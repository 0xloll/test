# Backup and Restore Specification

## 1. Export
Provide one simple export file containing:
- All Records and metadata.
- Original filenames and display titles.
- Descriptions.
- Favorites.
- Bookmarks and their timestamps/names.
- Segments and their ranges/names/descriptions.
- Relevant app preferences.
- Backup schema version and export timestamp.

Do not include:
- Audio file bytes.
- Private app cache.
- Temporary playback buffers.
- Any secret or credential.

## 2. Restore
- User selects a backup file through Android's system picker.
- Validate format, version, and data before changing the database.
- Prefer an atomic/transactional restore strategy.
- Explain that the MVP restore replaces current app-owned data after explicit
  confirmation; do not silently overwrite. A merge flow is not part of the MVP.
- Restored Records retain their metadata and children.
- Audio URIs are not portable guarantees. Mark audio unavailable and show Audio Not Found until user manually relinks.
- User may relink one Record at a time.
- Do not require or imply bulk relinking of all 114 surahs.
- Do not automatically infer a match from filename, duration, or metadata.

## 3. Relink and replacement
- User opens an unavailable Record and manually chooses its replacement audio.
- Show the selected filename and duration before confirming.
- If duration differs slightly, warn that timestamps may shift.
- If duration differs substantially, require stronger confirmation.
- Explain that matching duration does not guarantee the content is identical.
- Preserve Bookmarks and Segments timestamps unless user explicitly edits them.
- Do not silently shift timestamps.

## 4. File format and safety
- Use a documented, versioned archive or structured export format.
- Validate file size and structure before import.
- Handle malformed or incompatible backup gracefully.
- Avoid partial restore if validation fails.
- Do not store audio files inside the backup.
