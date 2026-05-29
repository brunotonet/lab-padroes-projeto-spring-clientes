# lab-padroes-projeto-spring-clientes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement a Spring Boot REST API that cadastra clientes, consulta endereço via ViaCEP (OpenFeign), persiste em H2 e aplica regras por tipo via Strategy, demonstrando Singleton/Repository/Strategy/Facade.

**Architecture:** Controller → `ClienteService` (facade em `ClienteServiceImpl`) → Repositories + Feign client + Strategy Factory. DTOs como contrato; entidades JPA isoladas. Exceptions tratadas globalmente.

**Tech Stack:** Java 21, Spring Boot 3.x, Spring Web, Spring Data JPA, H2, OpenFeign, Maven, Jakarta Validation.

---

## File map (criar)

- Build/config:
  - `pom.xml`
  - `src/main/resources/application.yml`
  - `src/main/resources/schema.sql` (opcional — preferir JPA ddl-auto)
- Boot:
  - `src/main/java/com/bruno/labpadroesprojeto/LabPadroesProjetoApplication.java`
- Controller:
  - `src/main/java/com/bruno/labpadroesprojeto/controller/ClienteController.java`
- Model (JPA + enums):
  - `src/main/java/com/bruno/labpadroesprojeto/model/Cliente.java`
  - `src/main/java/com/bruno/labpadroesprojeto/model/Endereco.java`
  - `src/main/java/com/bruno/labpadroesprojeto/model/TipoCliente.java`
  - `src/main/java/com/bruno/labpadroesprojeto/model/DadosAtendimento.java`
- DTO:
  - `src/main/java/com/bruno/labpadroesprojeto/dto/ClienteRequest.java`
  - `src/main/java/com/bruno/labpadroesprojeto/dto/ClientePatchRequest.java`
  - `src/main/java/com/bruno/labpadroesprojeto/dto/ClienteResponse.java`
  - `src/main/java/com/bruno/labpadroesprojeto/dto/EnderecoResponse.java`
- Repository:
  - `src/main/java/com/bruno/labpadroesprojeto/repository/ClienteRepository.java`
  - `src/main/java/com/bruno/labpadroesprojeto/repository/EnderecoRepository.java`
- Service:
  - `src/main/java/com/bruno/labpadroesprojeto/service/ClienteService.java`
  - `src/main/java/com/bruno/labpadroesprojeto/service/ViaCepService.java`
  - `src/main/java/com/bruno/labpadroesprojeto/service/impl/ClienteServiceImpl.java`
- Strategy:
  - `src/main/java/com/bruno/labpadroesprojeto/strategy/PerfilClienteStrategy.java`
  - `src/main/java/com/bruno/labpadroesprojeto/strategy/ClienteComumStrategy.java`
  - `src/main/java/com/bruno/labpadroesprojeto/strategy/ClienteVipStrategy.java`
  - `src/main/java/com/bruno/labpadroesprojeto/strategy/ClienteEmpresaStrategy.java`
  - `src/main/java/com/bruno/labpadroesprojeto/strategy/PerfilClienteStrategyFactory.java`
- Exceptions:
  - `src/main/java/com/bruno/labpadroesprojeto/exception/RecursoNaoEncontradoException.java`
  - `src/main/java/com/bruno/labpadroesprojeto/exception/RegraNegocioException.java`
  - `src/main/java/com/bruno/labpadroesprojeto/exception/GlobalExceptionHandler.java`
- Doc:
  - `README.md`

---

### Task 1: Scaffold Maven + Spring Boot

**Files:**
- Create: `pom.xml`
- Create: `src/main/resources/application.yml`

- [ ] Step 1: Criar `pom.xml` com Java 21 + deps

```xml
<properties>
  <java.version>21</java.version>
  <spring-cloud.version>2023.0.4</spring-cloud.version>
</properties>
```

Deps: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`,
`h2`, `spring-cloud-starter-openfeign`, `spring-boot-starter-test`.

- [ ] Step 2: Criar `application.yml`

```yml
spring:
  datasource:
    url: jdbc:h2:mem:clientesdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
  h2:
    console:
      enabled: true
      path: /h2-console
viacep:
  base-url: https://viacep.com.br/ws
```

- [ ] Step 3: Smoke build
Run: `mvn -q -DskipTests package`  
Expected: BUILD SUCCESS

---

### Task 2: Domínio + Repositories

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/model/Endereco.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/model/Cliente.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/model/TipoCliente.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/model/DadosAtendimento.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/repository/ClienteRepository.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/repository/EnderecoRepository.java`

- [ ] Step 1: Criar entidades JPA

`Endereco` com `@Id String cep`.  
`Cliente` com `@Column(unique=true)` em `email` e relação com `Endereco`.

- [ ] Step 2: Criar repositories Spring Data

`ClienteRepository` inclui:

```java
boolean existsByEmailIgnoreCase(String email);
```

- [ ] Step 3: Run unit tests base
Run: `mvn -q test`  
Expected: BUILD SUCCESS

---

### Task 3: Strategy + Factory (sem if/else)

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/strategy/*.java`

- [ ] Step 1: Definir `PerfilClienteStrategy`

```java
TipoCliente suporta();
DadosAtendimento obterDadosAtendimento();
```

- [ ] Step 2: Implementar 3 strategies (COMUM/VIP/EMPRESA)

- [ ] Step 3: Implementar factory com `Map<TipoCliente, PerfilClienteStrategy>`

---

### Task 4: Feign Client ViaCEP + DTO de endereço

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/service/ViaCepService.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/dto/EnderecoResponse.java`

- [ ] Step 1: Criar Feign client

```java
@FeignClient(name="viacep", url="${viacep.base-url}")
EnderecoResponse consultarCep(@PathVariable("cep") String cep);
```

- [ ] Step 2: `EnderecoResponse` inclui `Boolean erro` (para ViaCEP) com `@JsonInclude(NON_NULL)`

---

### Task 5: Facade `ClienteServiceImpl` (fluxo completo)

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/service/ClienteService.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/service/impl/ClienteServiceImpl.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/dto/ClienteRequest.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/dto/ClientePatchRequest.java`
- Create: `src/main/java/com/bruno/labpadroesprojeto/dto/ClienteResponse.java`

- [ ] Step 1: Implementar normalização de CEP

```java
private String normalizarCep(String cep) { return cep.replaceAll("\\\\D",""); }
```

- [ ] Step 2: Implementar create/update/patch/list/get/delete

Create:
- validar
- checar email único
- `enderecoRepository.findById(cep)` senão `viaCepService.consultarCep(cep)`
- se `erro==true` → lançar `RecursoNaoEncontradoException`
- salvar endereço
- aplicar Strategy (`factory.get(tipoCliente)`)
- salvar cliente
- mapear para `ClienteResponse`

- [ ] Step 3: `PATCH` aplica apenas campos presentes; se `tipoCliente` mudar reaplica strategy.

---

### Task 6: Controller + validações

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/controller/ClienteController.java`

- [ ] Step 1: Endpoints REST chamando `ClienteService` (sem lógica pesada)
- [ ] Step 2: `@Valid` no POST/PUT; no PATCH validações de formato (ex.: `@Email`) com campos opcionais

---

### Task 7: Exceptions + handler global

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/exception/*.java`

- [ ] Step 1: `RecursoNaoEncontradoException` (404) e `RegraNegocioException` (400)
- [ ] Step 2: `GlobalExceptionHandler` com `@RestControllerAdvice` para:
  - `MethodArgumentNotValidException` (400)
  - `DataIntegrityViolationException` (409 ou 400; escolher 409 p/ email único)
  - `RecursoNaoEncontradoException` (404)

---

### Task 8: Boot + Singleton demo

**Files:**
- Create: `src/main/java/com/bruno/labpadroesprojeto/LabPadroesProjetoApplication.java`
- (Opcional) Create: `src/main/java/com/bruno/labpadroesprojeto/service/impl/SingletonDemoLogger.java`

- [ ] Step 1: Habilitar `@EnableFeignClients`
- [ ] Step 2: Demonstrar singleton de beans (ex.: log do hashcode no startup) + explicar no README

---

### Task 9: README + runbook

**Files:**
- Create: `README.md`

- [ ] Step 1: Documentar objetivo, tech stack, padrões, pacotes
- [ ] Step 2: Instruções `mvn clean test` e `mvn spring-boot:run`
- [ ] Step 3: H2 console (URL / credenciais)
- [ ] Step 4: Exemplos de request/response + endpoints + comandos Git

---

### Task 10: Verificação final

- [ ] Step 1: Rodar `mvn clean test`
- [ ] Step 2: Subir app e sanity (manual): `POST /clientes` com CEP válido

