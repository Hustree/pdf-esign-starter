# ADR 0001: Hexagonal Package Layout

**Status:** Accepted
**Date:** 2026-04-22

## Context

A Spring-style `controller/service/repository` layout puts HTTP, business logic, and persistence in sibling packages. That works, but it gives no help enforcing that business logic stays pure or that persistence can be swapped. We want adoption as a standard by teams that will extend this POC; the layer rules should be self-evident from the file tree.

## Decision

Adopt a four-package hexagonal layout:

- `adapter/rest` — HTTP concerns only (routing, DTOs, envelope)
- `application` — use cases (Command record + CommandHandler)
- `domain` — pure model (enums, records, exceptions), no framework imports
- `infrastructure` — library adapters (PDFBox, file I/O, loggers)

Plus `config` for `@ConfigMapping` bundles.

## Consequences

- **Positive.** New engineers can tell at a glance which imports are allowed. `domain` has no `@Inject`, no `javax.*`, no `io.quarkus.*` — it's plain Java. Swapping `PdfBoxSigner` for `ITextSigner` would be a single-file change in `infrastructure`.
- **Negative.** More packages than a flat layout; initial scaffolding takes longer. New devs learning the pattern need a 10-minute orientation (see `backend/CLAUDE.md`).
- **Enforcement.** For now, by convention + code review. Future: ArchUnit tests to fail the build on cross-layer imports.

## Alternatives considered

1. Spring-style (`controller/service/repository`) — rejected; no enforcement of purity.
2. Feature-first layout (`sign/`, `audit/` with all layers per feature) — rejected; harder to see the architectural rules at the top level. Revisit if the POC grows to 10+ features.
