using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Models;
using SpaceMiningAPI.Repositories;

namespace SpaceMiningAPI.Services;

public class LoteService : ILoteService
{
    private readonly ILoteRepository _loteRepo;
    private readonly AppDbContext _context;

    public LoteService(ILoteRepository loteRepo, AppDbContext context)
    {
        _loteRepo = loteRepo;
        _context = context;
    }

    private static LoteResponseDto MapToDto(Lote lote)
    {
        return new LoteResponseDto
        {
            Id = lote.Id,
            IdMissao = lote.IdMissao,
            NomeMissao = lote.Missao?.Nome,
            OrigemMissao = lote.Missao?.Origem,
            IdTipoMinerio = lote.IdTipoMinerio,
            NomeTipoMinerio = lote.TipoMinerio?.Nome,
            PrecoBaseKg = lote.TipoMinerio?.PrecoBaseKg ?? 0,
            IdInvestidor = lote.IdInvestidor,
            NomeInvestidor = lote.Investidor?.Nome,
            PesoKg = lote.PesoKg,
            PrecoTotal = lote.PrecoTotal,
            StatusLote = lote.StatusLote,
            DtCompra = lote.DtCompra
        };
    }

    public async Task<List<LoteResponseDto>> GetAllAsync(string? status = null, string? minerio = null)
    {
        var lotes = await _loteRepo.GetAllAsync(status, minerio);
        return lotes.Select(MapToDto).ToList();
    }

    public async Task<LoteResponseDto?> GetByIdAsync(int id)
    {
        var lote = await _loteRepo.GetByIdAsync(id);
        return lote == null ? null : MapToDto(lote);
    }

    public async Task<LoteResponseDto> CreateAsync(LoteRequestDto dto)
    {
        var missaoExists = await _context.Missoes.AnyAsync(m => m.Id == dto.IdMissao);
        if (!missaoExists)
            throw new KeyNotFoundException("Missão não encontrada");

        var minerioExists = await _context.TiposMinerio.AnyAsync(t => t.Id == dto.IdTipoMinerio);
        if (!minerioExists)
            throw new KeyNotFoundException("Tipo de minério não encontrado");

        var lote = new Lote
        {
            IdMissao = dto.IdMissao,
            IdTipoMinerio = dto.IdTipoMinerio,
            PesoKg = dto.PesoKg,
            PrecoTotal = dto.PrecoTotal,
            StatusLote = "DISPONIVEL"
        };

        var created = await _loteRepo.CreateAsync(lote);
        return MapToDto(await _loteRepo.GetByIdAsync(created.Id)! 
            ?? throw new InvalidOperationException("Erro ao criar lote"));
    }

    public async Task<LoteResponseDto?> UpdateAsync(int id, LoteUpdateDto dto)
    {
        var lote = await _loteRepo.GetByIdAsync(id);
        if (lote == null) return null;

        if (dto.PesoKg.HasValue) lote.PesoKg = dto.PesoKg.Value;
        if (dto.PrecoTotal.HasValue) lote.PrecoTotal = dto.PrecoTotal.Value;

        if (!string.IsNullOrWhiteSpace(dto.StatusLote))
        {
            var validStatus = new[] { "DISPONIVEL", "EM_LEILAO", "EM_TRANSITO", "ENTREGUE", "CANCELADO", "CRITICO" };
            if (!validStatus.Contains(dto.StatusLote.ToUpper()))
                throw new ArgumentException($"Status inválido: {dto.StatusLote}");

            var oldStatus = lote.StatusLote;
            var newStatus = dto.StatusLote.ToUpper();

            // Regras de transição de status
            if (oldStatus == "ENTREGUE" || oldStatus == "CANCELADO")
                throw new InvalidOperationException(
                    $"Não é possível alterar status de lote {oldStatus}");

            lote.StatusLote = newStatus;

            if (newStatus == "EM_TRANSITO" && oldStatus == "DISPONIVEL")
                lote.DtCompra = DateTime.UtcNow;
        }

        var updated = await _loteRepo.UpdateAsync(lote);
        return MapToDto(updated);
    }

    public async Task<bool> DeleteAsync(int id)
    {
        var lote = await _loteRepo.GetByIdAsync(id);
        if (lote == null) return false;

        if (lote.StatusLote != "DISPONIVEL")
            throw new InvalidOperationException(
                $"Não é possível excluir lote com status {lote.StatusLote}. Apenas lotes DISPONIVEL podem ser removidos.");

        return await _loteRepo.DeleteAsync(id);
    }

    public async Task MarcarCritico(int loteId)
    {
        var lote = await _loteRepo.GetByIdAsync(loteId);
        if (lote == null)
            throw new KeyNotFoundException("Lote não encontrado");

        if (lote.StatusLote is "ENTREGUE" or "CANCELADO")
            return;

        lote.StatusLote = "CRITICO";
        await _loteRepo.UpdateAsync(lote);
    }
}
