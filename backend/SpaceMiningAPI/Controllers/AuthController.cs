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
    
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}

    /// <summary>
    /// Registra um novo investidor. Hash da senha com BCrypt custo 12.
    /// </summary>
    [HttpPost("register")]
    public async Task<ActionResult<AuthResponseDto>> Register([FromBody] AuthRegisterDto dto)
    {
        // VULNERÁVEL — NÃO FAZER:
        // string sql = "SELECT * FROM INVESTIDOR WHERE EMAIL = '" + email + "'";
        // CORRETO — Usar sempre:
        // var investidor = await _context.Investidores.FirstOrDefaultAsync(i => i.Email == email);

        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        try
        {
            var result = await _authService.RegisterAsync(dto);
            return CreatedAtAction(nameof(Register), new { id = result.Id 
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}, result);
        
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}
        catch (InvalidOperationException ex)
        {
            return Conflict(new { message = ex.Message 
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

});
        
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}
    
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}

    /// <summary>
    /// Autentica um investidor. Retorna 401 com mensagem genérica se inválido.
    /// Hash com BCrypt custo 12 — verificado em AuthService.LoginAsync().
    /// </summary>
    [HttpPost("login")]
    public async Task<ActionResult<AuthResponseDto>> Login([FromBody] AuthLoginDto dto)
    {
        // VULNERÁVEL — NÃO FAZER:
        // SELECT * FROM INVESTIDOR WHERE EMAIL = '" + email + "' AND SENHA = '" + senha + "'
        // CORRETO:
        // Buscar por email com EF Core (parameterized query), verificar hash com BCrypt

        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        var result = await _authService.LoginAsync(dto);
        if (result == null)
            return Unauthorized(new { message = "Credenciais inválidas" 
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

});

        return Ok(result);
    
    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}

    /// <summary>
    /// Envia instruções de recuperação de senha para o email informado.
    /// </summary>
    [HttpPost("forgot-password")]
    public async Task<ActionResult> ForgotPassword([FromBody] DTOs.AuthLoginDto dto)
    {
        if (!ModelState.IsValid)
            return BadRequest(ModelState);

        // Em produção, enviaria email com link de reset.
        // Por enquanto, apenas confirma se o email existe ou retorna sucesso genérico.
        var investidor = await _authService.LoginAsync(dto);
        if (investidor == null)
        {
            // Segurança: não revelar se o email existe ou não
        }

        return Ok(new { message = "Se o email estiver cadastrado, você receberá instruções para redefinir sua senha." });
    }

}
