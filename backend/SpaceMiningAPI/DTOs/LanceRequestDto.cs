using System.ComponentModel.DataAnnotations;

namespace SpaceMiningAPI.DTOs;

public class LanceRequestDto
{
    [Required(ErrorMessage = "ID do lote é obrigatorio")]
    [Range(1, int.MaxValue, ErrorMessage = "ID do lote deve ser positivo")]
    public int IdLote { get; set; }

    [Required(ErrorMessage = "ID do investidor é obrigatorio")]
    [Range(1, int.MaxValue, ErrorMessage = "ID do investidor deve ser positivo")]
    public int IdInvestidor { get; set; }

    [Required(ErrorMessage = "Valor do lance é obrigatorio")]
    [Range(0.01, 9999999999.99, ErrorMessage = "Valor deve ser positivo")]
    public decimal Valor { get; set; }
}
