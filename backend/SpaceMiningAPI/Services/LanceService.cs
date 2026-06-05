using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Models;
using SpaceMiningAPI.Repositories;

namespace SpaceMiningAPI.Services;

public class LanceService : ILanceService
{
    private readonly ILanceRepository _lanceRepo;
    private readonly ILoteRepository _loteRepo;
    private readonly IInvestidorRepository _investidorRepo;

    public LanceService(ILanceRepository lanceRepo, ILoteRepository loteRepo, IInvestidorRepository investidorRepo)
    {
        _lanceRepo = lanceRepo;
        _loteRepo = loteRepo;
        _investidorRepo = investidorRepo;
    }

    private static LanceResponseDto MapToDto(Lance lance)
    {
        return new LanceResponseDto
        {
            Id = lance.Id,
            IdLote = lance.IdLote,
            IdInvestidor = lance.IdInvestidor,
            NomeInvestidor = lance.Investidor?.Nome,
            Valor = lance.Valor,
            DtLance = lance.DtLance
        };
    }

    public async Task<LanceResponseDto> CriarLanceAsync(LanceRequestDto dto)
    {
        // Validar lote
        var lote = await _loteRepo.GetByIdAsync(dto.IdLote);
        if (lote == null)
            throw new KeyNotFoundException("Lote nao encontrado");

        if (lote.StatusLote != "EM_LEILAO")
            throw new InvalidOperationException(
                $"Lote nao esta em leilao. Status atual: {lote.StatusLote}");

        // Validar investidor
        var investidor = await _investidorRepo.GetByIdAsync(dto.IdInvestidor);
        if (investidor == null)
            throw new KeyNotFoundException("Investidor nao encontrado");

        // Validar valor minimo (preco total do lote)
        if (dto.Valor < lote.PrecoTotal)
            throw new InvalidOperationException(
                $"Lance minimo e de R$ {lote.PrecoTotal:N2}. Valor informado: R$ {dto.Valor:N2}");

        // Validar se ja existe lance maior
        var maiorLance = await _lanceRepo.GetMaiorLanceAsync(dto.IdLote);
        if (maiorLance != null && dto.Valor <= maiorLance.Valor)
            throw new InvalidOperationException(
                $"Ja existe um lance maior (R$ {maiorLance.Valor:N2}). Seu lance deve superar este valor.");

        var lance = new Lance
        {
            IdLote = dto.IdLote,
            IdInvestidor = dto.IdInvestidor,
            Valor = dto.Valor,
            DtLance = DateTime.UtcNow
        };

        var created = await _lanceRepo.CreateAsync(lance);
        return MapToDto(created);
    }

    public async Task<List<LanceResponseDto>> GetLancesPorLoteAsync(int loteId)
    {
        var lances = await _lanceRepo.GetByLoteIdAsync(loteId);
        return lances.Select(MapToDto).ToList();
    }

    public async Task<List<LanceResponseDto>> GetLancesPorInvestidorAsync(int investidorId)
    {
        var lances = await _lanceRepo.GetByInvestidorIdAsync(investidorId);
        return lances.Select(MapToDto).ToList();
    }

    public async Task<LanceResponseDto?> GetMaiorLanceAsync(int loteId)
    {
        var lance = await _lanceRepo.GetMaiorLanceAsync(loteId);
        return lance == null ? null : MapToDto(lance);
    }

    public async Task<int> GetTotalLancesAsync(int loteId)
    {
        return await _lanceRepo.GetTotalLancesAsync(loteId);
    }

    public async Task<LanceResponseDto> FinalizarLeilaoAsync(int loteId)
    {
        var lote = await _loteRepo.GetByIdAsync(loteId);
        if (lote == null)
            throw new KeyNotFoundException("Lote nao encontrado");

        if (lote.StatusLote != "EM_LEILAO")
            throw new InvalidOperationException(
                $"Lote nao esta em leilao. Status atual: {lote.StatusLote}");

        var maiorLance = await _lanceRepo.GetMaiorLanceAsync(loteId);
        if (maiorLance == null)
            throw new InvalidOperationException(
                "Nao ha lances para este lote. O leilao nao pode ser finalizado.");

        // Atualiza lote: vencedor leva, status vira EM_TRANSITO
        lote.IdInvestidor = maiorLance.IdInvestidor;
        lote.PrecoTotal = maiorLance.Valor;
        lote.StatusLote = "EM_TRANSITO";
        lote.DtCompra = DateTime.UtcNow;

        await _loteRepo.UpdateAsync(lote);

        return MapToDto(maiorLance);
    }
}
