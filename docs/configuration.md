# Configuration

Every backend knob lives in `backend/src/main/resources/application.properties` and is type-checked via `FeatureFlags` (`backend/src/main/java/com/codebiz/pdfesig/config/FeatureFlags.java`). Frontend env vars live in `frontend/.env.example`.

## Backend — feature flags (Tier 1 — boolean kill switches)

| Property | Default | Effect |
|---|---|---|
| `app.features.manual-plot.enabled` | `true` | When `false`, `mode=MANUAL` requests return HTTP 403 `FEATURE_DISABLED`. UI hides Manual Plot button. |
| `app.features.audit.persist` | `false` | When `true`, audit entries are persisted to the configured sink (currently file-based). |
| `app.features.watermark.enabled` | `false` | Reserved for a watermark overlay feature (not yet implemented). |
| `app.features.border.enabled` | `true` | When `true`, a thin border is drawn around the signature on the output PDF. |

## Backend — customization knobs (Tier 2 — values)

| Property | Default | Effect |
|---|---|---|
| `app.signature.size.small.width` | `80` | Pixel width for SMALL size preset |
| `app.signature.size.small.height` | `40` | Pixel height for SMALL |
| `app.signature.size.medium.width` | `120` | Pixel width for MEDIUM |
| `app.signature.size.medium.height` | `60` | Pixel height for MEDIUM |
| `app.signature.size.large.width` | `180` | Pixel width for LARGE |
| `app.signature.size.large.height` | `90` | Pixel height for LARGE |
| `app.signature.text-format` | `Signed by ${name} \| ${date} \| Code: ${code}` | Text overlay template. `${name}`/`${date}`/`${code}` are substituted at render time. |
| `app.signature.date-format` | `yyyy-MM-dd'T'HH:mm:ss'Z'` | `DateTimeFormatter` pattern used in overlay |
| `app.signature.default-position` | `RIGHT` | Default auto-position (`LEFT` or `RIGHT`) |
| `app.pdf.max-size-mb` | `10` | Max upload size for the PDF |
| `app.signature-image.max-size-mb` | `2` | Max upload size for the signature image |
| `app.cors.allowed-origins` | `http://localhost:5173` | Comma-separated CORS allowlist. **Never set to `*` in prod.** |
| `app.audit.file-path` | `logs/audit.log` | Path for audit JSON-line log (when `persist=true` or as a fallback) |

## Profile overrides

| Profile | Notes |
|---|---|
| `%dev` | Adds `http://localhost:3000` to CORS; DEBUG logging for `com.codebiz` |
| `%test` | Forces `manual-plot.enabled=true`, `audit.persist=false` for deterministic tests |
| (default / `%prod`) | Values above as-is |

Activate a profile: `./mvnw quarkus:dev -Dquarkus.profile=prod`

## Frontend env

| Env var | Default | Effect |
|---|---|---|
| `VITE_API_URL` | `http://localhost:8081` | Base URL for backend API calls |

Frontend reads **feature flags from the backend** via `GET /api/config` at boot. Do not duplicate flags in `.env` — use `useFeatureFlags()` to read them.

## Exposing a flag to the frontend

The `/api/config` endpoint returns a curated subset of `FeatureFlags` — only non-sensitive fields. To expose a new flag:

1. Add it to `application.properties` + `FeatureFlags.java`.
2. Edit `ConfigResource.get()` to add it to the `features` map.
3. Update the `PublicConfig` TypeScript type in `frontend/src/app/contexts/FeatureFlagsContext.tsx`.
4. Document in this file.

## Not exposed via `/api/config` (security)

- `app.audit.file-path` — internal path
- `app.cors.allowed-origins` — server-side enforcement only
- Upload limits are exposed under `limits` (they're not secrets).
