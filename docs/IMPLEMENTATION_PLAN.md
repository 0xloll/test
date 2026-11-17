# Implementation Plan

## Phase 0 — Product and design lock
Deliverables:
- Review this documentation package.
- Resolve only genuine blocking ambiguities.
- Approve screen map and design tokens.
- No code yet.

## Phase 1 — Android project foundation
- Create native Kotlin/Compose project.
- Configure package/application ID.
- Set up theme system, RTL, navigation, and design tokens.
- Add basic app shell and empty states.
- Add GitHub Actions debug APK workflow early, so build delivery is proven before feature work.

Acceptance:
- CI builds and publishes installable debug APK.
- App launches on a physical Android phone.
- Light/Dark/System themes work.

## Phase 2 — Local data and library
- Room schema and migrations.
- Record repository/use cases.
- SAF import and persisted URI permission.
- Library list, title/description editing, favorite, search, multi-select.
- Missing audio state and manual relink.

Acceptance:
- Import MP3/M4A from phone.
- Metadata survives app restart.
- Search and favorites work offline.
- Missing source does not erase metadata.

## Phase 3 — Audio engine
- Media3 playback.
- Full-record playback.
- Player UI and progress.
- Resume position.
- Foreground media service, notification, lock screen, headset controls.
- Audio focus and interruption behavior.

Acceptance:
- Playback works foreground/background.
- Resume works after app restart.
- No uncontrolled playback after stop.

## Phase 4 — Bookmarks
- Quick add at current position.
- Sequential default naming.
- Rename only.
- Individual and multi-delete.
- Single and multi-selection playback in timeline order.

Acceptance:
- Timestamp stays unchanged when renaming.
- Selection order does not affect playback order.
- Bookmark operations never mutate Segments.

## Phase 5 — Segments
- Bottom-sheet creation using time positions.
- Edit name, description, start, end.
- Duplicate.
- Individual and multi-delete.
- Single/group playback and repeat.

Acceptance:
- Valid range enforcement.
- Group plays in timeline order.
- Segment operations never mutate Bookmarks.

## Phase 6 — Revision playback
- Manual repeat count and Infinite.
- Auto Next.
- Speed control.
- Active item label and group progress.
- Context-aware next/previous.

Acceptance:
- Repeat counts behave predictably.
- Infinite repeat can be stopped.
- Group order and Auto Next are correct.

## Phase 7 — Backup and restore
- Versioned export.
- Validation and restore.
- Mark restored audio unavailable.
- Manual relink flow.
- Replacement mismatch warnings.

Acceptance:
- Round-trip restores all metadata.
- No audio bytes in backup.
- No automatic matching.
- Data is safe on invalid backup.

## Phase 8 — Polish and QA
- Liquid Glass refinement.
- Accessibility and RTL review.
- Performance and battery checks.
- Crash/error states.
- Regression test full workflows.
- Produce APK artifact.

## Token discipline
- One phase or focused subtask per Codex task.
- Ask Codex to inspect relevant docs and code, then implement only the named scope.
- Avoid repeated full-project summaries.
- Request concise change summaries.
- Run CI at meaningful checkpoints, not after every cosmetic edit.
