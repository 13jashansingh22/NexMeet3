# NexMeet Flutter App

Production-ready starter architecture for NexMeet (Instagram-like social app).

## Advanced Foundation Added

- Centralized startup via `lib/core/bootstrap/app_bootstrap.dart`
- Runtime flavor config via `lib/core/config/app_environment.dart`
- Structured logging via `lib/core/observability/app_logger.dart`
- Riverpod error/update observer via `lib/core/observability/riverpod_observer.dart`
- CI pipeline for analyze + tests + debug build via `.github/workflows/nexmeet_flutter_ci.yml`
- Unit tests for flavor behavior in `test/core/config/app_environment_test.dart`

## Advanced Enhancements (Phase 2)

- Feature flags via `--dart-define` in `lib/core/config/feature_flags.dart`
- Global connectivity banner powered by `connectivity_plus`
- Offline-first feed fallback using secure local cache for first page
- Feed UI cache status chip for clear user feedback
- Added tests for feature flags and feed cache serialization

## Current Status

Core foundation + authentication module implemented:

- Flutter + Riverpod + GoRouter architecture
- Firebase initialization in app startup
- Login with email/password
- Google sign-in integration
- Phone OTP flow (send, resend, verify)
- Forgot password screen
- Signup screen
- Account switching list scaffold (multi-account support)
- Home shell with Instagram-style bottom navigation
- Phase 1 Feed foundation complete:
  - infinite pagination
  - algorithm/chronological toggle
  - pull-to-refresh
  - skeleton loading placeholders
  - double-tap like animation stub

## Feature Roadmap

### Core Instagram features

1. Authentication and accounts (completed baseline)
2. Profile system (completed baseline)
3. Feed + engagement (feed baseline complete)
4. Posts + media upload
5. Stories
6. Reels
7. Direct messages
8. Explore and search
9. Notifications

### Advanced and AI features

- AI smart feed ranking
- AI caption and hashtag generation
- Voice-to-post and smart chat replies
- Ghost mode and anonymous posts
- Content moderation and anti-spam
- Creator analytics and monetization

## Folder Structure

```text
lib/
  app.dart
  main.dart
  core/
	router/
	  app_router.dart
	theme/
	  app_theme.dart
  screens/
	auth/
	  login_screen.dart
	home/
	  home_screen.dart
  services/
	auth_service.dart
  models/
	app_user.dart
  utils/
	validators.dart
  widgets/
	common/
	  section_title.dart
```

## Run

```bash
flutter pub get
flutter run
```

Run with a specific flavor:

```bash
flutter run --dart-define=FLAVOR=dev
flutter run --dart-define=FLAVOR=staging
flutter run --dart-define=FLAVOR=prod
```

Run with runtime flags:

```bash
flutter run --dart-define=FLAVOR=dev --dart-define=ENABLE_OFFLINE_BANNER=true
flutter run --dart-define=FLAVOR=staging --dart-define=ENABLE_DIAGNOSTICS_BADGE=false
```

## Firebase setup note

Before running auth flows, configure Firebase for Android/iOS and enable:

- Email/Password auth
- Google sign-in auth
- Phone auth

## Test

```bash
flutter test
```

## CI

GitHub Actions workflow runs automatically for Flutter changes:

- `flutter pub get`
- `flutter analyze`
- `flutter test`
- `flutter build apk --debug`

