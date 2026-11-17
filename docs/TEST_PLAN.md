# Test Plan and Acceptance Scenarios

## Device and build
- Test on a real Android phone.
- Install debug APK from GitHub Actions artifact.
- Record Android version, device model, and build identifier with bug reports.
- Emulator testing is optional; physical-device behavior is essential for SAF, notifications, audio focus, and background playback.

## Library and storage
1. Import a valid MP3.
2. Import a valid M4A.
3. Import unsupported/corrupt audio and verify clear error.
4. Rename Record; original filename metadata remains.
5. Add/edit description.
6. Search by partial title and description.
7. Search with mixed case and extra spaces.
8. Favorite/unfavorite and filter favorites.
9. Multi-select Records and perform supported bulk actions.
10. Revoke/move/delete source access; Record metadata remains and unavailable state appears.
11. Manually relink a file.
12. Verify no automatic matching occurs.

## Playback
1. Play full Record.
2. Pause/resume/seek.
3. Background playback.
4. Notification and lock-screen controls.
5. Headset/Bluetooth play/pause/next/previous.
6. Receive call or audio-focus interruption.
7. Disconnect headphones.
8. Force-stop/reopen and verify saved position behavior.
9. Verify no excessive battery use or stuck foreground notification after stop.

## Bookmarks
1. Add Bookmark during playback.
2. Verify current timestamp captured.
3. Verify sequential default names.
4. Rename; timestamp unchanged.
5. Delete one.
6. Multi-select and delete.
7. Select multiple in reverse tap order; verify timeline playback order.
8. Confirm Bookmark changes do not affect Segments.

## Segments
1. Create valid range.
2. Reject negative, zero-length, or end-before-start range.
3. Edit name/description/start/end.
4. Duplicate and verify independent copy.
5. Delete one.
6. Multi-select and delete.
7. Select multiple in reverse tap order; verify timeline order.
8. Confirm Segment changes do not affect Bookmarks.

## Repeat
1. Repeat once/item with manual count.
2. Repeat multiple times.
3. Infinite repeat.
4. Stop infinite repeat.
5. Auto Next after count completion.
6. Group progress indicator.
7. Verify selected group order never follows tap order.

## Backup and restore
1. Export backup.
2. Inspect that audio bytes are not included.
3. Restore to clean app state.
4. Verify all Records, Bookmarks, Segments, descriptions, favorites, and settings.
5. Verify audio marked unavailable after restore.
6. Relink individual Record manually.
7. Test invalid/corrupt backup; current data remains safe.
8. Test replacement audio with small and large duration mismatch.

## Visual and accessibility QA
- Light, Dark, and System themes.
- Arabic RTL across all screens.
- Large font/display size.
- Contrast and touch target sizes.
- Blur/performance fallback.
- Scrolling smoothness on a mid-range phone.
- Reduced motion / animation restraint.
