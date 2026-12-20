# ADR-0010: Plain Java by default, Lombok optional

- Status: accepted (2026-12-20)

## Context
The standard was derived from a codebase that uses Lombok (`@Getter` on aggregates, `@AllArgsConstructor` on services). hexforge is a general tool: a generated project should not need an annotation processor it did not ask for, but teams that already use Lombok expect it.

## Decision
`.hexforge/project.yaml` has `lombok: true|false`, default `false`.

- `false`: explicit getters on aggregates and entities, explicit constructors on services and adapters.
- `true`: `@Getter` and `@RequiredArgsConstructor` instead; nothing else changes.

Only those two spots differ, through one flag in the template model. Records (value objects, events, commands, queries) never use Lombok.

## Consequences
+ Zero extra dependency by default; the verbosity is written by hexforge, not by people.
+ Lombok users get the code they are used to.
- Two variants of a few templates: golden tests cover `lombok: false` for every reference module and `lombok: true` for one of them.
