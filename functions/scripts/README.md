# Seed Instagram-style Demo Data

This folder contains a safe seeding utility for NexMeet demo content.

## What it creates

- 50 AI accounts (Firebase Auth + `/users/{uid}` profile)
- 120 statuses under `/aiStatuses/{uid}`
  - 60 posts (`contentType: "post"`)
  - 60 reels (`contentType: "reel"`)

## Commands

Run from `functions/`:

```bash
npm run seed:dryrun
npm run seed:apply
npm run seed:verify
```

## Required environment for `seed:apply`

For production/staging database writes, set one of:

- `FIREBASE_PROJECT_ID` (+ valid Google credentials via `GOOGLE_APPLICATION_CREDENTIALS`), or
- `FIREBASE_DATABASE_URL`

For local emulator, set:

- `FIREBASE_DATABASE_EMULATOR_HOST=127.0.0.1:9000`
- `FIREBASE_PROJECT_ID=<your-project-id>`

## Notes

- The script is idempotent for users (reuses existing emails).
- Status IDs are deterministic (`seed_status_001...`) and overwritten each run.
- Generated users use a default demo password: `NexMeet@123`.

