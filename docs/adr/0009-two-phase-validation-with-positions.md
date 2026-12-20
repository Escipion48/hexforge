# ADR-0009: Two-phase validation with source positions and stable rule codes

- Status: proposed (2026-12-20)

## Context
`hexforge validate` must report "file, line, message" (ROADMAP M1). Jackson's `JsonNode` tree has no positions, and the JSON Schema alone cannot express cross-references (`handles`, `crud` needs, cycles). The schema is also what editors use, so it must stay the single source of truth for structure.

## Decision
1. **Positions**: the YAML text is streamed once to index the line/column of every key and array item by JSON pointer; the tree is read separately. Diagnostics look up the pointer (or its closest parent).
2. **Phase 1, structure**: YAML syntax (duplicate keys are errors) and the JSON Schema (networknt, draft 2020-12) run at runtime. If they fail, only their diagnostics are reported. Variants use `if/then/else` rather than `oneOf`, so a wrong value object reports the errors of one branch, not of every alternative.
3. **Phase 2, semantics**: the schema-valid tree is copied to `ModuleSpec` (raw strings plus positions), then `ModuleResolver` (types, signatures, defaults) and `ModuleRules` (cross-references) produce the `ModuleModel` and the remaining diagnostics.
4. Every rule has a stable kebab-case **code**, printed as `file:line:col: error: message [code]`. DSL.md lists the codes; a test fails if the list and the rule tests differ.

## Consequences
+ Readable, located errors; schema and runtime cannot disagree on structure.
+ Codes give later tools (MCP assistant, `doctor`, IDE integration) something stable to match.
- Semantic errors appear only after structural errors are fixed (two rounds in the worst case).
- networknt brings SLF4J; the CLI binds `slf4j-nop`.
