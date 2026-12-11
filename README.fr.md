<p align="center">
  <img src="docs/icon.png" width="112" alt="Icône de l’application Clipboard">
</p>

<h1 align="center">Multicopy to Clipboard</h1>

<p align="center">
  <b>Copier jusqu’à 40 textes dans le presse-papiers Android d’un seul geste</b><br>
  champs · mode espaces · mode point-virgule · modèles · fonctionne en arrière-plan · entièrement hors ligne
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence : Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 1.0" src="https://img.shields.io/badge/Version-1.0-success"></a>
  <img alt="Aucune autorisation Internet" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Français</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**Clipboard** est une application Android pour tous ceux qui doivent coller sans cesse le même
type d’informations – adresses, données de commande, réponses types. Vous remplissez jusqu’à
40 champs de texte, touchez une seule fois **Copier**, et l’application place les champs dans le
presse-papiers **l’un après l’autre, automatiquement**, avec une courte pause entre deux copies.
Chaque entrée apparaît ensuite dans l’historique du presse-papiers de votre clavier (par exemple
Samsung Keyboard ou Gboard) et peut être collée où vous voulez.

**Téléchargement :** l’APK se trouve sur la [page des versions](../../releases/latest). Android 8.0 ou plus récent est requis.

<p>
<img src="docs/screenshots/fr/1-language-selection.png" width="200" alt="Choix de la langue au premier démarrage">
<img src="docs/screenshots/fr/2-fields.png" width="200" alt="Champs remplis à partir d’un modèle">
<img src="docs/screenshots/fr/3-copying.png" width="200" alt="Copie en cours">
</p>
<p>
<img src="docs/screenshots/fr/4-semicolon-mode.png" width="200" alt="Mode point-virgule">
<img src="docs/screenshots/fr/5-template-editor.png" width="200" alt="Modifier un modèle">
<img src="docs/screenshots/fr/6-settings.png" width="200" alt="Paramètres">
</p>

## Fonctionnalités

- **Trois façons de saisir du texte**
  - **Champs** – de 1 à 40 champs de texte séparés.
  - **Espaces** – un seul champ ; chaque espace commence une nouvelle entrée, chaque mot est
    donc copié séparément.
  - **Point-virgule** – un seul champ ; chaque `;` commence une nouvelle entrée, une entrée peut
    donc contenir des espaces. Le `；` pleine chasse et le `؛` arabe fonctionnent aussi.
- **Modèles :** créer, modifier et supprimer des ensembles de champs nommés. Chaque champ a un
  libellé facultatif et un texte par défaut facultatif. Les champs actuels peuvent être
  enregistrés comme modèle en une seule étape.
- **Copie automatique :** une seule touche sur **Copier** – aucune autre touche entre les copies.
- **Travail en arrière-plan :** la copie continue quand vous passez à une autre application.
  Une notification affiche la progression et propose un bouton **Annuler**.
- **Paramètres :** pause entre deux copies (de 0,1 s à 30 s, 0,5 s par défaut) et **Ordre inversé**
  (la dernière entrée est copiée en premier ; la première se retrouve ainsi tout en haut de
  l’historique du presse-papiers).
- **11 langues :** anglais, allemand, chinois mandarin, hindi, espagnol, français, arabe (de
  droite à gauche), bengali, portugais, russe et ourdou. Au premier démarrage, l’application
  s’ouvre en anglais et demande votre langue ; vous pouvez la changer plus tard dans les paramètres.
- Bouton **Réinitialiser** pour toutes les saisies et bouton **Quitter**.
- **Journal de débogage** sous forme de fichier `.txt`, que vous pouvez afficher, partager,
  enregistrer ou supprimer dans l’application (détails plus bas).
- Vos saisies sont conservées lorsque Android ferme l’application en arrière-plan.

## Utilisation

1. Choisissez un mode en haut : **Champs**, **Espaces** ou **Point-virgule**.
2. Saisissez vos textes. En mode **Champs**, une touche sur un modèle remplit les champs,
   **Ajouter un champ** en ajoute, et **Enregistrer comme modèle** conserve les champs actuels.
3. Touchez **Copier**. Le bouton indique combien d’entrées seront copiées.
4. Passez à l’application où vous voulez coller et ouvrez l’historique du presse-papiers de votre
   clavier. Les entrées y arrivent l’une après l’autre.

En modes **Espaces** et **Point-virgule**, l’application affiche les entrées reconnues avant la
copie. S’il y en a plus de 40, seules les 40 premières sont copiées, et l’application vous le signale.

## Bon à savoir

- C’est votre clavier qui décide si chaque entrée apparaît dans l’**historique** du
  presse-papiers. S’il en manque, choisissez une pause plus longue dans **Paramètres → Copie**.
- Android ne conserve lui-même qu’une seule entrée courante. Après une copie complète, c’est la
  dernière entrée copiée.
- À partir d’Android 13, l’application demande une fois l’autorisation d’afficher des
  notifications. La copie fonctionne aussi sans ; seule la notification de progression manque alors.

## Confidentialité

- Aucune autorisation Internet, aucune analyse, aucune publicité, aucun compte.
- Les textes saisis, les modèles et le journal de débogage restent dans le stockage privé de
  l’application. Les sauvegardes et le transfert des données vers un autre appareil sont désactivés.
- Le journal de débogage ne contient jamais les textes saisis – seulement des nombres et des longueurs.

## Journal de débogage

Le journal aide à trouver les erreurs. Il est écrit automatiquement pendant les 24 heures qui
suivent l’installation, puis uniquement pendant la première minute après chaque démarrage de
l’application. Dans **Paramètres → Journal de débogage**, vous pouvez

- définir le nombre de minutes après chaque démarrage, ou journaliser en permanence,
- activer immédiatement la journalisation avec **Activer maintenant** (jusqu’à la fermeture de l’application),
- ouvrir le journal, le partager, l’enregistrer dans un fichier ou le supprimer.

## Autorisations

| Autorisation | Pourquoi |
|---|---|
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Continuer la copie pendant qu’une autre application est à l’écran |
| `POST_NOTIFICATIONS` | Afficher la progression et le bouton d’annulation dans la notification (facultatif) |
| `WAKE_LOCK` | Respecter les pauses si l’écran s’éteint pendant une copie |

## Vérifier le téléchargement

Le fichier `SHA256SUMS.txt` de la page des versions contient la somme de contrôle SHA-256 de l’APK.
L’APK est signé avec ce certificat (empreinte SHA-256) :

```
AC:7D:30:38:72:26:62:C4:B0:EC:64:89:E7:D3:20:71:71:47:BD:5B:5A:04:32:88:B0:22:56:1A:45:96:20:28
```

## Compiler à partir des sources

1. Ouvrez le dossier dans Android Studio (**File → Open**). Gradle se synchronise automatiquement
   (wrapper 8.14.3, Android Gradle Plugin 8.13.2, Kotlin 2.2.21, JDK 17 ou plus récent).
2. Choisissez la variante `githubDebug` et appuyez sur **Run ▶**, ou dans un terminal :
   ```
   ./gradlew assembleGithubDebug
   ```
3. Tests (tests unitaires et tests d’écran avec Robolectric) :
   ```
   ./gradlew testGithubDebugUnitTest
   ```
4. Pour une version release signée, créez le fichier `signing/github.properties` (le dossier est
   ignoré par Git) avec `storeFile`, `storePassword`, `keyAlias` et `keyPassword`, puis lancez
   `./gradlew assembleGithubRelease`. Sans ce fichier, l’APK release n’est pas signé.

Détails techniques : Kotlin, Jetpack Compose, Material 3, un service de premier plan pour la copie ;
`minSdk 26`, `targetSdk 36`. Aucune bibliothèque en dehors d’AndroidX.

### Structure du projet

```
app/src/main/java/app/multiclipboard/
  MainActivity.kt, MainViewModel.kt, App.kt
  core/   Splitter (formats de saisie), DebugLog + LogPolicy, Languages
  copy/   CopyService (service de premier plan), CopyController
  data/   paramètres, modèles et brouillon (JSON)
  ui/     écrans Compose
app/src/main/res/values-*/strings.xml   traductions
app/src/test/                           tests
```

## Licence

Apache License 2.0 – voir [LICENSE](LICENSE).

---

*Les traductions de cette page ont été réalisées avec l’aide de l’IA.*
