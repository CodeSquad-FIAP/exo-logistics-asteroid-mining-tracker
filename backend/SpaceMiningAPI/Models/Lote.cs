using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("LOTE")]
public class Lote
{
    [Key]
    [Column("ID_LOTE")]
    public int Id { get; set; }

    [Required]
    [Column("ID_MISSAO")]
    public int IdMissao { get; set; }

    [Required]
    [Column("ID_TIPO_MINERIO")]
    public int IdTipoMinerio { get; set; }

    [Column("ID_INVESTIDOR")]
    public int? IdInvestidor { get; set; }

    [Required]
    [Column("PESO_KG")]
    public decimal PesoKg { get; set; }

    [Required]
    [Column("PRECO_TOTAL")]
    public decimal PrecoTotal { get; set; }

    [MaxLength(20)]
    [Column("STATUS_LOTE")]
    public string StatusLote { get; set; } = "DISPONIVEL";

    [Column("DT_COMPRA")]
    public DateTime? DtCompra { get; set; }

    [ForeignKey("IdMissao")]
    public Missao? Missao { get; set; }

    [ForeignKey("IdTipoMinerio")]
    public TipoMinerio? TipoMinerio { get; set; }

    [ForeignKey("IdInvestidor")]
    public Investidor? Investidor { get; set; }

    public ICollection<Telemetria> Telemetrias { get; set; } = new List<Telemetria>();

    public ICollection<Lance> Lances { get; set; } = new List<Lance>();
}
