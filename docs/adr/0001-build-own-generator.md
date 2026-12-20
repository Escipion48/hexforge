# ADR-0001: Build our own generator

- Status: accepted (2026-12-20)

## Context
We want module skeletons in a hexagonal modular monolith with logical CQRS (one use case, command/query and service per operation), a framework-free domain, jMolecules stereotypes and Spring Modulith. Researched: seed4j, JHipster 9, ZenWave SDK, Spring Hex CLI (see VISION.md).

## Decision
Build hexforge. Reconsider ZenWave (custom template set over its engine) only if our DSL grows beyond structure.

## Consequences
+ Output matches our standard exactly; the templates encode it and we own them.
- We maintain parser, engine and templates (~15-20 days for the MVP).
