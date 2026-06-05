using Microsoft.AspNetCore.Mvc;
using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Services;

namespace SpaceMiningAPI.Controllers;

[ApiController]
[Route("api/telemetria")]
public class TelemetriaController : ControllerBase
{
    private readonly ITelemetriaService _telemetriaService;

    public TelemetriaController(ITelemetriaService telemetriaService)
    {
        _telemetriaService = telemetriaService;
    }

    /// <summary>
    /// Recebe dados de telemetria de sensores IoT.
    /// </summary>
    [HttpPost]
    public async Task<IActionResult> Post([FromBody] SensorPayloadDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            await _telemetriaService.ProcessarLeituraAsync(dto);
            return Created(string.Empty, new { message = "Leitura registrada com sucesso" });
        }
        catch (KeyNotFoundException ex)
        {
            return NotFound(new { message = ex.Message });
        }
    }

    /// <summary>
    /// Retorna as ultimas N leituras de telemetria de um lote.
    /// </summary>
    [HttpGet("lote/{loteId}/ultimas")]
    public async Task<ActionResult<List<TelemetriaResponseDto>>> GetUltimas(int loteId, [FromQuery] int qtd = 20)
    {
        var leituras = await _telemetriaService.GetUltimasLeiturasAsync(loteId, qtd);
        return Ok(leituras);
    }
}
