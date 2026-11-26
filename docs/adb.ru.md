# ChessBOT без экрана: adb, шаг за шагом

<a id="need"></a>
## Зачем нужен adb
adb (Android Debug Bridge) — официальный инструмент, через который компьютер общается с
телефоном Android по USB. ChessBOT он не нужен: все разрешения выдаются в приложении и в
настройках Android. adb помогает, когда прошивка скрывает список служб доступности, когда нужно
прочитать журнал распознавания или когда удобнее терминал.

<a id="install-adb"></a>
## Установка adb на компьютер
- Windows: установите Android SDK Platform Tools и добавьте папку в `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (или пакет вашего дистрибутива).
Проверка: `adb version`.

<a id="usb-debug"></a>
## Включение отладки по USB на телефоне
1. Настройки → О телефоне → нажмите **Номер сборки** семь раз.
2. Настройки → Система → Для разработчиков → включите **Отладка по USB**.
3. Подключите кабель и подтвердите **Разрешить отладку по USB?** на телефоне.

<a id="check"></a>
## Проверка подключения
```bash
adb devices
```

Строка должна заканчиваться на `device`. `unauthorized` — запрос не подтверждён; `offline` —
переподключите кабель.

<a id="install-app"></a>
## Установка ChessBOT с компьютера
```bash
adb install -r ChessBOT.apk
```

`-r` сохраняет настройки при повторной установке. После переустановки служба касаний
отключается — включите её снова.

<a id="permissions"></a>
## Выдача разрешений из терминала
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

Захват экрана нельзя выдать через adb: откройте приложение, нажмите **Начать партию** и один раз
подтвердите системный запрос.

<a id="start-match"></a>
## Запуск партии с компьютера
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

Ярлык `com.piboh.chessbot.StartMatchActivity` запускает партию, не открывая приложение.

<a id="read-log"></a>
## Чтение журнала
```bash
adb logcat -s ChessBOT
```

`grid=` — найденная доска, `fen=` — прочитанная позиция, `turn=` — чей ход, `move=` — ответ
движка. Если видно только `no board`, доска не видна или набор фигур не поддерживается.

<a id="problems"></a>
## Частые проблемы
- `Skipping enabling service disallowed by device admin policy`: сначала разрешите
  ограниченные настройки, затем включите службу снова.
- Служба пропала после переустановки: повторите две строки `settings put`.
- Приложение закрывается в партии: используйте белый список батареи выше и строку **Батарея**.
- Ничего не распознаётся: выберите плоский 2D-набор фигур и держите плавающую панель вне доски.

<a id="cleanup"></a>
## Отключение доступа в конце
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Затем выключите **Отладку по USB** в меню для разработчиков.
