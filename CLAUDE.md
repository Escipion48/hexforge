# CLAUDE.md

hexforge: a deterministic generator of hexagonal modular-monolith module skeletons for Spring Boot (jMolecules, Spring Modulith, logical CQRS, ArchUnit). Read `README.md` and `docs/` before working; `docs/ROADMAP.md` says what is next.

## Workflow

- Claude implements hexforge autonomously (this is not a thesis project; there is no author-only production code rule here). TDD is still the default: test first for DSL rules, writer behaviour and templates (golden tests).
- The author reviews two things before they are considered done: changes to the language (`docs/DSL.md`, the JSON Schema) and changes to templates, because they encode the standard.
- hexforge is a general tool: anyone must be able to go from nothing to a complete product with it and its docs alone. The standard is `docs/` (mainly `GENERATED_CODE.md` and `TESTING.md`), and it is normative. Never mention TrainFyre, its packages or its types in docs, examples, templates, code or tests.
- The project the standard was derived from (local path in `CLAUDE.local.md`, not versioned) is a source of ideas, not a parent project. Read it for ideas when a doc is silent, then write the decision into the docs in general terms. When the docs and that project disagree, the docs win.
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
./mvnw verify  # also writes the aggregated coverage hexforge-cli/target/site/jacoco-aggregate (what SonarQube reads)
./mvnw spotless:apply                           # format before committing; verify fails on unformatted code
./mvnw test -pl hexforge-cli -Dtest=HexforgeCliTest   # single module / class (Class#method for one test)
./mvnw -q -pl hexforge-cli -am package -DskipTests && java -jar hexforge-cli/target/hexforge-cli-0.1.0-SNAPSHOT-all.jar --help
java -jar hexforge-cli/target/hexforge-cli-0.1.0-SNAPSHOT-all.jar validate examples/*.hexforge.yaml
```

`./mvnw test -pl hexforge-kits -Dtest=GoldenTest -Dhexforge.golden.update=true` rewrites the golden files; review their diff (it is the template review). Planned: `./mvnw verify -Pit` (sample project integration with Docker, M6).

## Layout

Maven multi-module, group `io.github.escipion48.hexforge`, root package `io.github.escipion48.hexforge.<module>`:
`hexforge-model` (no deps) ← `hexforge-dsl`, `hexforge-engine` ← `hexforge-kits`; `hexforge-writer` (model); `hexforge-cli` (picocli, entry point `HexforgeCli`). The parent pom compiles with `-Xlint:all -Werror` and enforces dependency convergence. See `docs/ARCHITECTURE.md` for the pipeline and responsibilities.

## Gotchas

- Reference modules live in `examples/` (with `examples/.hexforge/project.yaml`); dsl and cli tests read them through `../examples`, and `ValidationRulesTest` checks that the rule codes in DSL.md match the tested ones.
- In YAML flow style a nullable type must be quoted: `{ id: "UUID?" }`.
- google-java-format runs inside the engine and needs `--add-exports` of `jdk.compiler` internals (`javac.exports` in the parent pom): surefire gets it through `argLine` (configured once in the parent pom) and the CLI jar through `Add-Exports` in its manifest.
- JTE templates live in `hexforge-engine/src/main/jte` and render typed views from `engine.view`; logic goes in the views, templates only arrange text.
- Before pushing, run `./mvnw verify` on a fresh `git clone` of the repo: empty folders are not versioned (a missing `src/main/jte` broke CI once) and Windows checkouts fail on paths over 260 characters (keep golden paths short).
- palantir-java-format does not work on JDK 27; the formatter is google-java-format 2.x in AOSP style (ADR-0003).
- picocli tests must disable ANSI colours (`Help.Ansi.OFF`) to compare output.
