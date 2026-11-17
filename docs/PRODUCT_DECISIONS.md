# Product Decisions and Quran Memorization Interpretation

This document records the decisions confirmed during product discussion and the
smallest Quran-memorization-oriented interpretation of the existing MVP. It does
not expand the MVP into a recitation-recognition, scheduling, or AI product.

## Confirmed decisions

### Bookmark

- A Bookmark is one saved playback position: minutes and seconds.
- It has no `startMs` and `endMs` range.
- Its timestamp is fixed after creation in the MVP.
- Only its display name can be edited.

### Segment and full Record playback

- A Segment is an explicit range from a start position to an end position.
- A Segment can be replayed as many times as the user wants.
- A complete Record can also be replayed as many times as the user wants.
- The app may keep a manual repeat count and Infinite repeat, but repetition is
  applied to the currently active Record, Bookmark playback, Segment, or selected
  playback group. There is no separate memorization algorithm in the MVP.

### Ownership and deletion

- The app stores a reference to user-selected audio; it does not own or copy the
  original audio by default.
- Deleting a Record from the app deletes the app's Record metadata after explicit
  confirmation. It must never imply or perform deletion of the user's source file.
- If the source audio is deleted, moved, or becomes inaccessible outside the app,
  the Record metadata, Bookmarks, and Segments remain available and the audio is
  shown as unavailable.

### Restore

- Restore imports the Record title, original filename, description, favorites,
  timestamps, Bookmarks, Segments, and relevant preferences.
- Restored audio is initially marked `Audio Not Found`; the old URI is not treated
  as a portable audio guarantee.
- The user manually relinks audio for an individual Record when needed.
- Restore must validate before changing data and must explain whether it replaces
  current app data. The MVP default is replace-after-confirmation unless a merge
  flow is explicitly approved later.

## Quran memorization interpretation

The app is best understood as an audio-based memorization and revision tool:

1. The user imports a recitation Record.
2. During listening, the user saves important positions as Bookmarks.
3. The user defines a focused passage as a Segment when a start/end range is
   useful for memorization or revision.
4. The user repeats the full Record or focused Segment according to their own
   method.
5. Multiple saved points or ranges may be played in original timeline order;
   tapping order must never reorder Quran content.

This supports common practical behaviors such as repeating a newly memorized
passage, revisiting a weak passage, and listening through a full surah. It does
not claim to measure memorization quality or correct the user's recitation.

## Deliberately out of current MVP

The following ideas may be useful in a later product discussion but are not added
to the current implementation scope:

- Voice recording or automatic recitation correction.
- AI transcription or word-level error detection.
- Automatic spaced-repetition scheduling.
- Automatic Quran text/ayah alignment from arbitrary imported audio.
- Daily study plans, streaks, gamification, or social features.
- Automatic matching of restored audio files.

These exclusions keep the current app focused on reliable local audio playback,
manual organization, and user-controlled revision.

## Research note

Public descriptions of Quran memorization tools commonly emphasize focused
repetition, review planning, weak-point tracking, and optional recitation/error
feedback. This app adopts only focused repetition and manual weak-point markers
for the MVP, because they fit the existing audio-pointer architecture without
introducing accounts, cloud services, or automatic analysis.
