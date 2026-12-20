# Generated code catalogue

This catalogue is the standard: it is normative and self-contained. Examples use the base package `com.example.app`. `<b>` = base package, `<m>` = module.

## `hexforge init` (once per project)

| File | Content |
|---|---|
| `<b>/common/UseCase.java` | `interface UseCase<I, O> { O execute(I input); }` |
| `<b>/common/EntityPort.java`, `DeletePort.java`, `PaginatedPort.java`, `SlicedPort.java` | generic output ports |
| `<b>/common/Pageable.java`, `PagedResponse.java`, `SliceResponse.java` | validated records |
| `<b>/common/security/ModuleAccessRules.java` | interface each module implements to register its route rules (see ADR-0006) |
| `<b>/security/**` | minimal security kernel: `AuthenticatedUser(id, roles)`, `Role`, `SecurityFilterChain` applying every `ModuleAccessRules` (ADR-0011) |
| `src/test/.../HexagonalArchitectureTest.java` | layered + framework-free domain + adapter rules |
| `src/test/.../JMoleculesArchitectureTest.java` | `JMoleculesArchitectureRules.ensureHexagonal()`, `JMoleculesDddRules.all()` |
| `src/test/.../ArchitectureTest.java` | `ApplicationModules.verify()` + Modulith documentation |
| `src/main/resources/db/changelog/db.changelog-master.yaml` | `includeAll: db/changelog/modules/` |
| `.hexforge/project.yaml` | base package, Java version, security principal type, `lombok` |
| `pom.xml`, `Application.java`, `application.yaml`, `compose.yaml` | only in an empty directory: runnable Spring Boot project with PostgreSQL (ADR-0011) |
| pom fragment (printed, not written) | in an existing project: jMolecules BOM, Modulith BOM, ArchUnit, Liquibase, Testcontainers |

## `hexforge generate <m>.hexforge.yaml`

Every generated file starts with the package, imports sorted by google-java-format (AOSP) and no unused import. A type of another module (`ext:`) whose simple name clashes with a type of the file is written fully qualified. Primitive elements of collections are boxed.

### Common rules for records and classes

These apply to value objects, domain events, commands, queries, aggregates and entities.

- **Null checks**: every non-nullable field of a reference type gets `Objects.requireNonNull(x, "x should not be null")`. Nullable fields (`?`) are not checked; their constraints apply only when the value is not null.
- **Constraint checks**, after the null checks, in field order, throwing `IllegalArgumentException`:

  | Constraint | Check | Message |
  |---|---|---|
  | `notBlank` | `x.isBlank()` | `x should not be blank` |
  | `min` / `max` on `int`, `long` | `x < min` / `x > max` | `x should be at least <min>` / `at most <max>` |
  | `min` / `max` on `BigDecimal` | `x.compareTo(BigDecimal.valueOf(min)) < 0` | same |
  | `size` | `x.length()` (String) or `x.size()` (collections) out of bounds | `x size should be between <min> and <max>` (or `at least` / `at most`) |
  | `pattern` | `!X_PATTERN.matcher(x).matches()` with a `private static final Pattern X_PATTERN` | `x should match <pattern>` |

- **Collections** are copied defensively: records store `List.copyOf(x)` / `Set.copyOf(x)`; classes keep a private mutable copy (`new ArrayList<>(x)` / `new LinkedHashSet<>(x)`) and getters return `List.copyOf` / `Set.copyOf`.
- **Sensitive fields** (`sensitive: true`): records override `toString()` and print `x=****` (or `x=null`). Classes have no `toString()`.

### Domain (`<b>/<m>/domain`)

| From | File | Content |
|---|---|---|
| module | `<b>/<m>/package-info.java` | `@ApplicationModule(displayName = "...")` (Spring Modulith) |
| `valueObject` record | `X.java` | `@ValueObject public record X(...)` with the common checks in the compact constructor |
| `valueObject` enum | `X.java` | `@ValueObject public enum X { A, B }` |
| `aggregateRoot X` | `X.java` | see "Aggregates and entities" |
| `entity Y` | `Y.java` | same as an aggregate, with `@Entity` and without version |
| `domainEvent E` | `event/E.java` | `@DomainEvent public record E(...)` with the common checks; `@NamedInterface("events")` on the type when `exposed` |
| `service S` | `S.java` | `@Service` (jMolecules) class; methods throw `UnsupportedOperationException("hexforge: implement with TDD")`; a private constructor when every method is static |
| `throws: [N]` | `NException.java` | `public class NException extends RuntimeException` with `@Serial serialVersionUID = 1L` and a `(String message)` constructor |
| `crud` read/update/delete | `XNotFoundException.java` | `extends RuntimeException`, constructor `(<IdentityType> id)`, message `X <id> not found` |

#### Aggregates and entities

```java
@AggregateRoot                       // @Entity for entities
public class Order {                 // with lombok: true, also @Getter

    @Identity private final UUID id;
    private final Long version;      // only with version: true; null until first saved
    private String reference;        // fields in declaration order, not final
    private final List<OrderLine> lines;

    private Order(UUID id, Long version, String reference, List<OrderLine> lines) {
        // common checks on the identity and every field
        ...
    }

    /** Creates a new Order. */
    public static Order create(String reference, List<OrderLine> lines) {
        return new Order(UUID.randomUUID(), null, reference, lines);
    }

    /** Rebuilds an Order from storage. */
    public static Order reconstitute(UUID id, Long version, String reference, List<OrderLine> lines) {
        return new Order(id, version, reference, lines);
    }

    // getters (explicit unless lombok: true; collection getters are always explicit copies)

    public void cancel(String reason) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
```

- Checks live in the private constructor, so `create` and `reconstitute` can never build an invalid object.
- A `UUID` identity is generated in `create` (`UUID.randomUUID()`); any other identity type is the first parameter of `create`.
- `crud: update` adds `public void update(<fields of the command except the identity>)`, which runs the common checks and assigns them. It is structural, not a behaviour; anything more (rules, events) is TDD work in the service or a behaviour.

### Application (`<b>/<m>/application`)

| From | File | Content |
|---|---|---|
| always | `port/in/package-info.java`, `port/out/package-info.java`, `service/package-info.java` | `@PrimaryPort`, `@SecondaryPort`, `@Application` (jMolecules hexagonal) |
| `command C` | `port/in/command/CCommand.java` | `@Command public record CCommand(...)` with the common checks |
| `queryModel Q` | `port/in/query/QQuery.java` | `@QueryModel public record QQuery(...)` with the common checks |
| `command C` / `queryModel Q` | `port/in/CUseCase.java` | `public interface CUseCase extends UseCase<CCommand, R> {}`; `R` is `returns` or `Void`; Javadoc lists the exceptions (`{@link}`) |
| `command C` / `queryModel Q` | `service/CService.java` | Spring `@Service` implementing the use case; constructor injection of the port when the body uses it (`@RequiredArgsConstructor` with `lombok: true`); `@CommandHandler` on `execute` for commands; body from the table below |
| `secondaryPort P` | `port/out/P.java` | `@SecondaryPort public interface P extends EntityPort<X, K>` plus `DeletePort<K>` (crud delete), `PaginatedPort<X>` (list), `SlicedPort<X>` (slice), plus finders: `Optional<X> findByA(A a)`, `List<X> findAllByA(A a)`, `boolean existsByA(A a)` |

The `common` types the code relies on (written by `init`, M5):

```java
public interface UseCase<I, O> { O execute(I input); }
public interface EntityPort<T, K> { void save(T aggregate); Optional<T> findById(K id); }
public interface DeletePort<K> { void delete(K id); }
public interface PaginatedPort<T> { PagedResponse<T> findAll(Pageable pageable); }
public interface SlicedPort<T> { SliceResponse<T> findSlice(Pageable pageable); }
```

Service bodies by `crud` (what each needs is checked by `crud-shape`, DSL.md):

| crud | Body |
|---|---|
| `create` | `X x = X.create(input.a(), ...); port.save(x); return x.getId();` (`return null;` when the command returns `Void`) |
| `read` | `X x = port.findById(input.id()).orElseThrow(() -> new XNotFoundException(input.id()));` then `return x;` when `returns` is the aggregate, or `return new R(x.getA(), ...);` when `R` is a record value object whose fields all exist in the aggregate with the same name and type; otherwise the TDD body plus a `// hexforge: map manually` marker listed in the report |
| `update` | load as in `read`, `x.update(input.a(), ...); port.save(x); return null;` |
| `delete` | load as in `read` (so a missing aggregate is a not-found), `port.delete(input.id()); return null;` |
| `list` / `slice` | `return port.findAll(input.pageable());` / `return port.findSlice(input.pageable());` |
| absent | `throw new UnsupportedOperationException("hexforge: implement with TDD");` and no injected dependencies: they are added with the logic |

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
| `adapter/out/persistence/sql/XJPARepository.java` | `@SecondaryAdapter @Repository`, implements the port, optimistic locking: the aggregate carries its version, saving an existing one forces an increment (`LockModeType.OPTIMISTIC_FORCE_INCREMENT`), a stale version fails with `OptimisticLockingFailureException`, which the exception handler maps to `409 Conflict` |
| `resources/db/changelog/modules/<m>/001-create-<table>.yaml` | Liquibase changeset |

Mapping limits: scalars, enums, single-field value objects, records of scalars (`@Embeddable`) and `List/Set` of module entities are generated. Anything else gets a `// hexforge: map manually` marker and is listed in the generation report.

### Tests (mirror packages under `src/test`)

See TESTING.md, "Tests hexforge generates".

## Deliberate choices

- Schema changes go through Liquibase changesets, never `ddl-auto=create/update` (ADR-0007).
- CRUD service tests use in-memory fake ports instead of Mockito (ADR-0005).
- Route rules are contributed per module (`ModuleAccessRules`), never edited into a shared security class (ADR-0006).
