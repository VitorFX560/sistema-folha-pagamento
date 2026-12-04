CREATE TABLE IF NOT EXISTS folha_processada (
    id BIGSERIAL PRIMARY KEY,
    data_processamento TIMESTAMP NOT NULL,
    matricula_colaborador VARCHAR(50) NOT NULL,
    nome_colaborador VARCHAR(255) NOT NULL,
    tipo_colaborador VARCHAR(50) NOT NULL,
    periodo_referencia VARCHAR(20) NOT NULL,
    salario_base NUMERIC(19, 2),
    percentual_comissao NUMERIC(19, 2),
    valor_vendas NUMERIC(19, 2),
    quantidade_produzida INTEGER,
    valor_por_unidade NUMERIC(19, 2),
    salario_final NUMERIC(19, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);