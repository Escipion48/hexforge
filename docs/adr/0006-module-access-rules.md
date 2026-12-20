# ADR-0006: Route access rules contributed per module

- Status: accepted (2026-12-20)

## Context
The reference project keeps all route rules in one `SecurityConfiguration`. A create-only generator cannot edit that file for each new module.

## Decision
`init` generates a `ModuleAccessRules` interface and a security configuration that applies every `ModuleAccessRules` bean. Each module gets a generated `<Module>AccessRules` from its endpoints' `access` values. Ownership (`owner-or-admin`) generates a domain policy skeleton (`<Aggregate>AccessPolicy`) whose rule is TDD work.

## Consequences
+ Adding a module never touches shared files; rules live next to the module's controller.
- Rule order across modules must be explicit (`order()` method, specific paths before generic ones).
