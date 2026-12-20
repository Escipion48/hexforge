# Generated code catalogue

Reference layout: TrainFyre (`es.codeurjc.students.trainfyre`). `<b>` = base package, `<m>` = module.

## `hexforge init` (once per project)

| File | Content |
|---|---|
| `<b>/common/UseCase.java` | `interface UseCase<I, O> { O execute(I input); }` |
| `<b>/common/EntityPort.java`, `DeletePort.java`, `PaginatedPort.java`, `SlicedPort.java` | generic output ports |
| `<b>/common/Pageable.java`, `PagedResponse.java`, `SliceResponse.java` | validated records |
| `<b>/common/security/ModuleAccessRules.java` | interface each module implements to register its route rules (see ADR-0006) |
| `src/test/.../HexagonalArchitectureTest.java` | layered + framework-free domain + adapter rules |
| `src/test/.../JMoleculesArchitectureTest.java` | `JMoleculesArchitectureRules.ensureHexagonal()`, `JMoleculesDddRules.all()` |
| `src/test/.../ArchitectureTest.java` | `ApplicationModules.verify()` + Modulith documentation |
| `src/main/resources/db/changelog/db.changelog-master.yaml` | `includeAll: db/changelog/modules/` |
| `.hexforge/project.yaml` | base package, Java version, security principal type, default kits |
| pom fragment (printed, not written) | jMolecules BOM, Modulith BOM, ArchUnit, Liquibase, Testcontainers |

## `hexforge generate <m>.hexforge.yaml`

### Domain (`<b>/<m>/domain`)

| From | Files |
|---|---|
| `aggregateRoot X` | `X.java`: `@AggregateRoot`, `@Getter`, `@Identity` field, optional `version`, constructor for reconstitution, static `create(...)` with null/constraint checks, `behaviors` with `UnsupportedOperationException("hexforge: implement with TDD")` |
| `entity Y` | `Y.java` likewise with `@Entity` |
| `valueObject` | record with compact constructor checks, or enum |
| `domainEvent` | `event/E.java` record + `event/package-info.java` (`@NamedInterface` if exposed) |
| `service` | class with `@Service` (jMolecules) and empty static/instance methods |
| `throws` | `XNotFoundException`, `<Name>Exception` extending `RuntimeException` |

### Application

| From | Files |
|---|---|
| `command C` | `port/in/CUseCase.java` (extends `UseCase<CCommand, R>`, Javadoc with `@throws`), `port/in/command/CCommand.java` (`@Command` record with checks), `service/CService.java` (`@Service`, `@AllArgsConstructor`, `@CommandHandler`) |
| `queryModel Q` | `port/in/QUseCase.java`, `port/in/query/QQuery.java` (`@QueryModel`), `service/QService.java` |
| `secondaryPort P` | `port/out/P.java` (`@SecondaryPort`, extends `EntityPort`/`DeletePort` according to the CRUD operations used, plus finders) |
| always | `port/in/package-info.java` (`@PrimaryPort`), `port/out/package-info.java` (`@SecondaryPort`), `service/package-info.java` (`@Application`) |

Service bodies by `crud`:

| crud | Body |
|---|---|
| `create` | build aggregate with `X.create(...)`, `port.save(x)`, return id |
| `read` | `port.findById(id)` mapped to `returns` |
| `update` | load, apply fields through setters-free `X.update(...)` (generated as behaviour with TDD body unless all fields are plain), save |
| `delete` | `port.delete(id)` |
| `list` / `slice` | `port.findAll(pageable)` / `port.findSlice(pageable)` |
| absent | `throw new UnsupportedOperationException("hexforge: implement with TDD")` |

### Infrastructure

Built by kits (KITS.md). For `rest` + `jpa`:

| File | Content |
|---|---|
| `adapter/in/web/XController.java` | `@PrimaryAdapter @RestController`, one method per endpoint, `request.toCommand(...)`, `@AuthenticationPrincipal` when the command/query has `requester` |
| `adapter/in/web/request/*Request.java` | records with Bean Validation and `toCommand(...)` |
| `adapter/in/web/response/*Response.java` | records with `static from(...)` |
| `adapter/in/web/<M>ExceptionHandler.java` | `@RestControllerAdvice(assignableTypes=...)`, `ProblemDetail` per exception |
| `adapter/in/web/<M>AccessRules.java` | implements `ModuleAccessRules` from the `access` values |
| `adapter/out/persistence/sql/XEntity.java` (+ child entities, embeddables) | JPA mapping, `XEntity(X)` and `toDomain()` |
| `adapter/out/persistence/sql/SpringDataXRepository.java` | Spring Data interface with finders |
| `adapter/out/persistence/sql/XJPARepository.java` | `@SecondaryAdapter @Repository`, implements the port, optimistic locking as in TrainFyre |
| `resources/db/changelog/modules/<m>/001-create-<table>.yaml` | Liquibase changeset |

Mapping limits: scalars, enums, single-field value objects, records of scalars (`@Embeddable`) and `List/Set` of module entities are generated. Anything else gets a `// hexforge: map manually` marker and is listed in the generation report.

### Tests (mirror packages under `src/test`)

See TESTING.md, "Tests hexforge generates".

## Differences from TrainFyre (deliberate)

- `persistence` instead of TrainFyre's `persistance` package name.
- Liquibase instead of `ddl-auto=create-drop`.
- CRUD service tests use in-memory fake ports instead of Mockito (ADR-0005).
