# Contributing

Thanks for the interest. This repo is a reference implementation, but patches are welcome.

## Ground rules

- Be respectful. Disagreements are about code, not people.
- Assume good intent. Ask before rewriting.
- Keep changes focused. Small PRs land faster.

## Workflow

1. Fork the repo.
2. Create a topic branch from `main`: `git checkout -b feat/short-name`.
3. Make your changes. Follow the conventions in the nearest `CLAUDE.md` (root, `backend/`, or `frontend/`).
4. Run the local checks before opening the PR:

   ```bash
   cd backend && ./mvnw verify
   cd ../frontend && npm run lint && npx tsc --noEmit && npm run test && npm run build
   ```

5. Open a PR against `main`. Fill out the PR template.

## Commit messages

Conventional Commits. `type(scope): message`. Types:

- `feat` — new capability
- `fix` — bug fix
- `refactor` — no behavior change
- `docs` — documentation only
- `build` — build system or dependencies
- `test` — tests only
- `ci` — CI config
- `chore` — housekeeping

Scopes: `backend`, `frontend`, `domain`, `adapter`, `application`, `infra`, `config`, `docs`, `ci`. Multiple scopes allowed.

## Scope guidelines

- One topic per PR. A PR adding a feature shouldn't also refactor unrelated code.
- Non-obvious design choices require an ADR under `docs/adr/`.
- New feature flags require updates to `docs/configuration.md` and `docs/feature-flags.md`.
- New endpoints require updates to `docs/api.md`.

## What not to do

- Don't break the hexagonal import rules on the backend. See `backend/CLAUDE.md`.
- Don't duplicate flags between backend config and frontend `.env`. The backend is the source of truth via `GET /api/config`.
- Don't add a secret to the repo. Use `.env.local` (gitignored) for local dev.
- Don't remove `LogSanitizer.sanitize()` or magic-byte validation.
- Don't force-push `main`.

## Review

One approving review is required. Status checks (backend-ci, frontend-ci, codeql) must be green. Maintainer merges after review.

## Releases

Tags follow semantic versioning once the project has a stable public API. Until then, `main` is the only supported branch.
