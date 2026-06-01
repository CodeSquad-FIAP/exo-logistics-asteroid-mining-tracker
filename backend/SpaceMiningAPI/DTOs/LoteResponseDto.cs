namespace SpaceMiningAPI.DTOs;

public class LoteResponseDto
{
    public int Id { get; set; }
    public int IdMissao { get; set; }
    public string? NomeMissao { get; set; }
    public string? OrigemMissao { get; set; }
    public int IdTipoMinerio { get; set; }
    public string? NomeTipoMinerio { get; set; }
    public decimal PrecoBaseKg { get; set; }
    public int? IdInvestidor { get; set; }
    public string? NomeInvestidor { get; set; }
    public decimal PesoKg { get; set; }
    public decimal PrecoTotal { get; set; }
    public string StatusLote { get; set; } = string.Empty;
    public DateTime? DtCompra { get; set; }
}
