-- Criar sequências
CREATE SEQUENCE IF NOT EXISTS usuario_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS categoria_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS fornecedor_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS produto_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS cliente_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS venda_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS venda_item_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS movimentacao_estoque_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS inventario_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS inventario_item_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS conta_pagar_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS conta_receber_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS audit_log_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS application_log_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS system_configuration_seq START WITH 1 INCREMENT BY 1;

-- Tabela Usuario
CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT PRIMARY KEY DEFAULT nextval('usuario_seq'),
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    perfil VARCHAR(50) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_acesso TIMESTAMP
);

-- Tabela Categoria
CREATE TABLE IF NOT EXISTS categoria (
    id BIGINT PRIMARY KEY DEFAULT nextval('categoria_seq'),
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela Fornecedor
CREATE TABLE IF NOT EXISTS fornecedor (
    id BIGINT PRIMARY KEY DEFAULT nextval('fornecedor_seq'),
    nome VARCHAR(200) NOT NULL,
    cnpj VARCHAR(14) UNIQUE,
    telefone VARCHAR(20),
    email VARCHAR(150) UNIQUE,
    endereco TEXT,
    cidade VARCHAR(100),
    estado VARCHAR(50),
    cep VARCHAR(8),
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela Produto
CREATE TABLE IF NOT EXISTS produto (
    id BIGINT PRIMARY KEY DEFAULT nextval('produto_seq'),
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(200) NOT NULL,
    descricao TEXT,
    categoria_id BIGINT NOT NULL,
    preco_compra NUMERIC(10, 2) NOT NULL,
    preco_venda NUMERIC(10, 2) NOT NULL,
    quantidade_estoque BIGINT NOT NULL DEFAULT 0,
    fornecedor_id BIGINT,
    status VARCHAR(50) NOT NULL DEFAULT 'ATIVO',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id)
);

CREATE INDEX idx_produto_codigo ON produto(codigo);
CREATE INDEX idx_produto_nome ON produto(nome);
CREATE INDEX idx_produto_categoria ON produto(categoria_id);

-- Tabela Cliente
CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT PRIMARY KEY DEFAULT nextval('cliente_seq'),
    nome VARCHAR(200) NOT NULL,
    cpf VARCHAR(11) UNIQUE,
    telefone VARCHAR(20),
    whatsapp VARCHAR(20),
    instagram VARCHAR(50),
    email VARCHAR(150) UNIQUE,
    endereco TEXT,
    cidade VARCHAR(100),
    estado VARCHAR(50),
    cep VARCHAR(8),
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cliente_cpf ON cliente(cpf);
CREATE INDEX idx_cliente_email ON cliente(email);

-- Tabela Venda
CREATE TABLE IF NOT EXISTS venda (
    id BIGINT PRIMARY KEY DEFAULT nextval('venda_seq'),
    cliente_id BIGINT NOT NULL,
    data_venda TIMESTAMP NOT NULL,
    valor_total NUMERIC(12, 2) NOT NULL DEFAULT 0,
    forma_pagamento VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
    observacoes TEXT,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

CREATE INDEX idx_venda_cliente ON venda(cliente_id);
CREATE INDEX idx_venda_data ON venda(data_venda);

-- Tabela VendaItem
CREATE TABLE IF NOT EXISTS venda_item (
    id BIGINT PRIMARY KEY DEFAULT nextval('venda_item_seq'),
    venda_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    quantidade BIGINT NOT NULL,
    valor_unitario NUMERIC(10, 2) NOT NULL,
    desconto NUMERIC(12, 2) DEFAULT 0,
    FOREIGN KEY (venda_id) REFERENCES venda(id) ON DELETE CASCADE,
    FOREIGN KEY (produto_id) REFERENCES produto(id)
);

-- Tabela MovimentacaoEstoque
CREATE TABLE IF NOT EXISTS movimentacao_estoque (
    id BIGINT PRIMARY KEY DEFAULT nextval('movimentacao_estoque_seq'),
    produto_id BIGINT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    quantidade BIGINT NOT NULL,
    quantidade_anterior BIGINT NOT NULL,
    quantidade_nova BIGINT NOT NULL,
    motivo TEXT,
    data_movimentacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id BIGINT,
    venda_id BIGINT,
    FOREIGN KEY (produto_id) REFERENCES produto(id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    FOREIGN KEY (venda_id) REFERENCES venda(id)
);

CREATE INDEX idx_movimentacao_produto ON movimentacao_estoque(produto_id);
CREATE INDEX idx_movimentacao_tipo ON movimentacao_estoque(tipo);
CREATE INDEX idx_movimentacao_data ON movimentacao_estoque(data_movimentacao);

-- Tabela Inventario
CREATE TABLE IF NOT EXISTS inventario (
    id BIGINT PRIMARY KEY DEFAULT nextval('inventario_seq'),
    descricao VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ABERTO',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_conclusao TIMESTAMP,
    usuario_id BIGINT
);

-- Tabela InventarioItem
CREATE TABLE IF NOT EXISTS inventario_item (
    id BIGINT PRIMARY KEY DEFAULT nextval('inventario_item_seq'),
    inventario_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    quantidade_sistema BIGINT NOT NULL,
    quantidade_fisica BIGINT NOT NULL,
    diferenca BIGINT,
    justificativa TEXT,
    FOREIGN KEY (inventario_id) REFERENCES inventario(id) ON DELETE CASCADE,
    FOREIGN KEY (produto_id) REFERENCES produto(id)
);

-- Tabela ContaPagar
CREATE TABLE IF NOT EXISTS conta_pagar (
    id BIGINT PRIMARY KEY DEFAULT nextval('conta_pagar_seq'),
    descricao VARCHAR(255) NOT NULL,
    fornecedor_id BIGINT NOT NULL,
    valor NUMERIC(12, 2) NOT NULL,
    vencimento DATE NOT NULL,
    data_pagamento DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
    observacoes TEXT,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id)
);

CREATE INDEX idx_conta_pagar_fornecedor ON conta_pagar(fornecedor_id);
CREATE INDEX idx_conta_pagar_vencimento ON conta_pagar(vencimento);

-- Tabela ContaReceber
CREATE TABLE IF NOT EXISTS conta_receber (
    id BIGINT PRIMARY KEY DEFAULT nextval('conta_receber_seq'),
    descricao VARCHAR(255) NOT NULL,
    cliente_id BIGINT NOT NULL,
    venda_id BIGINT,
    valor NUMERIC(12, 2) NOT NULL,
    vencimento DATE NOT NULL,
    data_recebimento DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
    observacoes TEXT,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    FOREIGN KEY (venda_id) REFERENCES venda(id)
);

CREATE INDEX idx_conta_receber_cliente ON conta_receber(cliente_id);
CREATE INDEX idx_conta_receber_vencimento ON conta_receber(vencimento);

-- Tabela AuditLog
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT PRIMARY KEY DEFAULT nextval('audit_log_seq'),
    usuario_id BIGINT,
    usuario VARCHAR(150) NOT NULL,
    data_operacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    operacao VARCHAR(50) NOT NULL,
    entidade VARCHAR(100) NOT NULL,
    entidade_id BIGINT,
    valor_anterior TEXT,
    valor_novo TEXT,
    detalhes TEXT
);

CREATE INDEX idx_audit_log_usuario ON audit_log(usuario_id);
CREATE INDEX idx_audit_log_entidade ON audit_log(entidade);
CREATE INDEX idx_audit_log_operacao ON audit_log(operacao);
CREATE INDEX idx_audit_log_data ON audit_log(data_operacao);

-- Tabela ApplicationLog
CREATE TABLE IF NOT EXISTS application_log (
    id BIGINT PRIMARY KEY DEFAULT nextval('application_log_seq'),
    data_log TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    nivel VARCHAR(50) NOT NULL,
    logger VARCHAR(255) NOT NULL,
    mensagem TEXT NOT NULL,
    stack_trace TEXT,
    usuario_id BIGINT,
    endpoint VARCHAR(500),
    status_code INTEGER
);

CREATE INDEX idx_application_log_nivel ON application_log(nivel);
CREATE INDEX idx_application_log_logger ON application_log(logger);
CREATE INDEX idx_application_log_data ON application_log(data_log);

-- Tabela SystemConfiguration
CREATE TABLE IF NOT EXISTS system_configuration (
    id BIGINT PRIMARY KEY DEFAULT nextval('system_configuration_seq'),
    chave VARCHAR(100) NOT NULL UNIQUE,
    valor TEXT NOT NULL,
    descricao TEXT,
    editavel BOOLEAN NOT NULL DEFAULT true,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Inserir categorias padrão
INSERT INTO categoria (nome, descricao, ativo) VALUES
('Brincos', 'Brincos de diversos tipos', true),
('Pulseiras', 'Pulseiras variadas', true),
('Colares', 'Colares e cordões', true),
('Anéis', 'Anéis para dedos', true),
('Tornozeleiras', 'Tornozeleiras femininas', true),
('Pingentes', 'Pingentes para colares', true),
('Conjuntos', 'Conjuntos de jóias', true),
('Gargantilhas', 'Gargantilhas e colares curtos', true),
('Relógios', 'Relógios e pulseiras relógio', true),
('Outros', 'Outros itens', true)
ON CONFLICT DO NOTHING;

-- Inserir configurações padrão do sistema
INSERT INTO system_configuration (chave, valor, descricao, editavel) VALUES
('estoque.minimo', '10', 'Quantidade mínima de estoque antes de alertar', true),
('alerta.estoque.habilitado', 'true', 'Habilitar alertas de estoque baixo', true),
('categorias.habilitadas', 'BRINCOS,PULSEIRAS,COLARES,ANEIS,TORNOZELEIRAS,PINGENTES,CONJUNTOS,GARGANTILHAS,RELOGIOS,OUTROS', 'Categorias habilitadas no sistema', true),
('formas.pagamento', 'DINHEIRO,DEBITO,CREDITO,PIX,BOLETO,CHEQUE', 'Formas de pagamento aceitas', true),
('indicadores.dashboard', 'FATURAMENTO_DIA,FATURAMENTO_MES,LUCRO_BRUTO,RECEITAS,DESPESAS,ESTOQUE_BAIXO', 'Indicadores do dashboard', true),
('imposto.padrao', '0.00', 'Imposto padrão em percentual', true),
('taxa.operacional', '0.00', 'Taxa operacional em percentual', true)
ON CONFLICT DO NOTHING;
