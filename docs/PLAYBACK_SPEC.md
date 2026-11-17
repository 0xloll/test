# Playback Specification

## 1. Modes
### Full-record mode
- Tapping a Record plays its complete audio file.
- It behaves like a normal music player.
- It does not automatically jump into a Bookmark or Segment.

### Bookmark mode
- A single selected Bookmark starts playback at its timestamp.
- Multiple selected Bookmarks form an ordered playback group.
- Group order is ascending by timestamp/original timeline, never tap order.
- A Bookmark is a point, not a duration. Define a sensible endpoint for single Bookmark playback during implementation (e.g. continue to end of Record unless a repeat-group rule defines the next selected Bookmark). If this behavior materially changes UX, surface a concise decision before implementation.

### Segment mode
- A single Segment plays from start to end.
- Multiple selected Segments play sequentially in ascending start-time order.
- Group order is original timeline order, never tap order.
- Segments do not depend on Bookmarks.

## 2. Repeat behavior
- User can enter a repeat count manually.
- Infinite repeat is available.
- Do not add preset chips, +/- controls, or unrequested repeat shortcuts.
- Auto Next advances after the configured repeat count is completed.
- Repetition is user-controlled and applies to the active full Record, Bookmark
  playback, Segment, or selected playback group. A Segment and a full Record may
  be replayed as many times as the user wants.
- For a selected group, use one clearly shown repeat policy: repeat each active
  item according to the configured count, then advance in original timeline order.
  Do not add a separate memorization algorithm or silently reorder the group.
- Do not silently change the selected order.

## 3. Player UI
- Hybrid design: standard uncluttered player for normal listening.
- Show specialized revision controls when a Bookmark/Segment or group is active.
- Display active Bookmark/Segment name and original Record title beneath/alongside it.
- Display audio progress.
- Display group progress such as `3 of 7`.
- Playback speed with default 1.0x.
- Quick-add Bookmark action visible during playback.
- Keep controls large and usable without precise touch.

## 4. Background and system integration
- Continue audio when app is backgrounded.
- Use MediaSession and media notification.
- Support lock-screen controls.
- Support headset/Bluetooth and hardware media buttons.
- Support next/previous in a context-aware way: within selected group when group mode is active; otherwise normal media navigation behavior. Do not invent an unrelated playlist.
- Handle calls and audio focus appropriately.
- Pause/duck on interruptions according to Android audio-focus conventions.
- Resume only when appropriate and if the app was playing before interruption; never resume if user manually paused during interruption.
- Handle becoming noisy (e.g. headphones disconnected) safely.

## 5. Resume and efficiency
- Resume each Record at its last saved full-record position.
- Save progress with throttling and on important lifecycle/player events.
- Avoid a database write for every playback tick.
- Release player resources when playback is stopped and no longer needed.
- Avoid permanent wakelocks and unnecessary background jobs.

## 6. Edge cases
- Missing/revoked audio permission.
- File provider unavailable.
- Audio decoder/format error.
- Zero-length or invalid range.
- Segment end beyond actual duration after relinking.
- Replacement file with slightly or substantially different duration.
- User deletes currently playing item.
- User edits/deletes currently active Bookmark/Segment.
- Audio focus loss and headset disconnect.
