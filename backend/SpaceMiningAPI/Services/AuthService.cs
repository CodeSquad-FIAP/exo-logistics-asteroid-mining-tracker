using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Models;
using SpaceMiningAPI.Repositories;

namespace SpaceMiningAPI.Services;

public class AuthService : IAuthService
{
    private readonly IInvestidorRepository _investidorRepo;

    public AuthService(IInvestidorRepository investidorRepo)
    {
        _investidorRepo = investidorRepo;
    }

    public async Task<AuthResponseDto> RegisterAsync(AuthRegisterDto dto)
    {
        var existing = await _investidorRepo.GetByEmailAsync(dto.Email);
        if (existing != null)
            throw new InvalidOperationException("Email já cadastrado");

        var senhaHash = BCrypt.Net.BCrypt.HashPassword(dto.Senha, workFactor: 12);

        var investidor = new Investidor
        {
            Nome = dto.Nome,
            Email = dto.Email,
            SenhaHash = senhaHash,
            DtCadastro = DateTime.UtcNow
        };

        var created = await _investidorRepo.CreateAsync(investidor);

        return new AuthResponseDto
        {
            Id = created.Id,
            Email = created.Email,
            Nome = created.Nome
        };
    }

    public async Task<AuthResponseDto?> LoginAsync(AuthLoginDto dto)
    {
        var investidor = await _investidorRepo.GetByEmailAsync(dto.Email);
        if (investidor == null)
            return null;

        var senhaValida = BCrypt.Net.BCrypt.Verify(dto.Senha, investidor.SenhaHash);
        if (!senhaValida)
            return null;

        return new AuthResponseDto
        {
            Id = investidor.Id,
            Email = investidor.Email,
            Nome = investidor.Nome
        };
    }
}
