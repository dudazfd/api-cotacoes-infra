<h1 align="center">API de Cotações de Infraestrutura</h1>

<p align="center">
  <b>API REST para montar cotações de servidores, storage, licenças e serviços, com cálculo automático de preço, desconto e margem.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/status-MVP-8B5CF6?style=flat-square&labelColor=0D0D12" alt="Status">
  <img src="https://img.shields.io/badge/Java-21-0D0D12?style=flat-square&logo=openjdk&logoColor=8B5CF6" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1-0D0D12?style=flat-square&logo=springboot&logoColor=8B5CF6" alt="Spring Boot">
  <img src="https://img.shields.io/badge/MySQL-8.4-0D0D12?style=flat-square&logo=mysql&logoColor=8B5CF6" alt="MySQL">
  <img src="https://img.shields.io/badge/Docker-0D0D12?style=flat-square&logo=docker&logoColor=8B5CF6" alt="Docker">
  <img src="https://img.shields.io/badge/licença-MIT-8B5CF6?style=flat-square&labelColor=0D0D12" alt="Licença">
</p>

<p align="center">
  <a href="#-problema">Problema</a> ·
  <a href="#-solução">Solução</a> ·
  <a href="#️-arquitetura-e-tecnologias">Arquitetura</a> ·
  <a href="#-endpoints">Endpoints</a> ·
  <a href="#-como-executar">Como executar</a> ·
  <a href="#-aprendizados">Aprendizados</a>
</p>

---

## 🎯 Problema

Em pré-vendas de infraestrutura, uma cotação junta itens muito diferentes (hardware, licenças e serviços), cada um com seu custo. O vendedor aplica margem e às vezes concede desconto. Quando tudo isso é feito em planilha, aparecem erros que custam caro: preço desatualizado, conta de margem errada e, no pior caso, um desconto que deixa a venda **abaixo do custo**.

## 💡 Solução

Uma API que centraliza o catálogo, os clientes e as cotações, e garante as regras de preço no back-end.

**Principais funcionalidades**
- **Catálogo** de produtos por categoria (servidor, storage, rede, licença, serviço), com exclusão lógica
- **Clientes** com **CNPJ validado** pelos dígitos verificadores
- **Cotações** com cálculo automático de preço de venda, subtotal, desconto, total, lucro bruto e margem efetiva
- **Proteção contra prejuízo:** a API recusa descontos que deixam o total abaixo do custo
- **Custo "congelado"** no item: se o preço do catálogo mudar depois, a cotação enviada não muda
- **Ciclo de vida** controlado: `RASCUNHO → ENVIADA → APROVADA | RECUSADA` (ou `CANCELADA`); cotação vencida não pode ser aprovada
- Erros padronizados no formato **Problem Details (RFC 9457)**
- Documentação interativa com **Swagger UI**

## 🏗️ Arquitetura e Tecnologias

```mermaid
flowchart LR
    C[Cliente HTTP<br>Swagger / Postman] --> CT[Controllers<br>REST + validação]
    CT --> S[Services<br>transações]
    S --> D[Domínio<br>regras de preço e status]
    S --> R[Repositories<br>Spring Data JPA]
    R --> DB[(MySQL<br>Flyway)]
```

```mermaid
erDiagram
    CLIENTE ||--o{ COTACAO : recebe
    COTACAO ||--|{ ITEM_COTACAO : contem
    PRODUTO ||--o{ ITEM_COTACAO : aparece_em
```

| Camada | Tecnologia | Por que escolhi |
|---|---|---|
| Linguagem | Java 21 (records, switch expressions) | Versão LTS, código mais enxuto nos DTOs |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Validation) | Padrão de mercado para APIs em Java |
| Banco | MySQL 8.4 + Flyway | Versionamento do schema em migrations SQL |
| Documentação | springdoc-openapi (Swagger UI) | Documentação gerada a partir do código |
| Testes | JUnit 5, AssertJ, MockMvc, H2 | Testes de unidade e de integração sem depender do MySQL |
| Entrega | Docker multi-stage + Docker Compose + GitHub Actions | Sobe API e banco com um comando; testes a cada push |

**Decisões técnicas**
- **Regras de negócio em Java puro** (`CalculadoraCotacao`, `Cnpj`, `StatusCotacao`), sem dependência do Spring. São fáceis de testar e de reaproveitar.
- **`BigDecimal` com arredondamento `HALF_EVEN`** em todos os valores. `double` gera erros de centavos.
- **DTOs (records) separados das entidades.** A API não expõe a estrutura do banco e a validação fica na entrada.
- **`open-in-view: false`**: o mapeamento para DTO acontece dentro da transação do service, evitando consultas escondidas na camada web.
- **Schema controlado pelo Flyway** (`ddl-auto: none`), como em produção.

## 📡 Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/produtos?categoria=` | Lista produtos ativos |
| GET | `/api/produtos/{id}` | Detalha um produto |
| POST | `/api/produtos` | Cadastra um produto |
| PUT | `/api/produtos/{id}` | Atualiza um produto |
| DELETE | `/api/produtos/{id}` | Desativa um produto |
| GET | `/api/clientes` | Lista clientes |
| GET | `/api/clientes/{id}` | Detalha um cliente |
| POST | `/api/clientes` | Cadastra um cliente |
| GET | `/api/cotacoes?status=` | Lista cotações |
| GET | `/api/cotacoes/{id}` | Detalha itens e resumo financeiro |
| POST | `/api/cotacoes` | Cria uma cotação |
| PATCH | `/api/cotacoes/{id}/status` | Muda o status |

**Exemplo:** `POST /api/cotacoes`
```json
{
  "clienteId": 1,
  "margemPercentual": 20,
  "descontoPercentual": 5,
  "validade": "2027-12-31",
  "itens": [
    { "produtoId": 1, "quantidade": 2 },
    { "produtoId": 6, "quantidade": 3 }
  ]
}
```

Resumo retornado:
```json
"resumo": {
  "custoTotal": 198500.00,
  "subtotal": 238200.00,
  "valorDesconto": 11910.00,
  "total": 226290.00,
  "lucroBruto": 27790.00,
  "margemEfetivaPercentual": 12.28
}
```

Com desconto de 30%, o total ficaria abaixo do custo e a API responde **422**:
```json
{
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "O desconto de 30% deixa a cotação abaixo do custo (prejuízo de R$ 31760.00)"
}
```

O arquivo [`requests.http`](requests.http) tem todas as requisições prontas para testar.

## 📁 Estrutura do projeto

```text
src/main/java/com/dudazfd/cotacoes/
├── controller/   # endpoints REST
├── service/      # casos de uso e transações
├── domain/       # entidades e regras de negócio
├── dto/          # objetos de entrada e saída (records)
├── repository/   # acesso a dados (Spring Data JPA)
└── exception/    # exceções e tratamento global de erros
src/main/resources/db/migration/   # migrations Flyway (schema + dados de exemplo)
```

## 🚀 Como executar

### Opção 1: Docker (mais simples)
Pré-requisito: Docker Desktop.

```bash
git clone https://github.com/dudazfd/api-cotacoes-infra.git
cd api-cotacoes-infra
cp .env.example .env      # edite as senhas
docker compose up --build
```

### Opção 2: Localmente
Pré-requisitos: Java 21, Maven 3.9+ e MySQL rodando (ou só o banco via `docker compose up mysql`).

```bash
# Linux/Mac
export DB_URL=jdbc:mysql://localhost:3306/cotacoes DB_USER=cotacoes DB_PASSWORD=sua-senha
# Windows (PowerShell)
$env:DB_URL="jdbc:mysql://localhost:3306/cotacoes"; $env:DB_USER="cotacoes"; $env:DB_PASSWORD="sua-senha"

mvn spring-boot:run
```

**Acesse:**
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

**Testes** (usam H2 em memória, não precisam de MySQL):
```bash
mvn test
```

## 📸 Demo

<!-- Tire um print do Swagger UI e salve em docs/img/swagger.png -->
<p align="center">
  <img src="docs/img/swagger.png" alt="Swagger UI da API" width="720">
</p>

## 🧠 Aprendizados

- Por que dinheiro nunca deve ser `double`, e como `BigDecimal` e arredondamento afetam o resultado.
- Separar regra de negócio do framework deixou os testes mais simples e rápidos.
- Usar a experiência de pré-vendas para modelar regras reais: custo congelado, proteção de margem e validade da proposta.
- [Acrescente aqui o que você aprendeu ao rodar e evoluir o projeto]

## 🗺️ Próximos passos

- [ ] Adicionar e remover itens em cotações em rascunho
- [ ] Gerar a proposta em PDF
- [ ] Autenticação com Spring Security (perfis vendedor e gerente; desconto acima de X% exige aprovação)
- [ ] Paginação nas listagens
- [ ] Testes com Testcontainers usando MySQL real

> Os produtos, preços e clientes dos dados de exemplo são **fictícios**.

---

<p align="center">
  Feito por <a href="https://github.com/dudazfd">Duda Santos</a> ·
  <a href="https://www.linkedin.com/in/mariaeduardaferreirasantos">LinkedIn</a>
</p>
