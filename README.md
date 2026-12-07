# CRUD App

An Angular 20 front end and a Java 17 / Spring Boot 4.1 API that run separately. Angular renders the screens and sends JSON requests. The API validates the data and stores users in H2 through Spring Data JPA. Passwords are stored as PBKDF2 hashes.

The backend is split into a small reusable framework layer (`arquitetura`) and a business layer (`api`), with domain names in Portuguese. See [Architecture decisions](#architecture-decisions) for the reasoning.

## Running locally

Backend terminal, from the repository root:

```powershell
cd backend
mvn spring-boot:run
```

Frontend terminal, from the repository root (Node.js 20.19+ or 22.12+):

```powershell
npm ci
npm start
```

Open [http://localhost:4200/users](http://localhost:4200/users). The dev proxy forwards `/v1/**` to `127.0.0.1:8989`. H2 runs in SQL Server compatibility mode and writes to `backend/data/` when started from that folder. Hibernate creates and updates the tables from the entities (`ddl-auto: update`), so there is no database to set up. This is a local study project and has no authentication.

## Tests

```powershell
cd backend
mvn test
```

```powershell
npm test
```

The backend has repository tests (H2), service tests (Mockito) and controller tests (`@WebMvcTest` with MockMvc).

## Backend structure

Everything lives under `com.alexispincowscy.crud`.

### `arquitetura` (reusable framework layer)

| Package | Responsibility |
| --- | --- |
| `model` | `BaseModel`, the base class every entity extends |
| `service` / `service.impl` | `BaseService` and `BaseServiceImpl`: generic create, read, update, delete and list, with `onBeforeUpdate` and `onBeforeDelete` hooks |
| `controller` | `BaseController` and `CrudController`: response envelope and list/page helpers |
| `converter` | `DTOConverter`, the entity to TO contract |
| `message` | `Message` and `MessageFactory`, which resolve codes from `messages.properties` |
| `pagination` | `PageableFactory` (1-based pages) and `PageObject` |
| `exception` | `BusinessException` (business rule) and `RecordNotFoundException` |
| `security` | `PasswordEncoder` bean (PBKDF2) |

### `api` (business layer)

A full CRUD is these 9 files, here for `Usuario`:

| File | Responsibility |
| --- | --- |
| `model/Usuario` | JPA entity, table `dbo.USUARIO`, with Bean Validation rules |
| `to/UsuarioTO` | Response DTO (never exposes the password) |
| `to/filtro/FiltroUsuarioTO` | Search filter fields |
| `repository/UsuarioRepository` | `CrudRepository` + `JpaSpecificationExecutor` |
| `converter/UsuarioConverter` | Entity to TO mapping |
| `specification/UsuarioSpec` | Dynamic filter, accent- and case-insensitive name search |
| `service/UsuarioService` | Service interface |
| `service/usuario/UsuarioServiceImpl` | Password rules and hashing, paged search |
| `controller/UsuarioController` | REST endpoints |

`util/RestResponseEntityExceptionHandler` turns exceptions into `Message` responses with the right HTTP status.

## HTTP contract

| Method | Path | Success |
| --- | --- | --- |
| GET | `/v1/usuario` | 200 with `data` (list), `total` and `message` |
| GET | `/v1/usuario/{id}` | 200 with `data` (user) and `message` |
| POST | `/v1/usuario` | 200 with the created user |
| PUT | `/v1/usuario` | 200 with the updated user (`id` goes in the body) |
| DELETE | `/v1/usuario/{id}` | 200 with `message` |
| POST | `/v1/usuario/paged/filtro` | 200 with `data`, `page` and `message`; headers `page` (starts at 1) and `pageSize`; body `{ "nome": "...", "email": "..." }` |

Successful responses look like:

```json
{
  "data": { "id": 1, "nome": "Maria Silva", "...": "..." },
  "message": { "category": "INFO", "code": "INF_001", "text": "Registro incluído com sucesso" }
}
```

Errors return a `Message` (`category`, `code`, `text`): 400 for invalid input or a broken business rule, 404 when the id does not exist, 500 for unexpected errors. User-facing texts are in Brazilian Portuguese.

POST and PUT use `nome`, `dataNascimento` (YYYY-MM-DD), `email`, `senha`, `uf`, `logradouro` and `numero` (digits, as a string). The password is required on POST and may be omitted on PUT to keep the current one. It must have 8 to 128 characters, with letters, numbers and a special character.

## Architecture decisions

**A framework layer separated from the business layer.** `arquitetura` holds generic code that knows nothing about users: base entity, base service, base controller, response envelope, pagination and exceptions. `api` holds the domain. Adding a new entity means writing the domain-specific files and extending the base classes, instead of copying CRUD logic.

**A fixed shape for every CRUD.** Each entity is the same 9 files (entity, TO, filter TO, repository, converter, specification, service interface, service implementation, controller). The predictable layout makes the code easy to navigate and review, and keeps every feature consistent.

**Hooks instead of overriding whole operations (Template Method).** `BaseServiceImpl.update` and `delete` check that the record exists and then call `onBeforeUpdate` / `onBeforeDelete`. `UsuarioServiceImpl` only overrides the hook to deal with the password, so the generic flow stays in one place.

**The entity is the request body, a TO is the response.** Bean Validation rules live on the entity, so the API validates exactly what it stores. Responses always go through `UsuarioConverter`, and the password is write-only in JSON, so the hash never leaves the server.

**Business rules raise `BusinessException`.** Rules that Bean Validation cannot express, such as "password is required on create but optional on update", live in the service and throw a checked `BusinessException` with a user-facing message. A single `@RestControllerAdvice` maps exceptions to HTTP statuses (400, 404, 500), so controllers have no error handling.

**A uniform response envelope.** Every success returns `data` plus a `message` with a category, a code and a text resolved from `messages.properties`. Lists add `total`, paged results add `page`. The front end always reads the same shape.

**Dynamic filters with JPA Specifications.** `UsuarioSpec` builds predicates only for the filter fields that were sent. The name search uppercases and strips accents on both sides, so `jose` matches `José`.

**Explicit, conventional database names.** Tables and columns use upper snake case with type prefixes (`ID_`, `NM_`, `DT_`, `DS_`, `SG_`) inside the `dbo` schema, and H2 runs in SQL Server mode. Moving to SQL Server later only changes the connection settings.

**Hibernate manages the schema for now.** While the model is still changing, `ddl-auto: update` creates and updates the tables from the entities. A real environment would switch to versioned DDL scripts and `ddl-auto: none`.

**Field injection and Lombok.** Services and controllers use `@Autowired` fields and entities/TOs use Lombok `@Getter`/`@Setter`, which keeps the many small classes of this layout short.

## Studying GoF patterns in the registration flow

Set breakpoints in `UsuarioController.create` and `UsuarioServiceImpl.create`. Register a user in Angular and follow the HTTP call down to H2.

| Pattern | Where to look |
| --- | --- |
| Template Method | `BaseServiceImpl.update` defines the steps and calls the `onBeforeUpdate` hook, which `UsuarioServiceImpl` overrides. |
| Strategy | The service depends on the `PasswordEncoder` interface. The configuration injects the PBKDF2 encoder. |
| Proxy | Spring applies `@Transactional` to calls on the service bean. Try throwing a runtime exception after changing the entity in a PUT and confirm the rollback with a GET. |
| Adapter | The `DispatcherServlet` uses a `HandlerAdapter` to invoke the annotated controller method. |
