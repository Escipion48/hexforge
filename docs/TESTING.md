# Testing

Two different things: tests **of** hexforge and tests hexforge **generates**.

## Tests of hexforge

| Level | What | Tooling |
|---|---|---|
| Unit | DSL parsing and validation (one test per rule, parameterized invalid cases), type resolution, naming, writer behaviour | JUnit 5, AssertJ |
| Template | each template renders the expected text for a small model | JUnit 5 |
| Golden | every reference module of `examples/` → `hexforge-kits/src/test/resources/golden/<case>/**` byte-for-byte (Java sources without `src/main/java/`, resources under `resources/`, to keep Windows paths short). Update with `-Dhexforge.golden.update=true`, reviewed in the diff. | JUnit 5 dynamic tests (`GoldenTest`) |
| Compile | every golden case compiles with `javac -Xlint:all -Werror` against the real jMolecules, Spring Modulith, Spring and Lombok jars, plus the `common` types `init` writes | `javax.tools` (`CompileGoldenTest`) |
| Sample project (IT) | `hexforge init` + `generate` of 3 reference modules into a temp Maven project, then `mvn verify` on it: compiles, ArchUnit, jMolecules rules, `ApplicationModules.verify()`, generated tests (PostgreSQL via Testcontainers) | `hexforge-it`, Maven Invoker or ProcessBuilder, Docker |
| Fidelity (maintainers) | regenerate a hand-written reference module from its YAML and diff; every difference is business logic or a choice listed in GENERATED_CODE.md | manual, per release |

Reference modules for golden and IT: `users` (ownership, `ext:` types, sensitive fields; it has no `@Entity`), `catalog` (every `crud` value, list/slice, constraints), `notes` (commands without CRUD, an entity, events). Together they cover every element of the language.

Coverage target for hexforge itself: 90 % lines, 100 % of DSL validation rules.

## Tests hexforge generates

Conventions: package-private `{Class}Test`, `should[Behaviour]When[Condition]`, one requirement per test, parameterized cases with readable names, AssertJ, Arrange-Act-Assert, suffixes `IntegrationTest` / `E2ETest` for Docker tests.

| Target | Generated test | Content |
|---|---|---|
| value objects, commands, queries, requests | `XTest` | parameterized null/blank/constraint cases, equality for records |
| aggregate/entity | `XTest` | `create(...)` null/constraint checks; empty section for `behaviors` |
| CRUD service | `XServiceTest` | against `InMemoryXPort` (generated test fixture): create stores the aggregate and returns its id; read returns or throws not-found; delete removes; list paginates |
| non-CRUD service | `XServiceTest` | fixture only (fake port, service in `@BeforeEach`), no test methods |
| test data | `XTestBuilder` | for aggregates/entities with 3+ fields |
| controller | `XControllerTest` | MockMvc standalone: status codes per endpoint, request validation → 400, exception → ProblemDetail |
| JPA adapter | `XJPARepositoryIntegrationTest` | Testcontainers PostgreSQL: save/find round trip, finders, delete, optimistic locking |
| access rules | `XAccessRulesTest` | each endpoint's access level |

Generated tests must pass on a freshly generated module with zero edits. Coverage of generated non-TDD code: >= 90 %.
