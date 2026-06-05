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

        if (dto.TemperaturaCelsius > 1650)
        {
            await _loteService.MarcarCritico(dto.IdLote);
        }
    }

    public async Task<List<TelemetriaResponseDto>> GetUltimasLeiturasAsync(int loteId, int quantidade = 20)
    {
        var leituras = await _telemetriaRepo.GetUltimasByLoteIdAsync(loteId, quantidade);
        return leituras.Select(l => new TelemetriaResponseDto
        {
            Id = l.Id,
            IdLote = l.IdLote,
            TemperaturaCelsius = l.TemperaturaCelsius,
            IntegridadeEstruturalPct = l.IntegridadeEstruturalPct,
            AltitudeKm = l.AltitudeKm,
            StatusSensor = l.StatusSensor,
            DtLeitura = l.DtLeitura
        }).ToList();
    }
}
