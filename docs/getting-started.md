# Getting Started

## Prerequisites

- **Java 21+** — `java --version`
- **Node 20+** — `node --version`
- **Maven** — bundled as `./mvnw` in `backend/`
- **npm** — bundled with Node (or substitute `pnpm`/`yarn`)

Optional:
- **GitHub CLI (`gh`)** — for the publish flow

## Clone and run

```bash
git clone https://github.com/joshuabascos/pdf-esign-reference.git
cd pdf-esign-reference
./scripts/dev.sh
```

The dev script launches the backend (`:8081`) and frontend (`:5173`) concurrently. Open http://localhost:5173 in a browser.

## Individually

### Backend

```bash
cd backend
./mvnw quarkus:dev    # hot-reload dev mode
./mvnw test           # unit tests only
./mvnw verify         # unit + IT + JaCoCo + OWASP dep-check
```

### Frontend

```bash
cd frontend
npm install
npm run dev           # dev server on :5173
npm run build         # typecheck + production bundle
npm run test          # Vitest
npm run e2e           # Playwright (auto-starts backend + frontend)
```

## Configuration

- **Backend** — edit `backend/src/main/resources/application.properties`. Every knob is listed in [`docs/configuration.md`](configuration.md).
- **Frontend** — copy `frontend/.env.example` -> `frontend/.env.local` and adjust `VITE_API_URL` if your backend is not on `:8081`.

## Trying it out

1. Start both servers via `./scripts/dev.sh`.
2. Open http://localhost:5173.
3. Upload a PDF (use `examples/sample-document.pdf`).
4. Upload a signature image (use `examples/sample-signature.png`).
5. Enter a name.
6. Choose **Auto** (preset corner) or **Manual Plot** (drag-and-drop).
7. Click **Sign PDF** — the signed PDF downloads.

## Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| `mvnw: command not found` | Missing execute bit | `chmod +x backend/mvnw` |
| Backend boots but `/api/sign` returns 500 | Fixture PDF not parseable | Use `examples/sample-document.pdf`; PDFBox 3 is strict |
| Frontend shows "Cannot reach server" | Backend not running or CORS | Verify backend on `:8081`; check `quarkus.http.cors.origins` in `application.properties` |
| Manual Plot button missing | Feature flag disabled | `app.features.manual-plot.enabled=true` in backend config, restart backend |
| Playwright fails to install | Missing system deps on Linux | Run `npx playwright install --with-deps chromium` as root or use Docker |
| Port already in use | Another process on 8081/5173 | `lsof -i :8081` / `:5173`, kill offenders, retry |

## Next steps

- Read [`docs/architecture.md`](architecture.md) to understand the layers.
- Read [`docs/feature-flags.md`](feature-flags.md) to add a toggleable feature.
- Read [`docs/api.md`](api.md) for endpoint reference.
