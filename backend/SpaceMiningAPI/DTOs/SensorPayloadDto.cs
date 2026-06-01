namespace SpaceMiningAPI.DTOs;

public class SensorPayloadDto
{
    public int IdLote { get; set; }
    public decimal? TemperaturaCelsius { get; set; }
    public decimal? IntegridadeEstruturalPct { get; set; }
    public decimal? AltitudeKm { get; set; }
}
