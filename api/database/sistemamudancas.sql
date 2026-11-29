-- ============================================================
-- Sistema de Mudanças - script do banco de dados (MySQL 8+)
-- Tabelas: cliente, orcamento, mudanca
--
-- Como usar:
--   1. mysql -u root -p < database/sistemamudancas.sql
--   2. Inicie a aplicação com o profile mysql:
--      ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
--
-- A aplicação também funciona sem este script usando H2 em memória.
-- ============================================================

CREATE DATABASE IF NOT EXISTS sistemamudancas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sistemamudancas;

-- ------------------------------------------------------------
-- Cliente
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente      INT NOT NULL AUTO_INCREMENT,
    nome_cliente    VARCHAR(150) NOT NULL,
    cpf             VARCHAR(14) NOT NULL,
    telefone        VARCHAR(20),
    endereco_origem VARCHAR(255),
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uk_cliente_cpf (cpf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Orçamento
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orcamento (
    id_orcamento     INT NOT NULL AUTO_INCREMENT,
    id_cliente       INT NOT NULL,
    endereco_destino VARCHAR(255) NOT NULL,
    valor_estimado   DOUBLE NOT NULL,
    data_orcamento   DATETIME(6) NOT NULL,
    PRIMARY KEY (id_orcamento),
    KEY idx_orcamento_cliente (id_cliente),
    CONSTRAINT fk_orcamento_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Mudança
-- status: 1 = Agendada, 2 = Em andamento, 3 = Concluída, 4 = Cancelada
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mudanca (
    id_mudanca    INT NOT NULL AUTO_INCREMENT,
    id_orcamento  INT NOT NULL,
    data_mudanca  DATETIME(6) NOT NULL,
    status        INT NOT NULL,
    observacoes   VARCHAR(500),
    PRIMARY KEY (id_mudanca),
    KEY idx_mudanca_orcamento (id_orcamento),
    CONSTRAINT fk_mudanca_orcamento
        FOREIGN KEY (id_orcamento) REFERENCES orcamento (id_orcamento)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Dados de exemplo (idempotentes: podem ser executados novamente)
-- ------------------------------------------------------------
INSERT IGNORE INTO cliente (id_cliente, nome_cliente, cpf, telefone, endereco_origem) VALUES
    (1, 'Ana Souza',    '12345678901', '(11) 99999-1111', 'Rua das Flores, 100 - São Paulo/SP'),
    (2, 'Bruno Lima',   '98765432100', '(11) 98888-2222', 'Av. Paulista, 1500 - São Paulo/SP'),
    (3, 'Carla Mendes', '45678912300', '(11) 97777-3333', 'Rua do Sol, 250 - Guarulhos/SP');

INSERT IGNORE INTO orcamento (id_orcamento, id_cliente, endereco_destino, valor_estimado, data_orcamento) VALUES
    (1, 1, 'Rua Nova, 45 - Campinas/SP',   1200.00, '2026-12-01 09:00:00'),
    (2, 2, 'Av. Central, 900 - Santos/SP', 1850.50, '2026-12-03 14:30:00'),
    (3, 3, 'Rua Verde, 77 - Jundiaí/SP',    980.00, '2026-12-05 08:15:00');

INSERT IGNORE INTO mudanca (id_mudanca, id_orcamento, data_mudanca, status, observacoes) VALUES
    (1, 1, '2026-12-10 08:00:00', 1, 'Mudança residencial. Levar caixas já embaladas.'),
    (2, 2, '2026-12-12 13:00:00', 2, 'Mudança comercial. Necessário dois ajudantes.'),
    (3, 3, '2026-12-15 09:30:00', 3, 'Mudança concluída sem avarias.');
