# ChessBOT bez ekranu: adb krok po kroku

<a id="need"></a>
## Czym jest adb i kiedy jest potrzebny
adb (Android Debug Bridge) to oficjalne narzędzie, które pozwala komputerowi rozmawiać z telefonem
Android przez USB. ChessBOT go nie wymaga: wszystkie uprawnienia można nadać w aplikacji i w
ustawieniach Androida. adb pomaga, gdy ROM ukrywa listę usług ułatwień dostępu, gdy chcesz czytać
log rozpoznawania albo wolisz terminal.

<a id="install-adb"></a>
## Instalacja adb na komputerze
- Windows: zainstaluj Android SDK Platform Tools i dodaj folder do `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (lub pakiet twojej dystrybucji).
Sprawdź poleceniem `adb version`.

<a id="usb-debug"></a>
## Włączanie debugowania USB w telefonie
1. Ustawienia → O telefonie → stuknij siedem razy **Numer kompilacji**.
2. Ustawienia → System → Opcje programisty → włącz **Debugowanie USB**.
3. Podłącz kabel i zaakceptuj **Zezwolić na debugowanie USB?** na telefonie.

<a id="check"></a>
## Sprawdzenie połączenia
```bash
adb devices
```

Linia musi kończyć się na `device`. `unauthorized` oznacza, że monit nie został zaakceptowany;
`offline` — odłącz i podłącz kabel ponownie.

<a id="install-app"></a>
## Instalacja ChessBOT z komputera
```bash
adb install -r ChessBOT.apk
```

`-r` zachowuje ustawienia przy ponownej instalacji. Reinstalacja wyłącza usługę dotykową —
włącz ją ponownie.

<a id="permissions"></a>
## Nadawanie uprawnień z terminala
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

Przechwytywania ekranu nie da się nadać przez adb: otwórz aplikację, stuknij **Rozpocznij partię**
i raz zaakceptuj okno systemowe.

<a id="start-match"></a>
## Rozpoczęcie partii z komputera
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

Skrót `com.piboh.chessbot.StartMatchActivity` uruchamia partię bez otwierania aplikacji.

<a id="read-log"></a>
## Czytanie logu
```bash
adb logcat -s ChessBOT
```

`grid=` to znaleziona szachownica, `fen=` odczytana pozycja, `turn=` czyj ruch, a `move=` odpowiedź
silnika. Jeśli widzisz tylko `no board`, szachownica nie jest widoczna lub zestaw bierek nie jest
obsługiwany.

<a id="problems"></a>
## Częste problemy
- `Skipping enabling service disallowed by device admin policy`: najpierw zezwól na ograniczone
  ustawienia, potem włącz usługę ponownie.
- Usługa znika po reinstalacji: uruchom ponownie dwie linie `settings put`.
- Aplikacja jest zabijana w trakcie partii: użyj listy dozwolonych baterii powyżej i wiersza **Bateria**.
- Nic nie jest rozpoznawane: wybierz płaski zestaw bierek 2D i trzymaj pasek poza szachownicą.

<a id="cleanup"></a>
## Wyłączanie dostępu po zakończeniu
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Następnie wyłącz **Debugowanie USB** w opcjach programisty.
