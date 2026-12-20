# Roadmap

Effort is in focused days. The MVP is M0-M6 (~15-20 days part-time); it is enough to scaffold a typical module such as `examples/users`.

Progress is tracked as GitHub milestones and issues (one issue per task below).

## M0. Bootstrap (1 day)

- [x] Maven multi-module build (Java 27, `maven-enforcer` for Java/Maven versions and dependency convergence), modules from ARCHITECTURE.md (maven-plugin and it come in M6)
- [x] Code style: Spotless + google-java-format AOSP checked in `verify`, `.editorconfig`, `.gitattributes`
- [x] GitHub Actions: build + unit tests (IT job with Docker comes with `hexforge-it` in M6)
- [x] JaCoCo report per module
- [x] SonarQube Cloud analysis in CI (organization `escipion48`, aggregated JaCoCo coverage; needs the `SONAR_TOKEN` secret)
- [x] `CLAUDE.md`, `CHANGELOG.md`
- [x] License: Apache-2.0
- [x] `hexforge --version` / `--help` as a smoke test of the CLI pipeline

**Done when** `./mvnw verify` is green on CI with empty modules.

## M1. Language (3 days)

- [x] `hexforge-module.schema.json` covering DSL.md (+ `hexforge-project.schema.json` for `.hexforge/project.yaml`)
- [x] `ModuleSpec` records + Jackson YAML parsing (with source positions, ADR-0009)
- [x] Resolution to `ModuleModel` (types, `ext:` types, defaults, naming)
- [x] Semantic validation rules (DSL.md, "Validation rules"), each with tests
- [x] `hexforge validate` command with readable diagnostics (file, line, message)
- [x] Reference YAMLs: `users`, `catalog`, `notes` (`examples/`)
- [x] Runnable fat jar (`hexforge-cli-<version>-all.jar`)

**Done when** the three reference files validate and each invalid case of the test suite reports the right diagnostic.

## M2. Core generation: domain and application (4 days)

- [x] JTE setup (precompiled, plain text) + formatter + deterministic plan
- [x] Templates: aggregate, entity, value object (record/enum), domain event, domain service, exceptions, `package-info`s
- [x] Templates: use case, command, query, service (CRUD bodies + TDD bodies), secondary port
- [x] Create-only writer, dry-run, manifest
- [x] `hexforge generate` without kits
- [x] Golden tests for the three reference modules (domain + application), plus `users-lombok`
- [x] Goldens compiled in `verify` with `-Xlint:all -Werror` against the real jMolecules, Spring Modulith, Spring and Lombok jars (`CompileGoldenTest`)

**Done when** generated domain/application code compiles in a sample project together with hand-written stubs for infrastructure.

## M3. Kits `rest` and `jpa` (4 days)

- [ ] `AdapterKit` SPI + `ServiceLoader`
- [ ] `rest`: controller, requests (Bean Validation, `toCommand`), responses (`from`), exception handler, access rules
- [ ] `rest` kit option: path variables bound from the authenticated principal (`/me` routes, e.g. `GET /me` handled by `GetUserById` with `id = requester.id()`). Endpoint key owned by the kit, not by the core language; the principal accessor (`id()`) comes from `.hexforge/project.yaml`. Until then `/me` routes are written by hand.
- [ ] `jpa`: JPA entities (+ children, embeddables), Spring Data repository, port adapter with optimistic locking, Liquibase changeset
- [ ] Mapping-limit detection and `// hexforge: map manually` markers in the report
- [ ] Golden tests for both kits

## M4. Generated tests (3 days)

- [ ] Test templates from TESTING.md (value objects, commands, CRUD services with fake ports, controllers, JPA IT, access rules, test builders)
- [ ] Empty logic test classes with fixtures

**Done when** a generated module's tests are green with zero edits and cover >= 90 % of generated non-TDD code.

## M5. `hexforge init` (2 days)

- [ ] `common` types, architecture tests, Modulith documentation test, Liquibase master changelog
- [ ] Security kernel: `AuthenticatedUser`, `Role`, `ModuleAccessRules`, `SecurityFilterChain` (ADR-0011)
- [ ] Empty directory: complete runnable project (`pom.xml`, `Application`, `application.yaml`, `compose.yaml` with PostgreSQL)
- [ ] Existing project: hexforge files only + printed pom fragment
- [ ] `.hexforge/project.yaml`

## M6. Integration and release 0.1.0 (2-3 days)

- [ ] `hexforge-it`: init + generate 3 modules in a temp project + `mvn verify`
- [ ] Maven plugin goals
- [ ] JBang catalog entry (`jbang hexforge@<user>`)
- [ ] Fidelity check (maintainers): regenerate a hand-written reference module and confirm the diff is only business logic or a documented choice
- [ ] README usage guide; tag `v0.1.0`

**MVP done when** a new module goes from YAML to green `mvn verify` in under a minute, and the fidelity diff contains only business logic and documented choices.

## After the MVP

| Milestone | Content |
|---|---|
| M7 | `hexforge add use-case` (new files + insertion at `// hexforge:` markers, refuses if the manifest hash shows a manual change there without markers); kits `event-listener`, `event-publisher` |
| M8 | kits `s3`, `mongo`, `scheduled` |
| M9 | OpenAPI fragment per module generated from `endpoints` (contract test against springdoc output) |
| M10 | TypeScript API types for a frontend (`openapi-typescript`) |
| M11 | MCP server / Claude Code skill: phase 1 assistant drafts and validates the YAML, then calls `generate` |
| M12 | `hexforge doctor`: checks a project against the standard (missing `package-info`, wrong packages, untouched TDD markers) |

## Open questions

1. Multiple aggregates per module: MVP allows one; decide after using it on a real second module.
2. Insertion into existing files (M7): markers vs. a Java AST (OpenRewrite). Markers first; OpenRewrite if markers prove brittle.
3. Distribution: Maven Central (needs a group id and signing) or GitHub Packages + JBang only.
