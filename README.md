<p align="center">
  <img src="logo.png" width="140" alt="ChessBOT">
</p>

<h1 align="center">ChessBOT</h1>

<p align="center">A chess coach that watches your screen and plays with you — entirely on your phone.</p>

---

ChessBOT captures the screen, recognises the board, computes the best move with a local engine and
either plays it through the accessibility service or draws a guide arrow over the board. It works on
top of any chess app or mobile site, with no account and no cloud.

- **100% local**: no board, move or position ever leaves the device. The only network call checks the
  official repository for a new release.
- **Local engine**: built-in Kotlin engine by default; drop a UCI binary (for example Stockfish) in
  `app/src/main/jniLibs/<abi>/libstockfish.so` to use the full engine.
- **Floating bar**: a compact Gemini-style pill with evaluation, depth and variation.
- **Quick activation**: register the app as the digital assistant, or open it from the launcher.
- **Guide arrow**: automatic gestures can be turned off; the move is then shown on the board.

## Requirements

- Android 8.0 (API 26) or newer.
- Screen capture permission, display-over-other-apps permission and (for automatic moves) the
  accessibility service.

## Build

```bash
./gradlew :app:assembleDebug
```

The version comes from `version.txt`. Release signing reads `keystore.properties` locally or
`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` in CI. Pushing a `v*` tag runs
`.github/workflows/release.yml` and publishes the signed APK with its SHA-256.

## Project docs

- `AGENTS.md` — architecture, conventions and the rules that must not be broken.
- `CHANGELOG.md` — public release notes.
- `CHANGELOG.dev.md` — technical notes and known limits.

## Credits

Built by **PiBOH**. UI in Jetpack Compose, liquid glass surfaces inspired by the PiBOH liquid glass
work. Licensed under the MIT License.
