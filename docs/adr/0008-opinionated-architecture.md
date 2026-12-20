# ADR-0008: One opinionated architecture

- Status: accepted (2026-12-20)

## Decision
Only the hexagonal modular monolith layout (`domain`, `application/{port/in,port/out,service}`, `infrastructure/adapter/{in,out}`) is supported. Configurable: base package, module name, Java version, security principal type, kits.

## Consequences
+ Fewer templates and test combinations; the standard is the product.
- Not usable for other architectures, on purpose.
