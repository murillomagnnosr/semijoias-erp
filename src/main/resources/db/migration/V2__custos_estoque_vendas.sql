-- ============================================================
-- V2: Controle de custos, estoque mínimo, formas de pagamento
-- ============================================================

-- Custos adicionais e estoque mínimo no produto
ALTER TABLE produto ADD COLUMN IF NOT EXISTS custo_frete NUMERIC(10, 2) NOT NULL DEFAULT 0;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS custo_embalagem NUMERIC(10, 2) NOT NULL DEFAULT 0;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS custo_taxas NUMERIC(10, 2) NOT NULL DEFAULT 0;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS custo_total NUMERIC(10, 2) NOT NULL DEFAULT 0;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS estoque_minimo BIGINT NOT NULL DEFAULT 0;

-- Estoque mínimo por categoria
ALTER TABLE categoria ADD COLUMN IF NOT EXISTS estoque_minimo BIGINT NOT NULL DEFAULT 0;

-- Cliente passa a ser opcional na venda (venda sem cliente identificado)
ALTER TABLE venda ALTER COLUMN cliente_id DROP NOT NULL;

-- Tabela de formas de pagamento (configurável pelo administrador)
CREATE SEQUENCE IF NOT EXISTS forma_pagamento_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS forma_pagamento (
    id BIGINT PRIMARY KEY DEFAULT nextval('forma_pagamento_seq'),
    nome VARCHAR(100) NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO forma_pagamento (nome, ativo) VALUES
('PIX', true),
('Dinheiro', true),
('Cartão de Crédito', true),
('Cartão de Débito', true),
('Transferência Bancária', true)
ON CONFLICT DO NOTHING;
