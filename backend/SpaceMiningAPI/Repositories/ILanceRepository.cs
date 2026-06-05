using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public interface ILanceRepository
{
    Task<List<Lance>> GetByLoteIdAsync(int loteId);
    Task<List<Lance>> GetByInvestidorIdAsync(int investidorId);
    Task<Lance?> GetMaiorLanceAsync(int loteId);
    Task<int> GetTotalLancesAsync(int loteId);
    Task<Lance> CreateAsync(Lance lance);
}
