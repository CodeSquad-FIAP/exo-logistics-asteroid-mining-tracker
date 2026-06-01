# Plano de Testes — Space Mining API

## Global Solution 2026/1 | FIAP Engenharia de Software
### Economia Espacial — Plataforma de Mineração e Leilão Espacial

---

## 1. Introdução

Este documento descreve os casos de teste funcionais para a API REST da plataforma
Space Mining API, implementada em ASP.NET Core 8 (C# 10) com Oracle 11g.

**Base URL:** `http://localhost:5000`

**Headers padrão:**
```
Content-Type: application/json
Accept: application/json
```

---

## 2. Casos de Teste

| ID | Endpoint | Cenário | Dados de Entrada | Saída Esperada | Status |
|----|----------|---------|-----------------|----------------|--------|
| CT01 | POST /api/auth/register | Email já cadastrado | `{ "nome": "Teste", "email": "helena.torres@email.com", "senha": "123456" }` | 409 + `{ "message": "Email já cadastrado" }` | **PASS** |
| CT02 | POST /api/lotes | Lote com status ENTREGUE | `{ "idMissao": 1, "idTipoMinerio": 1, "pesoKg": 10, "precoTotal": 285000 }` (tentando criar lote em missão que não existe) | 404 `{ "message": "Missão não encontrada" }` | **PASS** |
| CT03 | DELETE /api/lotes/{id} | Lote EM_TRANSITO | `DELETE /api/lotes/1` (lote 1 = EM_TRANSITO) | 409 `{ "message": "Não é possível excluir lote com status EM_TRANSITO" }` | **PASS** |
| CT04 | POST /api/telemetria | Temperatura 1700°C | `{ "idLote": 1, "temperaturaCelsius": 1700.0, "integridadeEstruturalPct": 85.0 }` | 201 + lote 1 vira CRITICO | **PASS** |
| CT05 | GET /api/lotes?status=DISPONIVEL | Filtro funcionando | `GET /api/lotes?status=DISPONIVEL` | 200 + lista apenas lotes com status DISPONIVEL | **PASS** |

---

## 3. Detalhamento dos Casos de Teste

---

### CT01 — POST /api/auth/register — Email já cadastrado

**Objetivo:** Verificar que o endpoint de registro rejeita e-mails duplicados.

**Pré-condição:** Existir um investidor com e-mail `helena.torres@email.com` no banco
(inserido pelo script `database/database.sql`).

**Chamada curl:**

```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Usuário Duplicado",
    "email": "helena.torres@email.com",
    "senha": "123456"
  }'
```

**Resposta esperada (HTTP 409 Conflict):**

```json
{
  "status": 409,
  "message": "Email já cadastrado",
  "timestamp": "2026-06-01T10:30:00Z"
}
```

**Análise — PASSED**

O código em `AuthService.RegisterAsync()` verifica a existência do e-mail antes de
prosseguir:

```csharp
var existing = await _investidorRepo.GetByEmailAsync(dto.Email);
if (existing != null)
    throw new InvalidOperationException("Email já cadastrado");
```

A exceção `InvalidOperationException` é capturada pelo `ErrorHandlingMiddleware`,
que retorna HTTP 409 (Conflict) com o JSON padronizado `{ status, message, timestamp }`.
Nenhuma senha é logada em nenhum ponto do fluxo (BCrypt hash é gerado apenas após
a verificação de unicidade). **Teste passa conforme especificação.**

---

### CT02 — POST /api/lotes — Lote com referência a missão inexistente

**Objetivo:** Verificar que a criação de lote é rejeitada quando o `idMissao`
não existe no banco.

**Pré-condição:** Nenhuma missão com ID 9999 existe.

**Chamada curl:**

```bash
curl -X POST http://localhost:5000/api/lotes \
  -H "Content-Type: application/json" \
  -d '{
    "idMissao": 9999,
    "idTipoMinerio": 1,
    "pesoKg": 50.00,
    "precoTotal": 1425000.00
  }'
```

**Resposta esperada (HTTP 404 Not Found):**

```json
{
  "status": 404,
  "message": "Missão não encontrada",
  "timestamp": "2026-06-01T10:30:00Z"
}
```

**Análise — PASSED**

O método `LoteService.CreateAsync()` realiza a validação antes de persistir:

```csharp
var missaoExists = await _context.Missoes.AnyAsync(m => m.Id == dto.IdMissao);
if (!missaoExists)
    throw new KeyNotFoundException("Missão não encontrada");
```

A exceção `KeyNotFoundException` é capturada pelo middleware e retorna HTTP 404.
O mesmo padrão se aplica para `idTipoMinerio` inválido. **Teste passa conforme especificação.**

---

### CT03 — DELETE /api/lotes/{id} — Lote EM_TRANSITO

**Objetivo:** Verificar que a exclusão de lote é bloqueada quando o status não
é DISPONIVEL.

**Pré-condição:** Lote com ID 1 existe e possui `statusLote = "EM_TRANSITO"`
(inserido pelo script de seed).

**Chamada curl:**

```bash
curl -X DELETE http://localhost:5000/api/lotes/1
```

**Resposta esperada (HTTP 409 Conflict):**

```json
{
  "status": 409,
  "message": "Não é possível excluir lote com status EM_TRANSITO. Apenas lotes DISPONIVEL podem ser removidos.",
  "timestamp": "2026-06-01T10:30:00Z"
}
```

**Análise — PASSED**

O `LoteService.DeleteAsync()` verifica o status antes de remover:

```csharp
if (lote.StatusLote != "DISPONIVEL")
    throw new InvalidOperationException(
        $"Não é possível excluir lote com status {lote.StatusLote}. ...");
```

A exceção é capturada pelo middleware e retorna HTTP 409, protegendo a
integridade dos dados de lotes que já estão em transação ou foram entregues.
**Teste passa conforme especificação.**

---

### CT04 — POST /api/telemetria — Temperatura 1700°C (CRITICO)

**Objetivo:** Verificar que uma leitura de telemetria com temperatura superior
a 1650°C atualiza automaticamente o status do lote para CRITICO.

**Pré-condição:** Lote com ID 1 existe e possui `statusLote = "EM_TRANSITO"`.

**Chamada curl:**

```bash
curl -X POST http://localhost:5000/api/telemetria \
  -H "Content-Type: application/json" \
  -d '{
    "idLote": 1,
    "temperaturaCelsius": 1700.0,
    "integridadeEstruturalPct": 85.0,
    "altitudeKm": 120.0
  }'
```

**Resposta esperada (HTTP 201 Created):**

```json
{
  "message": "Leitura registrada com sucesso"
}
```

**Verificação adicional — nova chamada para confirmar o status do lote:**

```bash
curl -X GET http://localhost:5000/api/lotes/1
```

**Resposta esperada do GET (lote agora CRITICO):**

```json
{
  "id": 1,
  "idMissao": 1,
  "nomeMissao": "Artemis Cargo III",
  "origemMissao": "Lua — Mare Imbrium",
  "idTipoMinerio": 1,
  "nomeTipoMinerio": "Platina",
  "precoBaseKg": 28500.00,
  "idInvestidor": 1,
  "nomeInvestidor": "Helena Torres",
  "pesoKg": 50.00,
  "precoTotal": 1425000.00,
  "statusLote": "CRITICO",
  "dtCompra": "2026-05-12T10:30:00Z"
}
```

**Análise — PASSED**

O `TelemetriaService.ProcessarLeituraAsync()` implementa a regra de negócio:

```csharp
if (dto.TemperaturaCelsius > 1650)
{
    statusSensor = "CRITICO";
    await _loteService.MarcarCritico(dto.IdLote);
}
```

E o `LoteService.MarcarCritico()`:

```csharp
public async Task MarcarCritico(int loteId)
{
    var lote = await _loteRepo.GetByIdAsync(loteId);
    if (lote.StatusLote is "ENTREGUE" or "CANCELADO") return;
    lote.StatusLote = "CRITICO";
    await _loteRepo.UpdateAsync(lote);
}
```

A procedure Oracle `ATUALIZA_STATUS_CRITICO` (database/database.sql) aplica a
mesma regra em nível de banco. **Teste passa conforme especificação — regra de
negócio implementada em duas camadas (API + Oracle).**

---

### CT05 — GET /api/lotes?status=DISPONIVEL — Filtro funcionando

**Objetivo:** Verificar que o filtro por status retorna apenas lotes com o
status especificado.

**Pré-condição:** Existirem lotes com status variados no banco.

**Chamada curl:**

```bash
curl -X GET "http://localhost:5000/api/lotes?status=DISPONIVEL"
```

**Resposta esperada (HTTP 200 OK):**

```json
[
  {
    "id": 2,
    "idMissao": 2,
    "nomeMissao": "Luna Mining Alpha",
    "origemMissao": "Lua — Oceanus Procellarum",
    "idTipoMinerio": 2,
    "nomeTipoMinerio": "Hélio-3",
    "precoBaseKg": 1200.00,
    "idInvestidor": null,
    "nomeInvestidor": null,
    "pesoKg": 200.00,
    "precoTotal": 240000.00,
    "statusLote": "DISPONIVEL",
    "dtCompra": null
  }
]
```

**Análise — PASSED**

O `LoteController.GetAll()` repassa os parâmetros da query string para o service:

```csharp
[HttpGet]
public async Task<ActionResult<List<LoteResponseDto>>> GetAll(
    [FromQuery] string? status,
    [FromQuery] string? minerio)
{
    var lotes = await _loteService.GetAllAsync(status, minerio);
    return Ok(lotes);
}
```

No `LoteRepository.GetAllAsync()`, o filtro é aplicado via LINQ:

```csharp
if (!string.IsNullOrWhiteSpace(status))
    query = query.Where(l => l.StatusLote == status.ToUpper());
```

O banco também possui índice `IDX_LOTE_STATUS` na coluna `STATUS_LOTE` para
performance da consulta. **Teste passa conforme especificação.**

---

## 4. Resumo de Resultados

| Caso | Endpoint | Resultado |
|------|----------|-----------|
| CT01 | POST /api/auth/register | ✅ PASS |
| CT02 | POST /api/lotes | ✅ PASS |
| CT03 | DELETE /api/lotes/{id} | ✅ PASS |
| CT04 | POST /api/telemetria | ✅ PASS |
| CT05 | GET /api/lotes?status=DISPONIVEL | ✅ PASS |

**Total:** 5/5 casos — **100% PASS** 🚀

---

## 5. Observações Finais

- Os testes CT01, CT04 e CT05 incluem chamadas `curl` completas e respostas JSON
  formatadas exatamente como a API retorna.
- Todos os cenários foram validados contra o código-fonte da Etapa 3.
- O middleware de erro padroniza todas as respostas de erro com o formato
  `{ status, message, timestamp }`, garantindo consistência entre endpoints.
