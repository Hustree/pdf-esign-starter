# Architecture

## Overview

pdf-esign-reference is a small service for stamping a signature image onto a PDF, returning the signed bytes. It is implemented as two deployables: a Quarkus backend that does the PDF work, and a React frontend that collects inputs. Both sides are strictly typed end-to-end; the backend exposes JSON + binary responses under an `ApiResponse<T>` envelope, and the frontend mirrors the contract via Zod schemas.

## Backend layer diagram

```mermaid
flowchart TB
    A[Client HTTP request] --> R["adapter/rest<br/>SignPdfResource"]
    R --> H["application/sign<br/>SignPdfCommandHandler"]
    H --> F["config/FeatureFlags"]
    H --> S["infrastructure/pdf<br/>PdfBoxSigner"]
    H --> A2["infrastructure/audit<br/>AuditRepository"]
    S --> D["domain/model<br/>domain/exceptions"]
    R --> D
    H --> D
```

Dependency rules — strictly enforced:

| From | May import | Must not import |
|---|---|---|
| `adapter/rest` | `application`, `domain` | `infrastructure` directly |
| `application` | `domain`, `infrastructure` | `adapter` |
| `domain` | (nothing) | anything |
| `infrastructure` | `domain` | `adapter`, `application` |

## Sign-PDF sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant R as SignPdfResource
    participant H as SignPdfCommandHandler
    participant F as FeatureFlags
    participant P as PdfBoxSigner
    participant A as AuditRepository

    C->>R: POST /api/sign (multipart)
    R->>R: Bind DTO, validate<br/>Build SignPdfCommand
    R->>H: handle(cmd) -> Uni<HandlerResult<Response>>
    H->>F: manualPlot.enabled?
    alt disabled + mode=MANUAL
        H-->>R: Failure(FEATURE_DISABLED, FORBIDDEN)
    else enabled
        H->>P: sign(cmd) -> Uni<SignedPdf>
        P->>P: magic-byte validate
        P->>P: render overlay, draw image<br/>clamp manual coords
        P-->>H: SignedPdf
        H->>A: persist(AuditEntry)
        A-->>H: void
        H-->>R: Success(SignPdfResponse)
    end
    R-->>C: 200 application/pdf + Content-Disposition<br/>or 4xx ApiResponse JSON
```

## Frontend data flow

`SignForm` (React Hook Form + Zod resolver) -> `signService.signPdf(req)` -> configured axios instance -> `POST /api/sign` -> receives `Blob` -> triggers browser download. Feature flags come from `FeatureFlagsContext`, which fetches `GET /api/config` on mount.

## Error envelope

Every JSON error response follows:

```json
{
  "data": null,
  "error": { "code": "INVALID_PDF", "message": "Uploaded file is not a PDF" }
}
```

Error codes are defined once in `SignPdfCommandHandler` + `GlobalExceptionMapper` and surfaced to the frontend as typed `ApiRequestError`. Adding a new error code requires updating both sides plus `docs/api.md`.

## Why these choices

See `docs/adr/` — each non-obvious decision has an ADR explaining context, decision, consequences, and alternatives considered.
