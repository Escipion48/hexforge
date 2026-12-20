# Vision

## Problem

Building a backend module as a hexagonal modular monolith (hexagonal, logical CQRS, jMolecules, Spring Modulith, ArchUnit) gives high-quality, well-documented code, but a large part of it is structural and repeated in every module:

- one `UseCase` interface, one `Command`/`Query` record and one `Service` per operation;
- `package-info.java` files carrying jMolecules stereotypes;
- secondary ports, JPA entities, Spring Data repositories and the adapter that maps between domain and JPA;
- controllers, request/response records, exception handlers;
- validation and boilerplate tests for all of the above.

Measured on a module of the production modular monolith the standard was derived from (110 production files, 4,230 lines):

| Layer | Files | Lines | Structural share (estimate) |
|---|---|---|---|
| domain | 26 | 1,183 | low (it is the business) |
| application/port (in + out) | 36 | 633 | ~90 % |
| application/service | 19 | 647 | skeleton only |
| infrastructure | 29 | 1,767 | ~60-70 % |

Writing this by hand is slow, error-prone and lets modules drift from the standard.

## Existing tools (researched 2026-12-20)

| Tool | Why it does not fit |
|---|---|
| seed4j (ex JHipster Lite) | Generates project-level technical modules, not business modules. Different hexagonal flavour (ports in domain, no logic in application). Custom modules require a fork today. |
| JHipster 9 (JDL) | Layered CRUD, not hexagonal. No value objects in JDL. Regeneration over edited code. |
| ZenWave SDK | Closest (ZDL, jMolecules, Modulith, template sets). Its domain is the JPA entity, it generates service bodies, uses MapStruct and is designed to regenerate with `--force`. |
| Spring Hex CLI | Immature (Spring Boot 3, very low adoption). |

## Goals

1. Generate a complete module skeleton from one YAML file, in seconds, deterministically.
2. Output indistinguishable from a hand-written module of the same shape that follows the standard (GENERATED_CODE.md).
3. Generated code compiles and passes architecture verification (ArchUnit hexagonal rules, jMolecules rules, `ApplicationModules.verify()`) and the generated tests, with no manual edits.
4. Basic CRUD patterns (create, read, update, delete, list) are generated with their tests; everything else is an explicit empty spot for TDD.
5. Pluggable adapter kits so a new technology (Mongo, S3, events) is a new kit, not a fork.
6. A language so close to jMolecules that knowing jMolecules is enough to read it.

## Non-goals

- Business logic, invariants beyond null/blank checks, or domain behaviour.
- Round-trip engineering or regeneration over edited files.
- Frontend generation (possible later: TypeScript API types).
- Supporting other architectures (layered, clean, microservices).
- A visual modeller.

## Success metrics

| Metric | Target |
|---|---|
| Time to scaffold a module like `users` | < 1 min (vs ~1-2 days by hand) |
| Generated files needing structural edits before TDD | 0 |
| Architecture tests on a generated project | 100 % green |
| Generated tests | 100 % green, coverage of generated CRUD code >= 90 % |
| Diff vs a hand-written module regenerated from its YAML | only business logic and documented differences |
| Development time saved per module | 30-40 % (structure is instant; domain and logic tests remain manual) |
