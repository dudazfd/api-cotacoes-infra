CREATE TABLE produto (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku         VARCHAR(40)    NOT NULL,
    nome        VARCHAR(150)   NOT NULL,
    fabricante  VARCHAR(60)    NOT NULL,
    categoria   VARCHAR(20)    NOT NULL,
    preco_custo DECIMAL(15, 2) NOT NULL,
    ativo       BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_produto_sku UNIQUE (sku)
);

CREATE TABLE cliente (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    razao_social VARCHAR(150) NOT NULL,
    cnpj         VARCHAR(14)  NOT NULL,
    email        VARCHAR(120) NOT NULL,
    CONSTRAINT uk_cliente_cnpj UNIQUE (cnpj)
);

CREATE TABLE cotacao (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id          BIGINT        NOT NULL,
    status              VARCHAR(20)   NOT NULL,
    margem_percentual   DECIMAL(5, 2) NOT NULL,
    desconto_percentual DECIMAL(5, 2) NOT NULL,
    validade            DATE          NOT NULL,
    criada_em           DATETIME      NOT NULL,
    CONSTRAINT fk_cotacao_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
);

CREATE TABLE item_cotacao (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    cotacao_id     BIGINT         NOT NULL,
    produto_id     BIGINT         NOT NULL,
    quantidade     INT            NOT NULL,
    custo_unitario DECIMAL(15, 2) NOT NULL,
    CONSTRAINT fk_item_cotacao FOREIGN KEY (cotacao_id) REFERENCES cotacao (id),
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto (id)
);

CREATE INDEX idx_cotacao_status ON cotacao (status);
