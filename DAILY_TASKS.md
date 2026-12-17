# Daily tasks: one small commit a day from your phone

This guide gives you **40 small, safe changes**, one for each day from **18 December 2026 to 26 January 2027** (and ideas to keep going until February). Each one is a real change to the app or its documentation: the study tips and quiz questions you add really appear in the app.

Why daily? The PICO Space Program perk portal gives **+5 points for each day you commit**, and it likes to see commits spread over time. **One commit a day is enough.** Doing more on the same day does not earn more.

---

## How to edit and commit a file from your phone

You only need your phone's web browser (Chrome is fine) and your GitHub login.

1. Open **https://github.com/Hauwarh/study-space-pico** and make sure you are signed in (your picture shows at the top right).
2. Tap through the folders to the file for today's task. For example, for `app/src/main/assets/study_tips.txt` tap **app**, then **src**, then **main**, then **assets**, then **study_tips.txt**.
   - Shortcut: type the address directly, for example
     `https://github.com/Hauwarh/study-space-pico/edit/main/app/src/main/assets/study_tips.txt`
     opens that file straight in the editor (replace the part after `main/` with any file path from this guide).
3. Tap the **pencil icon** (Edit this file). If you can't see it, tap the **⋯** (three dots) menu at the top right of the file and choose **Edit file**. If neither shows, open your browser menu and tick **Desktop site**.
4. Make the change described in the task. Tap at the end of the last line and press Enter to start a new line.
5. Tap the green **Commit changes...** button.
6. In the box that pops up, type the **commit message** suggested in the task (you can use your own words). Leave **Commit directly to the main branch** selected.
7. Tap **Commit changes**. Done! Your commit now shows on the repo's front page and in the commit history.

**Check your work:** after committing, open the file again and read your change. If something looks wrong, just edit it again and commit with a message like "Fix typo in study tips". That is a perfectly normal commit too.

---

## The golden rules

1. **Only edit the files listed below.** Each task names exactly one file.
2. **Change one thing at a time**, exactly like the example.
3. **Never paste an API key, password or token** into any file. The repo is public.
4. In the **.txt files**: one item per line. Lines starting with `#` are notes for humans and are ignored by the app.
5. In **quiz_questions.txt**: every line is `question | answer`. The `|` is the vertical bar key (on most phone keyboards it is on the second symbols page, `=\<`).
6. In the **.xml files**: only change what is **between `>` and `<`**. Don't delete or change the parts inside `< >`.
   - In `study_texts.xml`, an apostrophe must be typed as `\'`, for example `Let\'s study`. Don't use `&` or `<` in a text.
   - Colours are 8-character hex codes like `#FF7C9CFF`: keep the `#` and `FF` at the start and change the other six characters. Find codes at https://htmlcolorcodes.com (add `FF` after the `#`).
   - Timer settings are whole numbers only, inside the allowed range written above each line.

### Files that are safe to edit

| File | What it controls |
|---|---|
| `app/src/main/assets/study_tips.txt` | Study tips shown on the Focus Timer panel |
| `app/src/main/assets/quiz_questions.txt` | Practice questions for the tutor's **Quiz me** button |
| `app/src/main/res/values/study_texts.xml` | Panel titles and messages |
| `app/src/main/res/values/study_colors.xml` | The app's colours |
| `app/src/main/res/values/timer_settings.xml` | Default timer lengths and your daily goal |
| `README.md` | The project's front page |
| `CHANGELOG.md` | The list of changes |
| `docs/LEARNING_LOG.md` | Your personal learning log |

### Files NOT to touch

- Anything ending in **.kt** (the Kotlin code) or **.kts** (build settings)
- `AndroidManifest.xml`, `gradle.properties`, `settings.gradle.kts`, anything in the `gradle/` folder, `gradlew`, `gradlew.bat`
- Any other file in `app/src/main/res/` that is not in the table above (for example `strings.xml`, `colors.xml`, `themes.xml`, `drawables_3d.xml`), and the images
- `LICENSE` and `local.properties.example`

A mistake in these files can stop the app from building, and without a laptop it's hard to check. If you ever change one by accident, open the file, tap **History** (the clock icon), compare with the previous version, and edit it back.

---

## The 40 daily tasks

Tip: tick each one off in your head (or in your learning log) as you go. If you miss a day, just continue with the next task the following day.

### Day 1 · Fri, 18 Dec 2026: Add a study tip about the timer

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom of the file with your own study tip.
- **Example:**

```
Short focused sessions beat long tired ones, so trust the timer.
```

- **Commit message:** `Add study tip about focus sessions`

### Day 2 · Sat, 19 Dec 2026: Add two Python quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two new lines at the bottom. Each line is `question | answer`.
- **Example:**

```
What keyword starts a function in Python? | def
What does print() do in Python? | It shows text on the screen
```

- **Commit message:** `Add Python quiz questions`

### Day 3 · Sun, 20 Dec 2026: Start your learning log

- **File:** `docs/LEARNING_LOG.md`
- **What to do:** Under the line `## Entries`, add today's date and one or two sentences about what you learned or did.
- **Example:**

```
### 20 December 2026
- Learned how to edit and commit a file from my phone on GitHub.
```

- **Commit message:** `Add first learning log entry`

### Day 4 · Mon, 21 Dec 2026: Change the 'session finished' green

- **File:** `app/src/main/res/values/study_colors.xml`
- **What to do:** In the `study_success` line, change only the hex code between `>` and `<`.
- **Example:**

```
<color name="study_success">#FF4CAF50</color>
```

- **Commit message:** `Change success colour to a brighter green`

### Day 5 · Tue, 22 Dec 2026: Add an 'About the author' section to the README

- **File:** `README.md`
- **What to do:** Just above the line `## License`, add a short section about you.
- **Example:**

```
## About the author

Hauwa Ibrahim, a student at Bayero University Kano, Nigeria, interested in data, machine learning and AI.

```

- **Commit message:** `Add About the author section to README`

### Day 6 · Wed, 23 Dec 2026: Add a study tip about sleep

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Revise for 10 minutes before bed, then sleep: your brain keeps working on it.
```

- **Commit message:** `Add study tip about sleep`

### Day 7 · Thu, 24 Dec 2026: Add two machine learning quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is overfitting? | When a model learns the training data too closely and does badly on new data
What is a label in supervised learning? | The correct answer the model learns to predict
```

- **Commit message:** `Add machine learning quiz questions`

### Day 8 · Fri, 25 Dec 2026: Change the 'great work' message

- **File:** `app/src/main/res/values/study_texts.xml`
- **What to do:** Change the words inside the `timer_done_focus` line. Remember: write an apostrophe as `\'`.
- **Example:**

```
<string name="timer_done_focus">Well done! Stretch and drink some water.</string>
```

- **Commit message:** `Update focus session finished message`

### Day 9 · Sat, 26 Dec 2026: Add a changelog entry

- **File:** `CHANGELOG.md`
- **What to do:** Under `## Unreleased`, add a line starting with `- ` that describes a change you made this week.
- **Example:**

```
- Changed the message shown when a focus session ends
```

- **Commit message:** `Add changelog entry for new timer message`

### Day 10 · Sun, 27 Dec 2026: Raise your daily session goal

- **File:** `app/src/main/res/values/timer_settings.xml`
- **What to do:** In the `daily_session_goal` line, change the number (whole numbers 1 to 20 only).
- **Example:**

```
<integer name="daily_session_goal">8</integer>
```

- **Commit message:** `Raise daily focus session goal to 8`

### Day 11 · Mon, 28 Dec 2026: Add two biology quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the powerhouse of the cell? | The mitochondria
What carries oxygen in the blood? | Red blood cells (haemoglobin)
```

- **Commit message:** `Add biology quiz questions`

### Day 12 · Tue, 29 Dec 2026: Add a study tip about active recall

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Close your notes and write down everything you remember, then check what you missed.
```

- **Commit message:** `Add active recall study tip`

### Day 13 · Wed, 30 Dec 2026: Add a 'How to use' section to the README

- **File:** `README.md`
- **What to do:** Just above `## Project structure`, add three short steps that explain how a student uses the app.
- **Example:**

```
## How to use

1. Write your lecture notes in the Notes panel.
2. Start a 25-minute focus session.
3. When the break starts, tap Quiz me in the AI Tutor.

```

- **Commit message:** `Add How to use section to README`

### Day 14 · Thu, 31 Dec 2026: Change the main accent colour

- **File:** `app/src/main/res/values/study_colors.xml`
- **What to do:** Change the hex code in the `study_accent` line. This colours the panel titles.
- **Example:**

```
<color name="study_accent">#FFB388FF</color>
```

- **Commit message:** `Change accent colour to soft purple`

### Day 15 · Fri, 1 Jan 2027: Learning log entry

- **File:** `docs/LEARNING_LOG.md`
- **What to do:** Add today's date and what you learned this week (one to three lines) at the end of the file.
- **Example:**

```
### 1 January 2027
- Learned that colours are written as #AARRGGBB hex codes.
```

- **Commit message:** `Add learning log entry`

### Day 16 · Sat, 2 Jan 2027: Add two chemistry quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the chemical formula of water? | H2O
What is the pH of pure water? | 7
```

- **Commit message:** `Add chemistry quiz questions`

### Day 17 · Sun, 3 Jan 2027: Personalise the tutor's welcome message

- **File:** `app/src/main/res/values/study_texts.xml`
- **What to do:** Change the words inside the `tutor_welcome` line (use `\'` for an apostrophe).
- **Example:**

```
<string name="tutor_welcome">Hi! I am your study buddy. What are we learning today?</string>
```

- **Commit message:** `Personalise tutor welcome message`

### Day 18 · Mon, 4 Jan 2027: Add a study tip about breaks

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Walk away from your screen during breaks. Your eyes need rest too.
```

- **Commit message:** `Add study tip about breaks`

### Day 19 · Tue, 5 Jan 2027: Add two maths quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is 15% of 200? | 30
What is the square root of 81? | 9
```

- **Commit message:** `Add maths quiz questions`

### Day 20 · Wed, 6 Jan 2027: Changelog: summarise the last two weeks

- **File:** `CHANGELOG.md`
- **What to do:** Under `## Unreleased`, add one or two `- ` lines about the content you added.
- **Example:**

```
- Added new quiz questions for Python, biology, chemistry and maths
- Added more study tips
```

- **Commit message:** `Add changelog entries for new content`

### Day 21 · Thu, 7 Jan 2027: Add a 'Why I built this' paragraph

- **File:** `README.md`
- **What to do:** Just under the `## Concept` paragraph (before the numbered list), add a short paragraph in your own words.
- **Example:**

```
I built Study Space because I study from my phone and get distracted easily. I wanted a calm place where my notes, timer and a tutor are all around me.
```

- **Commit message:** `Explain why I built Study Space in README`

### Day 22 · Fri, 8 Jan 2027: Add two statistics quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the median of 2, 5, 9? | 5
What is the mean of 2, 4, 6? | 4
```

- **Commit message:** `Add statistics quiz questions`

### Day 23 · Sat, 9 Jan 2027: Add a study tip about exams

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Practise with past exam papers under a timer, just like the real exam.
```

- **Commit message:** `Add exam practice study tip`

### Day 24 · Sun, 10 Jan 2027: Change the Notes subtitle

- **File:** `app/src/main/res/values/study_texts.xml`
- **What to do:** Change the words inside the `notes_subtitle` line.
- **Example:**

```
<string name="notes_subtitle">Your ideas, saved as you type.</string>
```

- **Commit message:** `Update Notes panel subtitle`

### Day 25 · Mon, 11 Jan 2027: Learning log entry

- **File:** `docs/LEARNING_LOG.md`
- **What to do:** Add today's date and one to three lines at the end of the file.
- **Example:**

```
### 11 January 2027
- Read about how the Gemini API answers questions in the AI Tutor.
```

- **Commit message:** `Add learning log entry`

### Day 26 · Tue, 12 Jan 2027: Add two computer science quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What does RAM stand for? | Random Access Memory
How many bits are in a byte? | 8
```

- **Commit message:** `Add computer science quiz questions`

### Day 27 · Wed, 13 Jan 2027: Tweak the colour of your chat messages

- **File:** `app/src/main/res/values/study_colors.xml`
- **What to do:** Change the hex code in the `study_user_message` line (choose a light colour so it is easy to read).
- **Example:**

```
<color name="study_user_message">#FFFFF3C4</color>
```

- **Commit message:** `Change colour of my tutor chat messages`

### Day 28 · Thu, 14 Jan 2027: Add an FAQ section to the README

- **File:** `README.md`
- **What to do:** Just above `## License`, add a short FAQ with two questions.
- **Example:**

```
## FAQ

**Do I need internet?** Only for the AI Tutor. Notes, timer and practice questions work offline.

**Where are my notes saved?** On the headset only.

```

- **Commit message:** `Add FAQ section to README`

### Day 29 · Fri, 15 Jan 2027: Add a study tip about planning

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Write tomorrow's three most important study tasks before you sleep.
```

- **Commit message:** `Add planning study tip`

### Day 30 · Sat, 16 Jan 2027: Add two geography quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the longest river in Africa? | The Nile
What is the largest city in Nigeria by population? | Lagos
```

- **Commit message:** `Add geography quiz questions`

### Day 31 · Sun, 17 Jan 2027: Change when the long break comes

- **File:** `app/src/main/res/values/timer_settings.xml`
- **What to do:** Change the number in the `sessions_before_long_break` line (whole numbers 2 to 8 only).
- **Example:**

```
<integer name="sessions_before_long_break">3</integer>
```

- **Commit message:** `Give a long break after every 3 focus sessions`

### Day 32 · Mon, 18 Jan 2027: Changelog entry

- **File:** `CHANGELOG.md`
- **What to do:** Under `## Unreleased`, add a `- ` line about your recent changes.
- **Example:**

```
- Long break now comes after every 3 focus sessions
```

- **Commit message:** `Add changelog entry for long break change`

### Day 33 · Tue, 19 Jan 2027: Add two English grammar quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the plural of child? | Children
Which word is a verb: run, blue, table? | Run
```

- **Commit message:** `Add English grammar quiz questions`

### Day 34 · Wed, 20 Jan 2027: Add an Acknowledgements section

- **File:** `README.md`
- **What to do:** Just above `## License`, thank the tools and people that helped.
- **Example:**

```
## Acknowledgements

- PICO for the Spatial SDK and the PICO Space Program
- Google Gemini for the AI Tutor
- Grok Bot, the AI agent that helped write the code

```

- **Commit message:** `Add acknowledgements to README`

### Day 35 · Thu, 21 Jan 2027: Add a study tip about group study

- **File:** `app/src/main/assets/study_tips.txt`
- **What to do:** Add one new line at the bottom.
- **Example:**

```
Study with a friend once a week and quiz each other.
```

- **Commit message:** `Add group study tip`

### Day 36 · Fri, 22 Jan 2027: Add two AI quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What does LLM stand for? | Large Language Model
What is a prompt? | The instruction or question you give to an AI model
```

- **Commit message:** `Add AI quiz questions`

### Day 37 · Sat, 23 Jan 2027: Rename the study tip heading

- **File:** `app/src/main/res/values/study_texts.xml`
- **What to do:** Change the words inside the `tip_heading` line.
- **Example:**

```
<string name="tip_heading">Tip for this session</string>
```

- **Commit message:** `Rename study tip heading`

### Day 38 · Sun, 24 Jan 2027: Learning log entry

- **File:** `docs/LEARNING_LOG.md`
- **What to do:** Add today's date and what you learned this month at the end of the file.
- **Example:**

```
### 24 January 2027
- Made a commit every day for over a month!
```

- **Commit message:** `Add learning log entry`

### Day 39 · Mon, 25 Jan 2027: Add two physics quiz questions

- **File:** `app/src/main/assets/quiz_questions.txt`
- **What to do:** Add two `question | answer` lines at the bottom.
- **Example:**

```
What is the unit of force? | The newton
What is the speed of light, roughly? | 300,000 km per second
```

- **Commit message:** `Add physics quiz questions`

### Day 40 · Tue, 26 Jan 2027: Start a new version in the changelog

- **File:** `CHANGELOG.md`
- **What to do:** Change the heading `## Unreleased` to `## 0.3.0 - ` plus today's date, then add a new empty `## Unreleased` heading above it with one line `- (add new entries here)`.
- **Example:**

```
## Unreleased

- (add new entries here)

## 0.3.0 - 26 January 2027
```

- **Commit message:** `Release version 0.3.0 in changelog`

---

## After Day 40 (27 January to 1 February and beyond)

Keep going with the same kinds of change, one per day:

- Add a study tip (`app/src/main/assets/study_tips.txt`), commit message: `Add study tip about ...`
- Add two quiz questions on a subject you are studying (`app/src/main/assets/quiz_questions.txt`), commit message: `Add ... quiz questions`
- Write a learning log entry (`docs/LEARNING_LOG.md`), commit message: `Add learning log entry`
- Add a changelog line under `## Unreleased` (`CHANGELOG.md`)
- Fix a typo or improve a sentence in the README

Good luck, Hauwa. You've got this! 💪
