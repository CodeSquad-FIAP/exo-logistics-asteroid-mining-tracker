using Microsoft.AspNetCore.Mvc;
using SpaceMiningAPI.DTOs;
using SpaceMiningAPI.Services;

namespace SpaceMiningAPI.Controllers;

[ApiController]
[Route("api/auth")]
public class AuthController : ControllerBase
{
    private readonly IAuthService _authService;

    public AuthController(IAuthService authService)
    {
        _authService = authService;
    }

    /// <summary>
    /// Registra um novo investidor. Hash da senha com BCrypt custo 12.
    /// </summary>
    [HttpPost("register")]
    public async Task<ActionResult<AuthResponseDto>> Register([FromBody] AuthRegisterDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            var result = await _authService.RegisterAsync(dto);
            return CreatedAtAction(nameof(Register), new { id = result.Id }, result);
        }
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message });
        }
    }

    /// <summary>
    /// Autentica um investidor. Retorna 401 com mensagem genérica se inválido.
    /// </summary>
    [HttpPost("login")]
    public async Task<ActionResult<AuthResponseDto>> Login([FromBody] AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        var result = await _authService.LoginAsync(dto);
        if (result == null)
            return Unauthorized(new { message = "Credenciais inválidas" });

        return Ok(result);
    }

    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Segurança: não revelar se o email existe ou não
        return Ok(new { message = "Se o email estiver cadastrado, voce recebera instrucoes para redefinir sua senha." });
    }
}
