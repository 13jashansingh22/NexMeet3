# Release Checklist

## Pre-Release Quality

- [ ] `flutter analyze` passes
- [ ] `flutter test` passes
- [ ] CI workflow green on main branch
- [ ] Debug APK build succeeds in CI

## Security and Config

- [ ] Firebase rules reviewed for least privilege
- [ ] Production keys/secrets rotated and validated
- [ ] `FLAVOR=prod` configuration verified
- [ ] Feature flags for rollout agreed and documented

## Functional Verification

- [ ] Login/signup/logout flows verified
- [ ] Feed initial load + pagination verified
- [ ] Offline fallback validated (airplane mode)
- [ ] Profile view/edit paths verified

## Rollout and Monitoring

- [ ] Rollout staged (canary -> percentage rollout)
- [ ] Crash-free sessions target defined (e.g. >99.5%)
- [ ] Rollback plan tested
- [ ] Post-release smoke test executed

