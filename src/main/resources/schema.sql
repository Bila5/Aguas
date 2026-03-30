-- ═══════════════════════════════════════════════════════════════════
-- Águas Ndimande — Schema MySQL
-- Execute este ficheiro para criar a base de dados do zero.
-- ═══════════════════════════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS aguas_ndimande
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE aguas_ndimande;

-- ─── Utilizadores do sistema ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS usuarios (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nome_usuario VARCHAR(80)  NOT NULL UNIQUE,
    senha        VARCHAR(255) NOT NULL,
    nivel        ENUM('ADMIN','OPERADOR') NOT NULL DEFAULT 'OPERADOR',
    ativo        TINYINT(1)   NOT NULL DEFAULT 1,
    criado_em    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Clientes ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS clientes (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(120) NOT NULL,
    contacto        VARCHAR(20),
    codigo_cliente  VARCHAR(30)  NOT NULL UNIQUE,
    documento       VARCHAR(30),
    data_registo    DATE         NOT NULL DEFAULT (CURRENT_DATE),
    ativo           TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    INDEX idx_clientes_codigo (codigo_cliente),
    INDEX idx_clientes_nome   (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Leituras ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS leituras (
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id       BIGINT         NOT NULL,
    data_leitura     DATE           NOT NULL,
    leitura_anterior INT            NOT NULL DEFAULT 0,
    leitura_atual    INT            NOT NULL,
    consumo          INT            NOT NULL,
    valor_consumo    DECIMAL(10,2)  NOT NULL,
    mes_referencia   INT            NOT NULL COMMENT '1=Jan ... 12=Dez',
    ano_referencia   INT            NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_leitura_cliente_mes (cliente_id, mes_referencia, ano_referencia),
    CONSTRAINT fk_leitura_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id) ON DELETE CASCADE,
    INDEX idx_leitura_data (data_leitura)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Facturas ────────────────────────────────────────────────────────
-- Número da factura = "{mes_referencia}/{sequencial_mes}"
--   Ex.: "1/1" = Janeiro, 1ª factura
--        "3/12" = Março, 12ª factura
CREATE TABLE IF NOT EXISTS facturas (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    cliente_id       BIGINT        NOT NULL,
    leitura_id       BIGINT        NULL,
    mes_referencia   INT           NOT NULL COMMENT '1=Janeiro ... 12=Dezembro',
    ano_referencia   INT           NOT NULL,
    sequencial_mes   INT           NOT NULL COMMENT 'Sequência dentro do mês',
    valor_consumo    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    divida_anterior  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    multa            DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    valor_total      DECIMAL(10,2) NOT NULL,
    pago             TINYINT(1)    NOT NULL DEFAULT 0,
    data_geracao     DATE          NOT NULL DEFAULT (CURRENT_DATE),
    data_vencimento  DATE          NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_factura_cliente_mes (cliente_id, mes_referencia, ano_referencia),
    CONSTRAINT fk_factura_cliente  FOREIGN KEY (cliente_id) REFERENCES clientes(id)  ON DELETE CASCADE,
    CONSTRAINT fk_factura_leitura  FOREIGN KEY (leitura_id) REFERENCES leituras(id)  ON DELETE SET NULL,
    INDEX idx_factura_pago (pago),
    INDEX idx_factura_mes  (mes_referencia, ano_referencia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Pagamentos ──────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS pagamentos (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    cliente_id       BIGINT        NOT NULL,
    valor_pago       DECIMAL(10,2) NOT NULL,
    data_pagamento   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacao       VARCHAR(200),
    PRIMARY KEY (id),
    CONSTRAINT fk_pagamento_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id) ON DELETE CASCADE,
    INDEX idx_pag_data (data_pagamento),
    INDEX idx_pag_cliente (cliente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Dados iniciais: utilizador admin ────────────────────────────────
-- Senha: admin123  (hash BCrypt gerado pelo Spring ao arrancar)
-- O Spring Boot cria o admin automaticamente via DataInitializer.java
-- Este INSERT é um fallback caso prefira criar manualmente.
-- INSERT INTO usuarios (nome_usuario, senha, nivel, ativo)
-- VALUES ('admin', '$2a$10$PLACEHOLDER_ALTERE_ESTE_HASH', 'ADMIN', 1);

-- ─── Exemplos de clientes para testes ────────────────────────────────
-- INSERT INTO clientes (nome, contacto, codigo_cliente, documento) VALUES
-- ('João Manuel Sitoe',   '841234567', 'NDM-001', 'BI001'),
-- ('Maria Felicidade',    '852345678', 'NDM-002', 'BI002'),
-- ('Carlos Machava',      '863456789', 'NDM-003', 'BI003');
