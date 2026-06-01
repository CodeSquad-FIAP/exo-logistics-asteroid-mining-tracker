# 🚀 Space Mining Platform — Global Solution 2026/1 FIAP

**Plataforma digital para monitoramento e leilão de recursos minerais extraídos da Lua e de asteroides.** Investidores terrestres compram lotes de Platina (Pt), Hélio-3 (He-3) e Titânio (Ti) enquanto as cargas ainda estão em trânsito orbital rumo à Terra. Sensores IoT monitoram a telemetria dos módulos de carga em tempo real, com alertas automáticos para condições críticas de reentrada atmosférica.

---

## 📋 Índice

- [Pré-requisitos](#pré-requisitos)
- [Módulos](#módulos)
  - [1. Banco de Dados (Oracle 11g)](#1-banco-de-dados-oracle-11g)
  - [2. Backend API (C# ASP.NET Core)](#2-backend-api-c-aspnet-core)
  - [3. Mobile (Kotlin Jetpack Compose)](#3-mobile-kotlin-jetpack-compose)
  - [4. IoT Simulator (Python)](#4-iot-simulator-python)
- [Docker](#docker)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Vídeo Pitch](#vídeo-pitch)

---

## 🛠️ Pré-requisitos

| Módulo | Tecnologia | Versão Mínima |
|--------|-----------|---------------|
| Banco de Dados | Oracle 11g Client + SQL*Plus | 11g |
| Backend API | .NET SDK | 6.0 (compilado com 8.0) |
| Mobile | Android Studio + Kotlin | Arctic Fox + 1.8 |
| IoT Simulator | Python | 3.10+ |

---

## 📦 Módulos

### 1. Banco de Dados (Oracle 11g)

```bash
# 1. Conectar ao Oracle XE
sqlplus system/"$ORACLE_PASSWORD"@localhost:1521/XE

# 2. Executar o script completo
@database/database.sql

# 3. Verificar as tabelas criadas
SELECT TABLE_NAME FROM USER_TABLES;

# 4. Verificar os dados inseridos
SELECT * FROM TIPO_MINERIO;

# 5. Testar a procedure de status crítico
EXEC ATUALIZA_STATUS_CRITICO(1, 1700);
```

**Tabelas:** `TIPO_MINERIO`, `INVESTIDOR`, `MISSAO`, `LOTE`, `TELEMETRIA`

**Status:** `DISPONIVEL`, `EM_TRANSITO`, `ENTREGUE`, `CANCELADO`, `CRITICO`

---

### 2. Backend API (C# ASP.NET Core)

```bash
# 1. Navegar até o diretório da API
cd backend/SpaceMiningAPI

# 2. Restaurar pacotes NuGet
dotnet restore

# 3. Compilar o projeto
dotnet build

# 4. Executar a API (Oracle deve estar rodando)
set ORACLE_CONN_STRING="User Id=system;Password=$ORACLE_PASSWORD;Data Source=localhost:1521/XE;"
dotnet run

# 5. Acessar o Swagger
# http://localhost:5000/swagger
```

**Endpoints:**
| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/lotes` | Listar lotes (filtros: `?status=&minerio=`) |
| GET | `/api/lotes/{id}` | Detalhe do lote |
| POST | `/api/lotes` | Criar lote |
| PUT | `/api/lotes/{id}` | Atualizar lote |
| DELETE | `/api/lotes/{id}` | Remover lote (só DISPONIVEL) |
| POST | `/api/auth/register` | Registrar investidor |
| POST | `/api/auth/login` | Autenticar |
| POST | `/api/telemetria` | Receber leitura IoT |

---

### 3. Mobile (Kotlin Jetpack Compose)

```bash
# 1. Abrir o projeto no Android Studio
# File → Open → mobile/SpaceMiningApp

# 2. Sincronizar o Gradle
# File → Sync Project with Gradle Files

# 3. Conectar um dispositivo ou abrir emulador
# Tools → Device Manager

# 4. Executar o app
# Run → Run 'app' (Shift+F10)

# 5. Navegar: Login → Mercado Espacial → Detalhe do Lote
```

**Telas:** Login → Marketplace (com filtros) → Detalhe do Lote (com compra)

---

### 4. IoT Simulator (Python)

```bash
# 1. Instalar dependências
pip install requests

# 2. Executar o simulador (modo rápido — sem sleep)
python iot/sensor_simulator.py --fast

# 3. Executar conectado à API real
python iot/sensor_simulator.py --api-url http://localhost:5000 --lote-id LOT-001

# 4. Analisar dados gerados
python iot/data_analysis.py

# 5. Ver relatório gerado
cat iot/relatorio_telemetria.txt
```

---

## 🐳 Docker

### Dockerfile — API

```dockerfile
FROM mcr.microsoft.com/dotnet/sdk:8.0 AS build
WORKDIR /app
COPY backend/SpaceMiningAPI/SpaceMiningAPI.csproj .
RUN dotnet restore
COPY backend/SpaceMiningAPI/ .
RUN dotnet publish -c Release -o out

FROM mcr.microsoft.com/dotnet/aspnet:8.0
WORKDIR /app
COPY --from=build /app/out .
ENV ORACLE_CONN_STRING="User Id=system;Password=$ORACLE_PASSWORD;Data Source=oracle-db:1521/XE;"
EXPOSE 80
ENTRYPOINT ["dotnet", "SpaceMiningAPI.dll"]
```

### docker-compose.yml

```yaml
version: '3.8'

services:
  oracle-db:
    image: gvenzl/oracle-xe:11g
    container_name: oracle-xe
    environment:
      ORACLE_PASSWORD: oracle
    ports:
      - "1521:1521"
    volumes:
      - oracle-data:/opt/oracle/oradata
      - ./database:/docker-entrypoint-initdb.d

  spacemining-api:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: spacemining-api
    ports:
      - "5000:80"
    environment:
      ORACLE_CONN_STRING: "User Id=system;Password=$ORACLE_PASSWORD;Data Source=oracle-db:1521/XE;"
    depends_on:
      - oracle-db

volumes:
  oracle-data:
```

```bash
# Subir toda a stack
docker-compose up -d

# Verificar logs
docker-compose logs -f

# API disponível em: http://localhost:5000/swagger

# Parar tudo
docker-compose down
```

---

## 📁 Estrutura do Projeto

```
GlobalSolution2026/
├── README.md
├── AGENTS.md
├── integrantes.txt
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── database/
│   └── database.sql              # Oracle 11g: tables, sequences, triggers, data, procedures
├── backend/
│   └── SpaceMiningAPI/            # ASP.NET Core 8 (C# 10)
│       ├── Controllers/           # Lote, Auth, Telemetria
│       ├── Services/              # Regras de negócio
│       ├── Repositories/          # Acesso a dados
│       ├── Models/                # Entidades
│       ├── DTOs/                  # Request/Response (com Data Annotations)
│       ├── Data/                  # AppDbContext (EF Core Oracle)
│       ├── Middleware/            # Error handling global
│       └── Program.cs             # DI, Swagger, Config
├── mobile/
│   └── SpaceMiningApp/            # Kotlin Jetpack Compose
│       └── app/src/main/java/br/fiap/spacemining/
│           ├── data/MockData.kt
│           ├── ui/theme/Color.kt
│           ├── ui/components/LoteCard.kt
│           ├── ui/screens/{Login,Marketplace,LoteDetalhe,NavGraph}.kt
│           └── viewmodel/MarketplaceViewModel.kt
├── iot/
│   ├── sensor_simulator.py        # Simulador de telemetria
│   ├── data_analysis.py           # Analisador de dados
│   └── leituras.json              # Dados gerados (gitignored)
└── docs/
    ├── plano_de_testes.md         # 5 casos: CT01-CT05
    ├── seguranca.md               # OWASP + BCrypt + ZAP
    └── GlobalSolution_Documentacao.md  # Documentação completa para PDF
```

---

## 🎥 Vídeo Pitch

**VIDEO PITCH:** https://youtube.com/SEU_LINK_AQUI

> *Substitua o link acima pelo URL do vídeo pitch de 3 minutos na plataforma FIAP.*

---

## 👥 Integrantes

```
Integrante 1 — RM: XXXXXX — Nome Completo
Integrante 2 — RM: XXXXXX — Nome Completo
Integrante 3 — RM: XXXXXX — Nome Completo
Integrante 4 — RM: XXXXXX — Nome Completo
Integrante 5 — RM: XXXXXX — Nome Completo
```

---

## 📅 Prazo de Entrega

**09/06/2026 às 23h55** — Plataforma FIAP

Formato: `.zip` com todo o código + `docs/` + `README.md` + `integrantes.txt`
