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
}
