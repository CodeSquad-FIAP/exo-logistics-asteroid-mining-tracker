using SpaceMiningAPI.DTOs;

namespace SpaceMiningAPI.Services;

public interface ITelemetriaService
{
    Task ProcessarLeituraAsync(SensorPayloadDto dto);
}
