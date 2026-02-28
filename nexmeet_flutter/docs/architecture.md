# NexMeet Advanced Architecture

## Layers

- `screens/`: UI widgets and user interactions only.
- `providers/`: Riverpod state orchestration and side-effect control.
- `services/`: Firebase/network/data access logic.
- `models/`: immutable app/domain models.
- `core/`: app-wide infrastructure (`bootstrap`, `config`, `observability`, `router`, `theme`).

## Startup Flow

1. `main.dart` calls `bootstrap()`.
2. `bootstrap()` initializes Firebase.
3. Global Flutter/platform/zone error handlers are attached.
4. App runs under `ProviderScope` with `AppRiverpodObserver` for diagnostics.

## Environment Strategy

`FLAVOR` is set via `--dart-define`:

- `dev`
- `staging`
- `prod`

Behavior toggles (like verbose logs) are controlled through `AppEnvironment`.

## Feature Flags

Runtime flags are injected via `--dart-define` and read from `core/config/feature_flags.dart`.

- `ENABLE_DIAGNOSTICS_BADGE`
- `ENABLE_OFFLINE_BANNER`

Flags allow phased rollout without branching app code per release.

## Offline-First Feed

- First feed page is cached locally.
- On network failure, app falls back to cached page.
- UI marks cached mode in the feed and via top offline banner.

This keeps the app usable during transient connectivity outages.

## Quality Gates

- Static analysis must pass.
- Unit tests must pass.
- Debug APK build must succeed in CI.
- Feed cache/feature-flag tests should pass before release promotion.

