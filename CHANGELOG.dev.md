# Changelog (development)

Technical tracking for development builds. Keep entries short: what changed and what it breaks.

## [Unreleased]

### Vision

- `BoardGridDetector`: the projection now includes the first and last row/column (a board can sit on the
  screen edge, where there is no colour step), a lattice may span six to eight cells between two peaks,
  lattices that would end outside the image are rejected and the winner is chosen by matched cells
  first, then by the smaller step. Without this chess.com’s full-width board produced seven of nine
  lines and `grid=null`.
- `BoardRecognizer.classifyCell`: piece colour is measured against the board mid-tone, and the mean is
  taken only over pixels that deviate from the square, so the empty square does not wash out the piece.
- `vision/BoardGridTest` replaces the throwaway probe: edge-to-edge board, side-touching board, boardless
  frame.
- `AnalysisCoordinator`/`BoardRecognizer` log one line per frame (`grid=`, `fen=`, `turn=`, `move=`) under
  the `ChessBOT` tag.

### UI

- `ChessBotTheme` uses `dynamicLightColorScheme`/`dynamicDarkColorScheme` on API 31+ and the baseline
  schemes below it; `TextPrimary`/`TextSecondary`/`TextTertiary` now map to `colorScheme` values.
  `Accent`/`Mint` remain constants for the overlay only.
- `ui/Components.kt` rewrites the screens’ primitives on Material 3: `Scaffold` + `TopAppBar`,
  `Card(surfaceContainer, extraLarge)`, `HorizontalDivider`, `FilterChip`, M3 `Switch`/`Slider`/`Button`.
  `GlassGroup` is gone; `ui/Glass.kt` keeps `liquidGlass` for `OverlayService` alone.
- `App.kt` renders a `Surface(colorScheme.background)` instead of the studio gradient;
  `MainActivity` uses `enableEdgeToEdge()` so the bar icons follow the theme, and the window background
  is `?android:colorBackground`.
- `DocsScreen` reads `res/raw/adb_<language>.md`, chosen from `AppCompatDelegate.getApplicationLocales()`
  and falling back to English, and renders a Markdown subset (titles, sections, fenced code). It is
  reachable only by tapping the logo in `AboutScreen`.

### Docs

- `docs/adb*.md`, one per locale, share the same ten anchors (`need`, `install-adb`, `usb-debug`,
  `check`, `install-app`, `permissions`, `start-match`, `read-log`, `problems`, `cleanup`), so any
  document can link a specific step and keep the language of its own page.

## [0.2.0-nightly] - 2026-11-26

### Engine

- `EngineConfig` + `Settings` fields (`engineMode`, `binaryUrl`, `apiUrl`, `apiModel`, `apiKey`) select
  built-in, local UCI or API. `EngineController.downloadBinary` fetches a UCI binary into
  `filesDir/engine/stockfish` and marks it executable; failures keep the previous engine.
- `ApiEngine` speaks OpenAI-compatible chat completions, validates the returned move against
  `Position.legalMoves()` and returns null when it is unusable, so the controller falls back to the
  built-in engine. The API key is plain DataStore (private app storage) and is never logged.
- `res/xml/network_security_config.xml` allows cleartext only for loopback/emulator AI servers; remote
  endpoints must use HTTPS.

### UI

- `ChessBotTheme` provides `LocalContentColor = TextPrimary`: `MaterialTheme` does not set a content
  colour, so every `Text` without an explicit colour was black on the dark background.
- `ui/Glass.kt` draws the liquid glass reference directly (backdrop sheen, bevel rim, cool/warm edge
  fringe, lift shadow) instead of a flat white overlay. `App.kt` uses a neutral studio gradient; no
  tint colour is invented.
- `OverlayService` drops `FLAG_BLUR_BEHIND`/`blurBehindRadius` from the bar window: the system blur
  made the captured game unreadable and added blurred frames to board recognition.

### Analysis

- `core/MoveLink`: the side to move is inferred by finding the legal move of the previous board that
  produces the new placement. Unreachable boards wait six frames instead of three, so a piece caught
  mid-drag cannot flip the turn. `MoveLinkTest` covers the White/Black links and the first-board guess.
- First board: White when it is the standard start position, otherwise the player's colour (a session
  started mid-game expects help on the player's turn).
- `AnalysisCoordinator`: `FallbackEngine.analyse` is a blocking search, so it now runs in
  `Dispatchers.Default`; it used to freeze the main thread for up to 900 ms per move.
- A dropped accessibility drag is replayed after 2.5 s, twice at most, while the board is unchanged.
- The hint is cleared when a new candidate board appears and whenever it is the opponent's turn, so the
  arrow is not captured by MediaProjection and classified as a piece.

### Turn, updates and activation

- `BoardRecognizer` reads the squares in screen order and derives the orientation from the colour
  majority on the bottom two rows: the player's pieces are always at the bottom. The `playerColor`
  setting is now only the tie-break hint, and `AnalysisCoordinator` uses `geometry.flipped` for
  `ourTurn`.
- `UpdateManager.fetchLatest` reads `/releases?per_page=20` instead of `/releases/latest`, which omits
  prereleases and returned 404 with only nightlies published. `isNewer` compares the numeric core and
  then the channel (stable > rc > beta > nightly). Debug assets are skipped when a signed one exists.
- `MainActivity`: the capture status row requests the MediaProjection consent; the projection result
  opens the overlay settings when that permission is still missing, and `ON_RESUME` starts the overlay
  again once it is granted. `onNewIntent` accepts `EXTRA_START_MATCH`.
- `StartMatchActivity` is a no-UI trampoline plus a `res/xml/shortcuts.xml` launcher shortcut. Android
  gives no API to take over the Recents button: the shortcut can be bound to a custom key with a
  remapper, and the assistant role still covers the Home long-press.

### Permissions

- The MIT text ships in `res/raw/license.txt` and `ui/LicenseScreen` shows it behind `Screen.License`;
  the About row no longer leaves the app for the license.
- `accessibilityIntent` resolves `android.settings.ACCESSIBILITY_DETAILS_SETTINGS` with
  `Intent.EXTRA_COMPONENT_NAME` (the hidden system action the Settings app reads) and falls back to the
  accessibility list when the OEM Settings app does not handle it; the game settings row carries a
  one-line explanation of the warning.

### Capture and release

- `ScreenCaptureService` sizes the virtual display from `maximumWindowMetrics` (or `getRealMetrics`
  below API 30) instead of `resources.displayMetrics`, which excludes insets.
- `Auto Release` defaults to `release`; the debug APK is built and published only when the keystore is
  missing/invalid or `assembleRelease` cannot sign. `build_release` returns instead of exiting so the
  fallback can run.

### Known limits

- Piece classification is unchanged and still heuristic; it needs calibration against real boards on a
  device. The turn fix does not repair misread pieces.
- Starting a session mid-game with the opponent to move still assumes the player is to move until the
  first accepted move arrives.

## [0.1.0-nightly] - 2026-11-26

### Build

- `version.txt` moves to `0.1.0-nightly`: `versionName` keeps the suffix, `versionCode` comes from the
  numeric core only and is now `100`, so an APK built from this version cannot be installed over a
  `1.0.0` build (`versionCode` `10000`). Uninstall the old build, or raise the numeric part before
  shipping a stable update.
- `Auto Release` workflow (`.github/workflows/auto-release.yml`) replaces the tag-triggered `Release`:
  a push to `main` whose head commit message starts with `v` builds signed release + debug APKs,
  creates the `v<version>` tag, and publishes a prerelease or a stable release from the SemVer suffix.
  Assets follow the other PiBOH repositories: `ChessBOT.apk` plus `ChessBOT_v<version>.apk`.
- `app/build.gradle.kts` resolves the keystore against the repository root and no longer shadows the
  signing/version fields, so `assembleRelease` produces a signed APK with the right version.
- `gradlew` is executable in the repository again; the release workflow failed with
  `./gradlew: Permission denied`.


### Vision

- `vision/BoardGridDetector`: contour detection replaces the centred-square assumption. Edge
  magnitudes are projected on both axes, the nine square boundaries are fitted by least squares, and
  the result is validated by aspect ratio and checker contrast. `BoardRecognizer.centredGrid` remains
  as fallback only.
- Cell bounding boxes are normalised to the sampled window, so the 14% inset no longer squeezes a tall
  king into the bishop branch; the carriage colour now comes from per-square corner sampling instead
  of one global light/dark reference.
- `app/src/androidTest/.../BoardPipelineTest`: capture → recognition → move on a rendered board placed
  off centre, plus a direct geometry check.

### Locales

- Shipped: en, it, de, es, fr, pt, ru, zh, ja, ko, ar, hi, pl, tr. Added translations are hand-written
  with the app vocabulary, not native-reviewed. `ui/Languages.kt` drives the language screen.

### Known limits

- Contour detection is axis-aligned and needs the full grid visible; perspective boards, a board drawn
  over another board and boards cut by the screen edge still fall back to the centred scan.

## [1.0.0] - 2026-11-26

### Architecture

- Scaffold: Compose UI, DataStore settings, `SessionBus` state hub between capture, vision, engine and
  overlay services.
- `engine/chess`: pure-Kotlin FEN parser, legal move generation and alpha-beta search used as the
  always-available fallback engine and by the in-app tests.
- `engine/UciEngine`: process wrapper that speaks UCI over stdin/stdout with the binary found in the
  native library directory, `withTimeout` guard and process teardown on timeout.
- `vision/BoardRecognizer`: centred square assumption, checker-contrast validation, per-cell
  occupancy/colour heuristic and piece-type guess. Marked `shortcut` in code.
- `overlay`: two windows — a non-touchable full-screen arrow layer and a compact touchable bar.
- Release workflow runs unit tests, verifies tag against `version.txt`, signs with repository secrets
  and publishes APK + sha256.

### Known limits

- Piece-type classification is heuristic (`BoardRecognizer.classifyCell`), not a trained model.
  Swapping that function for a bundled TFLite classifier is the intended upgrade path.
- Castling and en-passant rights are not recovered from the screen; generated FENs use `-` for both.
- Board detection assumes the board is a centred square covering most of the short screen side.
- Locales: English and Italian only. No machine-translated locales are listed.
- No UCI binary ships in the repository; the built-in engine is the default.
