CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS tbl_dados_image (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(255) NOT NULL,
    tipo VARCHAR(255) NOT NULL,
    descricao VARCHAR(4000) NOT NULL,
    url VARCHAR(1000) NOT NULL,
    conteudo TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );