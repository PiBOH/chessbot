# Changelog

All notable user-facing changes to ChessBOT. Format follows Keep a Changelog; versions follow
SemVer and always match `version.txt`.

## [Unreleased]

## [0.2.0-nightly] - 2026-11-26

### Added

- **Engine** screen: pick the built-in engine, install a local UCI binary from a link, or use an
  OpenAI-compatible AI endpoint (a local Ollama/LM Studio server or your own provider). The AI mode
  sends the position only to the URL you enter; an illegal answer falls back to the built-in engine.
- Liquid glass panes: specular sheen, bright bevel rim, edge fringe and lift shadow, over a neutral
  backdrop instead of an invented blue gradient.

### Changed

- Interface text is readable again: content colour now follows the dark theme instead of the platform
  black, and secondary text has more contrast.
- The floating bar no longer blurs the game behind it, so the board stays sharp while capture runs.
- Automatic play follows whose turn it is from the moves that actually happened on the board, retries a
  drag the game ignored, and keeps engine search off the interface thread.
- The debug APK is published only when the signed release cannot be built, not next to every release.
- The player's colour is read from the pieces at the bottom of the board; the White/Black setting is
  only a fallback when that edge is empty.
- Updates are found again: the check reads the releases list, so prerelease builds are included, and a
  newer nightly/rc/stable is ordered by channel.
- Screen capture has its own **Enable** action on the status row, and the overlay starts by itself when
  you come back from granting it.
- The touch-control button opens the ChessBOT accessibility page directly, where the switch is, and the
  settings row explains what Android is asking.
- The full MIT license is readable inside the app under **About → License**.
- A **Start match** launcher shortcut (long-press the ChessBOT icon) and a no-UI activity exist for key
  remappers, so a custom button can start a match.

### Fixed

- Screen capture uses the whole display, so the guide arrow and the drag land on the squares that were
  recognised.
- A stale guide arrow is cleared as soon as the board changes, so it is not read as a piece.

## [0.1.0-nightly] - 2026-11-26

### Added

- Board detection from screen contours, so the board no longer has to be centred.
- Twelve more interface languages: German, Spanish, French, Portuguese, Russian, Chinese, Japanese,
  Korean, Arabic, Hindi, Polish and Turkish.

### Changed

- Piece colour and type are read against each square's own empty colour, so tall pieces on light
  squares are no longer misread.
- Public numbering restarts at 0.1.0: this is the first nightly build of the new series.

### Fixed

- Release builds are signed with the project keystore again, and the APK reports the version from
  `version.txt` instead of an empty name and a negative code.


## [1.0.0] - 2026-11-26

### Added

- Local board recognition from screen capture, with FEN generation and turn tracking.
- Built-in chess engine plus on-device UCI engine support (`libstockfish.so` in `jniLibs`).
- Gemini-style floating bar showing evaluation, depth and best variation.
- Automatic move playback through the accessibility service, with a guide arrow fallback.
- Digital assistant role (voice interaction service) with a 1300 ms long-press debounce.
- Expanded app with game, overlay, activation, language and about categories.
- Local update check against the official GitHub repository.
- Italian and English interface.
