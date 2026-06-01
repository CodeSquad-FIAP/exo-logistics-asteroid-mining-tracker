namespace SpaceMiningAPI.DTOs;

public class LoteRequestDto
{
    public int IdMissao { get; set; }
    public int IdTipoMinerio { get; set; }
    public decimal PesoKg { get; set; }
    public decimal PrecoTotal { get; set; }
}
