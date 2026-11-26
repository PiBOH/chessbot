<p align="center">
 <img src="logo.png" alt="ChessBOT logo" width="195">
</p>

<h1 align="center">ChessBOT</h1>

<p align="center">
 <b>A chess coach that watches your screen — entirely on your phone.</b><br>
 <sub>Board recognition, engine and moves never leave the device. No account, no cloud.</sub>
</p>

<p align="center">
 <a href="https://github.com/PiBOH/chessbot/releases/latest">
 <img src="https://img.shields.io/github/v/release/PiBOH/chessbot?include_prereleases&label=download&style=for-the-badge&color=4CAF50" alt="Download the latest release">
 </a>
 <a href="https://github.com/PiBOH/chessbot/releases">
 <img src="https://img.shields.io/github/downloads/PiBOH/chessbot/total?style=for-the-badge&color=blue" alt="Total downloads">
 </a>
 <a href="LICENSE">
 <img src="https://img.shields.io/github/license/PiBOH/chessbot?style=for-the-badge&color=brightgreen" alt="MIT license">
 </a>
 <a href="https://github.com/PiBOH/chessbot/commits/main">
 <img src="https://img.shields.io/github/last-commit/PiBOH/chessbot?style=for-the-badge" alt="Last commit">
 </a>
</p>

<p align="center">
 <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" alt="Android 8.0+">
 <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
 <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
 <img src="https://img.shields.io/badge/Offline-100%25-4CAF50?style=flat-square" alt="Works offline">
</p>

---

## ♟️ About ChessBOT

**ChessBOT** sits on top of any chess app or mobile site: it captures the screen, finds the board
from its grid contours, reads the position, asks a local engine for the best move and either plays it
with accessibility gestures or draws a guide arrow over the board.

It is a native Android app written in **Kotlin** and **Jetpack Compose**, targeting **Android 15
(SDK 35)** and running on **Android 8.0+**.

> **Local by default.** No position, move or preference leaves the phone unless you choose the optional
> AI engine, which sends the position to the endpoint you enter. The app itself only contacts the
> official repository for updates.

---

## Features

<table align="center" width="100%">
<tr valign="top">
<td width="50%">

### 🎯 Recognises the real board
- Contour detection finds the nine grid lines wherever the board sits on screen, not only in the centre.
- Piece colour and type are read against each square's own empty colour, with a centred scan as fallback
  for cut or covered boards.
- Works over any chess app or mobile site — no integration, no account.

</td>
<td width="50%">

### 🧠 A complete local engine
- Built-in Kotlin engine (FEN, legal moves, alpha-beta search) that always works, even without extra files.
- Engine screen: built-in, a local UCI binary downloaded from a link you paste, or an OpenAI-compatible
  AI endpoint (your own local server or provider). Only legal moves are accepted; anything else falls
  back to the built-in engine.
- Search depth from 4 to 24, play as White or Black.

</td>
</tr>
<tr valign="top">
<td width="50%">

### ♟️ Plays, or only suggests
- **Automatic moves** through the accessibility service, dragging the piece on the board.
- Your colour is read from the pieces at the bottom of the board, so the same install works for White
  and Black without changing a setting.
- **Guide arrow** overlay when automatic play is off.
- Long-press debounce on the assistant role, so holding the button does not start two sessions.

</td>
<td width="50%">

### 🪟 Floating bar
- A compact pill with evaluation, depth and the engine variation, modelled on the Gemini overlay.
- **Movable:** drag it anywhere on the screen; it opens at the top so it never covers a game's
  bottom buttons, and it stays inside the screen when you let go.
- Live state: *your move*, *waiting for the opponent*, *thinking*, *looking for the board*.
- Start and stop a match from the launcher, or use the app as the digital assistant.

</td>
</tr>
<tr valign="top">
<td width="50%">

### 🌍 Fourteen languages
- English, Italian, German, Spanish, French, Portuguese, Russian, Chinese, Japanese, Korean, Arabic, Hindi, Polish and Turkish.
- Per-app language picker, or follow the system language; the switch is applied without restarting.
- Arabic uses a right-to-left layout; the board and the engine are untouched by the interface language.

</td>
<td width="50%">

### 🔄 Updates from the source
- Checks GitHub releases on demand and shows the new version.
- Downloads the APK with progress and opens the installer.
- Signed release APK and SHA-256 published by CI for every tagged version.

</td>
</tr>
</table>

---

## 📲 Install

1. Open the [**latest release**](https://github.com/PiBOH/chessbot/releases/latest) page.
2. Download `ChessBOT.apk` (always the latest) or the versioned `ChessBOT_v<version>.apk`. A
   `ChessBOT-debug.apk` sits next to them only when the signed release could not be built.
3. Allow installation from unknown sources when Android asks.
4. Open ChessBOT, grant **screen capture**, **display over other apps** and — for automatic moves — the
   **touch control** accessibility service, then start a match. Each missing permission has an
   **Enable** action on the status list.
5. To start without opening the app, use **Start match** from the long-press menu of the ChessBOT icon,
   or bind that shortcut to a custom key with a key remapper.

> Requires **Android 8.0 (API 26)** or newer.

Prefer a terminal, or does your ROM hide the accessibility list? The [adb guide](docs/README.md) walks
through it step by step: [turn on USB debugging](docs/adb.md#usb-debug), [install ChessBOT from the
computer](docs/adb.md#install-app), [grant the permissions](docs/adb.md#permissions) and [read the
recognition log](docs/adb.md#read-log). It is translated into every app language and readable inside
the app (**About → tap the logo**).

### About Play Protect and "harmful app" warnings

ChessBOT uses screen capture and the accessibility service, and it is installed from GitHub instead
of a store. Android 13 and newer therefore treat it as a **restricted setting**, and some builds also
show a Play Protect or "app may be harmful" note. This is expected for any side-loaded app that can
see the screen; it is not a detection of malware, and the app is open source, so every line can be
checked here. What helps:

- **Android 13+:** *App info → ⋮ → Allow restricted settings*, then enable the touch service.
  ChessBOT links straight to that page from **Game settings → App info**.
- Install the signed `ChessBOT.apk` from this repository only, and compare its SHA-256 with the one
  published in the release notes.
- Keep the app up to date: the release is signed with the same key every time, so updates install
  over the previous version.

There is no way to remove the side-load warning while keeping the app outside Google Play, and
publishing to Play would ban screen-analysis of other apps. That trade-off is why the app ships here.

---

## 🛠️ Build from source

**Requirements:** [JDK 21](https://adoptium.net/), Android SDK 35 and Android Studio (or the command-line tools).

```bash
# 1. Clone
git clone https://github.com/PiBOH/chessbot.git
cd chessbot

# 2. Debug APK (signed with the local debug keystore)
./gradlew :app:assembleDebug

# 3. Unit tests (JVM)
./gradlew :app:testDebugUnitTest

# 4. Signed release APK
./gradlew :app:assembleRelease
```

The APK is written to `app/build/outputs/apk/`. The release build needs the signing material
(keystore and passwords): keep it outside the repository and never commit it.

---

## 🚀 Versioning and automatic releases

The single source of truth for the version is **`version.txt`**:

```text
0.2.0-nightly
```

Gradle reads it for `versionName` and derives `versionCode` from the numeric core
(`major*10000 + minor*100 + patch`); the workflow reads the same line to tag the release. A suffix
(`-nightly`, `-beta`, `-rc`) marks a prerelease, no suffix is a stable release.

- Push a commit to `main` whose message **starts with `v`** (for example `v0.2.0-nightly`):
  `.github/workflows/auto-release.yml` runs the unit tests, builds the signed release APK, creates the
  `v<version>` tag and publishes the GitHub release. The debug APK is built and attached only when the
  release cannot be signed.
- The release is a **prerelease** when the version has a suffix, a **stable release** otherwise.
- It can also be run by hand: **Actions → Auto Release → Run workflow** (version, build type, dry run).
- The `CHANGELOG.md` section for that version becomes the release notes; recent commits are used when
  there is none. `version.txt` and both changelogs change in the same commit.
- Assets follow the other PiBOH repositories: `ChessBOT.apk`, `ChessBOT_v<version>.apk` and
  `changelog.md`; the debug pair is added only when the signed release is unavailable.

For **signed** releases, add these repository secrets:

| Secret | Description |
| --- | --- |
| `KEYSTORE_BASE64` | base64 of the release keystore, one line (`base64 -w0 keystore.jks`) |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias inside the keystore |
| `KEY_PASSWORD` | password of that key |

Keep the keystore and its passwords backed up: without them you cannot publish updates that install
over the released app.

---

## 🗂️ Project structure

```text
app/src/main/java/com/piboh/chessbot/
├── MainActivity.kt            # Compose host, permissions, start/stop
├── core/                      # AppGraph, SessionBus, analysis coordinator, activation gate
├── data/                      # DataStore settings
├── engine/                    # Engine contract, UCI client, built-in engine
│   └── chess/                 # FEN, move generation, alpha-beta search
├── vision/                    # Board detection, piece classification, FEN building
├── capture/                   # MediaProjection → frames
├── accessibility/             # Touch control service and gesture driver
├── overlay/                   # Floating bar and guide arrow
├── assistant/                 # VoiceInteractionService for the assistant role
├── update/                    # GitHub release check and APK install
└── ui/                        # Material 3 theme, components and screens (dynamic colour)

.github/workflows/
└── auto-release.yml           # Tests, signed APK (debug as fallback), tag and GitHub release

docs/                          # adb guide in every app language (index: docs/README.md)
AGENTS.md                      # Architecture, conventions and rules
CONTRIBUTING.md                # Build, code rules and review times
SECURITY.md                    # Vulnerability reporting policy
CHANGELOG.md                   # Public release notes
CHANGELOG.dev.md               # Technical notes and known limits
```

Services talk only through `SessionBus`; no service holds a reference to another one.

---

## 🧪 Tests

```bash
./gradlew :app:testDebugUnitTest         # FEN, move generation, search, board contours, updates
./gradlew :app:assembleDebugAndroidTest  # Compiles the instrumented pipeline test
adb shell am instrument -w com.piboh.chessbot.test/androidx.test.runner.AndroidJUnitRunner
```

The instrumented test covers capture → recognition → move on a rendered board that is deliberately
off centre, and needs a device or emulator. On a real phone, [`adb logcat -s ChessBOT`](docs/adb.md#read-log)
prints what was read from the screen.

---

## 🔒 Privacy

ChessBOT collects nothing. There is no analytics, no telemetry, no advertising and no crash
reporting. Screen frames are analysed in memory and discarded; settings stay in the app's DataStore.
The app contacts `github.com/PiBOH/chessbot` for the optional update check. If you enable the AI engine,
the position is sent to the endpoint you configured and nowhere else; the API key is stored in the
app's private settings.

---

## ⚠️ Known limits

- Board detection is axis-aligned: perspective boards, boards cut by the screen edge or covered by an
  overlay fall back to the centred scan.
- Castling rights and en passant are not recognised, so the FEN always carries `-` for both.
- **Piece sets:** colour and type are read from the shape of the piece inside its square. Flat 2D sets
  (Neo, Classic, Alpha on chess.com, the default Lichess sets) are the supported ones; decorative 3D
  or heavily shaded sets can confuse the piece type and the position is rejected instead of played.
  If the bar keeps saying *looking for the board*, switch to a flat piece set in the chess app.
- The overlay is drawn by the app itself, so a board hidden behind the floating bar cannot be read:
  drag the bar away from the board.
- Aggressive ROMs (many Chinese and ZTE builds) kill background apps during a game: exempt ChessBOT
  from battery optimisation with the **Battery** row on the home screen.
- Recognition, gesture timing and the overlay are calibrated on real screens; report the device and
  the chess app you used in an issue if something drifts.

---

## ⚠️ Disclaimer

This project and its contents are **not affiliated with, funded, authorized, endorsed by, or in any
way associated with** chess.com, Lichess, ChessBase, or any other chess platform, or any of their
affiliates and subsidiaries. All trademarks and service marks belong to their respective owners.
ChessBOT is an independent project made for personal and educational use: use it only where the
rules of the platform you play on allow assistance.

---

## 📄 License

Released under the [MIT License](LICENSE).

---

<div align="center">

### Community & support

Report bugs, propose features or contribute code on GitHub.
Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request and [SECURITY.md](SECURITY.md)
for vulnerabilities. Issues and pull requests are answered within about a month; anything still open
after that is closed as *wontfix* and can be reopened with new information.

<a href="https://github.com/PiBOH/chessbot/issues/new/choose">
 <img src="https://img.shields.io/badge/Report%20a%20bug-EF4444?style=for-the-badge&logo=github&logoColor=white" alt="Report a bug">
</a>
<a href="https://github.com/PiBOH/chessbot/pulls">
 <img src="https://img.shields.io/badge/Pull%20requests-38BDF8?style=for-the-badge&logo=github&logoColor=white" alt="Pull requests">
</a>
<a href="https://github.com/PiBOH/chessbot/releases">
 <img src="https://img.shields.io/badge/Releases-4CAF50?style=for-the-badge&logo=github&logoColor=white" alt="Releases">
</a>

<br><br>

<sub>Made with ❤️ by <a href="https://piboh.github.io/">PiBOH</a></sub><br>
<sub>⭐ Star this repo if you find it useful!</sub>

</div>
