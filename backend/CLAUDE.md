# Backend — Agent Orientation

Quarkus 3 + Java 21 + PDFBox 3. Hexagonal layout. Read this file first before editing.

## How to run

```bash
./mvnw quarkus:dev           # hot reload on :8081
./mvnw test                  # unit tests
./mvnw verify                # unit + integration + coverage + OWASP check
./mvnw package -DskipTests   # build jar
```

## Package map — where things live

```
com.codebiz.pdfesig
├── adapter/rest/            HTTP layer — Resources, DTOs, envelope, exception mapper
│   ├── ApiResponse, ApiError       envelope records
│   ├── BaseResource                Uni<HandlerResult<T>> → Uni<Response>
│   ├── GlobalExceptionMapper       safety net for unhandled exceptions
│   ├── sign/
│   │   ├── SignPdfResource         @Path("/api/sign") POST
│   │   └── dto/SignPdfRequest      multipart form binding
│   └── config/
│       ├── ConfigResource          @Path("/api/config") GET — public-safe flag view
│       └── dto/PublicConfigResponse
├── application/             Use cases — commands + handlers
│   ├── common/
│   │   ├── HandlerResult<T>        sealed: Success<T> | Failure
│   │   └── ErrorCategory           maps to HTTP status
│   └── sign/
│       ├── SignPdfCommand          immutable input record
│       ├── SignPdfCommandHandler   business logic + orchestration
│       └── SignPdfResponse         output record
├── domain/                  Pure model — no Quarkus, no deps
│   ├── model/                      enums + records (SignatureMode, etc.)
│   ├── audit/AuditEntry            audit record
│   └── exceptions/                 InvalidPdf, OutOfBounds, FeatureDisabled, ...
├── infrastructure/          Library adapters
│   ├── pdf/                        PdfBoxSigner, SignatureOverlayRenderer, FileTypeValidator, SignedPdf
│   ├── audit/                      AuditRepository (iface) + File/InMemory impls
│   └── logging/LogSanitizer        log-injection prevention
└── config/FeatureFlags      @ConfigMapping bundle for all app.* properties
```

## Dependency rules

- `adapter` → may import `application`, `domain`. Not `infrastructure` directly.
- `application` → may import `domain`, `infrastructure`.
- `domain` → imports nothing from this project. Pure Java.
- `infrastructure` → may import `domain`. Not `adapter` or `application`.
- `config` → imports nothing from this project (except `domain.model.SignaturePosition` for enum binding).

If you violate this, the layer boundary is broken — fix by refactoring the import.

## Adding a new use case (worked pattern)

1. Add a Command record to `application/<domain>/<Name>Command.java`.
2. Add a Response record to `application/<domain>/<Name>Response.java`.
3. Add a Handler class: `application/<domain>/<Name>CommandHandler.java`
   - `@ApplicationScoped`
   - `@Inject` dependencies via constructor
   - `public Uni<HandlerResult<Response>> handle(Command cmd)`
   - Feature-flag check first, then delegate, then audit on success, `.onFailure(...)` recover.
4. Unit test the handler: `application/<domain>/<Name>CommandHandlerTest.java`
   - Mockito mocks for every dep; `InMemoryAuditRepository` for audit
   - One `@Test` per branch (happy path + each failure)
5. Add a Resource in `adapter/rest/<domain>/<Name>Resource.java`
   - Extends `BaseResource`
   - Binds DTO → Command, calls handler, returns `toJsonResponse` or `toBinaryResponse`
6. Add an integration test: `adapter/rest/<domain>/<Name>ResourceIT.java`
   - `@QuarkusTest` + REST-Assured + real fixtures in `../examples/`

## Adding a feature flag

1. Add the property to `application.properties` under `app.features.<name>.enabled`.
2. Add the typed accessor to `config/FeatureFlags.java` (see existing flags for shape).
3. Inject `FeatureFlags` where needed; check `flags.features().xxx().enabled()` before acting.
4. Expose in `ConfigResource.get()` so the frontend can read it via `GET /api/config`.
5. Document in `docs/configuration.md` and `docs/feature-flags.md` (both in the root `docs/` folder, written in Plan 3).
6. Add a test that flips the flag via `@TestProfile` and asserts behavior changes.

## Logging conventions

- Declare: `private static final Logger LOG = Logger.getLogger(ClassName.class);`
- Always `LogSanitizer.sanitize(userInput)` before logging caller-provided strings.
- Levels: `infof` for normal flow, `debugf` for dev debugging, `errorf` for unexpected failures.

## Test conventions

- Naming: `method_scenario_expectedResult` (e.g. `handle_manualModeDisabled_returnsForbidden`).
- `@BeforeEach` for setup; Mockito `mock()` + `when()/verify()`.
- REST-Assured for integration: `@QuarkusTest` class + `given().multiPart(...).when().post(...).then()...`
- Coverage gate: ≥ 80% on `application.*` and `infrastructure.pdf.*` (enforced by JaCoCo in `./mvnw verify`).

## PDFBox gotchas

- Coordinate origin is **bottom-left**, not top-left. A manual `y=0.0` places the signature at the bottom of the page.
- Multi-page: `doc.getPage(idx)` is zero-indexed.
- `PDPageContentStream` must be in `AppendMode.APPEND` to avoid clobbering existing content.
- Never commit a PDF to the repo that doesn't parse via `Loader.loadPDF(bytes)` — the test fixtures in `../examples/` are verified known-good.

## SmallRye Config gotcha

- Property values containing `${...}` placeholders are interpreted as property expansion references. If you need a literal `${x}` in a value (e.g. a text template), escape with `$${x}` in `application.properties`. The `@WithDefault` annotation in `FeatureFlags.java` should mirror the same escaping.

## Files you should not edit without a good reason

- `pom.xml` — dep version bumps are fine, but structural changes (new plugins, packaging) should go through an ADR.
- `application.properties` — adding a property is fine, renaming one is a breaking change.
- `BaseResource.java` — used by every Resource. Add methods, don't modify existing ones without migration.
