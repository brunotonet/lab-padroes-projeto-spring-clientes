# Design — lab-padroes-projeto-spring-clientes (Spring Boot + Java 21)

Data: 2026-05-28  
Objetivo: API REST didática para cadastro de clientes demonstrando **Singleton**, **Repository**, **Strategy (com Factory)** e **Facade** com Spring Framework.

## Escopo

- CRUD de `Cliente` via endpoints REST.
- Ao cadastrar/atualizar cliente: normalizar e validar CEP → consultar ViaCEP via OpenFeign → persistir `Endereco` (H2) → aplicar regra de atendimento conforme `TipoCliente` (Strategy) → persistir `Cliente` → responder via DTO.
- Contrato de API **não expõe** entidades JPA diretamente.

Fora de escopo:
- Autenticação/autorização
- Paginação/ordenação avançada
- Migrações (Flyway/Liquibase)

## Tecnologias e versões

- Java **21**
- Maven
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- H2 Database (em memória)
- OpenFeign
- Bean Validation (Jakarta Validation)

## Modelo de domínio

### Entidade `Endereco`

- `cep` (String) — chave primária, sempre **normalizado** (8 dígitos).
- `logradouro`, `complemento`, `bairro`, `localidade`, `uf` (String).

### Entidade `Cliente`

- `id` (Long)
- `nome` (String)
- `email` (String) — **único** no banco
- `tipoCliente` (enum `TipoCliente`)
- `prioridadeAtendimento` (String)
- `percentualDesconto` (BigDecimal) — em **pontos percentuais** (ex.: `10`, `5.5`)
- `endereco` (associação com `Endereco`)

## Contrato da API (DTOs)

### Requests

- `ClienteRequest` (POST/PUT completo): `nome`, `email`, `tipoCliente`, `cep`.
  - `cep` aceita com ou sem hífen (ex.: `01001-000` ou `01001000`) e é normalizado para 8 dígitos.
- `ClientePatchRequest` (PATCH parcial): mesmos campos, porém opcionais.

### Responses

- `ClienteResponse`: `id`, `nome`, `email`, `tipoCliente`, `prioridadeAtendimento`, `percentualDesconto`, `endereco` (`EnderecoResponse`).

## Endpoints

- `POST /clientes` — cria cliente
- `GET /clientes` — lista todos
- `GET /clientes/{id}` — busca por id
- `PUT /clientes/{id}` — atualização completa
- `PATCH /clientes/{id}` — atualização parcial
- `DELETE /clientes/{id}` — remove

## Regras e validações

- Validações básicas:
  - `nome` obrigatório (tamanho mínimo)
  - `email` obrigatório + formato válido + **unicidade** (constraint/validação)
  - `tipoCliente` obrigatório
  - `cep` obrigatório; após normalização deve ter 8 dígitos
- Erro de CEP inválido/não encontrado na ViaCEP: **404 Not Found**.

## Integração ViaCEP (OpenFeign)

- `ViaCepService` como Feign Client
- Base URL configurada em `application.yml` (ex.: `viacep.base-url=https://viacep.com.br/ws`)
- Endpoint consumido: `/{cep}/json/`

## Padrões de Projeto

### Singleton (Spring)

- Beans Spring anotados com `@Service`, `@Repository`, `@Component`, `@RestController` são **Singleton por padrão**.
- Demonstração: documentação no README e um exemplo simples (ex.: log do `identityHashCode` em um bean) sem acoplar lógica ao controller.

### Repository

- `ClienteRepository` e `EnderecoRepository` com Spring Data JPA para abstrair persistência.

### Strategy + Factory

- Interface `PerfilClienteStrategy` retorna um `DadosAtendimento` para um `TipoCliente`.
- Implementações:
  - `ClienteComumStrategy` → prioridade `NORMAL`, desconto `0`
  - `ClienteVipStrategy` → prioridade `ALTA`, desconto `10`
  - `ClienteEmpresaStrategy` → prioridade `CORPORATIVA`, desconto `15`
- `PerfilClienteStrategyFactory` injeta `List<PerfilClienteStrategy>` e monta um `Map<TipoCliente, PerfilClienteStrategy>` para seleção **sem if/else/switch** no fluxo principal.

### Facade

- `ClienteServiceImpl` atua como fachada do caso de uso:
  - validar entrada
  - normalizar CEP
  - buscar/consultar endereço por CEP (cache no H2 via `EnderecoRepository`)
  - salvar endereço
  - aplicar Strategy
  - salvar cliente
  - mapear entidade → DTO

## Persistência (H2) e configurações

- H2 em memória
- Console do H2 habilitado
- `spring.jpa.hibernate.ddl-auto=update` (ou create-drop) para didática

## Estrutura de pacotes

Conforme solicitado:

`com.bruno.labpadroesprojeto`
- `controller`, `dto`, `exception`, `model`, `repository`, `service`, `service.impl`, `strategy`

