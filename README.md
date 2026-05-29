# lab-padroes-projeto-spring-clientes

API REST simples e didática para cadastro de clientes, demonstrando os padrões **Singleton**, **Strategy**, **Repository** e **Facade** com Spring Framework.

> Observação: este projeto foi **inspirado** no laboratório da DIO *lab-padroes-projeto-spring*, porém foi implementado com **adaptação própria** (estrutura, entidades, fluxo e regras específicas para cadastro de clientes).

## Objetivo

Cadastrar clientes informando **nome**, **e-mail**, **tipo de cliente** e **CEP**. No cadastro/atualização:

1. O CEP é normalizado (aceita `01001000` e `01001-000`).
2. O endereço é consultado automaticamente via **ViaCEP** usando **OpenFeign**.
3. O endereço é salvo no banco **H2** (em memória).
4. A regra de atendimento é aplicada conforme o **TipoCliente** (Strategy).
5. O cliente é salvo e a API retorna um response formatado (DTO).

## Tipos de cliente

Você pode cadastrar clientes com os seguintes tipos:

- `COMUM`
- `VIP`
- `EMPRESA`

## Tecnologias utilizadas

- Java 21
- Maven
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- OpenFeign
- Jakarta Bean Validation

## Padrões de projeto aplicados

### 1) Singleton

No Spring, beans anotados como `@Service`, `@Repository`, `@Component` e `@RestController` são **Singleton por padrão** (um único objeto por aplicação).

- Demonstração: `src/main/java/com/bruno/labpadroesprojeto/SingletonBeanDemoRunner.java:1` obtém o bean `ClienteService` duas vezes no `ApplicationContext` e registra no log que é a mesma instância (`a == b`).

### 2) Repository

O acesso ao banco é abstraído por repositórios Spring Data JPA:

- `src/main/java/com/bruno/labpadroesprojeto/repository/ClienteRepository.java:1`
- `src/main/java/com/bruno/labpadroesprojeto/repository/EnderecoRepository.java:1`

### 3) Strategy

As regras de atendimento variam conforme o tipo de cliente. Para evitar `if/else` ou `switch`, cada regra foi isolada em uma estratégia:

- Interface: `src/main/java/com/bruno/labpadroesprojeto/strategy/PerfilClienteStrategy.java:1`
- Implementações:
  - `ClienteComumStrategy` → prioridade `NORMAL`, desconto `0%`
  - `ClienteVipStrategy` → prioridade `ALTA`, desconto `10%`
  - `ClienteEmpresaStrategy` → prioridade `CORPORATIVA`, desconto `15%`

### 4) Factory (seleção da Strategy)

`src/main/java/com/bruno/labpadroesprojeto/strategy/PerfilClienteStrategyFactory.java:1` recebe todas as estratégias via injeção de dependência e seleciona a correta com base no `TipoCliente`, mantendo o fluxo principal limpo e extensível.

### 5) Facade

`src/main/java/com/bruno/labpadroesprojeto/service/impl/ClienteServiceImpl.java:1` atua como **fachada** do processo de cadastro/atualização:

- valida entrada
- normaliza CEP
- busca/consulta endereço (cache no H2)
- salva endereço
- aplica Strategy do tipo do cliente
- salva cliente
- mapeia para DTO de resposta

## Estrutura de pacotes

`src/main/java/com/bruno/labpadroesprojeto`

- `controller` — endpoints REST
- `dto` — contratos de request/response (não expõe entidades)
- `exception` — exceções e handler global
- `model` — entidades JPA e enums
- `repository` — Spring Data JPA
- `service` / `service.impl` — serviços e facade
- `strategy` — strategies e factory

## Como executar o projeto

### Pré-requisitos

- Java 21
- Maven 3.9+

### Rodando testes e subindo a aplicação

```bash
./mvnw clean test
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

No Windows (PowerShell), você também pode usar:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Se você estiver no terminal do **Visual Studio Code** ou no terminal da **Antigravity IDE** e tiver o Maven instalado no `PATH`, também pode executar:

```bash
mvn spring-boot:run
```

## H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:clientesdb`
- User: `sa`
- Password: (vazio)

## Endpoints disponíveis

- `POST /clientes` — cadastrar cliente
- `GET /clientes` — listar todos
- `GET /clientes/{id}` — buscar por id
- `PUT /clientes/{id}` — atualizar completo
- `PATCH /clientes/{id}` — atualizar parcial
- `DELETE /clientes/{id}` — excluir

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Exemplo de requisição (POST /clientes)

```json
{
  "nome": "Bruno Tonet",
  "email": "bruno@email.com",
  "tipoCliente": "VIP",
  "cep": "01001000"
}
```

## Exemplo de resposta

```json
{
  "id": 1,
  "nome": "Bruno Tonet",
  "email": "bruno@email.com",
  "tipoCliente": "VIP",
  "prioridadeAtendimento": "ALTA",
  "percentualDesconto": 10,
  "endereco": {
    "cep": "01001000",
    "logradouro": "Praça da Sé",
    "complemento": "lado ímpar",
    "bairro": "Sé",
    "localidade": "São Paulo",
    "uf": "SP"
  }
}
```

## Comandos Git úteis (versionamento)

```bash
git init
git status
git add .
git commit -m "feat: projeto base"
git log --oneline
git checkout -b feature/minha-feature
git merge feature/minha-feature
```
