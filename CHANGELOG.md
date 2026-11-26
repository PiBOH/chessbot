# Changelog

All notable user-facing changes to ChessBOT. Format follows Keep a Changelog; versions follow
SemVer and always match `version.txt`.

## [Unreleased]

### Added

- Board detection from screen contours, so the board no longer has to be centred.
- Twelve more interface languages: German, Spanish, French, Portuguese, Russian, Chinese, Japanese,
  Korean, Arabic, Hindi, Polish and Turkish.

### Changed

- Piece colour and type are read against each square's own empty colour, so tall pieces on light
  squares are no longer misread.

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
