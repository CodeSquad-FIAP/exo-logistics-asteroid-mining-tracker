using SpaceMiningAPI.DTOs;

namespace SpaceMiningAPI.Services;

public interface IAuthService
{
    Task<AuthResponseDto> RegisterAsync(AuthRegisterDto dto);
    Task<AuthResponseDto?> LoginAsync(AuthLoginDto dto);
}
