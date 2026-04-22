# ADR 0002: Command / Handler for use cases

**Status:** Accepted
**Date:** 2026-04-22

## Context

Quarkus resources can directly call services that do everything. That makes the Resource a de-facto orchestrator and tangles HTTP concerns with business logic.

## Decision

Every use case is represented by two types:

1. A **Command** (Java record) — immutable input, built by the Resource from the DTO.
2. A **CommandHandler** class annotated `@ApplicationScoped`, with one public method: `handle(Command) -> Uni<HandlerResult<Response>>`.

Resources become thin: bind DTO -> Command, call handler, map result to `Response` via `BaseResource.toJsonResponse` / `toBinaryResponse`.

## Consequences

- **Positive.** Handlers are unit-testable with pure Mockito — no `@QuarkusTest` needed for most branches. The Command record freezes the input shape; schema changes are visible at a single point.
- **Positive.** Failure modes are expressed in the return type (`HandlerResult.Failure`), not exceptions. Exceptions stay for truly unexpected errors.
- **Negative.** More classes per use case. For a trivial endpoint this is overkill; for anything with feature flags, audit logging, or multiple failure modes it pays back quickly.

## Alternatives considered

1. Fat services (Resource calls `Service` that does everything). Rejected — breaks the test pyramid; Resources become hard to unit-test.
2. CQRS with Command + Query split. Rejected as overkill for this POC; Commands carry Query semantics fine at this scale.
