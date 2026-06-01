using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("TELEMETRIA")]
public class Telemetria
{
    [Key]
    [Column("ID_TELEMETRIA")]
    public int Id { get; set; }

    [Required]
    [Column("ID_LOTE")]
    public int IdLote { get; set; }

    [Column("TEMPERATURA_CELSIUS")]
    public decimal? TemperaturaCelsius { get; set; }

    [Column("INTEGRIDADE_ESTRUTURAL_PCT")]
    public decimal? IntegridadeEstruturalPct { get; set; }

    [Column("ALTITUDE_KM")]
    public decimal? AltitudeKm { get; set; }

    [MaxLength(20)]
    [Column("STATUS_SENSOR")]
    public string? StatusSensor { get; set; }

    [Column("DT_LEITURA")]
    public DateTime DtLeitura { get; set; } = DateTime.UtcNow;

    [ForeignKey("IdLote")]
    public Lote? Lote { get; set; }
}
