# QuranApp

An offline-first native Android app for organizing imported audio recordings and supporting Quran memorization and revision through independent Bookmarks and Segments.

## Current phase
Implementation is active through the audio engine, timestamp Bookmarks, repeatable Segments, and the first background playback service integration. The latest CI build is the source for the installable debug APK; device QA is still pending.

## Documentation map
- `AGENTS.md` — permanent instructions for Codex.
- `docs/PRODUCT_SPEC.md` — product scope and behavior.
- `docs/UI_DESIGN.md` — visual language, screens, and interactions.
- `docs/APP_ARCHITECTURE.md` — technical architecture.
- `docs/DATA_MODEL.md` — entities and persistence rules.
- `docs/PLAYBACK_SPEC.md` — playback, repeat, background audio.
- `docs/BACKUP_SPEC.md` — export, restore, and missing audio behavior.
- `docs/IMPLEMENTATION_PLAN.md` — staged implementation plan.
- `docs/TEST_PLAN.md` — acceptance and regression scenarios.
- `docs/PRODUCT_DECISIONS.md` — confirmed product decisions and Quran-memorization interpretation.

## Intended workflow
Codex Local edits source files on the user's computer. GitHub stores the repository. GitHub Actions performs remote Android builds and publishes the APK as a workflow artifact. The user installs the APK on a physical Android phone and reports consolidated feedback.

## Important constraints
- Do not install Android Studio or Android SDK locally by default.
- Do not upload audio files to GitHub.
- Keep the repository private.
- Never commit secrets, signing keys, keystores, passwords, or personal audio.

