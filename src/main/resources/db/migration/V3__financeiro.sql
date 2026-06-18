-- ============================================================
-- V3: Lançamentos financeiros (entradas e saídas) / fluxo de caixa
-- ============================================================

CREATE SEQUENCE IF NOT EXISTS lancamento_financeiro_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS lancamento_financeiro (
    id BIGINT PRIMARY KEY DEFAULT nextval('lancamento_financeiro_seq'),
    tipo VARCHAR(20) NOT NULL,          -- ENTRADA | SAIDA
    categoria VARCHAR(50) NOT NULL,     -- VENDA, RECEBIMENTO, COMPRA, DESPESA, TAXA, IMPOSTO, OUTRO
    descricao VARCHAR(255) NOT NULL,
    valor NUMERIC(12, 2) NOT NULL,
    data DATE NOT NULL,
    origem VARCHAR(100),
    venda_id BIGINT,
    conta_pagar_id BIGINT,
    conta_receber_id BIGINT,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_lancamento_tipo ON lancamento_financeiro(tipo);
CREATE INDEX idx_lancamento_data ON lancamento_financeiro(data);
CREATE INDEX idx_lancamento_categoria ON lancamento_financeiro(categoria);
CREATE INDEX idx_lancamento_venda ON lancamento_financeiro(venda_id);
