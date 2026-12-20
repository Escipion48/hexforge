# Changelog

All notable changes to hexforge are documented here. Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [SemVer](https://semver.org/).

## [Unreleased]

### Added
- Design documentation: vision, methodology, module language, generated code catalogue, kits, architecture, testing strategy, roadmap and ADRs 0001-0008.
- M0 bootstrap: Maven multi-module build on Java 27 (model, dsl, engine, kits, writer, cli), enforcer, Spotless with google-java-format AOSP, JaCoCo, GitHub Actions.
- `hexforge --version` and `--help`.
- M1 language: JSON Schemas for modules and `.hexforge/project.yaml`, YAML parsing with line/column positions, resolution to `ModuleModel`, 29 semantic rules with stable codes (DSL.md), `hexforge validate`, reference modules in `examples/` (`users`, `catalog`, `notes`).
- Language: `sensitive: true` on fields (masked in `toString`, never logged).
- Settings: `lombok: true|false` in `.hexforge/project.yaml` (default false, ADR-0010).
- M2: `hexforge generate [--dry-run] [--skip-existing]` writes the domain and application layers of a module: value objects, aggregates and entities (plain or Lombok), domain services, events, exceptions, commands, queries, use cases, services with CRUD or TDD bodies, secondary ports and `package-info`s. Create-only writer with `.hexforge/manifest.json` (SHA-256 per file). Golden tests, and every golden compiles with `-Xlint:all -Werror` against the real libraries.
- Language: Java-like signatures for `behaviors`/`methods`, required `identity` on entities, paging types (`Pageable`, `PagedResponse<T>`, `SliceResponse<T>`), aggregate root allowed in `returns`, `crud` per kind (commands: create/update/delete, queries: read/list/slice), finder `returns`.

### Changed
- hexforge is a general tool: docs and examples no longer depend on the project the standard was derived from (base package `com.example.app`); `GENERATED_CODE.md` is the normative standard, now with the exact shape of domain and application code.
- `crud-shape` is strict: a `crud` operation carries exactly the fields and `returns` its generated body uses (an ignored `requester` would skip an ownership rule).
- `init` (M5) will create a complete project in an empty directory with a minimal security kernel (ADR-0011).
- CI runs on Ubuntu and Windows and smoke-tests the CLI jar; `release.yml` publishes a GitHub Release (jar + SHA-256 + changelog notes) for `vX.Y.Z` tags; Dependabot for Maven and Actions.

### Fixed
- The CLI jar was not runnable (`java -jar` failed without picocli on the classpath); the build now produces a fat jar `hexforge-cli-<version>-all.jar`.
