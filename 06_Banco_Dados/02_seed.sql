-- ============================================================================
-- 02_seed.sql - Carga Inicial de Colaboradores (PostgreSQL)
-- Projeto: Folha Pay (Sistema de Folha de Pagamento)
-- Obs.: O usuário inicial (ADMIN/RH) é criado automaticamente pelo DataInitializer.
-- ============================================================================

INSERT INTO colaborador (matricula, nome, salario_base) VALUES
    ('1', 'João Silva', 3000.00),
    ('2', 'Maria Souza', 2000.00),
    ('3', 'Carlos Pereira', 1500.00)
ON CONFLICT (matricula) DO NOTHING;

INSERT INTO colaborador_padrao (matricula) VALUES ('1')
ON CONFLICT (matricula) DO NOTHING;

INSERT INTO colaborador_comissionado (matricula, valor_vendas, percentual_comissao) VALUES
    ('2', 10000.00, 10.00)
ON CONFLICT (matricula) DO NOTHING;

INSERT INTO colaborador_producao (matricula, quantidade_produzida, valor_por_unidade) VALUES
    ('3', 200, 5.00)
ON CONFLICT (matricula) DO NOTHING;