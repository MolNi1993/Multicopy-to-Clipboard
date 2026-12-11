<p align="center">
  <img src="docs/icon.png" width="112" alt="Clipboard app icon">
</p>

<h1 align="center">Multicopy to Clipboard</h1>

<p align="center">
  <b>Copy up to 40 texts to the Android clipboard with a single tap</b><br>
  fields · space mode · semicolon mode · templates · works in the background · fully offline
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 1.0" src="https://img.shields.io/badge/Version-1.0-success"></a>
  <img alt="No internet permission" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**Clipboard** is an Android app for everyone who has to paste the same kind of information
again and again – addresses, order data, standard replies. You fill in up to 40 text fields,
tap **Copy** once, and the app writes the fields to the clipboard **one after another,
automatically**, with a short pause between two copies. Every entry then appears in the
clipboard history of your keyboard (for example Samsung Keyboard or Gboard), ready to be pasted
wherever you need it.

**Download:** the APK is on the [Releases page](../../releases/latest). Requires Android 8.0 or later.

<p>
<img src="docs/screenshots/en/1-language-selection.png" width="200" alt="Language selection on first start">
<img src="docs/screenshots/en/2-fields.png" width="200" alt="Fields filled from a template">
<img src="docs/screenshots/en/3-copying.png" width="200" alt="Copying in progress">
</p>
<p>
<img src="docs/screenshots/en/4-semicolon-mode.png" width="200" alt="Semicolon mode">
<img src="docs/screenshots/en/5-template-editor.png" width="200" alt="Template editor">
<img src="docs/screenshots/en/6-settings.png" width="200" alt="Settings">
</p>

## Features

- **Three ways to enter text**
  - **Fields** – 1 to 40 separate text fields.
  - **Spaces** – one text field; every space starts a new entry, so each word is copied on its own.
  - **Semicolon** – one text field; every `;` starts a new entry, so an entry may contain spaces.
    The full-width `；` and the Arabic `؛` work as well.
- **Templates:** create, change and delete named sets of fields. Each field has an optional
  label and an optional default text. The current fields can be saved as a template in one step.
- **Automatic copying:** one tap on **Copy** – no further tap between the copies.
- **Background work:** the copying keeps running when you switch to another app. A notification
  shows the progress and has a **Cancel** button.
- **Settings:** pause between two copies (0.1 s to 30 s, default 0.5 s) and **Reverse order**
  (the last entry is copied first, so the first entry ends up at the top of the clipboard history).
- **11 languages:** English, German, Mandarin Chinese, Hindi, Spanish, French, Arabic
  (right to left), Bengali, Portuguese, Russian and Urdu. On the first start the app opens in
  English and asks for your language; you can change it later in the settings.
- **Reset** button for all inputs and an **Exit** button.
- **Debug log** as a `.txt` file that you can view, share, save or delete in the app (details below).
- Your inputs are kept when Android closes the app in the background.

## How to use

1. Choose a mode at the top: **Fields**, **Spaces** or **Semicolon**.
2. Enter your texts. In **Fields** mode you can tap a template to fill in the fields, add fields
   with **Add field**, and keep the current fields with **Save as template**.
3. Tap **Copy**. The button shows how many entries will be copied.
4. Switch to the app where you want to paste and open the clipboard history of your keyboard.
   The entries arrive there one by one.

In **Spaces** and **Semicolon** mode the app shows the recognised entries before you copy.
If there are more than 40, only the first 40 are copied, and the app tells you so.

## Good to know

- Whether every entry appears in the clipboard **history** depends on your keyboard. If entries
  are missing, choose a longer pause in **Settings → Copying**.
- Android itself keeps only one current clipboard entry. After a run this is the entry copied last.
- On Android 13 and later the app asks once for permission to show notifications. Copying also
  works without it; only the progress notification is missing then.

## Privacy

- No internet permission, no analytics, no ads, no accounts.
- Entered texts, templates and the debug log stay in the app's private storage. Backups and
  device-to-device transfer of the app data are switched off.
- The debug log never contains the texts you enter – only counts and lengths.

## Debug log

The log helps to find errors. It is written automatically during the first 24 hours after
installation, and afterwards only during the first minute after each app start.
In **Settings → Debug log** you can

- set the number of minutes after each start, or log permanently,
- switch logging on instantly with **Activate now** (until the app is closed),
- open the log and share it, save it as a file or delete it.

## Permissions

| Permission | Why |
|---|---|
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Keep copying while another app is on the screen |
| `POST_NOTIFICATIONS` | Show progress and the cancel button in the notification (optional) |
| `WAKE_LOCK` | Keep the pauses exact if the screen switches off during a run |

## Verify the download

The file `SHA256SUMS.txt` on the Releases page contains the SHA-256 checksum of the APK.
The APK is signed with this certificate (SHA-256 fingerprint):

```
AC:7D:30:38:72:26:62:C4:B0:EC:64:89:E7:D3:20:71:71:47:BD:5B:5A:04:32:88:B0:22:56:1A:45:96:20:28
```

## Build from source

1. Open the folder in Android Studio (**File → Open**). Gradle syncs automatically
   (wrapper 8.14.3, Android Gradle Plugin 8.13.2, Kotlin 2.2.21, JDK 17 or later).
2. Select the build variant `githubDebug` and press **Run ▶**, or in a terminal:
   ```
   ./gradlew assembleGithubDebug
   ```
3. Tests (unit tests and screen tests with Robolectric):
   ```
   ./gradlew testGithubDebugUnitTest
   ```
4. For a signed release build, create the file `signing/github.properties` (the folder is
   ignored by Git) with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`, then run
   `./gradlew assembleGithubRelease`. Without this file the release APK stays unsigned.

Technical details: Kotlin, Jetpack Compose, Material 3, a foreground service for the copying;
`minSdk 26`, `targetSdk 36`. No libraries apart from AndroidX.

### Project structure

```
app/src/main/java/app/multiclipboard/
  MainActivity.kt, MainViewModel.kt, App.kt
  core/   Splitter (input formats), DebugLog + LogPolicy, Languages
  copy/   CopyService (foreground service), CopyController
  data/   settings, templates and draft storage (JSON)
  ui/     Compose screens
app/src/main/res/values-*/strings.xml   translations
app/src/test/                           tests
```

## License

Apache License 2.0 – see [LICENSE](LICENSE).

---

*The translations of this page were made with the help of AI.*
