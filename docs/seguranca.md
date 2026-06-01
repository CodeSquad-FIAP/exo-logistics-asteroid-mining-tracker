# Documentação de Segurança — Space Mining API

## Global Solution 2026/1 | FIAP Engenharia de Software
### Economia Espacial — Plataforma de Mineração e Leilão Espacial

---

## 1. Introdução

Este documento descreve as medidas de segurança implementadas na Space Mining API,
mapeando cada ameaça do OWASP Top 10 para as mitigações aplicadas no código-fonte
da Etapa 3.

---

## 2. Matriz Ameaça × Mitigação (OWASP Top 10)

| ID | Ameaça OWASP | Mitigação | Arquivo / Método |
|----|-------------|-----------|------------------|
| A01 | **Injection** (SQLi) | Uso exclusivo de Entity Framework Core com LINQ parameterized queries. Nenhuma concatenação de strings SQL em nenhuma camada. | `Data/AppDbContext.cs` — DbSet + LINQ queries; `Repositories/*.cs` — `FirstOrDefaultAsync(i => i.Email == email)` |
| A02 | **Broken Authentication** | BCrypt.Net-Next com custo 12 (`workFactor: 12`). Hash gerado no registro, verificado no login. Senha nunca logada em texto puro. | `Services/AuthService.cs` — `RegisterAsync()`, `LoginAsync()` |
| A03 | **Sensitive Data Exposure** | Senhas trafegam apenas em HTTPS com body JSON (nunca em URL). Hash armazenado, nunca a senha original. Erros de login retornam mensagem genérica ("Credenciais inválidas") sem revelar se o email existe. | `Controllers/AuthController.cs` — login retorna `401 Unauthorized` com mensagem genérica |
| A04 | **XSS (Cross-Site Scripting)** | ASP.NET Core protege automaticamente contra XSS via output encoding do Razor/API. API REST retorna JSON, nunca HTML. Swagger desabilitado em produção. | `Program.cs` — Swagger apenas em Development |
| A05 | **Broken Access Control** | Validação de status em todas as operações de LOTE: DELETE bloqueado se status ≠ DISPONIVEL, UPDATE com regras de transição de status. | `Services/LoteService.cs` — `DeleteAsync()`, `UpdateAsync()` |
| A06 | **Security Misconfiguration** | Middleware global de erro padroniza respostas JSON, evitando vazamento de stack traces. `ORACLE_CONN_STRING` lida de variável de ambiente, nunca hardcoded. | `Middleware/ErrorHandlingMiddleware.cs`; `Program.cs` — env var |
| A07 | **Insecure Design** | DTOs separados para Request/Response, nunca expondo entidades do banco diretamente. Regras de negócio na camada Service (não no Controller). | `DTOs/*.cs` — separação Request/Response; `Services/*.cs` — lógica de negócio |
| A08 | **Input Validation** | Data Annotations em todos os DTOs: `[Required]`, `[EmailAddress]`, `[Range]`, `[MaxLength]`. `ModelState.IsValid` verificado em todos os endpoints POST/PUT. | `DTOs/*.cs` — Data Annotations; `Controllers/*.cs` — `BadRequest(ModelState)` |
| A09 | **Insufficient Logging** | Logs estruturados via `ILogger<ErrorHandlingMiddleware>` com níveis (Warning para 4xx, Error para 5xx). | `Middleware/ErrorHandlingMiddleware.cs` — `_logger.LogWarning()`, `_logger.LogError()` |
| A10 | **SSRF** | Chamadas HTTP não são feitas pela API a partir de input do usuário. O único POST externo é do `sensor_simulator.py` (IoT), que tem URL fixa via `--api-url`. | `iot/sensor_simulator.py` — `send_to_api()` com URL de argumento controlado |

---

## 3. BCrypt — Detalhes da Implementação

### Registro (`AuthService.RegisterAsync`)
```csharp
var senhaHash = BCrypt.Net.BCrypt.HashPassword(dto.Senha, workFactor: 12);
```

- **Algoritmo:** BCrypt (baseado em Blowfish)
- **Custo:** 12 (2¹² = 4.096 iterações) — recomendação mínima OWASP 2026
- **Salt:** Automático (128-bit, incorporado ao hash)
- **Formato armazenado:** `$2a$12$...` (59 caracteres)

### Login (`AuthService.LoginAsync`)
```csharp
var senhaValida = BCrypt.Net.BCrypt.Verify(dto.Senha, investidor.SenhaHash);
```

- **Timing-safe:** BCrypt.Net implementa comparação em tempo constante
- **Mensagem genérica:** Sempre retorna "Credenciais inválidas" independente de o email existir ou a senha estar errada

---

## 4. Prevenção contra SQL Injection

Em nenhum lugar da aplicação se concatena strings SQL. Todos os acessos a banco usam:

### Correto (EF Core — parameterized query):
```csharp
// LINQ — seguro contra SQL Injection
var investidor = await _context.Investidores
    .FirstOrDefaultAsync(i => i.Email == email);
```

### Incorreto (NÃO FAZER — vulnerável):
```csharp
// VULNERÁVEL — concatenação de string SQL
string sql = "SELECT * FROM INVESTIDOR WHERE EMAIL = '" + email + "'";
var cmd = new OracleCommand(sql, connection);
```

---

## 5. Validação de Entrada (Data Annotations)

Todos os DTOs de request possuem validação por Data Annotations:

### Exemplo — `AuthRegisterDto`
```csharp
[Required(ErrorMessage = "Nome é obrigatório")]
[MaxLength(200, ErrorMessage = "Nome deve ter no máximo 200 caracteres")]
public string Nome { get; set; } = string.Empty;

[Required(ErrorMessage = "Email é obrigatório")]
[EmailAddress(ErrorMessage = "Email inválido")]
[MaxLength(200, ErrorMessage = "Email deve ter no máximo 200 caracteres")]
public string Email { get; set; } = string.Empty;

[Required(ErrorMessage = "Senha é obrigatória")]
[MinLength(6, ErrorMessage = "Senha deve ter no mínimo 6 caracteres")]
[MaxLength(100, ErrorMessage = "Senha deve ter no máximo 100 caracteres")]
public string Senha { get; set; } = string.Empty;
```

### Exemplo — `SensorPayloadDto`
```csharp
[Range(-273.15, 10000, ErrorMessage = "Temperatura fora do intervalo")]
public decimal? TemperaturaCelsius { get; set; }

[Range(0, 100, ErrorMessage = "Integridade estrutural deve estar entre 0 e 100%")]
public decimal? IntegridadeEstruturalPct { get; set; }
```

### Validação no Controller
```csharp
if (!ModelState.IsValid)
    return BadRequest(ModelState);
```

---

## 6. Teste com OWASP ZAP

### Passo a passo

1. **Iniciar a API:**
   ```bash
   cd backend/SpaceMiningAPI
   dotnet run
   ```
   A API estará disponível em `http://localhost:5000`.

2. **Abrir o OWASP ZAP:**
   ```bash
   # Linux / macOS
   zap.sh
   
   # Windows
   zap.bat
   ```

3. **Configurar o Automated Scan:**
   - Na tela inicial, clique em **"Automated Scan"**
   - Em **"Target URL"**, insira: `http://localhost:5000`
   - Clique em **"Attack"**

4. **Aguardar a conclusão:**
   - O ZAP executará automaticamente:
     - Spider (crawler para descobrir endpoints)
     - Passive Scan (análise de respostas)
     - Active Scan (testes de injeção e vulnerabilidades ativas)
   - O processo leva de 2 a 10 minutos, dependendo da quantidade de endpoints

5. **Analisar resultados:**
   - Os alertas aparecerão na aba **"Alerts"**
   - Para exportar: **Report → Export Report → HTML**
   - Salve como `zap-report.html` na pasta `docs/`

6. **Interpretar alertas:**

### Alertas esperados em ambiente de desenvolvimento

| Alerta | Gravidade | Motivo | Aceitável? |
|--------|-----------|--------|------------|
| **Missing Anti-clickjacking Header** (X-Frame-Options) | Médio | API REST não renderiza em iframes, mas não envia o header. Em produção, adicionar middleware. | ✅ Aceitável em dev |
| **Server Leaks Version Information via Server Header** | Baixo | ASP.NET Core dev envia `Server: Kestrel`. Configurar `WebHostOptions` para suprimir em prod. | ✅ Aceitável em dev |
| **Content-Type Header Missing** | Baixo | Respostas de erro puro sem Content-Type. Nosso middleware já define `application/json`. | ❌ Falso positivo — verificar |
| **X-Content-Type-Options Header Missing** | Baixo | Header de proteção contra MIME sniffing. Adicionar `app.UseXContentTypeOptions()` em prod. | ✅ Aceitável em dev |
| **Cookie Without SameSite Attribute** | Baixo | Session cookie sem configuração. API REST é stateless (sem cookies de sessão). | ✅ Aceitável em dev |
| **SQL Injection** | Crítico | **Não esperado** — se aparecer, rever uso do EF Core. Com LINQ parameterized, não deve ocorrer. | ❌ **REJEITAR** — investigar imediatamente |

### Configurações recomendadas antes de produção

```csharp
// Program.cs — configurações de segurança adicionais
builder.WebHost.ConfigureKestrel(opts =>
{
    opts.AddServerHeader = false; // Remove "Server: Kestrel"
});

app.Use(async (context, next) =>
{
    context.Response.Headers.Append("X-Frame-Options", "DENY");
    context.Response.Headers.Append("X-Content-Type-Options", "nosniff");
    context.Response.Headers.Remove("Server");
    await next();
});
```

---

## 7. Checklist de Segurança

- [x] BCrypt custo 12 para hash de senhas
- [x] Nenhuma senha logada em texto puro
- [x] Mensagem genérica em falha de login (401 — "Credenciais inválidas")
- [x] SQL Injection mitigado via EF Core parameterized queries
- [x] Data Annotations em todos os DTOs de request
- [x] `ModelState.IsValid` em todos os endpoints POST/PUT
- [x] Middleware global de erro sem vazamento de stack trace
- [x] DTOs separados Request/Response (não expõe entidades do banco)
- [x] String de conexão via variável de ambiente
- [x] Swagger restrito a ambiente Development
- [ ] Adicionar rate limiting (`AspNetCoreRateLimit`)
- [ ] Adicionar JWT para autenticação stateless
- [ ] Adicionar HTTPS obrigatório em produção
- [ ] Adicionar `X-Frame-Options` e `X-Content-Type-Options` headers
- [ ] Suprimir header `Server` em produção

---

## 8. Referências

- [OWASP Top 10 — 2021](https://owasp.org/www-project-top-ten/)
- [BCrypt.Net-Next](https://github.com/BcryptNet/bcrypt.net)
- [OWASP ZAP](https://www.zaproxy.org/)
- [ASP.NET Core Security](https://learn.microsoft.com/en-us/aspnet/core/security/)
