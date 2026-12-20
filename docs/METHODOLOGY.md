# Methodology: explore, scaffold, TDD

A macro cycle per module. It keeps everything of a TDD workflow and removes the structural typing.

```
 Phase 1: Explore & plan          Phase 2: Scaffold              Phase 3: TDD
 (AI-assisted, light)             (hexforge, deterministic)      (human + AI)
 ─────────────────────            ─────────────────────────      ─────────────────────────
 research the domain      ──►     hexforge generate        ──►   red tests for each rule
 decide responsibilities          users.hexforge.yaml            implement until green
 write users.hexforge.yaml        commit: chore(users):          refactor + Javadoc of the
 review it (human)                  scaffold module              non-obvious decisions
                                  CI green (arch + CRUD tests)   CI + Sonar quality gate
```

## Phase 1: explore and plan

Goal: decide what the module is before any code exists. Time-box it (hours, not days).

Questions to answer (checklist):

1. **Domain fidelity.** Which real-world concept does the aggregate represent? What are its invariants? What is deliberately left out?
2. **Responsibilities and boundaries.** What does this module own? What does it read from other modules, and through which exposed API or event?
3. **User value.** Which user story does each operation serve? Drop operations without one.
4. **Operations.** List commands (change state) and queries (read state). Mark the ones that are plain CRUD.
5. **Access.** Public, authenticated, admin, owner-or-admin per endpoint.
6. **Persistence and integration.** Which kit per adapter (JPA, S3, events...).
7. **Events.** Which facts does the module publish? Who listens?

Output, committed with the module:

- `<module>.hexforge.yaml`, validated by `hexforge validate`;
- a short `docs/modules/<module>.md` with the answers and the rules to implement in phase 3 (they become the input of the red tests).

The AI helps with research and drafts the YAML; a human reviews and owns the decisions.

## Phase 2: scaffold

```
hexforge validate users.hexforge.yaml
hexforge generate users.hexforge.yaml --dry-run   # shows the file plan
hexforge generate users.hexforge.yaml
./mvnw verify                                     # must be green
git commit -m "chore(users): scaffold module"
```

The scaffold commit is **verified scaffold, not TDD**: the generated CRUD code arrives green with its generated tests. This is honest and documented; TDD applies to the logic written afterwards.

## Phase 3: TDD

Unchanged from the current workflow:

1. Take the rules from `docs/modules/<module>.md`.
2. Write red tests for one rule group, commit `test(<scope>): <rules>`.
3. Implement until green, commit `feat(<scope>): <rules>`.
4. Refactor; add Javadoc where the decision is not obvious.

The generated empty spots tell you where to work:

- domain behaviours declared in the YAML throw `UnsupportedOperationException("hexforge: implement with TDD")`;
- non-CRUD services have that same body;
- logic test classes exist with their fixture and no test methods.

`grep -r "hexforge: implement"` lists the remaining work.

## Growing a module later

MVP: modules are generated once. Later versions add `hexforge add use-case` which creates the new files and inserts into existing ones only at `// hexforge:` markers (see ROADMAP M7).
