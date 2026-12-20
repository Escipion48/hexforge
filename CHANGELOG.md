# Changelog

All notable changes to hexforge are documented here. Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [SemVer](https://semver.org/).

## [Unreleased]

### Added
- Design documentation: vision, methodology, module language, generated code catalogue, kits, architecture, testing strategy, roadmap and ADRs 0001-0008.
- M0 bootstrap: Maven multi-module build on Java 27 (model, dsl, engine, kits, writer, cli), enforcer, Spotless with google-java-format AOSP, JaCoCo, GitHub Actions.
- `hexforge --version` and `--help`.
- M1 language: JSON Schemas for modules and `.hexforge/project.yaml`, YAML parsing with line/column positions, resolution to `ModuleModel`, 29 semantic rules with stable codes (DSL.md), `hexforge validate`, reference modules in `examples/` (`users`, `catalog`, `notes`).
- Language: `sensitive: true` on fields (masked in `toString`, never logged).
- Language: Java-like signatures for `behaviors`/`methods`, required `identity` on entities, paging types (`Pageable`, `PagedResponse<T>`, `SliceResponse<T>`), aggregate root allowed in `returns`, `crud` per kind (commands: create/update/delete, queries: read/list/slice), finder `returns`.

### Changed
- CI runs on Ubuntu and Windows and smoke-tests the CLI jar; `release.yml` publishes a GitHub Release (jar + SHA-256 + changelog notes) for `vX.Y.Z` tags; Dependabot for Maven and Actions.

### Fixed
- The CLI jar was not runnable (`java -jar` failed without picocli on the classpath); the build now produces a fat jar `hexforge-cli-<version>-all.jar`.
