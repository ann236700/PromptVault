# PromptVault — Android AI Prompt Library

A native Android starter application built with Kotlin, Jetpack Compose, Material 3, MVVM and Room. Prompts are stored locally on the device; no account, server or API key is required.

## Included
- Browse prompt cards by category
- Search titles, descriptions and prompt contents
- Favourite/unfavourite prompts
- View full prompt text and copy it to the clipboard
- Share prompts using Android's share sheet
- Create, edit and delete personal prompts
- Light/dark appearance toggle
- 315 built-in prompts across 21 categories, including ChatGPT, Gemini, Claude and Microsoft Copilot
- Automatic library seeding that adds missing built-ins to an existing installation without duplicating matching titles
- Recently used prompts, ordered by usage count
- Editable prompt text with bracketed placeholders ready to personalise
- Import and export of prompt collections as JSON files using Android document picker
- Adaptive card grid for different screen widths

## Requirements
- Android Studio (recent stable version)
- JDK 17
- Android SDK Platform 35 and Build Tools installed through SDK Manager
- Internet connection for the first Gradle dependency download

## Run on an Android phone
1. Unzip the project.
2. Open the `PromptVault` folder in Android Studio.
3. Allow Gradle sync to finish and install any SDK components Android Studio requests.
4. On your phone, enable Developer options and USB debugging, then connect it by USB; alternatively create an Android emulator in Device Manager.
5. Select the phone/emulator in the device selector and press **Run ▶**.

## Build an installable APK
In Android Studio choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`. For a release APK, configure signing under **Build → Generate Signed Bundle / APK**.

## Architecture
- `data/Prompt.kt`: Room entity
- `data/PromptDao.kt`: database queries and mutations
- `data/PromptDatabase.kt`: Room database singleton
- `data/PromptRepository.kt`: data access boundary
- `viewmodel/PromptViewModel.kt`: lifecycle-aware state and actions
- Preferences DataStore: persists the light/dark appearance setting
- `MainActivity.kt`: Compose screens, navigation, dialogs and interactions

The app uses a single-activity Compose UI. Room Flow streams feed the ViewModel and Compose observes them using `collectAsState`. This keeps the UI reactive while keeping data on-device.

## Tests and validation
A full Android build and emulator/UI test could not be executed in this environment because Android Studio, the Android SDK and Gradle are not installed here. The project includes Android Gradle configuration and a conventional Android Studio run path, but it should be treated as a first runnable project delivery pending a local Gradle sync/build. See `TESTING.md` for a manual acceptance checklist.

## Notes / next improvements
- Add optional tags and alphabetical / recently-added sorting
- Add optional cloud backup/sync only if multi-device access is needed
- Add automated Compose UI tests and database migration tests before publishing
- Consider a dedicated prompt-variable form to replace placeholders individually
