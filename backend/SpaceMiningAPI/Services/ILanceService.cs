using SpaceMiningAPI.DTOs;

namespace SpaceMiningAPI.Services;

public interface ILanceService
{
    Task<LanceResponseDto> CriarLanceAsync(LanceRequestDto dto);
    Task<List<LanceResponseDto>> GetLancesPorLoteAsync(int loteId);
    Task<List<LanceResponseDto>> GetLancesPorInvestidorAsync(int investidorId);
    Task<LanceResponseDto?> GetMaiorLanceAsync(int loteId);
    Task<int> GetTotalLancesAsync(int loteId);
    Task<LanceResponseDto> FinalizarLeilaoAsync(int loteId);
}
