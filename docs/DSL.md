# The module language (`*.hexforge.yaml`)

One file describes one module. It is YAML validated by a JSON Schema shipped with hexforge (`hexforge-dsl/src/main/resources/schema/hexforge-module.schema.json`), so IntelliJ and VS Code give completion and errors while typing. Add this first line to get it:

```yaml
# yaml-language-server: $schema=<path or URL>/hexforge-module.schema.json
```

Two kinds of keys:

- **jMolecules keys**: named exactly after the jMolecules annotation they produce (`aggregateRoot`, `valueObject`, `command`, `secondaryPort`...).
- **Extension keys**: concepts jMolecules has no annotation for (`endpoints`, `access`, `persistence`, `crud`, `kit`). They never produce a jMolecules annotation.

Reference modules: [`examples/`](../examples) (`users` has ownership rules and sensitive fields, `catalog` is pure CRUD, `notes` has no CRUD and has events).

## jMolecules mapping

| Key | Annotation produced | Package | Notes |
|---|---|---|---|
| `module` | `@ApplicationModule` (Spring Modulith) on the module `package-info` | `<base>.<module>` | the slice |
| `aggregateRoot` | `@AggregateRoot` (`org.jmolecules.ddd.annotation`) | `domain` | one per module in the MVP |
| `identity` | `@Identity` | `domain` | field of an aggregate or entity; required on both |
| `entity` | `@Entity` | `domain` | lives inside the aggregate; must have an `identity` |
| `valueObject` | `@ValueObject` | `domain` | record (`fields`) or enum (`values`); never has an identity |
| `domainEvent` | `@DomainEvent` (`org.jmolecules.event.annotation`) | `domain/event` | record |
| `service` | `@Service` (jMolecules DDD) | `domain` | domain service / policy, empty methods |
| `command` | `@Command` (`org.jmolecules.architecture.cqrs`) | `application/port/in/command` | + `UseCase` + service with `@CommandHandler` |
| `queryModel` | `@QueryModel` | `application/port/in/query` | + `UseCase` + service |
| (implicit) | `@PrimaryPort` on `port/in/package-info` | `application/port/in` | |
| `secondaryPort` | `@SecondaryPort` | `application/port/out` | |
| (implicit) | `@Application` on `service/package-info` | `application/service` | |
| `primaryAdapter` | `@PrimaryAdapter` | `infrastructure/adapter/in/<kit>` | built by a kit |
| (implicit) | `@SecondaryAdapter` | `infrastructure/adapter/out/<kit>` | built by the kit of a `secondaryPort` |

Planned, not part of the language yet (unknown keys are errors): `factory` (`@Factory`), `domainEventHandler` (`@DomainEventHandler`, with the `event-listener` kit in M7) and `exposed` on value objects. Each is added with the milestone that generates it.

## Top-level keys

| Key | Required | Meaning |
|---|---|---|
| `hexforge` | yes | language version, always `1` |
| `module` | yes | lower-case package segment (`^[a-z][a-z0-9]*$`) |
| `displayName` | no | `@ApplicationModule(displayName)`; default: `module` capitalized |
| `valueObject`, `aggregateRoot`, `entity`, `service`, `domainEvent`, `command`, `queryModel`, `secondaryPort`, `primaryAdapter` | no | maps from a PascalCase name to the element |

## Types

Type expressions, used in fields, `identity`, `returns` and signatures:

- Scalars: `String`, `UUID`, `int`, `long`, `boolean`, `Instant`, `LocalDate`, `ZonedDateTime`, `BigDecimal`.
- Declared types: any `valueObject`, `entity` or `domainEvent` of this module. The `aggregateRoot` is a type too, but only in `returns` and signatures: fields reference it by its identity.
- Collections: `List<T>`, `Set<T>`, nestable. Primitive elements are boxed (`Set<long>` is `Set<Long>`).
- Paging (the project's `common` types created by `hexforge init`): `Pageable` only as a `queryModel` field; `PagedResponse<T>` and `SliceResponse<T>` only as a `queryModel`'s `returns`.
- External: `ext:<fully.qualified.Type>` for types of other modules or libraries (e.g. `ext:java.time.DayOfWeek`, `ext:com.example.app.security.domain.AuthenticatedUser`). Package in lower case, class in PascalCase.
- Nullable: suffix `?` on the whole type (`String?`, `List<Comment>?`), never inside a type argument; everything else gets `Objects.requireNonNull`. In YAML flow style (`{ ... }`) quote it, because `? ` is YAML syntax there: `{ id: "UUID?" }`. Block style needs no quotes: `password: String?`.

## Fields

A field is `name: Type`, or an object when it has constraints:

```yaml
fields:
  body: String
  title: { type: String, notBlank: true, size: { max: 200 } }
  stock: { type: int, min: 0 }
  currency: { type: String, pattern: "^[A-Z]{3}$" }
```

Constraints are structural only, no business rules. They become checks in compact constructors, Bean Validation on requests and their parameterized tests.

| Constraint | Applies to | Meaning |
|---|---|---|
| `notBlank: true` | `String` | contains a non-whitespace character |
| `min`, `max` (integers) | `int`, `long`, `BigDecimal` | inclusive bounds |
| `size: { min, max }` | `String`, `List`, `Set` | inclusive length / size bounds; either may be omitted |
| `pattern` | `String` | Java regular expression the value must match |

`sensitive: true` (any type) marks a value that generated code never prints: records mask it in `toString()` (`password=****`) and generated logs and error messages leave it out. Use it for passwords, tokens and secrets.

```yaml
password: { type: String, notBlank: true, sensitive: true }
```

Field names are camelCase (`^[a-z][A-Za-z0-9]*$`) and not Java keywords.

## Signatures

`behaviors` (aggregate, entity) and `methods` (service) are Java-like signature strings:

```
[static] [ReturnType] name(Type param, ...)
```

No return type, or `void`, means void. Return types cannot be nullable. Parameter types follow the type rules above and may be nullable (`String? reason`). `static` is only allowed in a `service`; behaviors are instance methods. Bodies are always left for TDD.

```yaml
behaviors:
  - changePassword(String encodedPassword)
  - boolean isOwnedBy(UUID userId)
  - Comment addComment(UUID authorId, String text)
methods:
  - static void assertCanManage(ext:com.example.security.AuthenticatedUser requester, UUID userId)
```

## Elements

| Element | Keys |
|---|---|
| `valueObject` | `fields` (record) **or** `values: [UPPER_CASE, ...]` (enum) |
| `aggregateRoot` | `identity: { name: Type }` (required), `version: true` (optimistic locking), `fields`, `behaviors` |
| `entity` | `identity` (required), `fields`, `behaviors` |
| `service` | `methods` (required) |
| `domainEvent` | `fields` (required), `exposed` |
| `command` | `fields`, `returns`, `crud`, `throws` |
| `queryModel` | `fields`, `returns` (required), `crud`, `throws` |
| `secondaryPort` | `aggregate` (required), `kit`, `persistence` |
| `primaryAdapter` | `kit` (required), `path`, `endpoints` |

The pure CRUD case is [`examples/catalog.hexforge.yaml`](../examples/catalog.hexforge.yaml).
Command and query names are given without suffix: `CreateUser` generates `CreateUserCommand`, `CreateUserUseCase` and `CreateUserService`; `GetUserById` generates `GetUserByIdQuery`, `GetUserByIdUseCase`, `GetUserByIdService`.

## Extension keys

| Key | Where | Meaning |
|---|---|---|
| `crud` | `command`: `create`, `update`, `delete`; `queryModel`: `read`, `list`, `slice` | generate the service body and its tests. Absent: empty body for TDD. |
| `returns` | `command`, `queryModel` | return type; default `Void` for commands, required for queries |
| `throws` | `command`, `queryModel` | domain exception names without the `Exception` suffix; created in `domain` and mapped in the exception handler |
| `kit` | `primaryAdapter`, `secondaryPort` | which adapter kit builds it (see KITS.md). A `secondaryPort` without `kit` generates only the port. |
| `path` | `primaryAdapter` | base path, e.g. `/api/v2/users` |
| `endpoints` | `primaryAdapter` | list of `{ method, path, handles, status, access }` |
| `method` | endpoint | `GET`, `POST`, `PUT`, `PATCH`, `DELETE` |
| `path` | endpoint | relative to the adapter path (`""` for the base path); `{name}` variables are fields of the handled command/query |
| `handles` | endpoint | name of a `command` or `queryModel` |
| `status` | endpoint | 2xx status on success; default `200` |
| `access` | endpoint (required) | `public`, `authenticated`, `admin`, `owner-or-admin` |
| `persistence` | `secondaryPort` | `table` (snake_case; the kit decides when absent), `versionColumn` (default `version`), `finders` |
| `finders` | `persistence` | `name: { by: [fields], returns: optional \| list \| exists }`; names start with `findBy`, `findAllBy` or `existsBy` |
| `exposed` | `domainEvent` | exposed through a Spring Modulith `@NamedInterface` |
| `errors`, `requests`, `responses` | `primaryAdapter` (rest kit) | HTTP status per thrown exception, custom request bodies and responses; see KITS.md |

A `crud` operation carries exactly what its generated body uses (rule `crud-shape`): the body never guesses a value and never ignores an input. Fields are matched by name, type and nullability. Anything else, e.g. a `requester` for an ownership check, means the operation is business logic: leave `crud` out and write it with TDD.

| crud | Fields | `returns` |
|---|---|---|
| `create` | every field of the aggregate (plus the identity when it is not a `UUID`, which is generated) | absent, or the identity type (the new id) |
| `read` | only the identity | anything; the aggregate or a record value object built from its fields is mapped, other types get a `// hexforge: map manually` marker |
| `update` | the identity plus fields of the aggregate to replace; needs `version: true` | absent |
| `delete` | only the identity | absent |
| `list` | only a `Pageable` | `PagedResponse<Aggregate>` |
| `slice` | only a `Pageable` | `SliceResponse<Aggregate>` |

Every `crud` needs an `aggregateRoot` and a `secondaryPort` storing it. `read`, `update` and `delete` add `<Aggregate>NotFoundException` to the module and to the use case's documented exceptions.

## Project settings (`.hexforge/project.yaml`)

`hexforge validate` and `generate` read the closest `.hexforge/project.yaml` above the module file (schema: `hexforge-project.schema.json`). `hexforge init` writes it (M5); until then it can be written by hand:

```yaml
basePackage: com.example.app      # required
java: 27                                         # default 27
securityPrincipal: com.example.app.security.domain.AuthenticatedUser
lombok: false                                    # default false (ADR-0010)
```

Without it, `validate` still works and only skips the `requester-type` check.

## Full example: `users`

[`examples/users.hexforge.yaml`](../examples/users.hexforge.yaml), abridged:

```yaml
hexforge: 1
module: users
displayName: Users

valueObject:
  AlertSubscription:
    fields:
      lines: Set<long>
      startTime: ZonedDateTime
      endTime: ZonedDateTime
      daysOfTheWeek: Set<ext:java.time.DayOfWeek>
      expiration: ZonedDateTime
  UserDetails:
    fields:
      username: String
      alertSubscriptions: List<AlertSubscription>
      roles: Set<ext:com.example.app.security.domain.Role>

aggregateRoot:
  User:
    identity: { id: UUID }
    version: true
    fields:
      username: { type: String, notBlank: true }
      password: { type: String, notBlank: true, sensitive: true }
      roles: Set<ext:com.example.app.security.domain.Role>
      alertSubscriptions: List<AlertSubscription>
    behaviors:
      - addAlertSubscription(AlertSubscription subscription)
      - changePassword(String newPassword)

service:
  UserAccessPolicy:
    methods:
      - static void assertCanManage(ext:com.example.app.security.domain.AuthenticatedUser requester, UUID targetUserId)

command:
  CreateUser:
    # no crud: hashing the password and choosing the initial roles are business logic -> TDD
    fields:
      username: { type: String, notBlank: true }
      password: { type: String, notBlank: true, sensitive: true }
    returns: UUID
  UpdateUser:
    # no crud: ownership and partial updates are business logic -> TDD
    fields:
      requester: ext:com.example.app.security.domain.AuthenticatedUser
      id: UUID
      password: { type: "String?", sensitive: true }
    throws: [UserAccessDenied]

queryModel:
  GetUserById:
    fields:
      requester: ext:com.example.app.security.domain.AuthenticatedUser
      id: UUID
    returns: UserDetails
    throws: [UserAccessDenied]

secondaryPort:
  UserPort:
    aggregate: User
    kit: jpa
    persistence:
      table: users
      finders:
        findByUsername: { by: [username], returns: optional }

primaryAdapter:
  UserController:
    kit: rest
    path: /api/v2/users
    endpoints:
      - { method: POST, path: "",      handles: CreateUser,  status: 201, access: public }
      - { method: GET,  path: "/{id}", handles: GetUserById, access: owner-or-admin }
      - { method: PUT,  path: "/{id}", handles: UpdateUser,  status: 204, access: owner-or-admin }
```

## Validation rules (`hexforge validate`)

Diagnostics are printed like a compiler's, one per line: `file:line:column: error: message [code]`. Every rule has a stable code and a test (`ValidationRulesTest` checks that this table and the tests list the same codes). Unknown keys are errors, never warnings.

| Code | Rule |
|---|---|
| `yaml-syntax` | the file is valid YAML, not empty, without duplicate keys |
| `schema` | the structure matches the JSON Schema: known keys, required keys, enum values, PascalCase type names, camelCase member names |
| `reserved-word` | module, field, parameter and method names are not Java keywords; type names do not shadow language or `java.lang` types (`String`, `List`, `Pageable`, `Integer`...) |
| `multiple-aggregates` | at most one `aggregateRoot` per module |
| `duplicate-member` | no field repeats the identity's name |
| `static-not-allowed` | `static` only in `service` methods |
| `signature-syntax` | signatures follow `[static] [ReturnType] name(Type param, ...)`, without repeated parameters or nullable return types |
| `type-syntax` | type expressions are well formed |
| `unknown-type` | every type is a scalar, a paging type, a declared type or `ext:`; only `List`, `Set`, `PagedResponse`, `SliceResponse` take a type argument; a custom response is `from` an aggregate, entity or record value object |
| `identity-type` | an identity is neither nullable nor a collection |
| `aggregate-reference` | the aggregate root is not a field type (reference it by identity) |
| `type-not-allowed` | `Pageable` only as a query field, `PagedResponse`/`SliceResponse` only as a query's `returns`, `returns` never nullable |
| `constraint-type` | each constraint is used on a type it applies to |
| `constraint-range` | `min` ≤ `max` and `size.min` ≤ `size.max` |
| `constraint-pattern` | `pattern` is a valid Java regular expression |
| `redundant-suffix` | command names do not end in `Command`, queries in `Query`, `throws` entries in `Exception` |
| `unknown-aggregate` | a `secondaryPort`'s `aggregate` is this module's `aggregateRoot` |
| `unknown-finder-field` | finder `by` fields exist in the aggregate |
| `finder-returns` | `existsBy` returns `exists`, `findAllBy` returns `list`, `findBy` returns `optional` or `list` |
| `crud-requires-port` | `crud` needs an `aggregateRoot` and a `secondaryPort` for it |
| `crud-requires-version` | `crud: update` needs `version: true` |
| `crud-shape` | a `crud` operation has exactly the fields and `returns` its body uses (table above) |
| `unknown-handles` | every `handles` names a `command` or `queryModel` |
| `path-variable` | `{name}` path variables are valid, unique, balanced and fields of the handled command/query |
| `endpoint-duplicate` | no two endpoints share method and path |
| `owner-requires-requester` | `access: owner-or-admin` needs a `requester` field in the handled command/query |
| `requester-type` | that `requester` has type `ext:<securityPrincipal>` from `.hexforge/project.yaml` (skipped without settings) |
| `name-collision` | no two elements generate the same class name (custom requests and responses included) |
| `unknown-exception` | every `errors` entry of an adapter names an exception some operation throws |
| `unknown-operation` | a custom request is `for` a `command` or `queryModel` of the module |
| `unknown-field` | the `fields` of a custom request or response exist in its operation or type |
| `value-object-cycle` | value objects do not reference each other in a cycle |

Rules that only a kit can check (a thrown exception without status, a request leaving out a non-nullable field, unmappable JPA types, unknown `kit` ids) are listed in KITS.md.
