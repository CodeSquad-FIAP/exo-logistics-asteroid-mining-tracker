using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public class LoteRepository : ILoteRepository
{
    private readonly AppDbContext _context;

    public LoteRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<List<Lote>> GetAllAsync(string? status = null, string? minerio = null)
    {
        var query = _context.Lotes
            .Include(l => l.Missao)
            .Include(l => l.TipoMinerio)
            .Include(l => l.Investidor)
            .AsQueryable();

        if (!string.IsNullOrWhiteSpace(status))
            query = query.Where(l => l.StatusLote == status.ToUpper());

        if (!string.IsNullOrWhiteSpace(minerio))
            query = query.Where(l => l.TipoMinerio != null && l.TipoMinerio.Nome.Contains(minerio));

        return await query.OrderByDescending(l => l.Id).ToListAsync();
    }

    public async Task<Lote?> GetByIdAsync(int id)
    {
        return await _context.Lotes
            .Include(l => l.Missao)
            .Include(l => l.TipoMinerio)
            .Include(l => l.Investidor)
            .FirstOrDefaultAsync(l => l.Id == id);
    }

    public async Task<Lote> CreateAsync(Lote lote)
    {
        _context.Lotes.Add(lote);
        await _context.SaveChangesAsync();
        return lote;
    }

    public async Task<Lote> UpdateAsync(Lote lote)
    {
        _context.Lotes.Update(lote);
        await _context.SaveChangesAsync();
        return lote;
    }

    public async Task<bool> DeleteAsync(int id)
    {
        var lote = await _context.Lotes.FindAsync(id);
        if (lote == null) return false;
        _context.Lotes.Remove(lote);
        await _context.SaveChangesAsync();
        return true;
    }
}
