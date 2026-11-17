# Application Architecture

## 1. Proposed stack
- Kotlin.
- Jetpack Compose + Material 3 foundations, customized to the design system.
- AndroidX Media3 ExoPlayer for playback.
- Room / SQLite for structured local data.
- DataStore for small preferences.
- Android Storage Access Framework for importing and relinking user audio.
- Kotlin Coroutines and Flow.
- GitHub Actions for remote CI/build and APK artifact publishing.

Use stable, mutually compatible dependency versions at implementation time. Avoid unnecessary libraries.

## 2. Architecture principles
- Offline-first and local-first.
- Clear separation between UI, domain/use cases, and data access.
- Keep architecture proportionate to a single-user MVP; avoid enterprise overengineering.
- Repository interfaces may be used where they materially improve testability.
- UI state should be observable and lifecycle-aware.
- Persist important state safely and avoid excessive writes.

## 3. Suggested package organization
The exact package name and Android application ID must be chosen before release; use a temporary clearly marked namespace during prototype if needed.

Suggested source organization:
- `app/` application entry point and dependency wiring.
- `core/designsystem/` theme, colors, typography, reusable glass surfaces.
- `core/database/` Room database, entities, DAOs, migrations.
- `core/audio/` Media3 player integration and audio focus.
- `core/storage/` SAF URI handling and permission persistence.
- `feature/home/`
- `feature/library/`
- `feature/record/`
- `feature/player/`
- `feature/settings/`
- `feature/backup/`

Do not create empty modules just to match this list; a single app module with packages is acceptable for the MVP.

## 4. Audio storage
- Persist SAF content URI and take persistable read permission when supported.
- Do not copy source audio by default.
- Handle provider-specific URI behavior defensively.
- Validate that the URI can be opened before attempting playback.
- Detect playback errors and update availability state without deleting metadata.
- Re-link is a user-confirmed operation.
- Consider URI permission loss after app reinstall, backup restore, file move, or provider changes.

## 5. Playback service
- Use Media3 with an appropriate foreground media playback service and media notification.
- Integrate Android audio focus and noisy-audio events.
- Support headset/Bluetooth hardware media controls and lock-screen controls.
- Release player resources appropriately when playback is stopped.
- Do not keep a permanent wakelock.
- Save playback position with a sensible throttled strategy and on lifecycle/player events.

## 6. Data and state
- Room stores Records, Bookmarks, Segments, and relevant metadata.
- DataStore stores theme and lightweight preferences.
- Keep Record-level playback resume position.
- Database operations should be transactional when creating/updating related data.
- Use migrations and test them.

## 7. Build and delivery
- Development edits happen through Codex Local.
- GitHub repository should be private.
- GitHub Actions runs on GitHub-hosted runners and builds a debug APK for user testing.
- Publish APK as a workflow artifact with a practical retention period.
- Do not commit signing secrets. A debug APK is sufficient for initial sideload testing.
- Release signing can be planned later if distribution outside personal testing is needed.
- Never upload imported Quran audio to the repository or CI artifacts.

## 8. Constraints
- User's laptop has limited free storage, especially on C:. Avoid local Android SDK/Android Studio installation by default.
- Cloud CI must be reproducible and not rely on untracked local machine configuration.
- Be explicit if Android SDK setup, dependency downloads, or GitHub runner limits prevent a build.
