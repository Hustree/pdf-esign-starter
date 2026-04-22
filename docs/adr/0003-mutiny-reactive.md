# ADR 0003: Mutiny `Uni<T>` reactive chains

**Status:** Accepted
**Date:** 2026-04-22

## Context

Quarkus supports both blocking (`Response`) and reactive (`Uni<Response>`) endpoint styles. The reactive style is the Quarkus default for new services and scales better under I/O load.

## Decision

All Resources return `Uni<Response>`. All CommandHandlers return `Uni<HandlerResult<T>>`. PDF signing, audit persistence, and any future I/O run inside the reactive chain.

## Consequences

- **Positive.** Uniform return type; `BaseResource` can pattern-match on the sealed `HandlerResult`. Future introduction of genuine async I/O (e.g., a DB audit sink) requires no code-shape change.
- **Negative.** Mutiny chains are less readable than blocking code for new Java engineers. We mitigate this by:
  1. Keeping chains shallow (`.chain(...)` + `.onFailure(X).recoverWithItem(...)`)
  2. Documenting the pattern in `backend/CLAUDE.md`
  3. Preferring `.chain(lambda -> unary return)` over deep nested `.onItem().transformToUni()` ladders.
- **Practical.** Tests call `.await().indefinitely()` to block for assertions — acceptable in JUnit context.

## Alternatives considered

1. Blocking `Response` everywhere. Rejected — clashes with PSSLAI standards and modern Quarkus idiom.
2. CompletionStage / CompletableFuture. Rejected — Mutiny is the Quarkus-native reactive type and has richer operators for error recovery.
