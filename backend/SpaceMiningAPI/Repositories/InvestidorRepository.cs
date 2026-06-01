using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public class InvestidorRepository : IInvestidorRepository
{
    private readonly AppDbContext _context;

    public InvestidorRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<Investidor?> GetByEmailAsync(string email)
    {
        return await _context.Investidores.FirstOrDefaultAsync(i => i.Email == email);
    }

    public async Task<Investidor?> GetByIdAsync(int id)
    {
        return await _context.Investidores.FindAsync(id);
    }

    public async Task<Investidor> CreateAsync(Investidor investidor)
    {
        _context.Investidores.Add(investidor);
        await _context.SaveChangesAsync();
        return investidor;
    }
}
