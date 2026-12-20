# hexforge architecture

## Pipeline

```
 users.hexforge.yaml
        │  parse (Jackson YAML) + JSON Schema validation
        ▼
   ModuleSpec (raw records)
        │  resolve types, names, defaults; semantic validation
        ▼
   ModuleModel (immutable, resolved)          ◄── ProjectSettings (.hexforge/project.yaml)
        │  plan: core generators + kits
        ▼
   GenerationPlan (List<GeneratedFile>: path, content, origin)
        │  format (google-java-format AOSP) + sort imports
        ▼
   Writer (create-only, dry-run, manifest)    ──► .hexforge/manifest.json
        ▼
   Report (files created, manual markers, next steps)
```

Each step is a pure function except the writer. The same input always produces byte-identical output.

## Maven modules

| Module | Responsibility | Depends on |
|---|---|---|
| `hexforge-model` | `ModuleSpec`, `ModuleModel`, `ProjectSettings`, `Diagnostic`. No dependencies beyond the JDK. | - |
| `hexforge-dsl` | YAML parsing with positions, JSON Schema validation, resolution to `ModuleModel` and semantic rules (ADR-0009). Ships `schema/hexforge-module.schema.json` and `schema/hexforge-project.schema.json`. | model, Jackson, networknt json-schema-validator |
| `hexforge-engine` | Core generators (domain, application, tests, `init`), template rendering, `AdapterKit` SPI, formatting, plan. | model |
| `hexforge-kits` | `rest` and `jpa` kits (later more, possibly one jar per kit). | engine |
| `hexforge-writer` | Create-only filesystem writer, dry-run, manifest. | model |
| `hexforge-cli` | picocli commands: `init`, `validate`, `generate`, `version`. Runnable with JBang and as a fat jar (`hexforge-cli-<version>-all.jar`). | all |
| `hexforge-maven-plugin` (added in M6) | Goals `hexforge:init`, `hexforge:validate`, `hexforge:generate`. | dsl, engine, kits, writer |
| `hexforge-it` (added in M6) | Integration tests: generate a sample project, run `mvn verify` on it. | cli |

## Templates

JTE in plain-text mode, precompiled at build time (ADR-0003). One template per generated artifact, with a typed model, so a renamed field breaks the build instead of producing wrong code. Templates live in `src/main/jte/<area>/<artifact>.jte`.

## Determinism

- Maps are `LinkedHashMap` / sorted; no timestamps or random values in output.
- Output is formatted with google-java-format in AOSP style (4-space indentation, like TrainFyre) so templates do not fight whitespace.
- Golden tests fail on any byte change.

## Writer

- Refuses to overwrite: if any target file exists, nothing is written and the conflicting paths are listed (`--skip-existing` writes only the new ones).
- `--dry-run` prints the plan as a tree.
- Writes `.hexforge/manifest.json` with every generated path and its SHA-256, so later commands (`add use-case`, `doctor`) know which files are still untouched.

## CLI

```
hexforge init --base-package es.codeurjc.students.trainfyre --java 27 [--dir .]
hexforge validate users.hexforge.yaml
hexforge generate users.hexforge.yaml [--dry-run] [--skip-existing]
hexforge version
```

Exit codes: 0 ok, 1 validation errors, 2 write conflicts, 3 internal error.
