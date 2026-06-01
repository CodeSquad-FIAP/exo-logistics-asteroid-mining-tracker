using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("MISSAO")]
public class Missao
{
    [Key]
    [Column("ID_MISSAO")]
    public int Id { get; set; }

    [Required]
    [MaxLength(200)]
    [Column("NOME")]
    public string Nome { get; set; } = string.Empty;

    [Required]
    [MaxLength(100)]
    [Column("ORIGEM")]
    public string Origem { get; set; } = string.Empty;

    [Required]
    [Column("DT_LANCAMENTO")]
    public DateTime DtLancamento { get; set; }

    [Required]
    [Column("DT_CHEGADA_ESTIMADA")]
    public DateTime DtChegadaEstimada { get; set; }

    [MaxLength(30)]
    [Column("STATUS_MISSAO")]
    public string StatusMissao { get; set; } = "ATIVA";

    public ICollection<Lote> Lotes { get; set; } = new List<Lote>();
}
