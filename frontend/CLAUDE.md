# Frontend — Agent Orientation

Vite + React 19 + TypeScript + Tailwind 4 + Zod + React Hook Form + axios + Playwright. Read this file first before editing.

## How to run

```bash
npm install           # once
npm run dev           # :5173 — requires backend running on :8081
npm run build         # typecheck + production bundle
npm run lint          # ESLint flat v9
npm run test          # Vitest unit tests
npm run e2e           # Playwright (spins up backend + frontend automatically)
```

## Folder map

```
frontend/
├── index.html
├── vite.config.ts
├── tsconfig.json
├── eslint.config.js
├── tailwind.config.ts      (via @theme in globals.css; Tailwind 4 uses CSS-first config)
├── .env.example            VITE_API_URL=http://localhost:8081
├── src/
│   ├── main.tsx            entry → mounts <App/>
│   ├── App.tsx             providers + <Shell/> with <SignForm/>
│   ├── app/contexts/
│   │   ├── LoadingContext.tsx       ref-counted spinner listener
│   │   └── FeatureFlagsContext.tsx  fetches GET /api/config at boot
│   ├── api/
│   │   └── signService.ts           POST /api/sign → Blob
│   ├── types/api.ts                 ApiResponse<T>, ApiError, ApiRequestError
│   ├── schemas/sign.ts              Zod SignPdfRequestSchema + enums
│   ├── hooks/
│   │   ├── useFeatureFlags.ts       re-export
│   │   └── useManualPlot.ts         normalized coord state + clamp
│   ├── components/
│   │   ├── ui/                      Button, Input, FileUpload, Toast
│   │   └── sign/                    SignForm, ManualPlotCanvas, SignatureSizeSelector
│   ├── utils/
│   │   ├── axios.ts                 configured axios instance + interceptors
│   │   ├── clsx.ts                  cn() helper
│   │   └── features.ts              envFlag() for VITE_FEATURE_*
│   ├── styles/globals.css
│   └── test/setup.ts                jest-dom for Vitest
└── e2e/
    ├── sign-auto.spec.ts
    └── sign-manual-plot.spec.ts
```

## Conventions

- **Zod-first:** Every form + every API response uses a Zod schema in `src/schemas/`. Types are inferred via `z.infer`, never declared twice.
- **Axios-first:** Never call `fetch()` directly. Use the configured `api` instance from `src/utils/axios.ts`. All endpoints live in `src/api/*Service.ts`.
- **Tailwind-only:** No CSS modules, no inline `style={{}}` for anything other than computed positions. Class names composed via `cn()`.
- **Feature-flag-gated UI:** Query the backend via `useFeatureFlags()` — never hard-code feature toggles. Flags come from `GET /api/config`, not env vars. `.env` env vars are for endpoint URLs only.
- **Accessibility:** Every interactive element has an accessible label. Focus styles are visible (`focus-visible:outline-...`). Don't remove them.

## Adding a new endpoint + view

1. Add a Zod schema to `src/schemas/<name>.ts`. Infer request + response types.
2. Add an API function in `src/api/<name>Service.ts` that uses `api.post/get` and is typed end-to-end.
3. Add any hooks to `src/hooks/use<Name>.ts`.
4. Add React Hook Form + components under `src/components/<domain>/`.
5. Vitest hook tests; Playwright E2E for the user flow.

## Adding a feature flag

The backend owns flags. The frontend **reads** them via `useFeatureFlags()`:

```tsx
const { config } = useFeatureFlags();
if (config?.features.myFlag) { ... }
```

Never duplicate the flag in `.env`. The single source of truth is `GET /api/config`.

## PDF preview gotcha

`pdfjs-dist` needs its worker URL configured. We use Vite's `?url` import:

```ts
import pdfjsWorker from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
pdfjs.GlobalWorkerOptions.workerSrc = pdfjsWorker;
```

The `ManualPlotCanvas` y-axis is **inverted** relative to the browser so UI drags feel natural — top of the preview = top of the page. PDFBox on the backend uses bottom-left origin, so the backend side inverts back.

## Testing conventions

- **Vitest** (unit): colocated `*.test.ts` next to the code. Hooks via `@testing-library/react`'s `renderHook`.
- **Playwright** (E2E): `e2e/*.spec.ts`. Tests spin up backend + frontend via `webServer` in `playwright.config.ts`.
- `data-testid` is preferred over CSS selectors for E2E stability.

## Do not edit

- `vite.config.ts` — dep bumps OK; plugin changes go through an ADR.
- `src/utils/axios.ts` — any new interceptor behavior must be documented here.
