# Glossary

| Term | Definition |
|---|---|
| **AUTO mode** | Signature placement at a preset corner (`LEFT`/`RIGHT`) near the bottom of the page, with a fixed Y offset (`80px`) and X margin (`40px`). |
| **MANUAL mode / Manual Plot** | User supplies normalized `(x, y)` coordinates in `[0, 1]` per page; the backend converts to PDF units and clamps within page bounds. |
| **Audit entry** | Immutable record of one signing event: unique code, user name, timestamp, mode, size, optional coordinates, pages signed. Emitted on every successful sign. |
| **ApiResponse envelope** | JSON response shape `{data: T or null, error: {code, message} or null}`. Exactly one of `data`/`error` is non-null. |
| **Command / Handler** | Pattern used in `application/`. A `Command` is an immutable input record; the `Handler` is the class with `handle(cmd) -> Uni<HandlerResult<T>>`. |
| **Feature flag** | Boolean or small-config value sourced from `application.properties` and exposed via `FeatureFlags` `@ConfigMapping`. |
| **Handler result** | Sealed `HandlerResult<T> = Success<T> | Failure(code, category)`. Expected failures live here; exceptions are reserved for genuine errors. |
| **Hexagonal layers** | Four packages: `adapter/rest`, `application`, `domain`, `infrastructure`. Dependencies flow inward (adapter->application->domain) and infrastructure implements interfaces declared in application/domain. |
| **Log sanitizer** | `LogSanitizer.sanitize(value)` — strips control characters and caps length before emitting user input to a log. Prevents CRLF injection. |
| **Magic-byte validation** | Verifying a file's type by its leading bytes (e.g. `%PDF-` for PDFs) rather than the `Content-Type` header. Headers lie; magic bytes don't. |
| **Mutiny `Uni<T>`** | Reactive "promise" from Quarkus. `Uni<Response>` is the standard return type for REST methods. |
| **Normalized coordinates** | `(x, y)` in `[0, 1]` relative to page width/height. Backend converts to absolute PDF coordinates and clamps. |
| **PDFBox origin** | Bottom-left. `y=0` is the bottom of the page. The frontend inverts Y for UI drag feel and the backend inverts back when rendering. |
| **Plot canvas** | The `ManualPlotCanvas` React component that renders a single PDF page via pdf.js and lets the user drag the signature overlay. |
| **Signature size preset** | `SMALL` / `MEDIUM` / `LARGE`. Pixel dimensions configured per preset in `application.properties`. |
| **Unique code** | Server-generated UUID stamped into the text overlay of every signature and written to the audit log. |
