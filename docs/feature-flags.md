# Feature Flags

Feature flags are defined on the backend via SmallRye Config `@ConfigMapping` and read on the frontend via `GET /api/config`. The backend is the source of truth — never duplicate a flag in frontend `.env`.

## Why backend-owned flags

- **Single source of truth.** Toggle once, UI + behavior update together.
- **No redeploy.** Restart the backend with a different `application.properties` value; the frontend re-fetches `/api/config` on reload.
- **Security.** Client cannot forge a flag; the server enforces its own gate.

## End-to-end walkthrough: adding a `watermark` flag

Assume we want to add a visible `CONFIDENTIAL` watermark when enabled.

### 1. Backend property

In `backend/src/main/resources/application.properties`:

```properties
app.features.watermark.enabled=false
```

Already present in this repo as a placeholder. Default remains `false`.

### 2. Backend type-safe accessor

In `backend/src/main/java/com/codebiz/pdfesig/config/FeatureFlags.java`, the nested interface already exists:

```java
interface Watermark {
    @WithDefault("false")
    boolean enabled();
}
```

No change needed. New flags follow the same pattern.

### 3. Use the flag in a Handler or infrastructure class

```java
if (flags.features().watermark().enabled()) {
    // draw watermark
}
```

### 4. Expose to the frontend

In `backend/src/main/java/com/codebiz/pdfesig/adapter/rest/config/ConfigResource.java`:

```java
features.put("watermark", flags.features().watermark().enabled());
```

Already exposed in this repo. New flags: add one line here.

### 5. Frontend type

`frontend/src/app/contexts/FeatureFlagsContext.tsx` already includes `watermark: boolean` in `PublicConfig['features']`. Add new fields here.

### 6. Gate the UI

```tsx
const { config } = useFeatureFlags();
if (config?.features.watermark) {
  // render watermark-related UI
}
```

### 7. Test

- Backend: create a `@TestProfile` that overrides the flag and assert behavior.
- Frontend: mock `GET /api/config` in Vitest via MSW.
- E2E: verify the UI reacts when the backend serves a different config.

### 8. Document

Add the flag to `docs/configuration.md`. Done.

## Per-environment overrides

Use Quarkus profiles. `application.properties`:

```properties
app.features.manual-plot.enabled=true
%prod.app.features.manual-plot.enabled=false
%test.app.features.manual-plot.enabled=true
```

Start with `./mvnw quarkus:dev -Dquarkus.profile=prod` to pick up `%prod` overrides.

## Why not Unleash / FF4j / LaunchDarkly?

Out of scope for this POC. For a real service, replace `FeatureFlags` with a client of a managed flag service; the injection pattern stays identical (`@Inject FeatureFlags flags;`), only the implementation changes.
