# pdf-esign-reference — Agent Orientation (root)

You're looking at a Quarkus + React reference implementation of a PDF e-signature service. This file is the entry point for any AI agent — read it before exploring.

## First-principle goals

1. **AI-readable first.** Every path is predictable; every decision is documented in `docs/adr/` or a local `CLAUDE.md`; every contract is typed (Java records <-> Zod schemas).
2. **Hexagonal backend.** `adapter/rest` -> `application` -> `domain`; `infrastructure` implements domain interfaces. Strict one-way dependencies.
3. **Feature-flag driven.** Every major capability sits behind an `@ConfigMapping` flag on the backend. The frontend queries `GET /api/config` at boot.
4. **Conventional Commits.** `feat/fix/chore/docs/build/test/refactor(scope): message`.

## How to run

```bash
./scripts/dev.sh               # runs backend + frontend concurrently
```

Or individually:

```bash
cd backend && ./mvnw quarkus:dev    # :8081
cd frontend && npm install && npm run dev    # :5173
```

Tests:
```bash
cd backend && ./mvnw verify         # unit + IT + coverage + OWASP
cd frontend && npm run test         # Vitest
cd frontend && npm run e2e          # Playwright (spins up both servers)
```

## Where things live

- **`backend/CLAUDE.md`** — backend-specific conventions (layer rules, Command/Handler, Mutiny, PDFBox gotchas)
- **`frontend/CLAUDE.md`** — frontend-specific conventions (Zod-first, axios-first, Tailwind, flag-gated UI)
- **`docs/architecture.md`** — system overview with mermaid diagrams
- **`docs/configuration.md`** — every config knob documented
- **`docs/feature-flags.md`** — end-to-end walkthrough for adding a flag
- **`docs/api.md`** — endpoint reference with JSON examples
- **`docs/adr/`** — decision records explaining *why* non-obvious choices were made
- **`examples/`** — sample PDF + signature + `.http` request files

## Adding a feature

1. Backend:
   - Domain types -> `backend/src/main/java/com/codebiz/pdfesig/domain/`
   - Command + Handler -> `application/<feature>/`
   - PDFBox/IO work -> `infrastructure/`
   - Resource -> `adapter/rest/<feature>/`
   - Config -> add to `config/FeatureFlags.java` + `application.properties`
   - Tests: unit per Handler, IT per Resource
2. Frontend:
   - Zod schema -> `src/schemas/`
   - API call -> `src/api/<name>Service.ts`
   - UI -> `src/components/<feature>/`
   - Gate on `useFeatureFlags()` if flag-controlled
3. Docs:
   - Update `docs/api.md`, `docs/configuration.md`, `docs/feature-flags.md`
   - Add an ADR to `docs/adr/` if the choice is non-obvious

## Adding a feature flag (fastest path)

1. `backend/src/main/resources/application.properties` -> `app.features.<name>.enabled=<default>`
2. `backend/src/main/java/com/codebiz/pdfesig/config/FeatureFlags.java` -> add a nested interface with `@WithDefault`
3. `ConfigResource.get()` -> expose it in the map
4. Frontend: `useFeatureFlags()` -> `config?.features.<name>` — gate UI
5. `docs/configuration.md` + `docs/feature-flags.md` -> document

## What not to do

- Don't import across hexagonal layers in the wrong direction (see `backend/CLAUDE.md` for the rules).
- Don't duplicate flags between backend properties and frontend `.env`. The backend is the source of truth; the frontend reads via `/api/config`.
- Don't remove `LogSanitizer.sanitize()` calls before logging user input.
- Don't skip magic-byte validation on file uploads.
