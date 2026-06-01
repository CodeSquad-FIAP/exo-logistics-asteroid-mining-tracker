using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public interface IInvestidorRepository
{
    Task<Investidor?> GetByEmailAsync(string email);
    Task<Investidor?> GetByIdAsync(int id);
    Task<Investidor> CreateAsync(Investidor investidor);
}
