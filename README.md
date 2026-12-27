# Ecommerce API

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

API REST para gerenciamento de usuários, produtos e pedidos de um e-commerce. Permite cadastrar usuários, montar pedidos com vários itens, calcular o total automaticamente e consultar pedidos de forma paginada ou detalhada, com os produtos e tags de cada item.

## Sobre o projeto

A Ecommerce API foi desenvolvida com Spring Boot e PostgreSQL, seguindo uma arquitetura em camadas (controller, service, repository e entity). Os produtos e tags iniciais são carregados automaticamente pelo `data.sql`, e os pedidos são persistidos com seus itens em uma tabela de chave composta (`order_id` + `product_id`).

## Funcionalidades

- [x] Cadastro, consulta e exclusão de usuários (com endereço de cobrança)
- [x] Cadastro de pedidos com um ou mais itens
- [x] Cálculo automático do total do pedido com base no preço do produto
- [x] Consulta paginada de pedidos (resumo)
- [x] Consulta de pedido por ID com itens, produtos e tags
- [x] Validação de usuário, produto e itens do pedido
- [x] Carga inicial de produtos e tags
- [x] Documentação interativa com Swagger/OpenAPI e com o arquivo `index.html` (Bruno API Docs)

## Tecnologias utilizadas

- **Java 25:** Linguagem principal da aplicação.
- **Spring Boot 4:** Framework para desenvolvimento da API e injeção de dependências.
- **Spring Data JPA / Hibernate:** Camada de persistência e mapeamento objeto-relacional.
- **PostgreSQL:** Banco de dados relacional.
- **Maven:** Gerenciamento de dependências e build (com Maven Wrapper).
- **Docker / Docker Compose:** Provisionamento do banco PostgreSQL.
- **Springdoc OpenAPI:** Documentação interativa dos endpoints (Swagger UI).
- **Bruno:** Coleção de requisições documentada no `index.html` (Bruno API Docs).

## Modelagem das entidades

### User (`tb_users`)

Representa um usuário cadastrado no sistema.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| userId | UUID | Sim | Identificador único gerado automaticamente |
| fullName | String | Sim | Nome completo do usuário |
| billingAddressEntity | BillingAddress | Sim | Endereço de cobrança associado (One-to-One) |

### BillingAddress (`tb_billing_address`)

Endereço de cobrança do usuário.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| billingAddressId | Long | Sim | Identificador único |
| address | String | Sim | Logradouro |
| number | String | Sim | Número |
| complement | String | Sim | Complemento |

### Product (`tb_products`)

Produto disponível para venda.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| productId | Long | Sim | Identificador único |
| name | String | Não | Nome do produto |
| price | BigDecimal | Não | Preço unitário |
| tags | List\<Tag\> | Não | Tags associadas (Many-to-Many via `tb_products_tags`) |

### Tag (`tb_tags`)

Tag utilizada para classificar produtos.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| tagId | Long | Sim | Identificador único |
| name | String | Não | Nome da tag (único) |

### Order (`tb_ordens`)

Pedido realizado por um usuário.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| orderId | Long | Sim | Identificador único |
| total | BigDecimal | Não | Valor total do pedido |
| orderDate | LocalDateTime | Não | Data e hora do pedido |
| user | User | Não | Usuário dono do pedido (Many-to-One) |
| items | List\<OrderItem\> | Não | Itens do pedido (One-to-Many com cascade) |

### OrderItem (`tb_order_item`)

Item de um pedido. A chave primária é composta por `order_id` + `product_id`.

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| id.order | Order | Sim | Pedido ao qual o item pertence |
| id.product | Product | Sim | Produto do item |
| salePrice | BigDecimal | Não | Preço de venda do produto no momento do pedido |
| quantity | Integer | Não | Quantidade do produto |

### Relacionamentos

- `User` possui um `BillingAddress` (One-to-One com cascade).
- `User` possui vários `Order` (One-to-Many).
- `Order` possui vários `OrderItem` (One-to-Many com cascade `ALL`).
- `OrderItem` pertence a um `Order` e referencia um `Product` (Many-to-One).
- `Product` possui várias `Tag` e `Tag` pertence a vários `Product` (Many-to-Many via `tb_products_tags`).

### Diagrama de entidades

```mermaid
erDiagram
    USER ||--|| BILLING_ADDRESS : possui
    USER ||--o{ ORDER : realiza
    ORDER ||--o{ ORDER_ITEM : contem
    PRODUCT ||--o{ ORDER_ITEM : aparece_em
    PRODUCT }o--o{ TAG : classificada_por

    USER {
        uuid user_id PK
        string full_name
        long billin_address_id FK
    }

    BILLING_ADDRESS {
        long billing_address_id PK
        string addess
        string number
        string complement
    }

    ORDER {
        long order_id PK
        decimal total
        datetime order_date
        uuid user_id FK
    }

    ORDER_ITEM {
        long order_id PK, FK
        long product_id PK, FK
        decimal sale_price
        int quantity
    }

    PRODUCT {
        long product_id PK
        string product_name
        decimal price
    }

    TAG {
        long tag_id PK
        string name
    }
```

## Endpoints

### Users

| Método | Endpoint | Descrição | Resposta |
|--------|----------|-----------|----------|
| POST | /users | Cadastrar usuário e endereço de cobrança | 201 Created + `Location: /users/{userId}` |
| GET | /users/{userId} | Buscar usuário por ID | 200 OK com o usuário, ou 204 No Content |
| DELETE | /users/{userId} | Excluir usuário por ID | 204 No Content, ou 404 Not Found |

### Orders

| Método | Endpoint | Parâmetros | Descrição | Resposta |
|--------|----------|------------|-----------|----------|
| POST | /orders | — | Cadastrar pedido | 201 Created + `Location: /orders/{orderId}` |
| GET | /orders | `page` (padrão 0), `pageSize` (padrão 10) | Listar pedidos com paginação | 200 OK |
| GET | /orders/{orderId} | — | Buscar pedido por ID com itens | 200 OK, ou 404 Not Found |

### Documentação interativa

Com a aplicação em execução, a documentação OpenAPI fica disponível em:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

#### Bruno API Docs (`index.html`)

O arquivo `index.html` na raiz contém uma coleção do Bruno embutida, com as requisições da API (`Users`: Create User, Get User, Delete User; `Order`: List Order, Get Order Id, Create Order) e a variável de ambiente `localhost` apontando para `http://localhost:8080`. Ele carrega o Bruno API Docs via CDN e pode ser aberto no navegador de duas formas:

1. Diretamente pelo navegador (duplo clique em `index.html`); ou
2. Servindo a pasta do projeto localmente:

```bash
python3 -m http.server 3000
# abra http://localhost:3000/index.html
```

É necessário conexão com a internet para carregar os scripts do CDN do Bruno.

### Corpos das requisições e respostas

#### Cadastrar usuário — `POST /users`

**Request Body:**

```json
{
  "fullName": "Maria Silva",
  "address": "Rua das Flores",
  "number": "123",
  "complement": "Apto 4"
}
```

**Response — 201 Created:** sem corpo; header `Location: /users/{userId}`.

#### Cadastrar pedido — `POST /orders`

**Request Body:**

```json
{
  "userId": "00000000-0000-0000-0000-000000000000",
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ]
}
```

**Response — 201 Created:** sem corpo; header `Location: /orders/{orderId}`.

#### Buscar pedido — `GET /orders/{orderId}`

**Response — 200 OK:**

```json
{
  "orderId": 1,
  "total": 9231.0,
  "orderDate": "2026-12-26T17:30:00",
  "userId": "00000000-0000-0000-0000-000000000000",
  "items": [
    {
      "salesPrice": 4500.5,
      "quantity": 2,
      "product": {
        "productId": 1,
        "name": "Computer",
        "tags": [{ "tagId": 1, "name": "Electronics" }]
      }
    }
  ]
}
```

#### Listar pedidos — `GET /orders?page=0&pageSize=10`

**Response — 200 OK:**

```json
{
  "data": [
    {
      "orderId": 1,
      "orderDate": "2026-12-26T17:30:00",
      "userId": "00000000-0000-0000-0000-000000000000",
      "total": 9231.0
    }
  ],
  "pagination": {
    "page": 0,
    "pageSize": 10,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### Códigos HTTP

| Código | Significado |
|--------|-------------|
| 200 | Requisição realizada com sucesso |
| 201 | Recurso criado |
| 204 | Operação concluída sem conteúdo |
| 404 | Recurso não encontrado |
| 500 | Erro interno (ex.: usuário, produto ou item inválido na criação do pedido) |

## Pré-requisitos

- Java 25
- Maven 3.9+ (ou use o Maven Wrapper `./mvnw`)
- PostgreSQL (ou Docker para subir o banco pelo Compose)
- Git

## Como executar o projeto

### 1. Clonar o repositório

```bash
git clone https://github.com/ysraelbaruk/ecommerce.git
cd ecommerce
```

### 2. Subir banco e aplicação com Docker

Na raiz do repositório, execute:

```bash
docker compose -f docker/docker-compose.yml up -d --build
```

Isso sobe um PostgreSQL em `localhost:5433` (banco `ecommercedb`, usuário `myuser` e senha `secret`, já configurados em `src/main/resources/application.properties`) e constrói a imagem da aplicação a partir do `Dockerfile`, expondo-a em http://localhost:8080.

O `Dockerfile` é multi-stage: no primeiro estágio (`eclipse-temurin:25-jdk`) baixa as dependências com `./mvnw dependency:go-offline` e empacota o jar com `./mvnw -DskipTests package`; no segundo estágio (`eclipse-temurin:25-jre`) copia o jar para a imagem final e o executa com `java -jar app.jar` na porta 8080. O `.dockerignore` deixa o contexto de build mais leve, excluindo `.git`, `.idea`, `target`, `docker` e a documentação.

Comandos úteis:

```bash
docker compose -f docker/docker-compose.yml ps       # status dos containers
docker compose -f docker/docker-compose.yml logs -f app  # logs da aplicação
docker compose -f docker/docker-compose.yml down    # derruba os containers
```

Para subir apenas o banco e executar a aplicação localmente, use `docker compose -f docker/docker-compose.yml up -d postgres` e siga para o passo 3. Para usar outro banco, ajuste as credenciais em `application.properties`.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/ecommercedb
spring.datasource.username=myuser
spring.datasource.password=secret
```

### 3. Executar a aplicação

```bash
./mvnw spring-boot:run
```

A aplicação estará disponível em http://localhost:8080. Na inicialização, o `data.sql` cadastra os produtos (1 - Computer, 2 - Smartphone, 3 - Mouse) e as tags iniciais.

### 4. Executar os testes

```bash
./mvnw test
```

## Como testar as requisições

### Utilizando cURL

**Cadastrar um usuário:**

```bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Maria Silva",
    "address": "Rua das Flores",
    "number": "123",
    "complement": "Apto 4"
  }'
```

Copie o `userId` retornado no header `Location` e use no pedido abaixo.

**Cadastrar um pedido:**

```bash
curl -i -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "SEU_USER_ID_AQUI",
    "items": [
      { "productId": 1, "quantity": 1 },
      { "productId": 3, "quantity": 2 }
    ]
  }'
```

**Buscar um pedido por ID:**

```bash
curl http://localhost:8080/orders/1
```

**Listar pedidos com paginação:**

```bash
curl "http://localhost:8080/orders?page=0&pageSize=10"
```

**Buscar um usuário:**

```bash
curl http://localhost:8080/users/SEU_USER_ID_AQUI
```

**Excluir um usuário:**

```bash
curl -X DELETE http://localhost:8080/users/SEU_USER_ID_AQUI
```

### Utilizando Postman

1. Crie uma requisição `POST` para `http://localhost:8080/users` com o corpo JSON de cadastro de usuário e guarde o `userId` retornado no header `Location`.
2. Crie uma requisição `POST` para `http://localhost:8080/orders` com o `userId` e os itens desejados.
3. Use `GET http://localhost:8080/orders/{orderId}` para consultar o pedido criado e `GET http://localhost:8080/orders` para listar todos.
4. Em `http://localhost:8080/swagger-ui.html` também é possível explorar e testar todos os endpoints.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/buildrun/ecommerce/
│   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── OrderController.java
│   │   │   └── UserController.java
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── service/
│   │   │   ├── OrderService.java
│   │   │   └── UserService.java
│   │   └── EcommerceApplication.java
│   └── resources/
│       ├── application.properties
│       └── data.sql
└── test/java/com/buildrun/ecommerce/
    └── EcommerceApplicationTests.java

docker/docker-compose.yml
Dockerfile
index.html
pom.xml
LICENSE
README.md
```

| Camada | Responsabilidade |
|--------|------------------|
| Controller | Recebimento das requisições HTTP e montagem das respostas |
| Service | Regras de negócio, validações e cálculo do total do pedido |
| Repository | Acesso aos dados via Spring Data JPA |
| Entity | Mapeamento das tabelas do banco de dados |
| DTO | Transferência de dados entre a API e o cliente |
| Exception | Lançamento de erros de negócio (`CreateOrderException`) |

## Decisões arquiteturais

### Arquitetura em camadas

Controller, service, repository e entity foram separados para isolar o transporte HTTP das regras de negócio e do acesso a dados, facilitando manutenção e evolução do sistema.

### Chave composta em itens de pedido

`OrderItem` usa `@EmbeddedId` (`OrderItemId`) com `order_id` + `product_id`, impedindo que o mesmo produto apareça duplicado no mesmo pedido.

### Cascade no pedido

`Order.items` usa `CascadeType.ALL`; ao salvar o pedido, os itens são persistidos juntos, mantendo o preço de venda (`salePrice`) registrado no momento da compra.

## Licença

Este projeto está licenciado sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais informações.

## Autor

Desenvolvido por ysraelbaruk.

- GitHub: https://github.com/ysraelbaruk
