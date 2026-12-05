# Tutor Log 📓✨

A modern retro tutor log application built with **Kotlin** and **Jetpack Compose** for Android. Designed with a Wes Anderson–inspired aesthetic, tactile retro ledger cards, and local-first persistence.

---

## 🎨 Color Palette

Built strictly around your chosen color palette:

| Name | Hex Code | Purpose |
| :--- | :--- | :--- |
| **Sinopia** | `#D7340B` | Primary action accents, retro stamp badges, FAB, duration indicators |
| **Vanilla** | `#E0DDAE` | Warm vintage parchment canvas, navigation bar, tactile ledger background |
| **Caribbean** | `#336467` | Deep slate teal headers, status bar, card borders, typography |

---

## 🚀 Key Features

1. **Activity Session Logging**:
   - **Student / Subject**: Autocomplete chip suggestions from previously logged students.
   - **Date Picker**: Retro calendar dialog defaults to today, with a day-of-week date stamp.
   - **Start & End Time Pickers**: Interactive retro dial pickers.
   - **Real-Time Duration Calculation**: Auto-computes and displays elapsed session hours and minutes (e.g., `1h 30m`).
   - **Notes & Activities**: Multiline notepad area for lesson notes, topics covered, and homework.

2. **Local Storage on Phone**:
   - Powered by a local SQLite database (`tutor_log.db`).
   - 100% offline — your data stays private and safe on your device.
   - Fast indexing on session date and time for instant load times.

3. **Share to Samsung Notes & Other Apps**:
   - Tap **SHARE** or **SHARE LEDGER** to open the export preview dialog.
   - Choose export scope:
     - **All logs saved up to today** (default)
     - **All recorded logs**
     - **Current filtered view**
   - Triggers Android's native share sheet (`Intent.createChooser`), allowing you to select **Samsung Notes**, **Google Keep**, **WhatsApp**, **Email**, or copy directly to clipboard.
   - Generates a cleanly formatted text ledger:
     ```text
     ╔══════════════════════════════════════════╗
     ║           TUTOR ACTIVITY LOG             ║
     ╚══════════════════════════════════════════╝
     Period: ALL LOGS SAVED UP TO TODAY (<date>)
     Total Sessions: <count>
     Total Hours Logged: <duration>
     ──────────────────────────────────────────
     [01] <date> (<day>)
          Student: <name> (<subject>)
          Time:    <start> – <end> (<duration>)
          Notes:   <lesson notes>
     ...
     ```

4. **Modern Retro UI & Dashboard**:
   - **Stats Ledger**: Live counters for total hours taught, total sessions, and student count.
   - **Date Filters**: Filter by `All Time`, `Up to Today`, `This Month`, `This Week`, or `Today`.
   - **Instant Search**: Search across student names, subjects, and session notes.
   - **Tactile Cards**: Offset solid shadows, crisp ink borders, and depression animations.

---

## 🛠️ Build and Install

### Requirements
- Android Studio with Android SDK 35 installed.
- JDK 17 (the Gradle wrapper downloads the configured Gradle version).
- Android 8.0 (API 26) or later to run the app.

### Build a debug APK

From the project root:

```bash
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Install on a connected Android phone

Enable USB debugging on the phone, connect it to your computer, then run:

```bash
./gradlew installDebug
```

Alternatively, open the project root in Android Studio, wait for Gradle sync to finish, select a device, and click **Run (▶)**.
