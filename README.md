# Study Space

**A spatial study room for PICO headsets.** Study Space surrounds you with three floating panels in your own room: your **Notes**, a **Focus Timer** (pomodoro) and an **AI Tutor** powered by Google Gemini.

Built for the [PICO Space Program](https://pico-space-program.devpost.com/) hackathon.

| | |
|---|---|
| **Track** | Native Spatial SDK (Kotlin / Android) |
| **Also aiming for** | Best Use of Frontier Models (Gemini AI Tutor), Best Use of Agentic Workflow (built with an AI coding agent) |
| **SDK** | PICO Spatial SDK 6.3.4, SpatialUI, Jetpack Compose |
| **Status** | Builds and passes unit tests; not yet run in the PICO emulator |

## Concept

Studying alone on a small screen is distracting. In Study Space you put on a PICO headset and your study tools float around you in your own room (Mixed Stage / passthrough):

1. **Notes** (left): all your notes in one place, saved on the device as you type.
2. **Focus Timer** (centre): a pomodoro timer that tells you when to focus and when to rest, and tracks your day.
3. **AI Tutor** (right): a friendly tutor that explains, quizzes you and summarises your notes.

## Features

### Notes
- Multiple notes: create (**+ New**), select from a scrollable list, rename, and delete (tap **Delete** twice to confirm)
- Auto-save on every keystroke (JSON in SharedPreferences); the selected note is remembered
- Character count and "last edited" time
- Notes from the first app version are migrated automatically

### Focus Timer
- Focus, Short break and Long break modes with Start / Pause / Reset and a progress bar
- Automatically switches to a break after focus, and a long break after every few focus sessions
- **Session-end alert:** beep + vibration (can be switched to banner only) and a green on-screen banner
- **Adjustable durations** in Settings (saved on the device); defaults in `res/values/timer_settings.xml`
- **Daily stats:** sessions today vs. a daily goal, minutes focused today (resets each day)
- **Study tip** card with a new tip after each session (tips in `assets/study_tips.txt`)

### AI Tutor
- **Multi-turn chat** with Google Gemini: the tutor remembers the conversation (last 20 messages)
- A system prompt tuned as a warm, patient study tutor: short, plain-text, step-by-step answers, one quiz question at a time, guides rather than giving homework answers
- **Quick actions:** Explain simply, Quiz me (on a typed topic, your current note, or the conversation), Summarise my notes (sends the current note)
- **Loading** ("Thinking...") and **error** states with friendly messages and a **Retry** button
- Uses Google's latest Flash-Lite model alias, with automatic fallback to other models if one is retired or overloaded
- **Offline mode** when no API key is set: Quiz me uses practice questions from `assets/quiz_questions.txt` (with Show answer) and Summarise gives a simple offline summary

### Look and content
- Shared glass panel style with an accent bar and coloured titles
- Colours in `res/values/study_colors.xml`, panel texts in `res/values/study_texts.xml`
- Study tips and quiz questions in plain text files, so content can be updated without touching code (see [DAILY_TASKS.md](DAILY_TASKS.md))

## Project structure

```
app/src/main/java/com/hauwarh/studyspace/
  Main.kt                      # app entry: DefaultStage { StudyRoomStage() }
  platform/                    # SpatialApplication + LaunchActivity (from the PICO template)
  content/
    StudyRoomStage.kt          # places the three panels in 3D
    PanelFrame.kt              # shared glass panel style and panel sizes
    StudyTheme.kt              # StudyColors (reads res/values/study_colors.xml)
    StudyContent.kt            # loads study tips and quiz questions from assets
    NotesPanel.kt              # notes list + editor
    FocusTimerPanel.kt         # pomodoro timer, settings, stats, tips
    TutorPanel.kt              # AI tutor chat
  notes/NotesRepository.kt     # notes storage (shared with the tutor)
  timer/TimerStore.kt          # timer settings + daily stats storage
  timer/SessionAlert.kt        # beep + vibration
  tutor/GeminiClient.kt        # Gemini REST client with conversation history
app/src/main/assets/
  study_tips.txt               # one study tip per line (editable)
  quiz_questions.txt           # "question | answer" per line (editable)
app/src/main/res/values/
  study_colors.xml             # theme colours (editable)
  study_texts.xml              # panel texts (editable)
  timer_settings.xml           # timer defaults and daily goal (editable)
app/src/test/.../StudyContentTest.kt  # unit tests for the content file formats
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
3. Build the debug APK and run the unit tests:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
   The APK is written to app/build/outputs/apk/debug/app-debug.apk.

## Testing in the PICO Emulator

1. Install and start the PICO Emulator (see the [PICO developer docs](https://developer.picoxr.com/)).
2. Install the APK: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
3. Launch **Study Space** from the emulator's app library.
4. Check that:
   - three panels appear around you: Notes (left), Focus Timer (centre), AI Tutor (right);
   - you can create, rename, switch and delete notes, and they are still there after restarting the app;
   - the timer counts down, beeps and shows a banner at the end (set Focus to 5 min in Settings to test faster), and "Today" goes up;
   - the tutor answers, remembers earlier messages, and the three quick-action buttons work; without a key, offline mode shows practice questions.

> Note: panel positions (StudyRoomStage.kt) and sizes (PanelFrame.kt) are estimates and have **not** been checked in the emulator yet.

## Tech and AI tools used

- Kotlin, Jetpack Compose, PICO Spatial SDK 6.3.4 (SpatialUI)
- Google Gemini API for the AI Tutor
- Gradle 8.13, Android Gradle Plugin 8.13.2, JUnit 4
- Built with an AI coding agent (Grok Bot), which wrote the code and committed it to GitHub, guided by Hauwa Ibrahim

## Roadmap

- [x] Multiple notes (create, select, rename, delete)
- [x] Timer alert (sound, vibration, banner) and custom durations
- [x] Tutor: conversation history, Explain simply / Quiz me / Summarise my notes
- [x] Daily study stats (sessions today, minutes focused, daily goal)
- [x] Study tips and offline quiz questions in editable text files
- [ ] Run and tune panel positions/sizes in the PICO emulator; record the demo video
- [ ] Turn notes into flashcards for spaced repetition
- [ ] Voice input for the tutor
- [ ] Weekly stats and study streaks
- [ ] Optional study-room environment and ambient sounds
- [ ] Spatial widgets / pinned panels

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

[MIT](LICENSE) © 2026 Hauwa Ibrahim
