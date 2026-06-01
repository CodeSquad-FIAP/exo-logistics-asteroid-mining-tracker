using Microsoft.AspNetCore.Mvc;
using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Services;

namespace SpaceMiningAPI.Controllers;

[ApiController]
[Route("api/lotes")]
public class LoteController : ControllerBase
{
    private readonly ILoteService _loteService;

    public LoteController(ILoteService loteService)
    {
        _loteService = loteService;
    }

    /// <summary>
    /// Retorna todos os lotes, com filtros opcionais por status e tipo de minério
    /// </summary>
    [HttpGet]
    public async Task<ActionResult<List<LoteResponseDto>>> GetAll(
        [FromQuery] string? status,
        [FromQuery] string? minerio)
    {
        var lotes = await _loteService.GetAllAsync(status, minerio);
        return Ok(lotes);
    }

    /// <summary>
    /// Retorna um lote específico pelo ID, incluindo dados da missão e tipo de minério
    /// </summary>
    [HttpGet("{id}")]
    public async Task<ActionResult<LoteResponseDto>> GetById(int id)
    {
        var lote = await _loteService.GetByIdAsync(id);
        if (lote == null)
            return NotFound(new { message = "Lote não encontrado" });
        return Ok(lote);
    }

    /// <summary>
    /// Cria um novo lote. Valida se a missão e o tipo de minério existem.
    /// </summary>
    [HttpPost]
    public async Task<ActionResult<LoteResponseDto>> Create([FromBody] LoteRequestDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            var lote = await _loteService.CreateAsync(dto);
            return CreatedAtAction(nameof(GetById), new { id = lote.Id }, lote);
        }
        catch (KeyNotFoundException ex)
        {
            return NotFound(new { message = ex.Message });
        }
    }

    /// <summary>
    /// Atualiza os dados de um lote. Aplica regras de negócio de transição de status.
    /// </summary>
    [HttpPut("{id}")]
    public async Task<ActionResult<LoteResponseDto>> Update(int id, [FromBody] LoteUpdateDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            var lote = await _loteService.UpdateAsync(id, dto);
            if (lote == null)
                return NotFound(new { message = "Lote não encontrado" });
            return Ok(lote);
        }
        catch (ArgumentException ex)
        {
            return BadRequest(new { message = ex.Message });
        }
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message });
        }
    }

    /// <summary>
    /// Remove um lote. Apenas permitido se status = DISPONIVEL.
    /// </summary>
    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(int id)
    {
        try
        {
            var deleted = await _loteService.DeleteAsync(id);
            if (!deleted)
                return NotFound(new { message = "Lote não encontrado" });
            return NoContent();
        }
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message });
        }
    }
}
