# ChessBOT without the screen: adb, step by step

<a id="need"></a>
## What adb is and when you need it
adb (Android Debug Bridge) is the official tool that lets a computer talk to an Android phone over
USB. ChessBOT does not need it: every permission can be granted from the app and from Android
settings. adb helps when a ROM hides the accessibility list, when you want to read the recognition
log, or when you prefer the terminal.

<a id="install-adb"></a>
## Install adb on the computer
- Windows: install the Android SDK Platform Tools and add the folder to `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (or your distribution's package).
Check it with `adb version`.

<a id="usb-debug"></a>
## Turn on USB debugging on the phone
1. Settings → About phone → tap **Build number** seven times.
2. Settings → System → Developer options → enable **USB debugging**.
3. Connect the cable and accept the **Allow USB debugging?** prompt on the phone.

<a id="check"></a>
## Check the connection
```bash
adb devices
```
The line must end with `device`. `unauthorized` means the prompt was not accepted; `offline` means
unplug and replug the cable.

<a id="install-app"></a>
## Install ChessBOT from the computer
```bash
adb install -r ChessBOT.apk
```
`-r` keeps the settings when the app is already installed. A reinstall disables the touch service:
enable it again afterwards.

<a id="permissions"></a>
## Grant the permissions from the terminal
```bash
# display over other apps
adb shell appops set com.piboh.chessbot SYSTEM_ALERT_WINDOW allow
# Android 13+: side-loaded apps need this before the touch service can be enabled
adb shell cmd appops set com.piboh.chessbot ACCESS_RESTRICTED_SETTINGS allow
# touch control
adb shell settings put secure enabled_accessibility_services com.piboh.chessbot/com.piboh.chessbot.accessibility.ChessAccessibilityService
adb shell settings put secure accessibility_enabled 1
# keep the app alive during a game
adb shell cmd deviceidle whitelist +com.piboh.chessbot
```
Screen capture cannot be granted from adb: open the app, tap **Start match** and accept the system
dialog once.

<a id="start-match"></a>
## Start a match from the computer
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```
The shortcut `com.piboh.chessbot.StartMatchActivity` starts a match without opening the app.

<a id="read-log"></a>
## Read the log
```bash
adb logcat -s ChessBOT
```
`grid=` is the board found on screen, `fen=` the position read, `turn=` whose move it is and `move=`
the engine's answer. If you only see `no board`, the board is not visible or the piece set is not
supported.

<a id="problems"></a>
## Common problems
- `Skipping enabling service disallowed by device admin policy` in the log: allow restricted settings
  first, then enable the service again.
- The service disappears after a reinstall: run the two `settings put` lines again.
- The app is killed mid-game: add the battery whitelist above, and use the **Battery** row in the app.
- Nothing is recognised: use a flat 2D piece set in the chess app and keep the floating bar off the
  board.

<a id="cleanup"></a>
## Turn the access off when you are done
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```
Then disable **USB debugging** in Developer options.
