using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public class TelemetriaRepository : ITelemetriaRepository
{
    private readonly AppDbContext _context;

    public TelemetriaRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<Telemetria> CreateAsync(Telemetria telemetria)
    {
        _context.Telemetrias.Add(telemetria);
        await _context.SaveChangesAsync();
        return telemetria;
    }

    public async Task<List<Telemetria>> GetUltimasByLoteIdAsync(int loteId, int quantidade = 20)
    {
        return await _context.Telemetrias
            .Where(t => t.IdLote == loteId)
            .OrderByDescending(t => t.DtLeitura)
            .Take(quantidade)
            .OrderBy(t => t.DtLeitura)
            .ToListAsync();
    }
}
