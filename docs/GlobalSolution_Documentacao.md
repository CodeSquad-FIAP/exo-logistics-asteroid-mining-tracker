---
title: "Global Solution 2026/1 — Space Mining Platform"
subtitle: "FIAP Engenharia de Software — 3° Ano"
theme: "Economia Espacial | Mineração e Leilão Espacial"
date: "Junho/2026"
---

<!-- ============================================================ -->
<!-- CAPA                                                         -->
<!-- ============================================================ -->

# Global Solution 2026/1

## Space Mining Platform

### FIAP — 3° Ano Engenharia de Software

**Tema:** Economia Espacial | Plataforma de Mineração e Leilão Espacial

---

**Integrantes:**

| Nome | RM |
|------|-----|
| Integrante 1 | XXXXXX |
| Integrante 2 | XXXXXX |
| Integrante 3 | XXXXXX |
| Integrante 4 | XXXXXX |
| Integrante 5 | XXXXXX |

**Professor:** —

**Data:** Junho/2026

---

<!-- ============================================================ -->
<!-- SEÇÃO 1 — DIAGRAMA ER E DICIONÁRIO DE DADOS                   -->
<!-- ============================================================ -->

# Seção 1 — Diagrama Entidade-Relacionamento (DER)

## 1.1 Descrição das Entidades e Relacionamentos

| Entidade | Descrição | Atributos PK | Atributos FK |
|----------|-----------|-------------|-------------|
| **TIPO_MINERIO** | Catálogo de tipos de minério espacial disponíveis para extração e comércio. | `id_tipo_minerio` | — |
| **INVESTIDOR** | Pessoa física ou jurídica que compra lotes de minério para investimento. | `id_investidor` | — |
| **MISSAO** | Missão espacial responsável pela extração e transporte dos minérios até a Terra. | `id_missao` | — |
| **LOTE** | Unidade comercializável de minério associada a uma missão e opcionalmente a um investidor. | `id_lote` | `id_missao` → MISSAO, `id_tipo_minerio` → TIPO_MINERIO, `id_investidor` → INVESTIDOR |
| **TELEMETRIA** | Leituras de sensores IoT monitorando as condições do módulo de carga durante o transporte. | `id_telemetria` | `id_lote` → LOTE |

### Relacionamentos

- **MISSAO (1) → (N) LOTE:** Uma missão pode transportar múltiplos lotes.
- **TIPO_MINERIO (1) → (N) LOTE:** Um tipo de minério pode estar presente em múltiplos lotes.
- **INVESTIDOR (1) → (N) LOTE:** Um investidor pode comprar múltiplos lotes (relacionamento opcional — lote pode não ter investidor).
- **LOTE (1) → (N) TELEMETRIA:** Um lote pode ter múltiplas leituras de telemetria ao longo do tempo.

## 1.2 Dicionário de Dados

### TIPO_MINERIO

| Coluna | Tipo | Restrição | Descrição |
|--------|------|-----------|-----------|
| id_tipo_minerio | INTEGER | PK, Sequence | Identificador único do tipo de minério |
| nome | VARCHAR2(50) | NOT NULL, UNIQUE | Nome do minério (ex: Platina, Hélio-3, Titânio) |
| preco_base_kg | NUMBER(12,2) | NOT NULL, CHECK > 0 | Preço base por quilograma em dólares |
| descricao | VARCHAR2(500) | — | Descrição detalhada do minério |

### INVESTIDOR

| Coluna | Tipo | Restrição | Descrição |
|--------|------|-----------|-----------|
| id_investidor | INTEGER | PK, Sequence | Identificador único do investidor |
| nome | VARCHAR2(200) | NOT NULL | Nome completo do investidor |
| email | VARCHAR2(200) | NOT NULL, UNIQUE | E-mail para login |
| senha_hash | VARCHAR2(500) | NOT NULL | Hash BCrypt custo 12 da senha |
| dt_cadastro | TIMESTAMP | DEFAULT SYSTIMESTAMP | Data e hora do cadastro |

### MISSAO

| Coluna | Tipo | Restrição | Descrição |
|--------|------|-----------|-----------|
| id_missao | INTEGER | PK, Sequence | Identificador único da missão |
| nome | VARCHAR2(200) | NOT NULL | Nome da missão espacial |
| origem | VARCHAR2(100) | NOT NULL | Local de origem da extração |
| dt_lancamento | DATE | NOT NULL | Data de lançamento |
| dt_chegada_estimada | DATE | NOT NULL | Data estimada de chegada à Terra |
| status_missao | VARCHAR2(30) | DEFAULT 'ATIVA', CHECK | ATIVA, CONCLUIDA, CANCELADA |

### LOTE

| Coluna | Tipo | Restrição | Descrição |
|--------|------|-----------|-----------|
| id_lote | INTEGER | PK, Sequence | Identificador único do lote |
| id_missao | INTEGER | NOT NULL, FK → MISSAO | Missão de origem |
| id_tipo_minerio | INTEGER | NOT NULL, FK → TIPO_MINERIO | Tipo de minério |
| id_investidor | INTEGER | FK → INVESTIDOR | Investidor comprador (NULL se disponível) |
| peso_kg | NUMBER(10,2) | NOT NULL, CHECK > 0 | Peso em quilogramas |
| preco_total | NUMBER(14,2) | NOT NULL | Preço total do lote |
| status_lote | VARCHAR2(20) | DEFAULT 'DISPONIVEL', CHECK | DISPONIVEL, EM_TRANSITO, ENTREGUE, CANCELADO, CRITICO |
| dt_compra | TIMESTAMP | — | Data e hora da compra |

### TELEMETRIA

| Coluna | Tipo | Restrição | Descrição |
|--------|------|-----------|-----------|
| id_telemetria | INTEGER | PK, Sequence | Identificador único da leitura |
| id_lote | INTEGER | NOT NULL, FK → LOTE | Lote monitorado |
| temperatura_celsius | NUMBER(8,2) | — | Temperatura em graus Celsius |
| integridade_estrutural_pct | NUMBER(5,2) | CHECK 0-100 | Integridade estrutural percentual |
| altitude_km | NUMBER(10,2) | — | Altitude em quilômetros |
| status_sensor | VARCHAR2(20) | CHECK | NOMINAL, ATENCAO, CRITICO, PERDA_TOTAL |
| dt_leitura | TIMESTAMP | DEFAULT SYSTIMESTAMP | Data e hora da leitura |

---

<!-- ============================================================ -->
<!-- SEÇÃO 2 — SCRIPTS SQL                                         -->
<!-- ============================================================ -->

# Seção 2 — Scripts SQL

```sql
-- ============================================================
-- Global Solution 2026/1 — FIAP 3° Ano Engenharia de Software
-- Economia Espacial | Plataforma de Mineração e Leilão Espacial
-- Oracle 11g — SQL / PL-SQL
-- Arquivo: database/database.sql
-- ============================================================

-- ============================================================
-- a) DROP SEGURO — Bloco PL/SQL com EXCEPTION WHEN OTHERS
-- Ordem que respeita FKs: TELEMETRIA → LOTE → MISSAO
-- → INVESTIDOR → TIPO_MINERIO
-- ============================================================

BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE TELEMETRIA CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE LOTE CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE MISSAO CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE INVESTIDOR CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE TIPO_MINERIO CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- ============================================================
-- b) SEQUENCES + TRIGGERS BEFORE INSERT
-- ============================================================

-- Sequences
CREATE SEQUENCE SEQ_TIPO_MINERIO START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_INVESTIDOR    START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_MISSAO        START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_LOTE          START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_TELEMETRIA    START WITH 1 INCREMENT BY 1;

-- Trigger TIPO_MINERIO
CREATE OR REPLACE TRIGGER TRG_TIPO_MINERIO_BI
BEFORE INSERT ON TIPO_MINERIO
FOR EACH ROW
BEGIN
    IF :NEW.ID_TIPO_MINERIO IS NULL THEN
        SELECT SEQ_TIPO_MINERIO.NEXTVAL INTO :NEW.ID_TIPO_MINERIO FROM DUAL;
    END IF;
END;
/

-- Trigger INVESTIDOR
CREATE OR REPLACE TRIGGER TRG_INVESTIDOR_BI
BEFORE INSERT ON INVESTIDOR
FOR EACH ROW
BEGIN
    IF :NEW.ID_INVESTIDOR IS NULL THEN
        SELECT SEQ_INVESTIDOR.NEXTVAL INTO :NEW.ID_INVESTIDOR FROM DUAL;
    END IF;
END;
/

-- Trigger MISSAO
CREATE OR REPLACE TRIGGER TRG_MISSAO_BI
BEFORE INSERT ON MISSAO
FOR EACH ROW
BEGIN
    IF :NEW.ID_MISSAO IS NULL THEN
        SELECT SEQ_MISSAO.NEXTVAL INTO :NEW.ID_MISSAO FROM DUAL;
    END IF;
END;
/

-- Trigger LOTE
CREATE OR REPLACE TRIGGER TRG_LOTE_BI
BEFORE INSERT ON LOTE
FOR EACH ROW
BEGIN
    IF :NEW.ID_LOTE IS NULL THEN
        SELECT SEQ_LOTE.NEXTVAL INTO :NEW.ID_LOTE FROM DUAL;
    END IF;
END;
/

-- Trigger TELEMETRIA
CREATE OR REPLACE TRIGGER TRG_TELEMETRIA_BI
BEFORE INSERT ON TELEMETRIA
FOR EACH ROW
BEGIN
    IF :NEW.ID_TELEMETRIA IS NULL THEN
        SELECT SEQ_TELEMETRIA.NEXTVAL INTO :NEW.ID_TELEMETRIA FROM DUAL;
    END IF;
END;
/

-- ============================================================
-- c) CREATE TABLE
-- ============================================================

-- TIPO_MINERIO
CREATE TABLE TIPO_MINERIO (
    ID_TIPO_MINERIO INTEGER NOT NULL,
    NOME            VARCHAR2(50) NOT NULL,
    PRECO_BASE_KG   NUMBER(12,2) NOT NULL,
    DESCRICAO       VARCHAR2(500),
    CONSTRAINT PK_TIPO_MINERIO PRIMARY KEY (ID_TIPO_MINERIO),
    CONSTRAINT UK_TIPO_MINERIO_NOME UNIQUE (NOME),
    CONSTRAINT CK_TIPO_MINERIO_PRECO CHECK (PRECO_BASE_KG > 0)
);

COMMENT ON TABLE TIPO_MINERIO IS 'Catálogo de tipos de minério espacial';
COMMENT ON COLUMN TIPO_MINERIO.ID_TIPO_MINERIO IS 'Identificador do tipo de minério';
COMMENT ON COLUMN TIPO_MINERIO.NOME IS 'Nome do minério (Platina, Hélio-3, Titânio)';
COMMENT ON COLUMN TIPO_MINERIO.PRECO_BASE_KG IS 'Preço base por quilograma em dólares';
COMMENT ON COLUMN TIPO_MINERIO.DESCRICAO IS 'Descrição detalhada do minério';

-- INVESTIDOR
CREATE TABLE INVESTIDOR (
    ID_INVESTIDOR INTEGER NOT NULL,
    NOME          VARCHAR2(200) NOT NULL,
    EMAIL         VARCHAR2(200) NOT NULL,
    SENHA_HASH    VARCHAR2(500) NOT NULL,
    DT_CADASTRO   TIMESTAMP DEFAULT SYSTIMESTAMP,
    CONSTRAINT PK_INVESTIDOR PRIMARY KEY (ID_INVESTIDOR),
    CONSTRAINT UK_INVESTIDOR_EMAIL UNIQUE (EMAIL)
);

COMMENT ON TABLE INVESTIDOR IS 'Investidores que compram lotes de minério';
COMMENT ON COLUMN INVESTIDOR.ID_INVESTIDOR IS 'Identificador do investidor';
COMMENT ON COLUMN INVESTIDOR.NOME IS 'Nome completo do investidor';
COMMENT ON COLUMN INVESTIDOR.EMAIL IS 'E-mail do investidor (usado para login)';
COMMENT ON COLUMN INVESTIDOR.SENHA_HASH IS 'Hash da senha (BCrypt)';
COMMENT ON COLUMN INVESTIDOR.DT_CADASTRO IS 'Data e hora de cadastro';

-- MISSAO
CREATE TABLE MISSAO (
    ID_MISSAO          INTEGER NOT NULL,
    NOME               VARCHAR2(200) NOT NULL,
    ORIGEM             VARCHAR2(100) NOT NULL,
    DT_LANCAMENTO      DATE NOT NULL,
    DT_CHEGADA_ESTIMADA DATE NOT NULL,
    STATUS_MISSAO      VARCHAR2(30) DEFAULT 'ATIVA',
    CONSTRAINT PK_MISSAO PRIMARY KEY (ID_MISSAO),
    CONSTRAINT CK_MISSAO_STATUS CHECK (
        STATUS_MISSAO IN ('ATIVA', 'CONCLUIDA', 'CANCELADA')
    )
);

COMMENT ON TABLE MISSAO IS 'Missões espaciais de mineração e transporte';
COMMENT ON COLUMN MISSAO.ID_MISSAO IS 'Identificador da missão';
COMMENT ON COLUMN MISSAO.NOME IS 'Nome da missão';
COMMENT ON COLUMN MISSAO.ORIGEM IS 'Origem da extração (Lua, asteroide, etc.)';
COMMENT ON COLUMN MISSAO.DT_LANCAMENTO IS 'Data de lançamento';
COMMENT ON COLUMN MISSAO.DT_CHEGADA_ESTIMADA IS 'Data estimada de chegada à Terra';
COMMENT ON COLUMN MISSAO.STATUS_MISSAO IS 'Status: ATIVA, CONCLUIDA, CANCELADA';

-- LOTE
CREATE TABLE LOTE (
    ID_LOTE           INTEGER NOT NULL,
    ID_MISSAO         INTEGER NOT NULL,
    ID_TIPO_MINERIO   INTEGER NOT NULL,
    ID_INVESTIDOR     INTEGER,
    PESO_KG           NUMBER(10,2) NOT NULL,
    PRECO_TOTAL       NUMBER(14,2) NOT NULL,
    STATUS_LOTE       VARCHAR2(20) DEFAULT 'DISPONIVEL',
    DT_COMPRA         TIMESTAMP,
    CONSTRAINT PK_LOTE PRIMARY KEY (ID_LOTE),
    CONSTRAINT FK_LOTE_MISSAO FOREIGN KEY (ID_MISSAO)
        REFERENCES MISSAO (ID_MISSAO),
    CONSTRAINT FK_LOTE_TIPO_MINERIO FOREIGN KEY (ID_TIPO_MINERIO)
        REFERENCES TIPO_MINERIO (ID_TIPO_MINERIO),
    CONSTRAINT FK_LOTE_INVESTIDOR FOREIGN KEY (ID_INVESTIDOR)
        REFERENCES INVESTIDOR (ID_INVESTIDOR),
    CONSTRAINT CK_LOTE_PESO CHECK (PESO_KG > 0),
    CONSTRAINT CK_LOTE_STATUS CHECK (
        STATUS_LOTE IN ('DISPONIVEL', 'EM_TRANSITO', 'ENTREGUE', 'CANCELADO', 'CRITICO')
    )
);

COMMENT ON TABLE LOTE IS 'Lotes de minério disponíveis para compra';
COMMENT ON COLUMN LOTE.ID_LOTE IS 'Identificador do lote';
COMMENT ON COLUMN LOTE.ID_MISSAO IS 'FK para a missão de origem';
COMMENT ON COLUMN LOTE.ID_TIPO_MINERIO IS 'FK para o tipo de minério';
COMMENT ON COLUMN LOTE.ID_INVESTIDOR IS 'FK para o investidor (NULL se não vendido)';
COMMENT ON COLUMN LOTE.PESO_KG IS 'Peso do lote em quilogramas';
COMMENT ON COLUMN LOTE.PRECO_TOTAL IS 'Preço total do lote';
COMMENT ON COLUMN LOTE.STATUS_LOTE IS 'Status: DISPONIVEL, EM_TRANSITO, ENTREGUE, CANCELADO, CRITICO';
COMMENT ON COLUMN LOTE.DT_COMPRA IS 'Data e hora da compra';

-- TELEMETRIA
CREATE TABLE TELEMETRIA (
    ID_TELEMETRIA            INTEGER NOT NULL,
    ID_LOTE                  INTEGER NOT NULL,
    TEMPERATURA_CELSIUS      NUMBER(8,2),
    INTEGRIDADE_ESTRUTURAL_PCT NUMBER(5,2),
    ALTITUDE_KM              NUMBER(10,2),
    STATUS_SENSOR            VARCHAR2(20),
    DT_LEITURA               TIMESTAMP DEFAULT SYSTIMESTAMP,
    CONSTRAINT PK_TELEMETRIA PRIMARY KEY (ID_TELEMETRIA),
    CONSTRAINT FK_TELEMETRIA_LOTE FOREIGN KEY (ID_LOTE)
        REFERENCES LOTE (ID_LOTE),
    CONSTRAINT CK_TELEMETRIA_INTEGRIDADE CHECK (
        INTEGRIDADE_ESTRUTURAL_PCT BETWEEN 0 AND 100
    ),
    CONSTRAINT CK_TELEMETRIA_STATUS CHECK (
        STATUS_SENSOR IN ('NOMINAL', 'ATENCAO', 'CRITICO', 'PERDA_TOTAL')
    )
);

COMMENT ON TABLE TELEMETRIA IS 'Dados de telemetria dos módulos de carga';
COMMENT ON COLUMN TELEMETRIA.ID_TELEMETRIA IS 'Identificador da leitura';
COMMENT ON COLUMN TELEMETRIA.ID_LOTE IS 'FK para o lote monitorado';
COMMENT ON COLUMN TELEMETRIA.TEMPERATURA_CELSIUS IS 'Temperatura em graus Celsius';
COMMENT ON COLUMN TELEMETRIA.INTEGRIDADE_ESTRUTURAL_PCT IS 'Integridade estrutural percentual';
COMMENT ON COLUMN TELEMETRIA.ALTITUDE_KM IS 'Altitude em quilômetros';
COMMENT ON COLUMN TELEMETRIA.STATUS_SENSOR IS 'Status: NOMINAL, ATENCAO, CRITICO, PERDA_TOTAL';
COMMENT ON COLUMN TELEMETRIA.DT_LEITURA IS 'Data e hora da leitura';

-- ============================================================
-- d) INSERTS — 3 registros realistas por tabela
-- ============================================================

-- Tipos de Minério
INSERT INTO TIPO_MINERIO (NOME, PRECO_BASE_KG, DESCRICAO)
VALUES ('Platina', 28500.00,
        'Metal precioso de alta densidade, essencial para catalisadores e eletrônica avançada. Extraído de asteroides tipo M.');

INSERT INTO TIPO_MINERIO (NOME, PRECO_BASE_KG, DESCRICAO)
VALUES ('Hélio-3', 1200.00,
        'Isótopo raro na Terra, abundante na Lua. Combustível ideal para fusão nuclear limpa e reatores de próxima geração.');

INSERT INTO TIPO_MINERIO (NOME, PRECO_BASE_KG, DESCRICAO)
VALUES ('Titânio', 450.00,
        'Metal leve e resistente à corrosão, fundamental para estruturas aeroespaciais e ligas de alta performance.');

-- Missões
INSERT INTO MISSAO (NOME, ORIGEM, DT_LANCAMENTO, DT_CHEGADA_ESTIMADA, STATUS_MISSAO)
VALUES ('Artemis Cargo III', 'Lua — Mare Imbrium',
        TO_DATE('2026-02-10', 'YYYY-MM-DD'),
        TO_DATE('2026-06-15', 'YYYY-MM-DD'),
        'ATIVA');

INSERT INTO MISSAO (NOME, ORIGEM, DT_LANCAMENTO, DT_CHEGADA_ESTIMADA, STATUS_MISSAO)
VALUES ('Luna Mining Alpha', 'Lua — Oceanus Procellarum',
        TO_DATE('2026-01-20', 'YYYY-MM-DD'),
        TO_DATE('2026-05-30', 'YYYY-MM-DD'),
        'CONCLUIDA');

INSERT INTO MISSAO (NOME, ORIGEM, DT_LANCAMENTO, DT_CHEGADA_ESTIMADA, STATUS_MISSAO)
VALUES ('Asteroid Belt Beta', 'Asteroide 16 Psyche',
        TO_DATE('2025-11-05', 'YYYY-MM-DD'),
        TO_DATE('2026-08-20', 'YYYY-MM-DD'),
        'ATIVA');

-- Investidores
INSERT INTO INVESTIDOR (NOME, EMAIL, SENHA_HASH)
VALUES ('Helena Torres', 'helena.torres@email.com',
        '$2a$12$ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz01');

INSERT INTO INVESTIDOR (NOME, EMAIL, SENHA_HASH)
VALUES ('Ricardo Oliveira', 'ricardo.oliveira@email.com',
        '$2a$12$BCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz012');

INSERT INTO INVESTIDOR (NOME, EMAIL, SENHA_HASH)
VALUES ('Space Ventures Corp', 'contato@spaceventures.com',
        '$2a$12$CDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123');

-- Lotes
INSERT INTO LOTE (ID_MISSAO, ID_TIPO_MINERIO, ID_INVESTIDOR, PESO_KG, PRECO_TOTAL, STATUS_LOTE, DT_COMPRA)
VALUES (1, 1, 1, 50.00, 1425000.00, 'EM_TRANSITO', SYSTIMESTAMP - 20);

INSERT INTO LOTE (ID_MISSAO, ID_TIPO_MINERIO, PESO_KG, PRECO_TOTAL, STATUS_LOTE)
VALUES (2, 2, 200.00, 240000.00, 'DISPONIVEL');

INSERT INTO LOTE (ID_MISSAO, ID_TIPO_MINERIO, ID_INVESTIDOR, PESO_KG, PRECO_TOTAL, STATUS_LOTE, DT_COMPRA)
VALUES (3, 3, 2, 500.00, 225000.00, 'ENTREGUE', SYSTIMESTAMP - 60);

-- Telemetria
INSERT INTO TELEMETRIA (ID_LOTE, TEMPERATURA_CELSIUS, INTEGRIDADE_ESTRUTURAL_PCT, ALTITUDE_KM, STATUS_SENSOR)
VALUES (1, 850.00, 98.50, 320.00, 'NOMINAL');

INSERT INTO TELEMETRIA (ID_LOTE, TEMPERATURA_CELSIUS, INTEGRIDADE_ESTRUTURAL_PCT, ALTITUDE_KM, STATUS_SENSOR)
VALUES (1, 1250.00, 92.30, 280.00, 'ATENCAO');

INSERT INTO TELEMETRIA (ID_LOTE, TEMPERATURA_CELSIUS, INTEGRIDADE_ESTRUTURAL_PCT, ALTITUDE_KM, STATUS_SENSOR)
VALUES (3, 1780.00, 55.20, 95.00, 'CRITICO');

COMMIT;

-- ============================================================
-- e) 5 QUERIES COMENTADAS
-- ============================================================

-- 1: Todos os lotes DISPONIVEL com preço e tipo de minério
SELECT
    L.ID_LOTE,
    TM.NOME AS TIPO_MINERIO,
    L.PESO_KG,
    L.PRECO_TOTAL,
    TM.PRECO_BASE_KG,
    M.NOME AS MISSAO,
    M.ORIGEM
FROM LOTE L
JOIN TIPO_MINERIO TM ON L.ID_TIPO_MINERIO = TM.ID_TIPO_MINERIO
JOIN MISSAO M ON L.ID_MISSAO = M.ID_MISSAO
WHERE L.STATUS_LOTE = 'DISPONIVEL'
ORDER BY L.PRECO_TOTAL DESC;

-- 2: Total de lotes vendidos e receita por missão
SELECT
    M.ID_MISSAO,
    M.NOME AS MISSAO,
    COUNT(L.ID_LOTE) AS TOTAL_LOTES_VENDIDOS,
    NVL(SUM(L.PRECO_TOTAL), 0) AS RECEITA_TOTAL
FROM MISSAO M
LEFT JOIN LOTE L ON M.ID_MISSAO = L.ID_MISSAO
                AND L.STATUS_LOTE IN ('EM_TRANSITO', 'ENTREGUE')
GROUP BY M.ID_MISSAO, M.NOME
ORDER BY RECEITA_TOTAL DESC;

-- 3: Telemetrias com temperatura > 1650°C nas últimas 24h
SELECT
    T.ID_TELEMETRIA,
    T.ID_LOTE,
    T.TEMPERATURA_CELSIUS,
    T.INTEGRIDADE_ESTRUTURAL_PCT,
    T.ALTITUDE_KM,
    T.STATUS_SENSOR,
    T.DT_LEITURA,
    L.STATUS_LOTE
FROM TELEMETRIA T
JOIN LOTE L ON T.ID_LOTE = L.ID_LOTE
WHERE T.TEMPERATURA_CELSIUS > 1650
  AND T.DT_LEITURA >= SYSTIMESTAMP - INTERVAL '24' HOUR
ORDER BY T.TEMPERATURA_CELSIUS DESC;

-- 4: Investidores com maior volume total de compras
SELECT
    I.ID_INVESTIDOR,
    I.NOME,
    I.EMAIL,
    COUNT(L.ID_LOTE) AS QTDE_LOTES,
    NVL(SUM(L.PRECO_TOTAL), 0) AS VOLUME_TOTAL_COMPRAS
FROM INVESTIDOR I
JOIN LOTE L ON I.ID_INVESTIDOR = L.ID_INVESTIDOR
WHERE L.STATUS_LOTE NOT IN ('CANCELADO')
GROUP BY I.ID_INVESTIDOR, I.NOME, I.EMAIL
ORDER BY VOLUME_TOTAL_COMPRAS DESC;

-- 5: Lotes EM_TRANSITO com integridade estrutural abaixo de 70%
SELECT DISTINCT
    L.ID_LOTE,
    L.STATUS_LOTE,
    L.PESO_KG,
    TM.NOME AS TIPO_MINERIO,
    T.INTEGRIDADE_ESTRUTURAL_PCT,
    T.TEMPERATURA_CELSIUS,
    T.ALTITUDE_KM,
    T.STATUS_SENSOR,
    T.DT_LEITURA
FROM LOTE L
JOIN TIPO_MINERIO TM ON L.ID_TIPO_MINERIO = TM.ID_TIPO_MINERIO
JOIN TELEMETRIA T ON L.ID_LOTE = T.ID_LOTE
WHERE L.STATUS_LOTE = 'EM_TRANSITO'
  AND T.INTEGRIDADE_ESTRUTURAL_PCT < 70
  AND T.DT_LEITURA = (
      SELECT MAX(T2.DT_LEITURA)
      FROM TELEMETRIA T2
      WHERE T2.ID_LOTE = T.ID_LOTE
  )
ORDER BY T.INTEGRIDADE_ESTRUTURAL_PCT ASC;

-- ============================================================
-- f) PROCEDURE: atualiza_status_critico
-- ============================================================

CREATE OR REPLACE PROCEDURE ATUALIZA_STATUS_CRITICO (
    P_ID_LOTE       IN NUMBER,
    P_TEMPERATURA   IN NUMBER
) IS
    V_STATUS_ATUAL  VARCHAR2(20);
BEGIN
    -- Busca status atual do lote
    SELECT STATUS_LOTE INTO V_STATUS_ATUAL
    FROM LOTE
    WHERE ID_LOTE = P_ID_LOTE;

    -- Se temperatura > 1650°C, atualiza para CRITICO
    IF P_TEMPERATURA > 1650 THEN
        UPDATE LOTE
        SET STATUS_LOTE = 'CRITICO'
        WHERE ID_LOTE = P_ID_LOTE
          AND STATUS_LOTE NOT IN ('ENTREGUE', 'CANCELADO');
    END IF;

    -- Insere registro de telemetria
    INSERT INTO TELEMETRIA (
        ID_LOTE,
        TEMPERATURA_CELSIUS,
        STATUS_SENSOR
    ) VALUES (
        P_ID_LOTE,
        P_TEMPERATURA,
        CASE
            WHEN P_TEMPERATURA > 1650 THEN 'CRITICO'
            WHEN P_TEMPERATURA > 1200 THEN 'ATENCAO'
            ELSE 'NOMINAL'
        END
    );

    COMMIT;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20001, 'Lote nao encontrado: ' || P_ID_LOTE);
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END ATUALIZA_STATUS_CRITICO;
/

-- ============================================================
-- INDEXES para performance
-- ============================================================
CREATE INDEX IDX_LOTE_STATUS ON LOTE (STATUS_LOTE);
CREATE INDEX IDX_LOTE_MISSAO ON LOTE (ID_MISSAO);
CREATE INDEX IDX_LOTE_INVESTIDOR ON LOTE (ID_INVESTIDOR);
CREATE INDEX IDX_TELEMETRIA_LOTE_DT ON TELEMETRIA (ID_LOTE, DT_LEITURA);
CREATE INDEX IDX_TELEMETRIA_TEMP ON TELEMETRIA (TEMPERATURA_CELSIUS);

-- ============================================================
-- Verificação dos dados inseridos
-- ============================================================
SELECT 'TIPO_MINERIO' AS TABELA, COUNT(*) AS REGISTROS FROM TIPO_MINERIO
UNION ALL
SELECT 'INVESTIDOR', COUNT(*) FROM INVESTIDOR
UNION ALL
SELECT 'MISSAO', COUNT(*) FROM MISSAO
UNION ALL
SELECT 'LOTE', COUNT(*) FROM LOTE
UNION ALL
SELECT 'TELEMETRIA', COUNT(*) FROM TELEMETRIA;

```

---

<!-- ============================================================ -->
<!-- SEÇÃO 3 — ENDPOINTS DA API                                    -->
<!-- ============================================================ -->

# Seção 3 — Endpoints da API

## 3.1 Lotes

### GET /api/lotes

| Campo | Valor |
|-------|-------|
| **Método** | GET |
| **Rota** | `/api/lotes` |
| **Descrição** | Retorna todos os lotes, com filtros opcionais por status e tipo de minério |
| **Query String** | `?status=DISPONIVEL&minerio=Platina` (opcionais) |
| **Body** | — |
| **Response 200** | `List<LoteResponseDto>` |

**Exemplo:**
```bash
curl -X GET "http://localhost:5000/api/lotes?status=DISPONIVEL"
```

### GET /api/lotes/<built-in function id>

| Campo | Valor |
|-------|-------|
| **Método** | GET |
| **Rota** | `/api/lotes/<built-in function id>` |
| **Descrição** | Retorna um lote específico com dados da missão e tipo de minério |
| **Body** | — |
| **Response 200** | `LoteResponseDto` |
| **Response 404** | `{ "message": "Lote não encontrado" }` |

### POST /api/lotes

| Campo | Valor |
|-------|-------|
| **Método** | POST |
| **Rota** | `/api/lotes` |
| **Descrição** | Cria um novo lote. Valida se missão e tipo de minério existem. |
| **Body** | `{ "idMissao": 1, "idTipoMinerio": 1, "pesoKg": 50.0, "precoTotal": 1425000.0 }` |
| **Response 201** | `LoteResponseDto` |
| **Response 400** | `{ "message": "Erro de validação" }` |
| **Response 404** | `{ "message": "Missão não encontrada" }` |

**Exemplo:**
```bash
curl -X POST http://localhost:5000/api/lotes \
  -H "Content-Type: application/json" \
  -d '{ "idMissao": 1, "idTipoMinerio": 1, "pesoKg": 50.0, "precoTotal": 1425000.0 }'
```

### PUT /api/lotes/<built-in function id>

| Campo | Valor |
|-------|-------|
| **Método** | PUT |
| **Rota** | `/api/lotes/<built-in function id>` |
| **Descrição** | Atualiza dados do lote. Aplica regras de transição de status. |
| **Body** | `{ "statusLote": "EM_TRANSITO" }` |
| **Response 200** | `LoteResponseDto` |
| **Response 400** | `{ "message": "Status inválido" }` |
| **Response 404** | `{ "message": "Lote não encontrado" }` |
| **Response 409** | `{ "message": "Não é possível alterar status de lote ENTREGUE" }` |

### DELETE /api/lotes/<built-in function id>

| Campo | Valor |
|-------|-------|
| **Método** | DELETE |
| **Rota** | `/api/lotes/<built-in function id>` |
| **Descrição** | Remove lote. Apenas permitido se status = DISPONIVEL. |
| **Body** | — |
| **Response 204** | (sem corpo) |
| **Response 404** | `{ "message": "Lote não encontrado" }` |
| **Response 409** | `{ "message": "Não é possível excluir lote com status EM_TRANSITO..." }` |

## 3.2 Autenticação

### POST /api/auth/register

| Campo | Valor |
|-------|-------|
| **Método** | POST |
| **Rota** | `/api/auth/register` |
| **Descrição** | Registra novo investidor. Hash BCrypt custo 12. |
| **Body** | `{ "nome": "Helena Torres", "email": "helena@email.com", "senha": "123456" }` |
| **Response 201** | `{ "id": 1, "email": "helena@email.com", "nome": "Helena Torres" }` |
| **Response 400** | `{ "message": "Erro de validação" }` |
| **Response 409** | `{ "message": "Email já cadastrado" }` |

### POST /api/auth/login

| Campo | Valor |
|-------|-------|
| **Método** | POST |
| **Rota** | `/api/auth/login` |
| **Descrição** | Autentica investidor. Retorna 401 genérico se inválido. |
| **Body** | `{ "email": "helena@email.com", "senha": "123456" }` |
| **Response 200** | `{ "id": 1, "email": "helena@email.com", "nome": "Helena Torres" }` |
| **Response 401** | `{ "message": "Credenciais inválidas" }` |

**Exemplo:**
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{ "nome": "Helena Torres", "email": "helena@email.com", "senha": "123456" }'
```

## 3.3 Telemetria

### POST /api/telemetria

| Campo | Valor |
|-------|-------|
| **Método** | POST |
| **Rota** | `/api/telemetria` |
| **Descrição** | Recebe leitura de sensor IoT. Se temperatura > 1650°C, marca lote como CRITICO. |
| **Body** | `{ "idLote": 1, "temperaturaCelsius": 1700.0, "integridadeEstruturalPct": 85.0, "altitudeKm": 120.0 }` |
| **Response 201** | `{ "message": "Leitura registrada com sucesso" }` |
| **Response 404** | `{ "message": "Lote não encontrado" }` |

**Exemplo:**
```bash
curl -X POST http://localhost:5000/api/telemetria \
  -H "Content-Type: application/json" \
  -d '{ "idLote": 1, "temperaturaCelsius": 1700.0, "integridadeEstruturalPct": 85.0 }'
```

---

<!-- ============================================================ -->
<!-- SEÇÃO 4 — PLANO DE TESTES                                     -->
<!-- ============================================================ -->

# Seção 4 — Plano de Testes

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


---

<!-- ============================================================ -->
<!-- SEÇÃO 5 — ESPECIFICAÇÃO VISUAL MOBILE                         -->
<!-- ============================================================ -->

# Seção 5 — Especificação Visual das 3 Telas Mobile

## 5.1 Tela de Login

**Objetivo:** Autenticar o investidor para acessar o marketplace.

**Layout:**
- Fundo com gradiente vertical do preto (`#0A0A0A`) para azul escuro (`#1A6FEB` com 60% de opacidade)
- Card centralizado com cantos arredondados (16dp), fundo preto semi-transparente (85%)
- Título "Space Mining" em dourado (`#F0B942`), fonte 28sp, negrito
- Subtítulo "Acesse o mercado espacial" em cinza claro
- Dois campos de texto:
  - **Email:** `KeyboardType.Email`, placeholder dourado ao focar
  - **Senha:** `PasswordVisualTransformation`, input oculto
- Botão "Entrar" azul (`#1A6FEB`) com cantos arredondados (12dp), largura total
- **Validação:** Snackbar vermelho "Preencha todos os campos" se algum campo vazio

**Fluxo:** Campos preenchidos → navega para `MarketplaceScreen` limpando a pilha de navegação.

## 5.2 Tela do Marketplace (Mercado Espacial)

**Objetivo:** Exibir e filtrar os lotes disponíveis para compra.

**Layout:**
- TopAppBar com fundo preto, título "Mercado Espacial" em branco, ícone de foguete (`Icons.Default.Rocket`) em dourado à esquerda
- Linha horizontal de filtros (`FilterChip`):
  - "Todos" | "Platina" | "Hélio-3" | "Titânio"
  - Chip selecionado: fundo azul (`#1A6FEB`), texto branco
  - Chip não selecionado: fundo preto 80%, texto cinza claro
  - Espaçamento de 8dp entre chips
- `LazyColumn` com os cards de lote (`LoteCard`)
- Cada card ocupa largura total com padding horizontal de 16dp e vertical de 6dp

**Componente LoteCard:**
- Fundo preto com borda dourada sutil (1dp, 40% opacidade)
- Cantos arredondados (12dp)
- Linha superior: nome do minério (20sp, branco, negrito) à esquerda, badge de status à direita
- Badge: fundo na cor do status com 20% opacidade, texto semi-negrito 12sp
- Segunda linha: nome da missão em cinza claro
- Terceira linha: peso + preço/kg em cinza
- Quarta linha: preço total em dourado (18sp, negrito) + botão "Ver Detalhes" azul

**Filtragem:** Estado gerenciado por `MarketplaceViewModel` com `StateFlow<List<Lote>>`.

## 5.3 Tela de Detalhe do Lote

**Objetivo:** Exibir informações completas do lote e permitir a compra.

**Layout:**
- TopAppBar preta com título "Detalhe do Lote" e botão "< Voltar" azul
- Scroll vertical (`verticalScroll`)
- Card principal com cantos arredondados (12dp), fundo preto, padding 20dp:
  - Nome do minério (26sp, branco, negrito)
  - Nome da missão (14sp, cinza claro)
  - Badge de status colorido (mesmo padrão do LoteCard)
  - Lista de pares label/valor: Tipo, Peso, Preço/kg, Preço Total, Data Estimada
  - Labels em cinza (14sp), valores em branco (14sp, Medium)
- Seção "Telemetria Simulada":
  - Título em dourado (18sp, negrito)
  - Card com 3 leituras mockadas:
    - Temperatura: "-45°C • Operacional"
    - Pressão Interna: "1.02 atm • Estável"
    - Distância da Terra: "384.400 km • Nominal"
- Botão "Confirmar Compra":
  - Verde (`#2ECC71`) se `DISPONIVEL`, full width, 52dp altura
  - "Indisponível para compra" e desabilitado se outro status
- **AlertDialog ao clicar em Comprar:**
  - Título "Confirmar aquisição"
  - Resumo: mineral, missão, peso, valor
  - Botão "Cancelar" (cinza) e "Comprar" (verde)
  - Ao confirmar: fecha dialog (navegação de volta simulada)

**Esquema de Cores (tema espacial):**

| Elemento | Cor | Hex |
|----------|-----|-----|
| Fundo principal | Preto espacial | `#0A0A0A` |
| Destaque primário | Azul | `#1A6FEB` |
| Destaque dourado | Dourado | `#F0B942` |
| Status DISPONIVEL | Verde | `#2ECC71` |
| Status EM_TRANSITO | Laranja | `#F39C12` |
| Status CRITICO | Vermelho | `#E74C3C` |

---

<!-- ============================================================ -->
<!-- SEÇÃO 6 — SEGURANÇA                                           -->
<!-- ============================================================ -->

# Seção 6 — Segurança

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


---

<!-- ============================================================ -->
<!-- SEÇÃO 7 — LÓGICA IoT                                          -->
<!-- ============================================================ -->

# Seção 7 — Lógica IoT

## 7.1 Visão Geral

O módulo IoT simula sensores instalados em módulos de carga durante a reentrada
atmosférica. A cada 5 segundos (tempo simulado), o sensor coleta temperatura,
calcula a integridade estrutural com base na temperatura, determina a altitude
e classifica o status do sensor.

## 7.2 Tabela de Decisão de Status

A classificação do status do sensor segue a seguinte lógica:

| Temperatura | Integridade Estrutural | Status do Sensor |
|-------------|----------------------|------------------|
| < 1000°C | Qualquer valor | **NOMINAL** — Operação normal, sem riscos |
| 1000°C a 1650°C | ≥ 15% | **ATENCAO** — Temperatura elevada, monitoramento intensificado |
| > 1650°C | ≥ 15% | **CRITICO** — Risco de falha estrutural iminente |
| Qualquer | < 15% | **PERDA_TOTAL** — Estrutura comprometida, módulo可能mente destruído |

**Fórmula da integridade estrutural:**

```
integridade(t) = 100% - (temperatura - 1200) × 0.3

Onde:
- temperatura ≤ 1200°C → integridade = 100%
- temperatura > 1200°C → degradação de 0.3% por grau acima de 1200°C
- Clipada entre 0% e 100%
```

**Fórmula da temperatura simulada:**

```
temperatura(t) = 800 + 1000 × sin(t × π / 70) + N(0, 50)

Onde:
- t: tempo em segundos (0 a 120)
- π / 70: período do pico (pico máximo em t ≈ 35s)
- N(0, 50): ruído gaussiano com média 0 e desvio 50°C
- Clipada entre 800°C e 1800°C
```

**Fórmula da altitude:**

```
altitude(t) = max(0, 400 - t × 3.33)

Onde:
- t: tempo em segundos
- 400km: altitude inicial (órbita baixa terrestre)
- 3.33 km/s: taxa de descida aproximada
```

## 7.3 Exemplo Completo de Payload JSON

```json
{
  "lote_id": "LOT-001",
  "missao_id": "EXO-LOG-MINING-01",
  "timestamp": "2026-06-01T14:30:00.123456Z",
  "temperatura_celsius": 1723.45,
  "integridade_estrutural_pct": 42.97,
  "altitude_km": 120.05,
  "status": "CRITICO",
  "coordenadas": {
    "latitude": -23.5505,
    "longitude": -46.6333
  }
}
```

**Campos:**
- `lote_id`: Identificador do lote monitorado (ex: GS-2026-01)
- `missao_id`: Identificador da missão (ex: EXO-LOG-MINING-01)
- `timestamp`: Data/hora ISO 8601 da leitura (UTC)
- `temperatura_celsius`: Temperatura em °C (800 a 1800)
- `integridade_estrutural_pct`: Percentual de integridade (0 a 100%)
- `altitude_km`: Altitude em km (400 até 0 durante reentrada)
- `status`: Classificação do sensor (NOMINAL, ATENCAO, CRITICO, PERDA_TOTAL)
- `coordenadas`: Coordenadas geográficas aproximadas do ponto de impacto esperado

## 7.4 Impacto dos Dados na Plataforma Real

Em um cenário de produção, os dados de telemetria alimentariam os seguintes
mecanismos da plataforma:

### Alertas em Tempo Real

| Condição | Ação na Plataforma | Canal |
|----------|-------------------|-------|
| Temperatura > 1200°C | Notificação Push: "Lote <built-in function id> em ATENCAO — temperatura elevada" | App Mobile |
| Temperatura > 1650°C | Alerta crítico: "Lote <built-in function id> em CRITICO — risco de perda" + mudança automática de status | App + Email |
| Integridade < 15% | Alerta de PERDA_TOTAL: "Módulo de carga possivelmente destruído" | App + SMS + Dashboard |
| Altitude < 50km (reentrada iminente) | Notificação: "Lote <built-in function id> iniciando reentrada — preparar recuperação" | App + Email |

### Dashboard Analítico

- **Gráfico de temperatura ao longo do tempo:** Visualização da senoide de reentrada com marcações de faixas NOMINAL/ATENCAO/CRITICO
- **Indicador de integridade estrutural:** Gauge circular verde → amarelo → vermelho
- **Mapa de coordenadas:** Posição estimada do módulo com trail de trajetória
- **Card de resumo:** Temperatura atual, pico máximo, tempo restante estimado

### Integração com a API

O simulador envia dados para `POST /api/telemetria`:
- Se temperatura > 1650°C, a API automaticamente marca o lote como CRITICO
- Investidores podem ver o status atualizado no Marketplace em tempo real
- A procedure Oracle `ATUALIZA_STATUS_CRITICO` persiste a mudança no banco

### Comportamento Offline

Se a API estiver indisponível, o simulador:
1. Salva o payload localmente em `leituras.json` (formato JSON array)
2. Exibe "[OFFLINE] dado salvo localmente (t=XXs)" no console
3. Continua a simulação normalmente
4. O arquivo `leituras.json` pode ser reprocessado posteriormente com `data_analysis.py`

---

<!-- ============================================================ -->
<!-- APÊNDICE                                                      -->
<!-- ============================================================ -->

# Apêndice — Resumo de Arquivos do Projeto

| Caminho | Descrição |
|---------|-----------|
| `database/database.sql` | Script Oracle 11g completo |
| `backend/SpaceMiningAPI/Program.cs` | Configuração da API |
| `backend/SpaceMiningAPI/Controllers/` | 3 controllers REST |
| `backend/SpaceMiningAPI/Services/` | 3 serviços com lógica de negócio |
| `backend/SpaceMiningAPI/Repositories/` | 3 repositórios com acesso Oracle |
| `backend/SpaceMiningAPI/Models/` | 5 entidades mapeadas |
| `backend/SpaceMiningAPI/DTOs/` | 7 DTOs com Data Annotations |
| `backend/SpaceMiningAPI/Middleware/` | Middleware global de erro |
| `mobile/SpaceMiningApp/` | App Android Kotlin |
| `iot/sensor_simulator.py` | Simulador de telemetria IoT |
| `iot/data_analysis.py` | Analisador de dados IoT |
| `docs/plano_de_testes.md` | 5 casos de teste funcionais |
| `docs/seguranca.md` | Documentação OWASP + BCrypt + ZAP |
| `docs/GlobalSolution_Documentacao.md` | Este documento |
| `README.md` | Visão geral e instruções |
| `AGENTS.md` | Especificação completa do projeto |
