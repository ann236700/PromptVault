# PromptVault test checklist

## Build checks
- [ ] Open project in Android Studio and confirm Gradle sync succeeds.
- [ ] Build the `app` debug variant.
- [ ] Run on API 26+ emulator or physical Android device.

## Functional acceptance
- [ ] First launch seeds 315 built-in prompts across 21 categories; force-stop and relaunch to confirm they are not duplicated. Existing installations should receive missing built-ins without losing personal prompts.
- [ ] Search matches prompt title, description and body; clearing search restores results.
- [ ] Category chips filter the visible prompt list; Reset filters restores all categories.
- [ ] Favourites tab is empty initially; tapping a card heart adds/removes it.
- [ ] Open a prompt and verify the full prompt text is readable and scrollable.
- [ ] Edit bracketed placeholders in the prompt detail text box; Copy puts the edited text on the clipboard and increments its usage count. Verify it appears in Recent.
- [ ] Share opens Android's system share sheet with title and prompt text.
- [ ] Create a prompt with a title, category, description and body; confirm it appears after leaving and reopening the screen.
- [ ] Attempt to save with a blank title or body; validation message appears and the prompt is not saved.
- [ ] Edit a saved prompt; verify its ID, favourite state and usage count are retained.
- [ ] Delete a prompt; verify it disappears from the list.
- [ ] Export prompts to a JSON file; confirm it contains built-in and personal prompts.
- [ ] Import the exported JSON file; confirm prompts are added and malformed JSON shows a helpful error.
- [ ] Toggle light/dark appearance and confirm the UI remains legible.
- [ ] Rotate device and test narrow and wide layouts.

## Known validation limitation
This delivery environment does not contain Android SDK/Gradle, so no APK, emulator execution, automated Android tests or runtime bug-fix cycle can honestly be claimed as completed here. The checklist is provided for the first Android Studio run. Any Gradle/compiler errors should be resolved before release.
