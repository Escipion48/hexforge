# The module language (`*.hexforge.yaml`)

One file describes one module. It is YAML validated by a JSON Schema shipped with hexforge (`schema/hexforge-module.schema.json`), so IntelliJ and VS Code give completion and errors while typing.

Two kinds of keys:

- **jMolecules keys**: named exactly after the jMolecules annotation they produce (`aggregateRoot`, `valueObject`, `command`, `secondaryPort`...).
- **Extension keys**: concepts jMolecules has no annotation for (`endpoints`, `access`, `persistence`, `crud`, `kit`). They never produce a jMolecules annotation.

## jMolecules mapping

| Key | Annotation produced | Package | Notes |
|---|---|---|---|
| `module` | `@ApplicationModule` (Spring Modulith) on the module `package-info` | `<base>.<module>` | the slice |
| `aggregateRoot` | `@AggregateRoot` (`org.jmolecules.ddd.annotation`) | `domain` | one per module in the MVP |
| `identity` | `@Identity` | `domain` | field of an aggregate or entity |
| `entity` | `@Entity` | `domain` | lives inside the aggregate |
| `valueObject` | `@ValueObject` | `domain` | record, or enum with `values` |
| `domainEvent` | `@DomainEvent` (`org.jmolecules.event.annotation`) | `domain/event` | record |
| `service` | `@Service` (jMolecules DDD) | `domain` | domain service / policy, empty methods |
| `factory` | `@Factory` | `domain` | optional |
| `command` | `@Command` (`org.jmolecules.architecture.cqrs`) | `application/port/in/command` | + `UseCase` + service with `@CommandHandler` |
| `queryModel` | `@QueryModel` | `application/port/in/query` | + `UseCase` + service |
| (implicit) | `@PrimaryPort` on `port/in/package-info` | `application/port/in` | |
| `secondaryPort` | `@SecondaryPort` | `application/port/out` | |
| (implicit) | `@Application` on `service/package-info` | `application/service` | |
| `primaryAdapter` | `@PrimaryAdapter` | `infrastructure/adapter/in/<kit>` | built by a kit |
| `secondaryAdapter` | `@SecondaryAdapter` | `infrastructure/adapter/out/<kit>` | built by a kit, usually implicit from `secondaryPort.kit` |
| `domainEventHandler` | `@DomainEventHandler` | `infrastructure/adapter/in/event` | listener of another module's event |

## Types

- Scalars: `String`, `UUID`, `int`, `long`, `boolean`, `Instant`, `LocalDate`, `ZonedDateTime`, `BigDecimal`.
- Declared types: any `valueObject`, `entity` or `domainEvent` name of this module.
- Collections: `List<T>`, `Set<T>`.
- Optional: suffix `?` (`String?`) means nullable; everything else gets `Objects.requireNonNull`.
- External: `ext:<fully.qualified.Type>` for types of other modules exposed through a named interface (e.g. `ext:es.codeurjc.students.trainfyre.security.domain.AuthenticatedUser`).

Field constraints (structural only, no business rules): `notBlank`, `min`, `max`, `size`, `pattern`. They become checks in compact constructors and Bean Validation on requests, plus their parameterized tests.

## Extension keys

| Key | Where | Meaning |
|---|---|---|
| `crud` | `command`, `queryModel` | `create`, `read`, `update`, `delete`, `list`, `slice`: generate the service body and its tests. Absent: empty body for TDD. |
| `returns` | `command`, `queryModel` | return type; default `Void` for commands |
| `throws` | `command`, `queryModel` | domain exceptions created in `domain` and mapped in the exception handler |
| `kit` | `primaryAdapter`, `secondaryPort` | which adapter kit builds it (see KITS.md) |
| `endpoints` | `primaryAdapter` (rest kit) | method, path, handled command/query, status |
| `access` | endpoint | `public`, `authenticated`, `admin`, `owner-or-admin` |
| `persistence` | `secondaryPort` (jpa kit) | table name, version column, finders |
| `behaviors` | `aggregateRoot`, `entity` | method signatures with empty bodies for TDD |
| `exposed` | `domainEvent`, types | exposed through a Spring Modulith `@NamedInterface` |

## Full example: TrainFyre `users` (simplified)

```yaml
hexforge: 1
module: users
displayName: Users

valueObject:
  Role:
    values: [USER, ADMIN]
  UserDetails:
    fields:
      username: String
      alertSubscriptions: List<AlertSubscription>
      roles: Set<Role>

aggregateRoot:
  User:
    identity: { id: UUID }
    version: true
    fields:
      username: { type: String, notBlank: true }
      password: { type: String, notBlank: true }
      roles: Set<Role>
      alertSubscriptions: List<AlertSubscription>
    behaviors:
      - changePassword(String encodedPassword)
      - subscribeTo(long lineId)

entity:
  AlertSubscription:
    fields:
      lineId: long
      createdAt: Instant

service:
  UserAccessPolicy:
    methods:
      - static assertCanManage(ext:es.codeurjc.students.trainfyre.security.domain.AuthenticatedUser requester, UUID userId)

domainEvent:
  UserDeleted:
    exposed: true
    fields: { userId: UUID }

command:
  CreateUser:
    fields:
      username: { type: String, notBlank: true }
      password: { type: String, notBlank: true }
    returns: UUID
    crud: create
    throws: [UsernameAlreadyTaken]
  UpdateUser:
    fields:
      requester: ext:es.codeurjc.students.trainfyre.security.domain.AuthenticatedUser
      id: UUID
      password: String?
    # no crud: ownership and password rules are business logic -> TDD
  DeleteUser:
    fields: { id: UUID }
    crud: delete

queryModel:
  GetUserById:
    fields:
      requester: ext:es.codeurjc.students.trainfyre.security.domain.AuthenticatedUser
      id: UUID
    returns: UserDetails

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
      - { method: POST,   path: "",       handles: CreateUser,  status: 201, access: public }
      - { method: GET,    path: "/{id}",  handles: GetUserById, access: owner-or-admin }
      - { method: PUT,    path: "/{id}",  handles: UpdateUser,  status: 204, access: owner-or-admin }
      - { method: DELETE, path: "/{id}",  handles: DeleteUser,  status: 204, access: owner-or-admin }
```

## Validation rules (`hexforge validate`)

- Every `handles` points to an existing `command` or `queryModel`.
- Every declared type is resolvable; no cycles between value objects.
- `crud` requires a `secondaryPort` for the aggregate; `crud: update` requires `version: true`.
- Paths use `{name}` variables that exist as fields of the handled command/query.
- `access: owner-or-admin` requires a field named `requester` of the security type configured in `init`.
- Names are PascalCase; generated class names must not collide.
- Unknown keys are errors, never warnings.
