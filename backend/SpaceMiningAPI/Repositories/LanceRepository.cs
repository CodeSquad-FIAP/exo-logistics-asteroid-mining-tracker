using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public class LanceRepository : ILanceRepository
{
    private readonly AppDbContext _context;

    public LanceRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<List<Lance>> GetByLoteIdAsync(int loteId)
    {
        // SQLite nao suporta ORDER BY decimal, entao ordenamos no cliente
        var lances = await _context.Lances
            .Include(l => l.Investidor)
            .Where(l => l.IdLote == loteId)
            .ToListAsync();

        return lances.OrderByDescending(l => l.Valor).ToList();
    }

    public async Task<List<Lance>> GetByInvestidorIdAsync(int investidorId)
    {
        var lances = await _context.Lances
            .Include(l => l.Lote)
                .ThenInclude(l => l.TipoMinerio)
            .Where(l => l.IdInvestidor == investidorId)
            .ToListAsync();

        return lances.OrderByDescending(l => l.DtLance).ToList();
    }

    public async Task<Lance?> GetMaiorLanceAsync(int loteId)
    {
        var lances = await _context.Lances
            .Include(l => l.Investidor)
            .Where(l => l.IdLote == loteId)
            .ToListAsync();

        return lances.OrderByDescending(l => l.Valor).FirstOrDefault();
    }

    public async Task<int> GetTotalLancesAsync(int loteId)
    {
        return await _context.Lances.CountAsync(l => l.IdLote == loteId);
    }

    public async Task<Lance> CreateAsync(Lance lance)
    {
        _context.Lances.Add(lance);
        await _context.SaveChangesAsync();
        return lance;
    }
}
