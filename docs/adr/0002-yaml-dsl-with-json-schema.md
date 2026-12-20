# ADR-0002: YAML + JSON Schema as the module language

- Status: accepted (2026-12-20)

## Context
Options: a custom textual DSL (ANTLR/Xtext), Java annotations on stub classes, or YAML.

## Decision
YAML validated by a JSON Schema, with keys named after jMolecules annotations plus a small set of extension keys.

## Consequences
+ No parser to write; free completion and validation in IntelliJ/VS Code through the schema; easy for an AI to draft.
+ Diffable and reviewable in pull requests.
- Less expressive than a real DSL; behaviours are plain signature strings parsed by hexforge.
