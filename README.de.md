<p align="center">
  <img src="docs/icon.png" width="112" alt="App-Symbol von Clipboard">
</p>

<h1 align="center">Multicopy to Clipboard</h1>

<p align="center">
  <b>Bis zu 40 Texte mit einem Tipp in die Android-Zwischenablage kopieren</b><br>
  Felder · Leerzeichen-Modus · Semikolon-Modus · Vorlagen · arbeitet im Hintergrund · vollständig offline
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 1.0" src="https://img.shields.io/badge/Version-1.0-success"></a>
  <img alt="Keine Internet-Berechtigung" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Deutsch</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**Clipboard** ist eine Android-App für alle, die immer wieder dieselbe Art von Angaben einfügen
müssen – Adressen, Bestelldaten, Standardantworten. Du füllst bis zu 40 Textfelder aus, tippst
einmal auf **Kopieren**, und die App schreibt die Felder **automatisch nacheinander** in die
Zwischenablage, mit einer kurzen Pause zwischen zwei Kopiervorgängen. Jeder Eintrag erscheint
danach im Zwischenablage-Verlauf deiner Tastatur (zum Beispiel Samsung Keyboard oder Gboard)
und lässt sich überall einfügen.

**Download:** Die APK liegt auf der [Releases-Seite](../../releases/latest). Benötigt Android 8.0 oder neuer.

<p>
<img src="docs/screenshots/de/1-language-selection.png" width="200" alt="Sprachwahl beim ersten Start">
<img src="docs/screenshots/de/2-fields.png" width="200" alt="Felder aus einer Vorlage ausgefüllt">
<img src="docs/screenshots/de/3-copying.png" width="200" alt="Kopiervorgang läuft">
</p>
<p>
<img src="docs/screenshots/de/4-semicolon-mode.png" width="200" alt="Semikolon-Modus">
<img src="docs/screenshots/de/5-template-editor.png" width="200" alt="Vorlage bearbeiten">
<img src="docs/screenshots/de/6-settings.png" width="200" alt="Einstellungen">
</p>

## Funktionen

- **Drei Eingabeformate**
  - **Felder** – 1 bis 40 einzelne Textfelder.
  - **Leerzeichen** – ein Textfeld; jedes Leerzeichen beginnt einen neuen Eintrag, jedes Wort
    wird also einzeln kopiert.
  - **Semikolon** – ein Textfeld; jedes `;` beginnt einen neuen Eintrag, ein Eintrag darf also
    Leerzeichen enthalten. Das breite `；` und das arabische `؛` funktionieren ebenfalls.
- **Vorlagen:** benannte Feldsätze anlegen, ändern und löschen. Jedes Feld hat eine optionale
  Bezeichnung und einen optionalen Vorgabetext. Die aktuellen Felder lassen sich mit einem
  Schritt als Vorlage speichern.
- **Automatisches Kopieren:** ein Tipp auf **Kopieren** – kein weiterer Tipp zwischen den Kopiervorgängen.
- **Hintergrundarbeit:** Der Kopiervorgang läuft weiter, wenn du in eine andere App wechselst.
  Eine Benachrichtigung zeigt den Fortschritt und hat einen Knopf **Abbrechen**.
- **Einstellungen:** Pause zwischen zwei Kopiervorgängen (0,1 s bis 30 s, Standard 0,5 s) und
  **Umgekehrte Reihenfolge** (der letzte Eintrag wird zuerst kopiert, so steht der erste Eintrag
  im Zwischenablage-Verlauf ganz oben).
- **11 Sprachen:** Englisch, Deutsch, Mandarin-Chinesisch, Hindi, Spanisch, Französisch,
  Arabisch (von rechts nach links), Bengali, Portugiesisch, Russisch und Urdu. Beim ersten Start
  öffnet die App auf Englisch und fragt nach deiner Sprache; ändern lässt sie sich später in den
  Einstellungen.
- Knopf **Zurücksetzen** für alle Eingaben und ein Knopf **Beenden**.
- **Debug-Protokoll** als `.txt`-Datei, das du in der App ansehen, teilen, speichern oder
  löschen kannst (Einzelheiten unten).
- Deine Eingaben bleiben erhalten, wenn Android die App im Hintergrund schließt.

## Bedienung

1. Oben einen Modus wählen: **Felder**, **Leerzeichen** oder **Semikolon**.
2. Texte eingeben. Im Modus **Felder** füllt ein Tipp auf eine Vorlage die Felder aus, mit
   **Feld hinzufügen** kommen Felder dazu, und **Als Vorlage speichern** behält die aktuellen Felder.
3. Auf **Kopieren** tippen. Der Knopf zeigt, wie viele Einträge kopiert werden.
4. In die App wechseln, in der du einfügen willst, und den Zwischenablage-Verlauf der Tastatur
   öffnen. Die Einträge kommen dort einer nach dem anderen an.

In den Modi **Leerzeichen** und **Semikolon** zeigt die App die erkannten Einträge vor dem
Kopieren an. Sind es mehr als 40, werden nur die ersten 40 kopiert, und die App weist darauf hin.

## Gut zu wissen

- Ob jeder Eintrag im Zwischenablage-**Verlauf** erscheint, hängt von deiner Tastatur ab. Fehlen
  Einträge, unter **Einstellungen → Kopiervorgang** eine längere Pause wählen.
- Android selbst hält immer nur einen aktuellen Eintrag. Nach einem Durchgang ist das der zuletzt
  kopierte.
- Ab Android 13 fragt die App einmal nach der Erlaubnis für Benachrichtigungen. Kopiert wird auch
  ohne sie; es fehlt dann nur die Fortschrittsanzeige in der Benachrichtigung.

## Datenschutz

- Keine Internet-Berechtigung, keine Analyse, keine Werbung, keine Konten.
- Eingegebene Texte, Vorlagen und das Debug-Protokoll bleiben im privaten Speicher der App.
  Sicherungen und die Übertragung der App-Daten auf ein anderes Gerät sind ausgeschaltet.
- Das Debug-Protokoll enthält niemals die eingegebenen Texte – nur Anzahlen und Längen.

## Debug-Protokoll

Das Protokoll hilft bei der Fehlersuche. Es wird in den ersten 24 Stunden nach der Installation
automatisch geschrieben, danach nur in der ersten Minute nach jedem App-Start.
Unter **Einstellungen → Debug-Protokoll** kannst du

- die Anzahl der Minuten nach jedem Start festlegen oder dauerhaft protokollieren,
- die Protokollierung mit **Jetzt sofort aktivieren** sofort einschalten (bis die App beendet wird),
- das Protokoll öffnen und teilen, als Datei speichern oder löschen.

## Berechtigungen

| Berechtigung | Wozu |
|---|---|
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Weiterkopieren, während eine andere App auf dem Bildschirm ist |
| `POST_NOTIFICATIONS` | Fortschritt und Abbrechen-Knopf in der Benachrichtigung zeigen (optional) |
| `WAKE_LOCK` | Pausen genau einhalten, falls sich der Bildschirm während eines Durchgangs ausschaltet |

## Download prüfen

Die Datei `SHA256SUMS.txt` auf der Releases-Seite enthält die SHA-256-Prüfsumme der APK.
Die APK ist mit diesem Zertifikat signiert (SHA-256-Fingerabdruck):

```
AC:7D:30:38:72:26:62:C4:B0:EC:64:89:E7:D3:20:71:71:47:BD:5B:5A:04:32:88:B0:22:56:1A:45:96:20:28
```

## Aus dem Quellcode bauen

1. Den Ordner in Android Studio öffnen (**File → Open**). Gradle synchronisiert automatisch
   (Wrapper 8.14.3, Android Gradle Plugin 8.13.2, Kotlin 2.2.21, JDK 17 oder neuer).
2. Die Build-Variante `githubDebug` wählen und **Run ▶** drücken, oder im Terminal:
   ```
   ./gradlew assembleGithubDebug
   ```
3. Tests (Unit-Tests und Bildschirm-Tests mit Robolectric):
   ```
   ./gradlew testGithubDebugUnitTest
   ```
4. Für einen signierten Release-Build die Datei `signing/github.properties` anlegen (der Ordner
   wird von Git ignoriert) mit `storeFile`, `storePassword`, `keyAlias` und `keyPassword`, dann
   `./gradlew assembleGithubRelease` ausführen. Ohne diese Datei bleibt die Release-APK unsigniert.

Technische Angaben: Kotlin, Jetpack Compose, Material 3, ein Vordergrunddienst für das Kopieren;
`minSdk 26`, `targetSdk 36`. Keine Bibliotheken außer AndroidX.

### Projektaufbau

```
app/src/main/java/app/multiclipboard/
  MainActivity.kt, MainViewModel.kt, App.kt
  core/   Splitter (Eingabeformate), DebugLog + LogPolicy, Languages
  copy/   CopyService (Vordergrunddienst), CopyController
  data/   Einstellungen, Vorlagen und Entwurf (JSON)
  ui/     Compose-Bildschirme
app/src/main/res/values-*/strings.xml   Übersetzungen
app/src/test/                           Tests
```

## Lizenz

Apache License 2.0 – siehe [LICENSE](LICENSE).

---

*Die Übersetzungen dieser Seite wurden mit Hilfe von KI erstellt.*
