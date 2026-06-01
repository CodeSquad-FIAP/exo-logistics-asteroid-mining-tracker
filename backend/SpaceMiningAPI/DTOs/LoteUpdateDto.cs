using System.ComponentModel.DataAnnotations;

namespace SpaceMiningAPI.DTOs;

public class LoteUpdateDto
{
    [Range(0.01, 999999.99, ErrorMessage = "Peso deve ser positivo")]
    public decimal? PesoKg { get; set; }

    [Range(0.01, 999999999.99, ErrorMessage = "Preço total deve ser positivo")]
    public decimal? PrecoTotal { get; set; }

    [MaxLength(20, ErrorMessage = "Status deve ter no máximo 20 caracteres")]
    public string? StatusLote { get; set; }
}
