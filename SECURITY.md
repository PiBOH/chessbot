# Security policy

ChessBOT reads the screen, can draw over other apps and can send touch gestures. Those are powerful
permissions, so security reports are taken seriously.

## Supported versions

| Version | Supported |
| --- | --- |
| latest release and the one before it | yes |
| older releases and nightly builds | no — update first |

## Reporting a vulnerability

**Do not open a public issue.** Use GitHub's private reporting: *Security → Report a vulnerability*
on <https://github.com/PiBOH/chessbot/security/advisories/new>, or email the address on the author's
profile if private reporting is unavailable.

Please include:

- the ChessBOT version (`version.txt` / the version row in the app) and the device + Android version;
- what an attacker gains, and the steps to reproduce;
- whether it needs a malicious app, a malicious UCI binary, a malicious AI endpoint, or only the user.

## What is in scope

- Screen frames, positions or settings leaving the device unexpectedly.
- The update path: a downloaded APK that is not the signed release, or a redirect to another host.
- Injection through the UCI binary URL or the OpenAI-compatible endpoint (including an endpoint that
  answers with a crafted move), and unsafe handling of the API key.
- Privilege escalation through the accessibility service, the overlay or the installer intent.

## What is not in scope

- The Android warning for side-loaded apps and the Play Protect note (see the README: they are
  inherent to an app that analyses the screen outside Google Play).
- The app being detectable by another app or by a chess platform's anti-cheat, and the consequences
  of using assistance where the platform forbids it.
- Anything that requires root, a modified system, or physical access to an unlocked device.
- Vulnerabilities in dependencies that are already fixed upstream: report those upstream.

## What to expect

- Acknowledgement **within about a month**. This is a hobby project with a single maintainer, so a
  report that is still unanswered after **one month** is treated as **wontfix** and closed; it can be
  reopened with new information.
- If a fix is needed, it ships in the next release, and the advisory credits you unless you ask
  otherwise.
- There is no bug bounty.

## Verifying a download

Every release is signed with the same key. Compare the SHA-256 published in the release notes with
the file you downloaded:

```bash
sha256sum ChessBOT.apk
```
