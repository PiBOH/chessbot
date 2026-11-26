# Changelog (development)

Technical tracking for development builds. Keep entries short: what changed and what it breaks.

## [Unreleased]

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
