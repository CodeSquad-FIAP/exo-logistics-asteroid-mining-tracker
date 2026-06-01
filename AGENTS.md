# Global Solution 2026/1 — FIAP 3º Ano Engenharia de Software
# Tema: Economia Espacial | Plataforma de Mineração e Leilão Espacial

## O Que É Este Projeto

Plataforma digital para monitoramento e leilão de recursos minerais extraídos da Lua e de
asteroides. Investidores terrestres compram "lotes" de Platina (Pt), Hélio-3 (He-3) e
Titânio (Ti) enquanto as cargas ainda estão em trânsito orbital rumo à Terra.
O sistema monitora em tempo real a telemetria dos módulos de carga via sensores IoT.

## Stack Tecnológico — Imutável (regras da instituição)

| Frente         | Tecnologia                                            |
|----------------|-------------------------------------------------------|
| Banco de Dados | Oracle 11g — SQL / PL-SQL                            |
| Backend API    | C# 10 com ASP.NET Core 6 e Entity Framework Core 6   |
| Mobile         | Kotlin com Jetpack Compose e Material Design 3       |
| Simulação IoT  | Python 3.10+                                          |
| Segurança      | BCrypt.Net-Next (custo mínimo 12) + OWASP ZAP audit  |
| Versionamento  | Git + Docker (diferencial)                           |

NÃO usar jamais: MySQL, MongoDB, PostgreSQL, Node.js, FastAPI, Flask,
Spring Boot, Flutter, React Native, AUTO_INCREMENT, IDENTITY.

## Estrutura de Pastas — Criar Exatamente Assim

```
GlobalSolution2026/
├── AGENTS.md
├── README.md
├── integrantes.txt
├── database/
│   └── database.sql
├── backend/
│   └── SpaceMiningAPI/
│       ├── Controllers/
│       ├── Services/
│       ├── Repositories/
│       ├── Models/
│       ├── DTOs/
│       ├── Data/
│       ├── Middleware/
│       └── Program.cs
├── mobile/
│   └── SpaceMiningApp/
│       └── app/src/main/java/br/fiap/spacemining/
│           ├── ui/screens/
│           ├── ui/components/
│           ├── ui/theme/
│           ├── viewmodel/
│           └── data/MockData.kt
├── iot/
│   ├── sensor_simulator.py
│   └── data_analysis.py
└── docs/
    ├── plano_de_testes.md
    ├── seguranca.md
    └── GlobalSolution_Documentacao.md
```

## Regras de Negócio — Aplicar em Todas as Camadas

1. Lote comprável apenas se status = DISPONIVEL ou EM_TRANSITO. Qualquer outro → HTTP 409.
2. Lote com status ENTREGUE ou CANCELADO: retornar 409 com mensagem clara.
3. Hierarquia de preço base por kg: Platina > Hélio-3 > Titânio.
4. Cada investidor pode ter múltiplos lotes; cada lote pertence a exatamente 1 missão.
5. Telemetria com temperatura > 1650°C → atualizar status do lote para CRITICO automaticamente.

## Nomenclatura Consistente Entre Todas as Camadas

```
Oracle (tabelas):  TIPO_MINERIO | INVESTIDOR | MISSAO | LOTE | TELEMETRIA
Oracle (status):   DISPONIVEL | EM_TRANSITO | ENTREGUE | CANCELADO | CRITICO
C# (classes):      TipoMinerio | Investidor | Missao | Lote | Telemetria
Endpoints:         /api/lotes | /api/missoes | /api/investidores | /api/telemetria | /api/auth
JSON (campos):     camelCase — loteId, missaoId, statusLote, temperaturaCelsius
Kotlin (classes):  Lote | Missao | Investidor (mirror dos DTOs da API)
Python (campos):   snake_case — lote_id, missao_id, temperatura_celsius
```

## Armadilhas Críticas do Oracle 11g

- DROP TABLE sem IF EXISTS → usar bloco PL/SQL com EXCEPTION WHEN OTHERS THEN NULL
- Auto-increment → CREATE SEQUENCE seq_nome START WITH 1 INCREMENT BY 1 + TRIGGER BEFORE INSERT
- VARCHAR2 máximo 4000 bytes; usar CLOB para textos longos
- DATE já inclui hora; usar TIMESTAMP para precisão de milissegundos
- SYSDATE para data atual (não NOW() nem GETDATE())

## Verificação de Build por Frente

```bash
# Banco (Frente 1)
sqlplus system/"$ORACLE_PASSWORD"@localhost:1521/XE @database/database.sql

# API (Frente 2)
cd backend/SpaceMiningAPI && dotnet build

# IoT (Frente 6)
python -m py_compile iot/sensor_simulator.py && echo "IoT OK"

# Mobile (Frente 4) — dentro da pasta do projeto Android
./gradlew assembleDebug
```

## Entrega Acadêmica

- Prazo: 09/06/2026 às 23h55 na plataforma FIAP
- Formato: arquivo .zip com todo o código + docs/ + README.md + integrantes.txt
- Pontuação: 15 pontos para o projeto + 5 pontos para vídeo pitch de 3 minutos
- Grupos de até 5 integrantes; desenvolvimento individual não é permitido
- Integração entre módulos NÃO é obrigatória; cada frente avaliada independentemente
