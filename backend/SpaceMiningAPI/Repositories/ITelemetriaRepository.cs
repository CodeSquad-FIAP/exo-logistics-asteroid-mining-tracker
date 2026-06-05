using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public interface ITelemetriaRepository
{
    Task<Telemetria> CreateAsync(Telemetria telemetria);
    Task<List<Telemetria>> GetUltimasByLoteIdAsync(int loteId, int quantidade = 20);
}
