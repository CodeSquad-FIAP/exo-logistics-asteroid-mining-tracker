using SpaceMiningAPI.DTOs;

namespace SpaceMiningAPI.Services;

public interface ITelemetriaService
{
    Task ProcessarLeituraAsync(SensorPayloadDto dto);
    Task<List<TelemetriaResponseDto>> GetUltimasLeiturasAsync(int loteId, int quantidade = 20);
}
