# ADR-0004: Generate once, never overwrite

- Status: accepted (2026-12-20)

## Context
Regeneration over edited code is the main pain of JHipster-style generators.

## Decision
The writer never overwrites. A manifest records generated paths and hashes. Growing a module later is done by `add use-case` (new files + insertion only at explicit markers), not by regenerating.

## Consequences
+ Generated code is owned by the developer immediately; no merge conflicts with a generator.
- Template improvements do not propagate to existing modules automatically (`doctor` will report drift).
