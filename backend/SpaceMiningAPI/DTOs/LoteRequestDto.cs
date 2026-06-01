using System.ComponentModel.DataAnnotations;

namespace SpaceMiningAPI.DTOs;

public class LoteRequestDto
{
    [Required(ErrorMessage = "ID da missão é obrigatório")]
    [Range(1, int.MaxValue, ErrorMessage = "ID da missão deve ser positivo")]
    public int IdMissao { get; set; }

    [Required(ErrorMessage = "ID do tipo de minério é obrigatório")]
    [Range(1, int.MaxValue, ErrorMessage = "ID do tipo de minério deve ser positivo")]
    public int IdTipoMinerio { get; set; }

    [Required(ErrorMessage = "Peso é obrigatório")]
    [Range(0.01, 999999.99, ErrorMessage = "Peso deve ser positivo")]
    public decimal PesoKg { get; set; }

    [Required(ErrorMessage = "Preço total é obrigatório")]
    [Range(0.01, 999999999.99, ErrorMessage = "Preço total deve ser positivo")]
    public decimal PrecoTotal { get; set; }
}
