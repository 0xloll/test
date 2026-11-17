# UI Design Specification

## 1. Art direction
A modern, premium, calm Quran-focused Android interface. Use a restrained Liquid Glass-inspired visual language without sacrificing legibility or performance.

### Light theme
- Warm off-white / ivory background.
- Sage and muted green as primary tones.
- Very restrained soft-gold accent.
- Frosted surfaces with subtle translucency and thin highlights.

### Dark theme
- Deep emerald / near-black green foundation.
- Layered dark glass surfaces.
- High-contrast readable text and controls.
- Avoid pure black everywhere and avoid neon green.

### Liquid Glass rules
- Use translucent/frosted treatment selectively for top bars, floating player controls, bottom sheets, and key surfaces.
- Blur should be restrained and must have a solid/opaque fallback.
- Use subtle specular highlights, fine borders, depth, and gentle elevation.
- Do not turn every list row into a glass card.
- Keep text backgrounds sufficiently opaque for Arabic readability.
- Avoid excessive gradients, glow, ornament, and visual noise.
- Use smooth, short transitions; respect reduced-motion settings where practical.
- Performance takes precedence over visual effects on lower-end devices.

## 2. Typography and RTL
- Arabic-first layout with correct RTL behavior.
- Use a clear Arabic font with comfortable line height and weights.
- Ensure Arabic, Latin filenames, numbers, and timestamps mix correctly.
- Avoid tiny metadata text.
- Verify all screens in RTL, including dialogs, sliders, player controls, and selection states.

## 3. Navigation and screen inventory
Proposed MVP screens:
1. Home Dashboard.
2. Library list and search.
3. Record details with Bookmarks and Segments tabs.
4. Full player / revision player.
5. Import and relink flows.
6. Settings and backup/restore.
7. Small dialogs/bottom sheets for creation/editing/confirmation.

Use familiar Android navigation patterns. Keep the hierarchy shallow and avoid unnecessary nested pages.

## 4. Dashboard
- Continue Listening with the last active Record and a clear resume action.
- Recently Played list.
- Entry to the complete Library.
- Favorites entry.
- Quick Import action.
- Maintain generous spacing but avoid excessive empty space or giant hero cards.

## 5. Library
- Clean vertical list.
- Each row should prioritize title, optional short description, availability state, and favorite control.
- No required cover image.
- Search field supports live filtering by title and description.
- Multi-select mode should be obvious and easy to exit.
- Missing audio state must be visible but should not erase or hide the Record's metadata.

## 6. Record details
- Display title and optional description.
- Two visually distinct tabs: Bookmarks and Segments.
- Tabs remain independent.
- Provide clear add action for the active tab.
- Lists should remain compact and support scrolling and multi-selection.
- Segment creation/editing uses a simple bottom sheet, not a complicated multi-screen wizard.

## 7. Player
- Familiar music-player hierarchy: title, transport controls, timeline, speed, and output/playing state.
- Normal playback should remain visually simple.
- Revision controls can expand when Bookmark/Segment repeat mode is active.
- Quick-add Bookmark should be easy to reach while listening.
- Show active Bookmark or Segment label, with Record title beneath it.
- Group playback progress should be clear (e.g. 3 of 7).
- Background playback controls must remain consistent with the in-app player.

## 8. Interaction principles
- One primary action per surface.
- Avoid tiny touch targets; follow Android accessibility guidance.
- Confirm destructive permanent actions.
- Distinguish removing a Record from the library from deleting its source audio file. Never imply source deletion if Android permissions do not allow it.
- Use clear empty, loading, error, unavailable-audio, and permission-revoked states.
- Provide accessible labels for icons and playback controls.

## 9. Responsive and quality requirements
- Support common Android phone sizes and display densities.
- Avoid content clipping with large font/display settings.
- Test gesture navigation and system bars.
- Check contrast in both themes.
- Test with reduced animation and lower-performance conditions.
- Avoid expensive real-time blur over large scrolling lists.
