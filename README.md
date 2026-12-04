# 🌌 Stellar Resources — Exo-Logistics & Asteroid Mining Tracker

**Global Solution 2026/1 | 3º Ano Engenharia de Software | FIAP**

> Plataforma full-stack para monitoramento e leilão de recursos minerais extraídos da Lua e de asteroides. Investidores terrestres podem adquirir lotes de Platina, Hélio-3 e Titânio enquanto as cargas ainda estão em trânsito orbital, com telemetria em tempo real dos módulos espaciais.

---

## 📋 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Stack Tecnológica](#-stack-tecnológica)
- [Pré-requisitos](#-pré-requisitos)
- [Banco de Dados (Oracle 11g)](#1-banco-de-dados-oracle-11g)
- [Backend API (C# ASP.NET Core)](#2-backend-api-c-aspnet-core)
- [Mobile (Kotlin Jetpack Compose)](#3-mobile-kotlin-jetpack-compose)
- [Simulação IoT (Python)](#4-simulação-iot-python)
- [Segurança](#-segurança)
- [Docker](#-docker)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Check-list de Requisitos](#-check-list-de-requisitos)
- [Integrantes](#-integrantes)

---

## 🚀 Sobre o Projeto

**Stellar Resources** é um MVP de economia espacial que conecta a exploração de recursos em corpos celestes com oportunidades de investimento na Terra.

### Funcionalidades

- **Welcome & Autenticação**: Tela inicial com identidade visual espacial, login com criptografia BCrypt, cadastro e recuperação de senha
- **Marketplace Interativo**: Catálogo de lotes minerais com filtros por tipo, visualização de preços e status em tempo real
- **Detalhe do Lote**: Informações completas do mineral, seção de leilão com lances, opção de adquirir lote
- **Leilão Ativo**: Lances registrados, maior lance destacado, encerramento de leilão
- **Dashboard de Telemetria**: Gráficos animados de temperatura de reentrada, integridade estrutural e altitude com dados IoT simulados
- **Simulação IoT**: Script Python que gera dados senoidais de sensores com alertas de condição crítica

### Tema

> **Economia Espacial** — Conectando a exploração de recursos em asteroides e na Lua com oportunidades reais de negócio na Terra, utilizando tecnologia full-stack distribuída e segura.

---

## 🛠️ Stack Tecnológica

| Frente | Tecnologia | Status |
|--------|-----------|--------|
| **Banco de Dados** | Oracle 11g — SQL / PL-SQL | ✅ |
| **Backend API** | C# com ASP.NET Core 6 (.NET 6) + EF Core | ✅ |
| **Mobile** | Kotlin com Jetpack Compose + Material Design 3 | ✅ |
| **Simulação IoT** | Python 3.10+ | ✅ |
| **Segurança** | BCrypt.Net-Next (custo 12) + Data Annotations | ✅ |
| **Versionamento** | Git + GitHub + Docker | ✅ |

### Tecnologias NÃO utilizadas (conforme requisitos)

❌ MySQL · ❌ MongoDB · ❌ PostgreSQL · ❌ Node.js · ❌ FastAPI · ❌ Flask · ❌ Spring Boot · ❌ Flutter · ❌ React Native

---

## 🛠️ Pré-requisitos

| Módulo | Tecnologia | Versão Mínima |
|--------|-----------|---------------|
| Banco de Dados | Oracle 11g Client + SQL\*Plus (ou Docker) | 11g |
| Backend API | .NET SDK | 6.0 |
| Mobile | Android Studio | Arctic Fox + |
| Mobile | Kotlin | 1.9+ |
| Mobile | Gradle | 8.0+ |
| IoT Simulator | Python | 3.10+ |
| IoT | pip: requests | — |

---

## 1️⃣ Banco de Dados (Oracle 11g)

### Modelo Relacional

**5 entidades:** TIPO_MINERIO, INVESTIDOR, MISSAO, LOTE, TELEMETRIA

- Relacionamentos com chaves estrangeiras e constraints de integridade
- Sequences Oracle para geração de IDs (sem AUTO_INCREMENT)
- Triggers para inserção automática de IDs
- Procedure PRC_MONITORAR_TEMPERATURA para alertas críticos (> 1650°C)
- 5 consultas SQL comentadas com regras de negócio

### Execução

```bash
# Opção 1 — Docker (recomendado)
# Defina a senha local do SYS/SYSTEM: ela não é versionada, use a mesma em ORACLE_CONN_STRING.
export ORACLE_PASSWORD="escolha-uma-senha-local"
docker run -d --name oracle-xe -p 1521:1521 -e ORACLE_PASSWORD="$ORACLE_PASSWORD" \
  -v oracle-xe-data:/u01/app/oracle/oradata gvenzl/oracle-xe:11

# Aguarde o banco ficar pronto (a inicialização do 11g leva alguns minutos):
docker logs -f oracle-xe   # até aparecer "DATABASE IS READY TO USE"

# Opção 2 — Docker Compose: NÃO existe serviço `oracle-db` no docker-compose.yml atual,
# então `docker-compose up -d oracle-db` falha. O compose hoje só define o serviço `api`
# (ver seção "Docker"). Para o Oracle, use a Opção 1. Pendente da equipe: adicionar um
# serviço `oracle-db` ao compose (imagem gvenzl/oracle-xe:11) ou remover esta opção.

# Conectar e executar script
sqlplus system/"$ORACLE_PASSWORD"@localhost:1521/XE
@database/database.sql
```

---

## 2️⃣ Backend API (C# ASP.NET Core)

### Arquitetura em Camadas

Controllers → Services → Repositories → Data (EF Core) → Oracle 11g

### Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | /api/lotes | Listar lotes (filtros: ?status=&minerio=) |
| GET | /api/lotes/{id} | Detalhe do lote |
| POST | /api/lotes | Criar novo lote |
| PUT | /api/lotes/{id} | Atualizar lote |
| DELETE | /api/lotes/{id} | Remover lote (apenas DISPONIVEL) |
| POST | /api/auth/register | Registrar investidor (BCrypt hash) |
| POST | /api/auth/login | Autenticar |
| POST | /api/telemetria | Receber leitura de sensor IoT |

### Execução

```bash
cd backend/SpaceMiningAPI
dotnet restore
dotnet build
dotnet run
# API em: http://localhost:5198/swagger
```

> **SDK necessário: .NET 6.0.** A API tem `TargetFramework` `net6.0` e usa
> `Oracle.EntityFrameworkCore` 6.21.190 — só o SDK .NET 6 compila e roda o projeto;
> um ambiente com apenas o SDK .NET 10 não basta, e a API **não** foi reescrita
> para .NET 10. **Stack completa não testada neste ambiente:** no teste de
> 04/12/2026 a API não subiu (só havia SDK .NET 10 na máquina), então a porta
> **5198 segue não verificada** — falta validar a API com Oracle 11g + .NET 6
> instalados (ou, no mínimo, com o SDK .NET 6 e o fallback SQLite).

### Banco de dados: Oracle ou SQLite (fallback)

A escolha do banco está em `backend/SpaceMiningAPI/Program.cs`, nesta ordem de prioridade:

1. Variável de ambiente `ORACLE_CONN_STRING` — se definida, a API usa Oracle.
2. `ConnectionStrings:OracleConnection` no `appsettings.json` — hoje o arquivo **não** tem
   nenhuma `ConnectionStrings` (só `Logging` e `AllowedHosts`); para usar esta via, adicione
   a entrada ao `appsettings.json` (ou a `appsettings.Development.json`, sem versionar senha).
3. Se nenhuma das duas existir, a API usa **SQLite local** (`spacedb_dev.sqlite`, com seed
   automático via `DbSeeder.Seed`) — é o modo mais rápido de testar sem Oracle.

Para apontar para o Oracle local (Opção 1 da seção 1), exporte a connection string com a
**mesma senha** de `ORACLE_PASSWORD` (nunca versione o valor):

```bash
export ORACLE_CONN_STRING="User Id=system;Password=$ORACLE_PASSWORD;Data Source=localhost:1521/XE"
```

> Formato a confirmar pela equipe na primeira execução contra o Oracle: o serviço `XE` e o
> usuário `system` são os mesmos do comando `sqlplus` da seção 1; o provedor é
> `Oracle.EntityFrameworkCore` 6.21.190 (ver `SpaceMiningAPI.csproj`). Com Oracle, o
> histórico de migrations vai para a tabela `__EFMigrationsHistory` no schema `SYSTEM`.

---

## 3️⃣ Mobile (Kotlin Jetpack Compose)

### Telas Implementadas (7 telas)

| Tela | Funcionalidades |
|------|----------------|
| **Welcome** | Branding espacial, acesso ao login ou cadastro |
| **Login** | Autenticação com credenciais, fallback offline |
| **Cadastro** | Criar conta com validação |
| **Esqueci Senha** | Recuperação de senha |
| **Marketplace** | Catálogo de lotes com filtros por tipo mineral |
| **Detalhe do Lote** | Comprar lote, dar lance em leilão, acessar dashboard |
| **Telemetria Dashboard** | Gráficos animados de temperatura, integridade, altitude |

### Fluxo de Navegação

```
Welcome → Login → Marketplace → Detalhe do Lote → Telemetria Dashboard
       → Cadastro
       → Esqueci Senha
```

### Execução

```bash
# Abrir no Android Studio: File → Open → mobile/SpaceMiningApp
# Sync Gradle: File → Sync Project with Gradle Files
# Conectar dispositivo ou usar emulador
# Run → Run 'app' (Shift+F10)
```

> **Nota:** O app funciona em modo offline com dados mockados. A conexão com a API é automática quando o backend está disponível.

> **gradlew (quebras de linha LF):** o script `mobile/SpaceMiningApp/gradlew`
> precisa de LF — com CRLF ele quebra no bash (`sed: unknown command`, só roda
> `:help`). O arquivo `.gitattributes` deste repositório força LF nesse arquivo
> em qualquer checkout, inclusive no Windows (onde o `autocrlf` do Git causava a
> conversão). Se o erro persistir num clone antigo, converta com
> `dos2unix mobile/SpaceMiningApp/gradlew`, ou contorne com o wrapper direto:
>
> ```bash
> cd mobile/SpaceMiningApp
> java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug
> ```
>
> Observação: o `gradlew` está versionado sem o bit de execução (`100644`); num
> checkout Linux/macOS, rode `chmod +x mobile/SpaceMiningApp/gradlew` antes de
> `./gradlew` (o bit ainda precisa ser corrigido num commit via git — ver PR).

---

## 4️⃣ Simulação IoT (Python)

### Funcionamento

O sensor_simulator.py gera dados de telemetria para módulos de carga espacial:

| Sensor | Faixa | Alerta |
|--------|-------|--------|
| 🌡️ Temperatura | 800°C - 1800°C | CRÍTICO > 1650°C |
| 🔧 Integridade Estrutural | 0% - 100% | CRÍTICO < 30% |
| 📏 Altitude | 0 - 400 km | Monitoramento contínuo |

### Execução

```bash
pip install requests

# Modo rápido (sem delay)
python iot/sensor_simulator.py --fast

# Com conexão à API
python iot/sensor_simulator.py --api http://localhost:5198

# Análise dos dados
python iot/data_analysis.py
```

---

## 🔒 Segurança

| Prática | Implementação |
|---------|--------------|
| Hash de Senhas | BCrypt.Net-Next com custo 12 |
| Validação de Entrada | Data Annotations em todos os DTOs |
| ModelState.IsValid | Verificação em todos os POST/PUT |
| Proteção SQL Injection | LINQ parametrizado |
| Exception Middleware | Tratamento centralizado de erros |
| OWASP ZAP | Documento docs/seguranca.md com guia |

---

## 🐳 Docker

```bash
# Subir a API (o compose atual só define o serviço `api`; não há Oracle nele)
docker-compose up -d

# API em: http://localhost:5198/swagger

# Parar
docker-compose down
```
> Atenção: o serviço `api` do `docker-compose.yml` não define `ORACLE_CONN_STRING` nem
> `depends_on` para o Oracle — no Docker, a API sobe com o fallback SQLite (com seed). Para
> ligar a API ao Oracle no Docker, adicione `ORACLE_CONN_STRING` ao `environment:` do
> serviço `api` (pendente de confirmação da equipe; ver `Program.cs`).


---

## 📁 Estrutura do Projeto

```
exo-logistics-asteroid-mining-tracker/
├── README.md
├── AGENTS.md
├── integrantes.txt
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── database/
│   └── database.sql
├── backend/
│   └── SpaceMiningAPI/  # projeto da API (csproj net6.0)
│       ├── Controllers/     # Lote, Auth, Telemetria
│       ├── Services/        # Regras de negócio
│       ├── Repositories/    # Acesso a dados
│       ├── Models/          # Entidades
│       ├── DTOs/            # Request/Response
│       ├── Data/            # AppDbContext
│       ├── Middleware/      # Error handling
│       └── Program.cs
├── mobile/
│   └── SpaceMiningApp/
│       └── app/src/main/java/br/fiap/spacemining/
│           ├── data/           # Modelos, MockData, API
│           ├── ui/theme/       # Cores espaciais
│           ├── ui/components/  # GlassCard, SpaceBackground
│           ├── ui/screens/     # 7 telas
│           └── viewmodel/      # MarketplaceViewModel
├── iot/
│   ├── sensor_simulator.py
│   └── data_analysis.py
└── docs/
    ├── plano_de_testes.md
    ├── seguranca.md
    └── GlobalSolution_Documentacao.md
```

---

## ✅ Check-list de Requisitos

| # | Requisito | Status |
|---|-----------|--------|
| 1️⃣ | Banco Oracle 11g - 5 tabelas, sequences, triggers, FKs, procedures | ✅ |
| 1️⃣ | Diagrama ER e consultas SQL | ✅ |
| 2️⃣ | API RESTful C# ASP.NET - 8 endpoints, camadas C/S/R | ✅ |
| 2️⃣ | Documentação Swagger | ✅ |
| 3️⃣ | Plano de Testes - 5 casos (CT01-CT05) | ✅ |
| 4️⃣ | Mobile - 7 telas, Jetpack Compose, MD3, mockado | ✅ |
| 5️⃣ | Segurança - BCrypt custo 12, validação, anti SQLi | ✅ |
| 6️⃣ | IoT - sensor_simulator.py + dashboard telemetria | ✅ |
| 📦 | Código completo + README + Docker | ✅ |
| 🚫 | Nenhuma tecnologia proibida utilizada | ✅ |

---

## 🎥 Vídeo Pitch

**Link:** [INSERIR LINK DO VÍDEO PITCH AQUI]

> Vídeo de até 3 minutos demonstrando o protótipo e explicando a solução.

> Pendente da equipe: substituir o placeholder pelo link real do vídeo pitch.
> Nenhum link foi inventado — o teste de 04/12/2026 confirmou que o vídeo ainda
> é placeholder.

---

## 👥 Integrantes

**CodeSquad - FIAP**

André Luiz
Arthur Corrêa
Kevin Benevides
Roger Viana
Yasmin Kimura

---

## 📅 Prazo de Entrega

**09/06/2026 às 23h55** — Plataforma FIAP

**Formato:** .zip com todo o código + docs/ + README.md + integrantes.txt

---

<div align="center">
  <p><strong>CodeSquad - FIAP</strong> · Global Solution 2026/1</p>
  <p>3º Ano · Engenharia de Software</p>
</div>
