# QuranApp — Codex Project Instructions

You are the lead Android engineer for QuranApp, an offline-first Quran memorization and revision audio app.

## Mandatory workflow
1. Read this file and the relevant files in `docs/` before every task.
2. Treat `docs/PRODUCT_SPEC.md` as the product source of truth. Other docs provide detail.
3. Do not silently change requirements, add features, remove features, or reinterpret settled decisions.
4. If a genuine contradiction is found, stop and report the exact conflict instead of guessing.
5. Keep tasks small, focused, and independently verifiable to conserve model usage.
6. Inspect existing files before editing. Prefer minimal targeted changes; never rewrite working code wholesale.
7. Do not claim a build, test, or validation passed unless it was actually executed and passed.
8. Summarize changed files, checks actually run, results, and remaining issues concisely.
9. Do not begin implementation until explicitly asked by the user.
10. During the documentation-only phase, do not create application code, Android project scaffolding, install tools, download dependencies, or run builds.

## Technical direction
- Native Android application.
- Kotlin + Jetpack Compose.
- AndroidX Media3 / ExoPlayer for playback.
- Room (SQLite) for local structured data.
- DataStore for preferences.
- Android Storage Access Framework (SAF) with persistable URI permissions for user-selected audio.
- Kotlin Coroutines and Flow where appropriate.
- Offline-first. No backend, login, cloud sync, analytics, or account system in MVP.
- Build APK remotely using GitHub Actions; do not install Android Studio or Android SDK on the user's laptop unless explicitly approved.

## Product invariants
- Bookmarks and Segments are separate, independent features and separate tabs. Segments must not depend on Bookmarks.
- A main recording plays as its complete original audio when tapped.
- Never reorder selected Quran items by tap-selection order. Preserve the original order.
- Audio files are not copied into app storage by default. Keep metadata when audio is unavailable.
- Backup exports app data and metadata, not audio bytes. Restored audio references may be unavailable and must be relinked manually.
- Never automatically match or suggest a missing audio file to a recording.
- No folders, playlists, or queue in the initial MVP.
- Avoid unnecessary dependencies, abstractions, background work, database writes, wakelocks, and battery use.

## Design direction
Create a polished, modern Android-native interface with a restrained Liquid Glass visual language:
- Light: warm off-white, sage green, subtle soft-gold accents.
- Dark: deep emerald / near-black green surfaces with readable contrast.
- Frosted/translucent surfaces, restrained blur, subtle highlights, layered depth, and smooth motion.
- Do not make every element a glass card. Keep lists clean and information-dense.
- Arabic typography must be clear and comfortable.
- Respect accessibility, reduced-motion preferences where practical, and performance on mid-range devices.
- Avoid copying iOS UI literally. Use Android-native navigation and interaction patterns.
- No cover images for recordings.

## Token and scope discipline
- Do not repeat or re-summarize all project requirements in every task.
- Work only on the requested task and necessary dependencies.
- Avoid broad refactors and speculative features.
- Ask one concise question only when a missing product decision blocks safe implementation; otherwise follow the documented defaults and record assumptions.
