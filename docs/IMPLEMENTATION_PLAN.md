# Implementation Plan

This plan combines the original product roadmap with the implementation review. A phase is complete only after its CI build succeeds; device behavior remains part of QA.

## Phase 0 — Product and design lock — complete
- Review product, architecture, data, playback, backup, UI, and test specifications.
- Confirm timestamp Bookmarks, independent time-range Segments, pointer-only audio ownership, delete/restore semantics, and offline-first scope.

## Phase 1 — Android foundation — complete
- Native Kotlin/Compose project, RTL shell, theme modes, navigation, and GitHub Actions APK workflow.

## Phase 2 — Local data and library — complete with follow-up polish
- Room entities/DAOs/repositories.
- SAF MP3/M4A import with URI persistence.
- Library search, title/description editing, favorites, missing-audio detection, and manual relink.
- Follow-up: DataStore persistence, multi-select, and Record Details screen.

## Phase 3 — Audio engine

### 3A — Foreground playback — complete
- Media3 full-record playback, progress, seek, resume position, and basic segment playback.

### 3B — System playback integration — CI complete; device QA pending
- Foreground media service, MediaSession, notification, lock-screen/headset controls, audio focus, interruption handling, and safe stop behavior.

## Phase 4 — Bookmarks

### 4A — Timestamp Bookmark core — complete
- Quick add at current position, rename, jump, delete, and Room persistence.

### 4B — Bookmark product completion — planned
- Sequential default names.
- Full bookmark list in the Record Details Bookmarks tab.
- Multi-select, multi-delete, and ordered group playback.
- Preserve timestamp immutability when renaming.

## Phase 5 — Segments

### 5A — Segment core — complete
- Create a start/end range, play it, repeat it, and delete it.

### 5B — Segment product completion — planned
- Record Details Segments tab.
- Edit name, description, start, and end.
- Duplicate, multi-select, multi-delete, and ordered group playback.
- Strict range validation and independence from Bookmarks.

## Phase 6 — Revision playback — planned
- Manual repeat count and Infinite mode.
- Auto Next and context-aware previous/next.
- Playback speed control.
- Active item label, group progress, and stop behavior.

## Phase 7 — Delete, backup, and restore — planned
- Explicit delete confirmation and app-only metadata deletion; never delete source audio.
- Versioned metadata export with no audio bytes.
- Validated atomic restore.
- Restored audio marked unavailable and manually relinked; no automatic matching.

## Phase 8 — Preferences, dashboard, polish, and QA — planned
- DataStore-backed theme/preferences.
- Real dashboard data and useful empty/error states.
- Liquid Glass refinement, accessibility, RTL, performance, and battery review.
- Unit/instrumentation tests for Room, repositories, playback modes, SAF, backup, and regression workflows.
- Physical-device verification and final APK artifact.

## Verification rule
- GitHub Actions `assembleDebug` is a compile/package check, not proof of device behavior.
- Every completed phase must include its CI run and a short manual test checklist.
- No audio bytes, secrets, signing keys, or personal files enter the repository.

