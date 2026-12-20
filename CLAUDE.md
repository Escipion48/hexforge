# CLAUDE.md

hexforge: a deterministic generator of hexagonal modular-monolith module skeletons for Spring Boot (jMolecules, Spring Modulith, logical CQRS, ArchUnit). Read `README.md` and `docs/` before working; `docs/ROADMAP.md` says what is next.

## Workflow

- Claude implements hexforge autonomously (this is not a thesis project; there is no author-only production code rule here). TDD is still the default: test first for DSL rules, writer behaviour and templates (golden tests).
- The author reviews two things before they are considered done: changes to the language (`docs/DSL.md`, the JSON Schema) and changes to templates, because they encode the standard.
- The reference standard is TrainFyre's backend (`D:\Jetbrains\IntelliJ IDEA\2026-TrainFyre\backend\TrainFyre`). When in doubt about how generated code should look, read the equivalent file there. Deliberate differences are listed in `docs/GENERATED_CODE.md`.
- Decisions that change the design get an ADR in `docs/adr/`.

## Conventions

- Java 27, Maven wrapper, code/comments/docs in English.
- Commits: `type(scope): short description` (`feat|fix|test|refactor|docs|ci|chore`), one line, under the author's identity, no `Co-Authored-By` trailer. Commit or push only when the author asks.
- Output must be deterministic: no timestamps, no unordered maps, formatted with palantir-java-format.
- Never generate business logic. Unknown or unsupported constructs produce a diagnostic or a `// hexforge:` marker, never a guess.

## Commands (once M0 exists)

```bash
./mvnw verify                                   # unit + golden tests
./mvnw verify -Pit                              # + sample project integration (Docker)
./mvnw test -Dhexforge.golden.update=true       # refresh golden files, then review the diff
```
