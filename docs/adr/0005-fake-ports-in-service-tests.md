# ADR-0005: Generated CRUD service tests use in-memory fake ports

- Status: accepted (2026-12-20)

## Context
TrainFyre's service tests mock output ports with Mockito and verify with `ArgumentCaptor`. Interaction tests break when the implementation is refactored, and a generated interaction test mostly restates the generated code.

## Decision
Generate an `InMemory<Port>` fixture per secondary port and assert state ("after create, the port contains the aggregate"). Logic tests written later may use Mockito if the author prefers.

## Consequences
+ Tests survive refactors and verify behaviour.
- One extra generated fixture per port; it differs from TrainFyre's current convention (documented in GENERATED_CODE.md).
