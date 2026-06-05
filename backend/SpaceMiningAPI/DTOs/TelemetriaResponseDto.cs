namespace SpaceMiningAPI.DTOs;

public class TelemetriaResponseDto
{
    public int Id { get; set; }
    public int IdLote { get; set; }
    public decimal? TemperaturaCelsius { get; set; }
    public decimal? IntegridadeEstruturalPct { get; set; }
    public decimal? AltitudeKm { get; set; }
    public string? StatusSensor { get; set; }
    public DateTime DtLeitura { get; set; }
}
