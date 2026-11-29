# WordSphere Android (Java)

A smartphone-first native Android starter project for an Afaan Oromoo ↔ English dictionary.

## Included
- Native Android app written in Java with XML layouts
- Responsive, scrollable smartphone interface
- Afaan Oromoo → English and English → Afaan Oromoo search
- Offline SQLite sample dictionary
- Word of the day card
- Word detail dialog with definition and example
- Favorites
- Recently viewed history
- Text-to-speech button (voice availability depends on the phone's installed TTS languages)
- Light/dark theme toggle
- Share app text

## Open and run
1. Download and extract `WordSphere.zip`.
2. Open Android Studio.
3. Choose **Open** and select the extracted `WordSphere` folder.
4. Allow Gradle sync. Use JDK 17 and Android SDK 35 (or let Android Studio install the required SDK).
5. Connect your Android phone with USB debugging enabled, or start an emulator.
6. Press **Run ▶**.

## Important
This is a working starter project, not a finished commercial dictionary. It contains a small sample word list so you can test the app. The accuracy and size of the Afaan Oromoo dictionary must be expanded and reviewed before public release. Daily notifications, cloud sync, advanced quizzes, and a full settings screen are not implemented in this first build.

## Build APK
In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
The debug APK is usually at `app/build/outputs/apk/debug/app-debug.apk`.
