# ChessBOT ohne Bildschirm: adb, Schritt für Schritt

<a id="need"></a>
## Wofür adb gut ist
adb (Android Debug Bridge) ist das offizielle Werkzeug, mit dem ein Computer per USB mit einem
Android-Telefon spricht. ChessBOT braucht es nicht: jede Berechtigung lässt sich in der App und
in den Android-Einstellungen erteilen. adb hilft, wenn ein ROM die Liste der Bedienungshilfen
versteckt, wenn du das Erkennungsprotokoll lesen willst oder lieber das Terminal benutzt.

<a id="install-adb"></a>
## adb auf dem Computer installieren
- Windows: Android SDK Platform Tools installieren und den Ordner zum `PATH` hinzufügen.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (oder das Paket deiner Distribution).
Prüfen mit `adb version`.

<a id="usb-debug"></a>
## USB-Debugging am Telefon einschalten
1. Einstellungen → Über das Telefon → **Build-Nummer** siebenmal antippen.
2. Einstellungen → System → Entwickleroptionen → **USB-Debugging** aktivieren.
3. Kabel anschließen und die Abfrage **USB-Debugging zulassen?** bestätigen.

<a id="check"></a>
## Verbindung prüfen
```bash
adb devices
```

Die Zeile muss auf `device` enden. `unauthorized` heißt, die Abfrage wurde nicht bestätigt;
`offline` heißt, Kabel abziehen und neu anstecken.

<a id="install-app"></a>
## ChessBOT vom Computer installieren
```bash
adb install -r ChessBOT.apk
```

`-r` behält die Einstellungen bei einer Neuinstallation. Danach ist der Touch-Dienst aus:
erneut aktivieren.

<a id="permissions"></a>
## Berechtigungen im Terminal erteilen
```bash
# display over other apps
adb shell appops set com.piboh.chessbot SYSTEM_ALERT_WINDOW allow
# Android 13+: side-loaded apps must allow this before the touch service works
adb shell cmd appops set com.piboh.chessbot ACCESS_RESTRICTED_SETTINGS allow
# touch control
adb shell settings put secure enabled_accessibility_services com.piboh.chessbot/com.piboh.chessbot.accessibility.ChessAccessibilityService
adb shell settings put secure accessibility_enabled 1
# keep the app alive during a game
adb shell cmd deviceidle whitelist +com.piboh.chessbot
```

Die Bildschirmaufnahme lässt sich nicht per adb erteilen: App öffnen, **Partie starten** antippen
und den Systemdialog einmal bestätigen.

<a id="start-match"></a>
## Eine Partie vom Computer starten
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

Die Verknüpfung `com.piboh.chessbot.StartMatchActivity` startet eine Partie, ohne die App zu öffnen.

<a id="read-log"></a>
## Protokoll lesen
```bash
adb logcat -s ChessBOT
```

`grid=` ist das gefundene Brett, `fen=` die gelesene Stellung, `turn=` wer am Zug ist und `move=`
die Antwort der Engine. Steht dort nur `no board`, ist das Brett nicht sichtbar oder das Figurenset
wird nicht unterstützt.

<a id="problems"></a>
## Häufige Probleme
- `Skipping enabling service disallowed by device admin policy`: zuerst eingeschränkte Einstellungen
  erlauben, dann den Dienst erneut aktivieren.
- Der Dienst ist nach einer Neuinstallation weg: die beiden `settings put`-Zeilen erneut ausführen.
- Die App wird während der Partie beendet: Akku-Whitelist oben nutzen und die Zeile **Akku** in der App.
- Nichts wird erkannt: im Schachprogramm ein flaches 2D-Figurenset wählen und die Leiste vom Brett
  fernhalten.

<a id="cleanup"></a>
## Zugriff am Ende abschalten
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Danach **USB-Debugging** in den Entwickleroptionen deaktivieren.
