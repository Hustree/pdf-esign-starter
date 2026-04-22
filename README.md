# pdf-esign-reference

> Reference implementation of a PDF e-signature service — Quarkus + React — designed to be read and extended by humans **and** AI agents.

[![Backend CI](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/backend-ci.yml)
[![Frontend CI](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/frontend-ci.yml/badge.svg)](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/frontend-ci.yml)
[![CodeQL](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/codeql.yml/badge.svg)](https://github.com/joshuabascos/pdf-esign-reference/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

## What this is

A small, opinionated reference implementation of a PDF e-signature service. Upload a PDF plus a signature image; the backend stamps the signature at either a preset or a manually-plotted position and returns the signed PDF. The project is designed as a **coding-standards exemplar** — hexagonal architecture, feature flags, audit logging, strict typing end-to-end — small enough that an AI agent can model the entire codebase in context.

## Stack

| Layer | Tech |
|---|---|
| Backend | Java 21, Quarkus 3, Apache PDFBox 3, Mutiny (reactive), SmallRye Config, JUnit 5, Mockito, REST-Assured |
| Frontend | React 19, TypeScript 5, Vite 6, Tailwind 4, Zod, React Hook Form, axios, pdf.js, Vitest, Playwright |
| CI | GitHub Actions, JaCoCo (backend coverage), OWASP dependency-check, CodeQL, Dependabot |

## Quick start

```bash
git clone https://github.com/joshuabascos/pdf-esign-reference.git
cd pdf-esign-reference
./scripts/dev.sh
```

Then open http://localhost:5173.

- Backend alone: `cd backend && ./mvnw quarkus:dev` → http://localhost:8081
- Frontend alone: `cd frontend && npm install && npm run dev` → http://localhost:5173

## Features

- **Auto or manual signature placement.** Auto places at bottom-left/right; manual uses normalized drag-and-drop coordinates, clamped to page bounds.
- **Multi-page targeting.** Sign a specific page, last page, or a list of pages.
- **Feature flags.** Every major capability has an `@ConfigMapping` flag; `GET /api/config` exposes them to the frontend so UI gates react to backend config without a rebuild.
- **Audit logging.** Each signing event writes a JSON-line audit record (user, timestamp, code, page, mode, coords).
- **Security hygiene.** Magic-byte MIME validation, CRLF-safe log sanitizer, security headers by default, OWASP dep-check in CI, CodeQL scanning.

## Repo layout

```
pdf-esign-reference/
├── backend/          Quarkus + PDFBox service
├── frontend/         Vite + React + TS app
├── docs/             Architecture, config, API reference, ADRs, glossary
├── examples/         Fixtures + sample HTTP requests
├── scripts/dev.sh    Run backend + frontend concurrently
├── CLAUDE.md         Agent orientation (root)
├── LICENSE           MIT
└── .github/          CI workflows, Dependabot, templates
```

## Documentation

- [Architecture](docs/architecture.md) — layers, dependency rules, sequence diagram
- [Getting Started](docs/getting-started.md) — setup, dev loop, troubleshooting
- [Configuration](docs/configuration.md) — every knob, default, effect
- [Feature Flags](docs/feature-flags.md) — how to add, toggle, and consume flags
- [API Reference](docs/api.md) — endpoints with example requests/responses
- [Glossary](docs/glossary.md) — domain terms
- [ADRs](docs/adr/) — Architecture Decision Records

## For AI agents

Start with [`CLAUDE.md`](CLAUDE.md). Each major directory (`backend/`, `frontend/`) has its own `CLAUDE.md` with local conventions.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Commits follow Conventional Commits. All PRs require green CI.

## Security

Vulnerabilities: see [SECURITY.md](SECURITY.md).

## License

MIT — see [LICENSE](LICENSE).
