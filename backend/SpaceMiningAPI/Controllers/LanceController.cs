using Microsoft.AspNetCore.Mvc;
using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Services;

namespace SpaceMiningAPI.Controllers;

[ApiController]
[Route("api/lances")]
public class LanceController : ControllerBase
{
    private readonly ILanceService _lanceService;

    public LanceController(ILanceService lanceService)
    {
        _lanceService = lanceService;
    }

    /// <summary>
    /// Registra um novo lance em um lote em leilao.
    /// </summary>
    [HttpPost]
    public async Task<ActionResult<LanceResponseDto>> CriarLance([FromBody] LanceRequestDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            var lance = await _lanceService.CriarLanceAsync(dto);
            return CreatedAtAction(nameof(GetLancesPorLote), new { loteId = dto.IdLote }, lance);
        }
        catch (KeyNotFoundException ex)
        {
            return NotFound(new { message = ex.Message });
        }
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message });
        }
    }

    /// <summary>
    /// Retorna todos os lances de um lote, ordenados do maior para o menor valor.
    /// </summary>
    [HttpGet("lote/{loteId}")]
    public async Task<ActionResult<List<LanceResponseDto>>> GetLancesPorLote(int loteId)
    {
        var lances = await _lanceService.GetLancesPorLoteAsync(loteId);
        return Ok(lances);
    }

    /// <summary>
    /// Retorna o maior lance de um lote.
    /// </summary>
    [HttpGet("lote/{loteId}/maior")]
    public async Task<ActionResult<LanceResponseDto>> GetMaiorLance(int loteId)
    {
        var lance = await _lanceService.GetMaiorLanceAsync(loteId);
        if (lance == null)
            return Ok(new { message = "Nenhum lance registrado para este lote", maiorLance = (object?)null });
        return Ok(new { maiorLance = lance });
    }

    /// <summary>
    /// Retorna todos os lances de um investidor.
    /// </summary>
    [HttpGet("investidor/{investidorId}")]
    public async Task<ActionResult<List<LanceResponseDto>>> GetLancesPorInvestidor(int investidorId)
    {
        var lances = await _lanceService.GetLancesPorInvestidorAsync(investidorId);
        return Ok(lances);
    }

    /// <summary>
    /// Finaliza o leilao de um lote. O maior lance vence,
    /// o lote e atribuido ao investidor vencedor e o status muda para EM_TRANSITO.
    /// </summary>
    [HttpPost("finalizar/{loteId}")]
    public async Task<ActionResult<LanceResponseDto>> FinalizarLeilao(int loteId)
    {
        try
        {
            var vencedor = await _lanceService.FinalizarLeilaoAsync(loteId);
            return Ok(new
            {
                message = "Leilao finalizado com sucesso",
                vencedor
            });
        }
        catch (KeyNotFoundException ex)
        {
            return NotFound(new { message = ex.Message });
        }
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message });
        }
    }
}
