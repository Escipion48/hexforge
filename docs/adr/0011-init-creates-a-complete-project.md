# ADR-0011: `init` creates a complete project with a minimal security kernel

- Status: accepted (2026-12-20)

## Context
hexforge must take someone from nothing to a working product without knowing any other codebase. Generated modules need a principal type for `requester` fields and a place where route rules are applied (ADR-0006).

## Decision
- In an empty directory, `hexforge init` writes a runnable Spring Boot project: `pom.xml` (Spring Boot parent, jMolecules and Spring Modulith BOMs, ArchUnit, Liquibase, Testcontainers), the `Application` class, `application.yaml`, `compose.yaml` with PostgreSQL, the `common` types, the architecture tests and the Liquibase master changelog.
- In an existing project it writes only the hexforge files and prints the pom fragment.
- In both cases it generates a minimal `security` module: `AuthenticatedUser(UUID id, Set<Role> roles)` with `isOwner(UUID)` and `isAdmin()`, a `Role` enum, `ModuleAccessRules` and a `SecurityFilterChain` that applies every `ModuleAccessRules` bean. `securityPrincipal` defaults to that `AuthenticatedUser`.
- Authentication itself (JWT, sessions, OAuth2) is not part of the kernel; it is plugged in by the user or by a future kit.

## Consequences
+ `init` + `generate` + `mvn verify` works on a blank machine.
+ Projects with their own security keep it: they point `securityPrincipal` at their type.
- More files owned by `init` (still create-only, ADR-0004).
