using SpaceMiningAPI.DTOs;

namespace SpaceMiningAPI.Services;

public interface ILoteService
{
    Task<List<LoteResponseDto>> GetAllAsync(string? status = null, string? minerio = null);
    Task<LoteResponseDto?> GetByIdAsync(int id);
    Task<LoteResponseDto> CreateAsync(LoteRequestDto dto);
    Task<LoteResponseDto?> UpdateAsync(int id, LoteUpdateDto dto);
    Task<bool> DeleteAsync(int id);
    Task MarcarCritico(int loteId);
}
