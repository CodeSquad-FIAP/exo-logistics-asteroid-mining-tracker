using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("LANCE")]
public class Lance
{
    [Key]
    [Column("ID_LANCE")]
    public int Id { get; set; }

    [Required]
    [Column("ID_LOTE")]
    public int IdLote { get; set; }

    [Required]
    [Column("ID_INVESTIDOR")]
    public int IdInvestidor { get; set; }

    [Required]
    [Column("VALOR")]
    public decimal Valor { get; set; }

    [Column("DT_LANCE")]
    public DateTime DtLance { get; set; } = DateTime.UtcNow;

    [ForeignKey("IdLote")]
    public Lote? Lote { get; set; }

    [ForeignKey("IdInvestidor")]
    public Investidor? Investidor { get; set; }
}
