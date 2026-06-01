using System.ComponentModel.DataAnnotations;

namespace SpaceMiningAPI.DTOs;

public class SensorPayloadDto
{
    [Required(ErrorMessage = "ID do lote é obrigatório")]
    [Range(1, int.MaxValue, ErrorMessage = "ID do lote deve ser positivo")]
    public int IdLote { get; set; }

    [Range(-273.15, 10000, ErrorMessage = "Temperatura fora do intervalo")]
    public decimal? TemperaturaCelsius { get; set; }

    [Range(0, 100, ErrorMessage = "Integridade estrutural deve estar entre 0 e 100%")]
    public decimal? IntegridadeEstruturalPct { get; set; }

    [Range(0, 100000, ErrorMessage = "Altitude fora do intervalo")]
    public decimal? AltitudeKm { get; set; }
}
