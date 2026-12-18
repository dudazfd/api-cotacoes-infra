-- Dados FICTÍCIOS para demonstração. Nomes e preços não representam produtos ou tabelas reais.

INSERT INTO produto (sku, nome, fabricante, categoria, preco_custo, ativo) VALUES
('SRV-2U-256', 'Servidor rack 2U, 2 processadores, 256 GB RAM', 'Fabricante A', 'SERVIDOR', 85000.00, TRUE),
('SRV-1U-128', 'Servidor rack 1U, 1 processador, 128 GB RAM', 'Fabricante A', 'SERVIDOR', 42000.00, TRUE),
('STO-HCI-4N', 'Cluster hiperconvergente 4 nós', 'Fabricante B', 'STORAGE', 610000.00, TRUE),
('STO-NAS-96', 'Storage NAS 96 TB brutos para repositório de backup', 'Fabricante C', 'STORAGE', 120000.00, TRUE),
('NET-SW-48', 'Switch 48 portas 10 GbE', 'Fabricante D', 'REDE', 38000.00, TRUE),
('LIC-BKP-10', 'Licença de backup, pacote 10 workloads (1 ano)', 'Fabricante E', 'LICENCA', 9500.00, TRUE),
('SVC-IMPL', 'Serviço de implantação (pacote 40 horas)', 'Integradora', 'SERVICO', 14000.00, TRUE);

INSERT INTO cliente (razao_social, cnpj, email) VALUES
('Exemplo Indústria Ltda', '11222333000181', 'ti@exemplo-industria.com.br'),
('Clínica Modelo S.A.', '12345678000195', 'infra@clinica-modelo.com.br'),
('Varejo Demonstração Ltda', '98765432000198', 'compras@varejo-demo.com.br');
