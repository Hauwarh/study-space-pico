# Study Space

**A spatial study room for PICO headsets.** Study Space surrounds you with three floating panels: your **Notes**, a **Focus Timer** (pomodoro), and an **AI Tutor** powered by Google Gemini.

Built for the [PICO Space Program](https://pico-space-program.devpost.com/) hackathon.

| | |
|---|---|
| **Track** | Native Spatial SDK (Kotlin / Android) |
| **Also aiming for** | Best Use of Frontier Models (Gemini AI Tutor), Best Use of Agentic Workflow (built with an AI coding agent) |
| **SDK** | PICO Spatial SDK 6.3.4, SpatialUI, Jetpack Compose |
| **Status** | Early skeleton: builds, panels implemented, not yet tested in the emulator |

## Concept

Studying alone on a small screen is distracting. In Study Space you put on a PICO headset and your study tools float around you in your own room (Mixed Stage / passthrough):

1. **Notes panel** (left): a multi-line text area. Type notes; they are saved on the device automatically.
2. **Focus Timer** (centre): a pomodoro timer with Focus (25 min), Short break (5 min) and Long break (15 min) modes, Start/Pause/Reset, a progress bar, and a count of completed focus sessions. After every 4th focus session it switches to a long break.
3. **AI Tutor panel** (right): type a question and get a short, step-by-step explanation from Google Gemini.

## Current features

- Mixed Stage with three attachment panels placed in an arc around the user
- Working countdown timer with mode switching
- Editable notes persisted with SharedPreferences
- AI Tutor with question input; calls the Gemini API (gemini-2.5-flash, REST generateContent) when a key is configured, otherwise shows a placeholder answer

## Project structure

```
app/src/main/java/com/hauwarh/studyspace/
  Main.kt                      # app entry: DefaultStage { StudyRoomStage() }
  platform/                    # SpatialApplication + LaunchActivity (from the PICO template)
  content/
    StudyRoomStage.kt          # places the three panels in 3D
    PanelFrame.kt              # shared rounded "glass" panel style and sizes
    NotesPanel.kt              # notes panel
    FocusTimerPanel.kt         # pomodoro timer
    TutorPanel.kt              # AI tutor panel
  tutor/
    GeminiClient.kt            # minimal Gemini REST client
app/src/main/AndroidManifest.xml  # Mixed Stage config + INTERNET permission
```

## Requirements

- JDK 17 or 21
- Android SDK with platform 35 (command-line tools or Android Studio / PICO Developer Center)
- PICO Spatial SDK 6.3.x dependencies (downloaded automatically from the Maven repository configured in settings.gradle.kts)
- To run: the **PICO Emulator** (Windows with a GPU, or an Apple Silicon Mac) or a PICO OS 6 headset

## Build

1. Clone the repo and create your local config:
   ```bash
   git clone https://github.com/Hauwarh/study-space-pico.git
   cd study-space-pico
   cp local.properties.example local.properties
   ```
2. Edit local.properties: set sdk.dir to your Android SDK path, and optionally add your Gemini key:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   GEMINI_API_KEY=your_key_here
   ```
   The key can also come from a GEMINI_API_KEY environment variable. local.properties is git-ignored, so the key is never committed.
3. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK is written to app/build/outputs/apk/debug/app-debug.apk.

## Testing in the PICO Emulator

1. Install and start the PICO Emulator (see the [PICO developer docs](https://developer.picoxr.com/)).
2. Install the APK:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
3. Launch **Study Space** from the emulator's app library.
4. Check that:
   - three panels appear around you: Notes (left), Focus Timer (centre), AI Tutor (right);
   - you can type in Notes, and the text is still there after restarting the app;
   - Start makes the timer count down, Pause stops it, Reset restores the selected mode;
   - asking the tutor a question shows "Thinking..." and then either a Gemini answer (key set) or the placeholder answer (no key).

> Note: the panel positions in StudyRoomStage.kt are a starting estimate and have **not** been checked in the emulator yet. They may need adjusting.

## Tech and AI tools used

- Kotlin, Jetpack Compose, PICO Spatial SDK 6.3.4 (SpatialUI)
- Google Gemini API for the AI Tutor
- Gradle 8.13, Android Gradle Plugin 8.13.2
- Built with an AI coding agent (Grok Bot), which set up the project, wrote the starter code and committed it to GitHub, guided by Hauwa Ibrahim

## Roadmap

- [ ] Run and tune panel positions/sizes in the PICO emulator; record the demo video
- [ ] Save notes as multiple named notes / flashcards
- [ ] Timer notifications or sound when a session ends; custom durations
- [ ] Tutor: conversation history, "explain my notes" and "quiz me" buttons, voice input
- [ ] Study stats (sessions completed, time focused)
- [ ] Optional study-room environment and ambient sounds
- [ ] Spatial widgets / pinned panels

## License

[MIT](LICENSE) © 2026 Hauwa Ibrahim
