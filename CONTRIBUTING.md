# Contributing to ChessBOT

Thanks for taking a look. This project is small and deliberately strict: the fastest way to get a
change merged is to keep it minimal and to prove it on a real phone.

## Before you start

- Read [`AGENTS.md`](AGENTS.md). It is the architecture and conventions document, and the rules in
  it apply to humans and to AI assistants alike.
- Search the [issues](https://github.com/PiBOH/chessbot/issues) first. A short issue with the device,
  the Android version and the chess app you used is worth more than a large patch.
- The app is MIT licensed; by contributing you agree your work is released under the same licence.

## Build and test

Requirements: JDK 21, Android SDK 35, and the Android command-line tools or Android Studio.

```bash
./gradlew :app:testDebugUnitTest          # JVM: FEN, move generation, search, grid detection, updates
./gradlew :app:assembleDebug              # compile and merge resources
./gradlew :app:assembleRelease            # signed release (needs keystore.properties)
./gradlew :app:assembleDebugAndroidTest   # compiles the instrumented pipeline test
```

A pull request has to pass `testDebugUnitTest` and `assembleDebug`. If you touch `vision/`,
`accessibility/` or `overlay/`, also run the app on a device with at least one chess app and paste
the relevant part of `adb logcat -s ChessBOT` into the pull request — the
[adb guide](docs/adb.md#read-log) explains what each log field means.

If you change the guide, update all fourteen `docs/adb*.md` files and copy them to
`app/src/main/res/raw/adb_<language>.md`: the in-app page reads those copies.

## Rules that reviewers will check

- **One change, one reason.** No drive-by refactors, no new dependencies without a reason in the
  description, no "for later" options.
- **Material 3 for every screen.** Dynamic colour, `Scaffold`, cards, M3 components. The floating
  overlay bar is the only custom surface, and it must stay movable.
- **Android 8.0+ (API 26).** Do not raise `minSdk`, and do not use an API above 26 without a guarded
  fallback.
- **Nothing leaves the device** unless the user picked the optional AI engine. No analytics, no
  telemetry, no default endpoint or key.
- **Strings in all fourteen locales.** `res/values/strings.xml` and every `values-<lang>/strings.xml`
  must have the same keys; the app ships `en, it, de, es, fr, pt, ru, zh, ja, ko, ar, hi, pl, tr`.
  Machine-written translations are fine, but mark the language as unverified in the description.
- **Never show the application id or a package name in the UI.**
- **Tests for parsers and searches.** A new branch in `vision/`, a new format, a new rule in
  `engine/chess/`: add a small unit test next to the existing ones.

## Commits and releases

- Commit messages in English, imperative, one or two sentences about **why**. No AI attribution and
  no `Co-Authored-By` trailer.
- Bump `version.txt` and add an entry to **both** `CHANGELOG.md` (user-facing) and
  `CHANGELOG.dev.md` (technical) in the same commit.
- A push to `main` publishes a release only when the head commit message starts with `v` — for
  example `v0.3.0-nightly`. Do not use that prefix unless a release is intended.

## Review times

Issues and pull requests are answered **within about a month**. Anything that is still unanswered or
unactioned after a month of inactivity is closed as **wontfix**; it can be reopened at any time with
new information. This is a hobby project, so a small, well-described change is much more likely to
land than a large one.

## Security

Do not open a public issue for a vulnerability: see [`SECURITY.md`](SECURITY.md).
