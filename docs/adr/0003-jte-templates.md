# ADR-0003: JTE templates in plain-text mode, precompiled

- Status: accepted (2026-12-20)

## Context
Options: Mustache/Handlebars (logic-less, untyped), FreeMarker, JavaPoet (code builder), JTE (typed, compiled).

## Decision
JTE with `ContentType.Plain`, precompiled by its Maven plugin, one typed template per artifact. Output formatted afterwards with palantir-java-format.

## Consequences
+ Template/model mismatches fail at build time; templates read like the code they produce.
- JavaPoet would guarantee syntactic validity; we compensate with the formatter (fails on invalid Java) and golden + compile tests.
