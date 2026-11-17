# Data Model

This is a logical model. Exact Room schema and migrations are implementation decisions.

## 1. Record
Fields:
- `id`: stable primary key.
- `title`: editable display name.
- `originalFileName`: original filename captured at import.
- `description`: nullable.
- `audioUri`: nullable persisted SAF URI.
- `audioAvailability`: available / missing / permission-lost / unknown (exact enum can be refined).
- `isFavorite`: boolean.
- `lastPositionMs`: last known full-record playback position.
- `durationMs`: last known duration, nullable.
- `createdAt`, `updatedAt`, `lastPlayedAt`: timestamps as needed.

Rules:
- Record metadata survives audio loss.
- A Record can exist without an audio URI after restore.
- Audio URI is not assumed to be a permanent guarantee of access.

## 2. Bookmark
Fields:
- `id`.
- `recordId` foreign key.
- `positionMs`.
- `name`.
- `createdAt`.

Rules:
- Timestamp is immutable through normal MVP editing.
- Only name is editable.
- No description and no range.
- Deleting a Bookmark does not affect Segments.

## 3. Segment
Fields:
- `id`.
- `recordId` foreign key.
- `startMs`.
- `endMs`.
- `name` (optional).
- `description` (optional).
- `createdAt`, `updatedAt`.

Rules:
- Segment is independent from Bookmarks.
- Enforce `startMs >= 0` and `endMs > startMs`.
- Editing a Segment never changes Bookmarks.
- Duplicating a Segment creates a new independent Segment row.
- Deleting a Segment does not affect Bookmarks.

## 4. Preferences
Use DataStore for:
- Theme: system / light / dark.
- Playback speed default (if exposed as a preference).
- Other small user preferences only when justified.

## 5. Relationships and deletion
- One Record has many Bookmarks and many Segments.
- Removing a Record from the app must clearly define what happens to its child metadata. Preferred safe behavior: remove the Record and its child metadata only after explicit confirmation; source audio deletion is separate and must not be implied.
- If the user explicitly deletes a Record from the app, the app may remove its
  app-owned Record metadata and children after confirmation, but must never delete
  or imply deletion of the source audio file. If audio becomes unavailable outside
  the app, the Record, Bookmarks, and Segments remain intact.
- If implementing "remove from library" distinct from permanent delete, document exact behavior before coding.
- No automatic source-file deletion.

## 6. Backup representation
Export all app-owned metadata and preferences in a versioned format.
- Include Records, Bookmarks, Segments, descriptions, favorites, timestamps, and relevant settings.
- Do not include audio bytes.
- Audio URIs should not be treated as portable after restore; restored Records should be marked unavailable until manually relinked.
- Include schema/version metadata for forward-compatible import.
