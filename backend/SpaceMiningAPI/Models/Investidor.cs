using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace SpaceMiningAPI.Models;

[Table("INVESTIDOR")]
public class Investidor
{
    [Key]
    [Column("ID_INVESTIDOR")]
    public int Id { get; set; }

    [Required]
    [MaxLength(200)]
    [Column("NOME")]
    public string Nome { get; set; } = string.Empty;

    [Required]
    [MaxLength(200)]
    [Column("EMAIL")]
    public string Email { get; set; } = string.Empty;

    [Required]
    [MaxLength(500)]
    [Column("SENHA_HASH")]
    public string SenhaHash { get; set; } = string.Empty;

    [Column("DT_CADASTRO")]
    public DateTime DtCadastro { get; set; } = DateTime.UtcNow;

    public ICollection<Lote> Lotes { get; set; } = new List<Lote>();
}
