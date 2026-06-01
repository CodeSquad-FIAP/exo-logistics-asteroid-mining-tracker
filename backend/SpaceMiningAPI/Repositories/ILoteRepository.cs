using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public interface ILoteRepository
{
    Task<List<Lote>> GetAllAsync(string? status = null, string? minerio = null);
    Task<Lote?> GetByIdAsync(int id);
    Task<Lote> CreateAsync(Lote lote);
    Task<Lote> UpdateAsync(Lote lote);
    Task<bool> DeleteAsync(int id);
}
