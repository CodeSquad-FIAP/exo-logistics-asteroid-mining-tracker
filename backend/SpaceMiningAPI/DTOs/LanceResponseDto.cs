namespace SpaceMiningAPI.DTOs;

public class LanceResponseDto
{
    public int Id { get; set; }
    public int IdLote { get; set; }
    public int IdInvestidor { get; set; }
    public string? NomeInvestidor { get; set; }
    public decimal Valor { get; set; }
    public DateTime DtLance { get; set; }
}
