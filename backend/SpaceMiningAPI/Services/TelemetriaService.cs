using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Models;
using SpaceMiningAPI.Repositories;

namespace SpaceMiningAPI.Services;

public class TelemetriaService : ITelemetriaService
{
    private readonly ITelemetriaRepository _telemetriaRepo;
    private readonly ILoteService _loteService;

    public TelemetriaService(ITelemetriaRepository telemetriaRepo, ILoteService loteService)
    {
        _telemetriaRepo = telemetriaRepo;
        _loteService = loteService;
    }

    public async Task ProcessarLeituraAsync(SensorPayloadDto dto)
    {
        var statusSensor = "NOMINAL";
        if (dto.TemperaturaCelsius > 1650)
            statusSensor = "CRITICO";
        else if (dto.TemperaturaCelsius > 1200)
            statusSensor = "ATENCAO";

        var telemetria = new Telemetria
        {
            IdLote = dto.IdLote,
            TemperaturaCelsius = dto.TemperaturaCelsius,
            IntegridadeEstruturalPct = dto.IntegridadeEstruturalPct,
            AltitudeKm = dto.AltitudeKm,
            StatusSensor = statusSensor,
            DtLeitura = DateTime.UtcNow
        };

        await _telemetriaRepo.CreateAsync(telemetria);

        // Regra: temperatura > 1650°C → marcar lote como CRITICO
        if (dto.TemperaturaCelsius > 1650)
        {
            await _loteService.MarcarCritico(dto.IdLote);
        }
    }
}
