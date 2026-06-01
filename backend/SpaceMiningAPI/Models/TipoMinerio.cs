using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("TIPO_MINERIO")]
public class TipoMinerio
{
    [Key]
    [Column("ID_TIPO_MINERIO")]
    public int Id { get; set; }

    [Required]
    [MaxLength(50)]
    [Column("NOME")]
    public string Nome { get; set; } = string.Empty;

    [Required]
    [Column("PRECO_BASE_KG")]
    public decimal PrecoBaseKg { get; set; }

    [MaxLength(500)]
    [Column("DESCRICAO")]
    public string? Descricao { get; set; }
}
