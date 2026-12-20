# hexforge

Deterministic generator of **module skeletons** for Spring Boot applications built as a **hexagonal modular monolith** with **jMolecules**, **Spring Modulith**, **logical CQRS** and **ArchUnit**.

You describe a module (a "slice", e.g. `users`) in a small YAML language whose keywords map 1:1 to jMolecules annotations. hexforge writes every file of the module with the agreed standard (ports, use cases, commands and queries, services, adapters, persistence, migrations, exception handling, `package-info` with jMolecules, and the boilerplate tests). Business logic is left empty on purpose: it is written afterwards with TDD.

> Status: **design phase**. Nothing is implemented yet. See [`docs/ROADMAP.md`](docs/ROADMAP.md).

## Why

A hexagonal module with CQRS has a lot of high-quality but repetitive code. In a typical module of a production modular monolith about half of the production files are structural (ports, commands, use cases, adapters, DTOs). Writing them by hand is slow and they drift apart. hexforge makes that part instant and identical every time, so the human effort goes to the domain.

## How it fits in a development cycle

1. **Explore and plan** (AI-assisted, lightweight): research the module, its domain, its responsibilities and its value. Output: `<module>.hexforge.yaml`.
2. **Scaffold** (hexforge, deterministic): `hexforge generate users.hexforge.yaml`. One commit: `chore(users): scaffold module`.
3. **TDD** (human + AI): red tests for the business rules, implementation, refactor. CI, ArchUnit and Sonar verify everything.

See [`docs/METHODOLOGY.md`](docs/METHODOLOGY.md).

## Principles

- **Skeletons, not applications.** Structure and basic CRUD patterns only. No business rules.
- **Opinionated.** One architecture (hexagonal modular monolith). Configurable: base package, module name, Java version and adapter kits. Nothing else.
- **Create-only.** Never overwrites a file. Generated code belongs to the developer from the first second.
- **1:1 with jMolecules.** The language speaks the annotations the code will carry; extensions cover what jMolecules does not (endpoints, access, persistence).
- **Verified output.** Every generated project compiles and passes its own architecture tests, Spring Modulith verification and generated tests.

## Documentation

| Document | Content |
|---|---|
| [VISION](docs/VISION.md) | Problem, goals, non-goals, success metrics |
| [METHODOLOGY](docs/METHODOLOGY.md) | The 3-phase cycle and how hexforge fits |
| [DSL](docs/DSL.md) | The module language, jMolecules mapping and a full example |
| [GENERATED_CODE](docs/GENERATED_CODE.md) | Exact catalogue of what is generated and where |
| [KITS](docs/KITS.md) | Pluggable adapter templates (REST, JPA, ...) |
| [ARCHITECTURE](docs/ARCHITECTURE.md) | How hexforge itself is built |
| [TESTING](docs/TESTING.md) | Tests of the generator and tests it generates |
| [ROADMAP](docs/ROADMAP.md) | Milestones, tasks and definition of done |
| [RELEASING](docs/RELEASING.md) | How a version is tagged and published |
| [adr/](docs/adr) | Architecture decision records |

## Requirements (planned)

- Java 27 to build and run hexforge. The Java version of generated projects is a property (`init --java`), 27 by default.
- Maven 3.9+.

## License

hexforge is licensed under the [Apache License 2.0](LICENSE).

The code hexforge generates in your project is yours: it is output of the tool, not a copy of hexforge, and you may license it however you want.
