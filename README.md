# ProjetoSpringProduto

API REST de pedidos feita com Spring Boot e JPA. Gerencia usuários, produtos e categorias, e permite consultar pedidos com itens, pagamento e total calculado.

Projeto de estudo, com foco em arquitetura em camadas, mapeamento objeto-relacional e tratamento de erros.

## Tecnologias

- Java 25
- Spring Boot 4.1 (Web MVC e Data JPA)
- H2, banco em memória usado por padrão
- MySQL 8.4, opcional
- BCrypt (Spring Security Crypto) para o hash de senhas
- Maven

## Como executar

Você só precisa do **JDK 25 ou superior**, com a variável `JAVA_HOME` apontando para ele. O perfil padrão (`test`) usa o H2 e já sobe com dados de exemplo.

```bash
git clone https://github.com/paulohenrique2411/ProjetoSpringProduto.git
cd ProjetoSpringProduto
sh mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`.

A API fica em `http://localhost:8080`. Para testar, abra `http://localhost:8080/orders/1`.

O console do H2 fica em `http://localhost:8080/h2-console`. Os dados de conexão estão em `src/main/resources/application-test.properties`.

### Com MySQL

O perfil `hml` usa MySQL e lê o usuário e a senha de variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `DB_USERNAME` | usuário do banco |
| `DB_PASSWORD` | senha do banco |

Suba o banco com Docker, trocando `sua_senha`:

```bash
docker run -d --name mysql-produto -p 127.0.0.1:3306:3306 \
  -e MYSQL_ROOT_PASSWORD=sua_senha \
  -e MYSQL_DATABASE=springboot_hml \
  mysql:8.4
```

Depois, inicie a aplicação:

```bash
SPRING_PROFILES_ACTIVE=hml DB_USERNAME=root DB_PASSWORD=sua_senha sh mvnw spring-boot:run
```

> **Atenção:** no perfil `hml`, as tabelas são apagadas e recriadas a cada início (`ddl-auto=create`), para a aplicação sempre começar com os mesmos dados de exemplo. Não use esse perfil em um banco com dados reais.

### Testes

```bash
sh mvnw test
```

Hoje há um teste, que verifica se a aplicação sobe corretamente.

## Endpoints

| Recurso | Listar | Buscar por id | Criar | Atualizar | Remover |
|---|:---:|:---:|:---:|:---:|:---:|
| `/users` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `/products` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `/categories` | ✅ | ✅ | ✅ | – | ✅ |
| `/orders` | ✅ | ✅ | – | – | – |

### Exemplo: criar um produto

```http
POST /products
Content-Type: application/json

{
  "name": "Teclado",
  "description": "Teclado mecanico",
  "price": 250.0,
  "imgUrl": ""
}
```

Resposta `201 Created`, com o endereço do novo produto no cabeçalho `Location`:

```json
{
  "id": 6,
  "name": "Teclado",
  "description": "Teclado mecanico",
  "price": 250.0,
  "imgUrl": "",
  "categories": []
}
```

### Exemplo: erro

Os erros tratados seguem o mesmo formato. `GET /products/999` responde `404 Not Found`:

```json
{
  "timestamp": "2026-12-16T18:09:35Z",
  "status": 404,
  "error": "Resource not found",
  "message": "Resource not found. 999",
  "path": "/products/999"
}
```

## Regras de negócio

- Não é possível ter dois produtos com o mesmo nome.
- Uma categoria que tem produtos não pode ser removida.
- Um produto que está em um pedido e um usuário que tem pedidos não podem ser removidos.
- A senha do usuário é gravada com hash BCrypt e nunca aparece nas respostas.

As operações recusadas pelas três primeiras regras respondem `400 Bad Request`.

## Modelo de dados

```mermaid
erDiagram
    USER ||--o{ ORDER : faz
    ORDER ||--o{ ORDER_ITEM : contem
    PRODUCT ||--o{ ORDER_ITEM : "aparece em"
    ORDER ||--o| PAYMENT : possui
    PRODUCT }o--o{ CATEGORY : "pertence a"
```

## Estrutura

```text
src/main/java/.../course
├── config         carga de dados de cada perfil e configuração do BCrypt
├── entities       entidades JPA
├── repositories   acesso ao banco com Spring Data
├── resources      controllers REST e tratamento global de erros
└── services       regras de negócio e exceções
```

## Próximas melhorias

- [ ] Validar os dados de entrada com Bean Validation
- [ ] Usar `BigDecimal` no lugar de `Double` para valores em dinheiro
- [ ] Usar DTOs em vez de expor as entidades
- [ ] Criar testes para os services e controllers
- [ ] Adicionar autenticação

## Autor

Paulo Henrique – [github.com/paulohenrique2411](https://github.com/paulohenrique2411)
