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
- Output must be deterministic: no timestamps, no unordered maps, formatted with google-java-format (AOSP).
- Never generate business logic. Unknown or unsupported constructs produce a diagnostic or a `// hexforge:` marker, never a guess.

## Commands

JDK 27 required. On Windows use `mvnw.cmd`.

```bash
./mvnw verify                                   # format check (Spotless), tests, JaCoCo (target/site/jacoco per module)
./mvnw spotless:apply                           # format before committing; verify fails on unformatted code
./mvnw test -pl hexforge-cli -Dtest=HexforgeCliTest   # single module / class (Class#method for one test)
./mvnw -q -pl hexforge-cli -am package -DskipTests && java -jar hexforge-cli/target/hexforge-cli-0.1.0-SNAPSHOT-all.jar --help
java -jar hexforge-cli/target/hexforge-cli-0.1.0-SNAPSHOT-all.jar validate examples/*.hexforge.yaml
```

Planned (not yet implemented): `./mvnw verify -Pit` (sample project integration with Docker, M6), `-Dhexforge.golden.update=true` (refresh golden files, M2).

## Layout

Maven multi-module, group `io.github.escipion48.hexforge`, root package `io.github.escipion48.hexforge.<module>`:
`hexforge-model` (no deps) ← `hexforge-dsl`, `hexforge-engine` ← `hexforge-kits`; `hexforge-writer` (model); `hexforge-cli` (picocli, entry point `HexforgeCli`). The parent pom compiles with `-Xlint:all -Werror` and enforces dependency convergence. See `docs/ARCHITECTURE.md` for the pipeline and responsibilities.

## Gotchas

- Reference modules live in `examples/` (with `examples/.hexforge/project.yaml`); dsl and cli tests read them through `../examples`, and `ValidationRulesTest` checks that the rule codes in DSL.md match the tested ones.
- In YAML flow style a nullable type must be quoted: `{ id: "UUID?" }`.
- palantir-java-format does not work on JDK 27; the formatter is google-java-format 2.x in AOSP style (ADR-0003).
- picocli tests must disable ANSI colours (`Help.Ansi.OFF`) to compare output.
