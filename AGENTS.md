# AGENTS.md

Instructions for anyone (human or agent) changing ChessBOT.

## What this project is

ChessBOT is a native Android app (Kotlin + Jetpack Compose) that watches a chess board on screen,
recognises the position locally, asks a chess engine running on the phone for the best move and plays
it through the accessibility service, or draws a guide arrow when automatic play is off.

Board recognition, the built-in engine and the moves stay on the device. The app itself contacts only
`https://github.com/PiBOH/chessbot` releases, for the update check and download. The optional engine
modes are user-configured and off by default: a UCI binary URL the user pastes, or an
OpenAI-compatible endpoint they choose (a local server or their own provider). Never ship a default
endpoint, key or telemetry, and never call an engine endpoint while the built-in engine is selected.

## Mandatory skill: ponytail

Every UI component, flow and animation is built with the `ponytail` skill (`.agents/skills/ponytail`,
installed with `npx skills add dietrichgebert/ponytail --skill ponytail`).

In practice:

- The smallest change that fully solves the problem wins. No speculative abstractions, options or
  "for later" code.
- Reuse an existing composable, helper or platform API before writing a new one.
- Comment only the why that the code cannot express, in one line. Known limits use
  `shortcut: <limit>, <when to upgrade>`.
- Every non-trivial branch, parser or search gets one small unit test under `app/src/test`.
- Never cut validation, error handling, security, accessibility or hardware calibration.

## Architecture (all local)

```
app/src/main/java/com/piboh/chessbot/
├── ChessBotApplication.kt        Application + AppGraph bootstrap
├── MainActivity.kt               Compose host, projection permission, start/stop
├── core/                         AppGraph, SessionBus, AnalysisCoordinator, ActivationGate
├── data/SettingsStore.kt         DataStore preferences
├── engine/                       Engine contract, built-in engine, UCI client, optional API engine
│   └── chess/                    FEN, move generation, alpha-beta search
├── vision/                       Board detection, piece classification, FEN building
├── capture/ScreenCaptureService.kt  MediaProjection → frames
├── accessibility/                AccessibilityService + gesture driver
├── overlay/                      Floating bar (Compose) + arrow layer (Canvas)
├── assistant/                    VoiceInteractionService/Session + recognition stub
├── update/                       GitHub release check and APK install
└── ui/                           Theme, liquid glass components, screens
```

Data flow: `ScreenCaptureService` → `SessionBus.frames` → `AnalysisCoordinator` (recognise → FEN →
turn) → `EngineController` → `SessionBus.thought` → overlay bar, and either
`MoveGestureDriver` (accessibility) or the arrow layer.

Services talk through `SessionBus` only. No service holds a reference to another service.

## Branding rules

- The official logo is `logo.png` in the repository root and `res/drawable/logo.png` in the app.
  It is the launcher icon and the brand element on the About screen. Never replace it with a
  generated placeholder.
- **Never show the application id or any package name in the UI.** No settings row, no about row, no
  error message, no accessibility description, no notification, no test string. The id exists only in
  `build.gradle.kts`, `AndroidManifest.xml`, XML service metadata and `package` declarations.
- Name the app `ChessBOT`, author `PiBOH`, repository `https://github.com/PiBOH/chessbot`.
- UI follows the Apple Human Interface Guidelines: large titles, grouped inset cards, generous
  spacing, one accent color, translucent "liquid glass" surfaces, motion that explains state.

## Version and changelog are one unit

1. `version.txt` (root, `MAJOR.MINOR.PATCH` with an optional SemVer suffix such as `-nightly`,
   `-beta` or `-rc`) is the only version source. `app/build.gradle.kts` reads it for `versionName`
   and derives `versionCode` from the numeric core as `major*10000 + minor*100 + patch`.
2. A non-empty suffix is a prerelease; no suffix is a stable release. The workflow derives the
   channel from the suffix, so nothing else has to be declared.
3. Bump `version.txt` and add an entry to **both** changelogs in the same commit:
   - `CHANGELOG.md` for user-facing notes, headed `## [x.y.z] - YYYY-MM-DD` (suffix included in the
     heading when there is one).
   - `CHANGELOG.dev.md` for technical notes, migrations and known limits.
4. `Auto Release` (`.github/workflows/auto-release.yml`) publishes on a push to `main` whose head
   commit message starts with `v`; the workflow creates the `v<version>` tag itself.
5. Never reuse or decrement a published version, and never make a stable release sort below an
   earlier prerelease of the same series.

## Language strings

`locales_config.xml`, `res/values/strings.xml` and `res/values-<lang>/strings.xml` move together.
Every locale in the config needs a `values-<tag>/strings.xml` with the same keys as the English file,
and every string file must be listed in the config. A locale is listed only when its strings exist.

Shipped locales: `en`, `it`, `de`, `es`, `fr`, `pt`, `ru`, `zh`, `ja`, `ko`, `ar`, `hi`, `pl`, `tr`.
The added translations were written with the app vocabulary but not reviewed by native speakers. When
you change an English string, update every locale in the same commit, and treat a language as verified
only after a native speaker has read it.

Native language names for the language screen live in `ui/Languages.kt`; keep it in sync with
`locales_config.xml`.

## Board recognition

`vision/BoardGridDetector` finds the board from the contours of the grid: edges are projected onto both
axes and the nine square boundaries are fitted by least squares, so the board can sit anywhere on the
screen. `BoardRecognizer.centredGrid` is only the fallback for boards cut by the screen edge or covered
by an overlay — do not extend the centred scan into the primary path.

`app/src/androidTest/.../BoardPipelineTest` covers capture → recognition → move on a rendered board
that is deliberately not centred. It needs a device or emulator:

```bash
./gradlew :app:assembleDebugAndroidTest
adb shell am instrument -w com.piboh.chessbot.test/androidx.test.runner.AndroidJUnitRunner
```

## Commits

- Write commit messages in English, imperative mood: one or two sentences about why the change was
  made, not a list of files.
- No AI attribution. Never add a `Co-Authored-By` trailer or a "Generated with" line.
- Pushing to `main` publishes nothing unless the head commit message starts with `v` (for example
  `v0.1.0-nightly`): that is the release signal, so use it only when the user asked for a release.

## Checks before committing

```bash
./gradlew :app:testDebugUnitTest        # JVM: FEN, move generation, search, board contours, updates
./gradlew :app:assembleDebug            # Compile + resource merge
./gradlew :app:assembleDebugAndroidTest # Compiles the instrumented pipeline test
```

Both must pass. A UI change you did not run on a device is not verified: say so.

## Hardware-sensitive areas

Board detection, piece classification and gesture timing are calibrated against real screens. When
changing `vision/` or `accessibility/`, test on a physical device with at least two chess apps and one
mobile site, and record the results in `CHANGELOG.dev.md`.
