namespace SpaceMiningAPI.DTOs;

public class AuthResponseDto
{
    public int Id { get; set; }
    public string Email { get; set; } = string.Empty;
    public string? Nome { get; set; }
}
