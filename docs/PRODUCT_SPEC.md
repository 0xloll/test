# Product Specification

## 1. Product vision
A polished, simple, premium-feeling Android app for listening to imported audio and organizing Quran memorization/revision. The audio engine is generic and can play user-imported audio; Quran recitation is the primary use case.

The app should make it easy to:
- Import and organize recordings.
- Listen to a complete recording like a normal music player.
- Save timestamp Bookmarks.
- Define independent time-range Segments.
- Repeat one item or an ordered selection.
- Preserve the user's organization and progress locally.

## 2. Platform and operating principles
- Native Android.
- Offline-first; all core functionality works without internet after installation.
- No account, backend, cloud sync, or server dependency in the MVP.
- Local database and local preferences.
- User owns and selects the audio files.
- Prioritize reliability, simple interactions, accessibility, and battery efficiency.

## 3. Recording library
Each main recording (Record) has:
- Internal stable ID.
- Display title.
- Original imported filename retained as metadata.
- Optional description.
- Audio URI reference and availability/permission state.
- Import/creation metadata.
- Last playback position.
- Favorite state.
- Bookmarks and Segments associated with it.

Behavior:
- User imports audio using Android's system file picker.
- Initial supported formats: MP3 and M4A. Confirm actual device/Media3 support during implementation and testing.
- User may rename the recording; preserve original filename separately.
- User may edit optional description.
- Search by title and description.
- Search updates while typing and should be case-insensitive. Normalize whitespace and Arabic diacritics where practical. Do not introduce expensive fuzzy-search dependencies for MVP.
- Library is primarily a clean list, not a grid of large cover cards.
- Multi-select Records for supported bulk actions such as favorite/unfavorite and remove.
- Favorites have a clear filter/list.
- Recently played and continue listening are useful dashboard sections.
- No folders in MVP.
- No playlists or temporary queue in MVP.
- Sorting choices are not locked by the product owner yet; use a simple sensible default and do not add a complex sorting UI without approval.

## 4. Audio file ownership and missing audio
- Use Android Storage Access Framework and persistable URI permissions where available.
- Do not copy audio into app-private storage by default.
- Do not assume a URI permission remains valid forever.
- If file is moved, deleted, or permission is revoked, retain the Record and all metadata.
- Show a clear unavailable state such as "Audio Not Found" and provide a manual relink/replace action.
- User manually chooses which existing unavailable Record a newly selected file belongs to.
- Do not automatically match files by name, duration, or guessed content.
- A replacement file may differ slightly in duration. Warn about mismatch and explain that matching duration does not prove identical content. Large mismatch should require stronger confirmation.
- Preserve stored timestamps, but clearly communicate that timestamps may no longer align if replacement audio differs.

## 5. Record details
A Record details screen contains two distinct tabs:
1. Bookmarks
2. Segments

These are independent features. They do not depend on each other, and operations on one must not silently alter the other.

The main Record itself remains a complete audio recording. Tapping the Record plays the full file from its saved/current position; it does not automatically enter a Segment or Bookmark.

## 6. Bookmarks
- A Bookmark is a single timestamp marker, not a time range.
- Quick-add is available from the player and saves the current playback timestamp immediately.
- Default names are sequential, e.g. Bookmark 1, Bookmark 2.
- User can edit the Bookmark name only.
- Timestamp is fixed after creation in the MVP.
- No Bookmark description.
- No start/end range.
- Support individual deletion and multi-select deletion.
- Selecting one Bookmark for playback plays from that timestamp according to playback behavior in PLAYBACK_SPEC.
- Selecting multiple Bookmarks creates a playback selection/group, not a Segment.
- Group order follows the original timeline/order, never the order in which the user tapped items.

## 7. Segments
- A Segment is an independent audio range with start and end timestamps.
- Segment creation uses time positions directly, not Bookmarks.
- Creation UI should be a simple bottom sheet/dialog with fields for start, end, optional name, and optional description.
- User may choose/set start and end times through a clear, practical interaction (e.g. current player position plus editable time fields).
- User can edit Segment name, description, start, and end after creation.
- User can duplicate a Segment.
- Support individual deletion and multi-select deletion.
- Selecting one Segment plays/repeats that range.
- Selecting multiple Segments plays them in original timeline order, not selection tap order.
- Segments do not read from or write to Bookmarks.

## 8. Playback and revision
See `PLAYBACK_SPEC.md`.
- Standard full-record playback.
- Repeat a selected Bookmark, Segment, or selected group.
- Repeat count is manually entered as a number or set to Infinite.
- Auto Next after an item's repeat count completes.
- Playback speed; default 1.0x.
- Hybrid player: uncluttered normal music player by default; specialized revision/repeat controls appear when relevant.
- Show current Bookmark/Segment name and original Record title.
- Show group progress such as 3 of 7.
- Resume each Record from its last saved playback position.

## 9. Dashboard and navigation
Home Dashboard rather than opening directly into the library.
Suggested content:
- Continue Listening.
- Recently Played.
- My Recordings / Library.
- Favorites.
- Quick Import.
Do not overfill the dashboard or add decorative widgets that distract from core use.

Primary navigation should remain simple and discoverable. Exact navigation structure can be decided during UI design, without changing product scope.

## 10. Settings
- Light / Dark / System appearance.
- Backup export and restore.
- Essential playback and app preferences only.
- No account or cloud-sync settings.

## 11. Explicitly out of MVP
- Backend, user accounts, sync.
- Audio hosting or audio uploads.
- Folders.
- Playlists and queue.
- Social/sharing features.
- AI transcription or recitation analysis.
- Automatic file matching.
- Cover images per recording.
- Unapproved gamification or feature bloat.
