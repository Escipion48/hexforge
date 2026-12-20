# Adapter kits

A kit builds the infrastructure for one adapter technology. The core generates domain and application; kits generate the edges. A kit is a Java class implementing `AdapterKit` plus its templates, discovered through `ServiceLoader`, so a new kit is a new jar, not a fork.

## SPI (`hexforge-engine`, package `io.github.escipion48.hexforge.engine.kit`)

```java
public interface AdapterKit {
    String id();                                   // "rest", "jpa", ...
    Direction direction();                         // IN (primaryAdapter) or OUT (secondaryPort)
    List<Diagnostic> validate(KitInput input);     // kit rules, with source positions
    void generate(KitContext context);             // writes files through the context
}
```

- `KitInput` gives the resolved module, the project settings and the adapter (`PrimaryAdapterModel` or `SecondaryPortModel`), each with its source position.
- `KitContext` adds what generation needs: packages, imports, template rendering, formatting, `write(...)`, `resource(...)` for non-Java files and `marker(...)` for the report. Kits render their own precompiled JTE templates through it.
- Kits are found with `ServiceLoader<AdapterKit>`. An adapter whose `kit` has no implementation is a diagnostic (`unknown-kit`). `hexforge validate` runs the kit rules too.
- Tests a kit generates arrive with M4 (`generateTests`).

## Kit rules

- A kit writes only under `infrastructure/adapter/<in|out>/<kit-package>` of the module, plus the `resources/` paths it declares.
- A kit never changes domain or application code. If it needs something from them (e.g. a finder), it declares it in `validate` and the core adds it to the port.
- Every kit ships golden tests, and its golden output compiles against the real libraries in `verify` (`CompileGoldenTest`).
- Keys a kit understands are part of the JSON Schema, documented here, and checked by the kit's `validate`.

## `rest` (in, package `infrastructure/adapter/in/web`)

### Keys on `primaryAdapter`

| Key | Meaning |
|---|---|
| `path` | base path of the controller |
| `endpoints` | `{ method, path, handles, status, access }` (DSL.md) |
| `errors` | `ExceptionName: status` for every exception the handled operations throw (`throws`), e.g. `{ UsernameAlreadyTaken: 409, UserAccessDenied: 403 }`. Without it, a thrown exception is an error (`unmapped-exception`): hexforge never guesses a status. |
| `requests` | optional custom request bodies: `CreateUserRequest: { for: CreateUser, fields: [username, password] }`. `fields` are body fields of the operation (not `requester`, path variables or `Pageable`); a body field left out is passed to the command as `null`, so it must be nullable (`request-field-required`). Without it, every operation with a body gets a mirror request. |
| `responses` | optional custom responses: `UserResponse: { from: UserDetails, fields: [username, roles] }` shows only some fields of a returned type, and is used by every endpoint returning that type. Without it, every returned type gets a mirror response. |

```yaml
primaryAdapter:
  UserController:
    kit: rest
    path: /api/v2/users
    errors: { UserAccessDenied: 403 }
    requests:
      UpdateUserRequest: { for: UpdateUser, fields: [password] }   # username not editable here
    responses:
      UserResponse: { from: UserDetails, fields: [username, roles] }   # hides alertSubscriptions
    endpoints: [ ... ]
```

Custom names must not collide with generated ones (`name-collision`), and `fields` must exist in the source (`unknown-field`).

Automatic statuses: `<Aggregate>NotFoundException` → 404, `OptimisticLockingFailureException` → 409, Bean Validation errors → 400.

### Generated files

| File | Content |
|---|---|
| `XController.java` | `@PrimaryAdapter @RestController @RequestMapping(path)`, one method per endpoint calling the use case; `@ResponseStatus` when `status` is not 200; `@AuthenticationPrincipal <principal> requester` when the command/query has `requester`; path variables with `@PathVariable`; `Pageable` fields as `page` and `size` request parameters |
| `request/<Operation>Request.java` | for operations with a body (POST, PUT, PATCH): the command fields except `requester`, path variables and `Pageable`; Bean Validation from the constraints (`@NotNull`, `@NotBlank`, `@Size`, `@Min`, `@Max`, `@Pattern`); `toCommand(<requester and path variables>)`; masked `toString()` for sensitive fields; nested value objects as nested `XRequest` records with `toDomain()` |
| `response/XResponse.java` | mirror of a returned type (aggregate without its version, record value object) with `static XResponse from(X)`; nested value objects get their own response; enums and scalars as they are. A scalar return is wrapped: `CreateUserResponse(UUID id)` |
| `<Module>ExceptionHandler.java` | `@RestControllerAdvice(assignableTypes = {controllers})`, one `ProblemDetail` method per exception and status |
| `<Module>AccessRules.java` | implements `common.security.ModuleAccessRules` (ADR-0006): `public` → `permitAll()`, `authenticated` and `owner-or-admin` → `authenticated()`, `admin` → `hasRole("ADMIN")`; specific paths before generic ones |

`owner-or-admin` is `authenticated()` at route level; the ownership rule itself lives in the domain policy `<Aggregate>AccessPolicy.assertCanManage(requester, id)`, which the core generates (TDD body) when a module has such endpoints and does not declare the policy, and which the TDD service body calls first.

Planned option (issue in M3): path variables bound from the principal (`/me` routes).

## `jpa` (out, package `infrastructure/adapter/out/persistence/sql`)

Targets PostgreSQL. Column types and changesets go through a `SqlDialect` inside the kit, so other databases are a new dialect plus a kit option later, not a rewrite.

### Keys on `secondaryPort.persistence`

| Key | Meaning |
|---|---|
| `table` | table of the aggregate (required by this kit) |
| `versionColumn` | default `version` |
| `finders` | DSL.md; become Spring Data derived queries |

### Mapping

| Domain type | JPA | PostgreSQL |
|---|---|---|
| `String` | column, `length` from `size.max` | `varchar(n)` (`text` without `size.max`) |
| `UUID`, `int`, `long`, `boolean`, `BigDecimal` | column | `uuid`, `integer`, `bigint`, `boolean`, `numeric(19, 4)` |
| `Instant`, `ZonedDateTime`, `LocalDate` | column | `timestamptz`, `timestamptz`, `date` |
| enum value object | `@Enumerated(STRING)` | `varchar(64)` |
| record value object of scalars | `@Embedded` + `XEmbeddable` (`@AttributeOverride` prefixes) | columns `<field>_<component>` |
| `List`/`Set` of scalars or enums | `@ElementCollection` + `@CollectionTable(<table>_<field>)` | child table |
| `List`/`Set` of record value objects of scalars | `@ElementCollection` of `XEmbeddable` | child table |
| `List`/`Set` of module entities | `@OneToMany(mappedBy, cascade = ALL, orphanRemoval = true)` + `YEntity` | child table with foreign key |
| anything else (`ext:` types, nested collections, deeper nesting) | `// hexforge: map manually` marker, listed in the report | none |

### Generated files

| File | Content |
|---|---|
| `XEntity.java` (+ child entities, embeddables) | `@Entity @Table`, protected no-arg constructor, `XEntity(X)` and `X toDomain()` (through `X.reconstitute`) |
| `SpringDataXRepository.java` | `JpaRepository<XEntity, K>` with the finders |
| `XJPARepository.java` | `@SecondaryAdapter @Repository`, implements the port; `save` forces a version increment on existing aggregates (`LockModeType.OPTIMISTIC_FORCE_INCREMENT`); `findById` returns `Optional`; `findAll`/`findSlice` map Spring pages to `PagedResponse`/`SliceResponse` |
| `resources/db/changelog/modules/<m>/001-create-<table>.yaml` | Liquibase changeset: table, child tables, primary and foreign keys, version column |

## Kit diagnostics

Reported by `hexforge validate` and `generate` after the language rules (DSL.md), with the same format. One test per rule (`KitRulesTest`), and the test checks this table.

| Code | Rule |
|---|---|
| `unknown-kit` | the `kit` of an adapter is installed and builds that side of the hexagon (`rest` is in, `jpa` is out) |
| `missing-endpoints` | a `rest` adapter has at least one endpoint |
| `unmapped-exception` | every exception thrown by an operation a `rest` adapter handles has a status in `errors` (not-found is automatic) |
| `request-field-required` | a custom request leaves out only nullable body fields |
| `missing-table` | a `jpa` port declares `persistence.table` |

## Planned kits

| Kit | Direction | Generates | Milestone |
|---|---|---|---|
| `rest` | in | controller, requests, responses, exception handler, access rules, controller tests | M3 (MVP) |
| `jpa` | out | JPA entities, Spring Data repo, port adapter, Liquibase changeset, Testcontainers PostgreSQL test | M3 (MVP) |
| `event-listener` | in | `@ApplicationModuleListener` handler of another module's event, calling a use case | M7 |
| `event-publisher` | out | port + adapter publishing domain events via `ApplicationEventPublisher` | M7 |
| `s3` | out | object storage port adapter (AWS SDK v2), Testcontainers test | M8 |
| `mongo` | out | document mapping + Spring Data Mongo adapter | M8 |
| `scheduled` | in | `@Scheduled` trigger calling a use case | M8 |
