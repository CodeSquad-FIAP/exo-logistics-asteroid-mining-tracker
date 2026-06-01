using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Repositories;

public interface ITelemetriaRepository
{
    Task<Telemetria> CreateAsync(Telemetria telemetria);
}
