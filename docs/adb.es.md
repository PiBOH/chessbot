# ChessBOT sin pantalla: adb, paso a paso

<a id="need"></a>
## Para qué sirve adb
adb (Android Debug Bridge) es la herramienta oficial que permite a un ordenador hablar con un
teléfono Android por USB. ChessBOT no lo necesita: cada permiso se concede desde la app y los
ajustes de Android. adb ayuda cuando una ROM oculta la lista de accesibilidad, cuando quieres leer
el registro del reconocimiento o cuando prefieres la terminal.

<a id="install-adb"></a>
## Instalar adb en el ordenador
- Windows: instala Android SDK Platform Tools y añade la carpeta al `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (o el paquete de tu distribución).
Compruébalo con `adb version`.

<a id="usb-debug"></a>
## Activar la depuración USB en el teléfono
1. Ajustes → Información del teléfono → toca **Número de compilación** siete veces.
2. Ajustes → Sistema → Opciones de desarrollador → activa **Depuración USB**.
3. Conecta el cable y acepta **¿Permitir depuración USB?** en el teléfono.

<a id="check"></a>
## Comprobar la conexión
```bash
adb devices
```

La línea debe terminar en `device`. `unauthorized` significa que no aceptaste el aviso; `offline`
significa que hay que desconectar y volver a conectar el cable.

<a id="install-app"></a>
## Instalar ChessBOT desde el ordenador
```bash
adb install -r ChessBOT.apk
```

`-r` conserva los ajustes si la app ya está instalada. Reinstalar desactiva el servicio táctil:
vuelve a activarlo después.

<a id="permissions"></a>
## Conceder los permisos desde la terminal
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

La captura de pantalla no se puede conceder con adb: abre la app, toca **Empezar partida** y acepta
una vez el diálogo del sistema.

<a id="start-match"></a>
## Empezar una partida desde el ordenador
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

El atajo `com.piboh.chessbot.StartMatchActivity` inicia una partida sin abrir la app.

<a id="read-log"></a>
## Leer el registro
```bash
adb logcat -s ChessBOT
```

`grid=` es el tablero encontrado, `fen=` la posición leída, `turn=` de quién es el turno y `move=`
la respuesta del motor. Si solo aparece `no board`, el tablero no se ve o el set de piezas no es
compatible.

<a id="problems"></a>
## Problemas habituales
- `Skipping enabling service disallowed by device admin policy`: permite antes los ajustes
  restringidos y vuelve a activar el servicio.
- El servicio desaparece tras reinstalar: ejecuta otra vez las dos líneas `settings put`.
- La app muere a mitad de partida: usa la lista blanca de batería de arriba y la fila **Batería**.
- No reconoce nada: usa un set de piezas plano 2D en la app de ajedrez y mantén la barra flotante
  fuera del tablero.

<a id="cleanup"></a>
## Desactivar el acceso al terminar
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Después desactiva **Depuración USB** en las opciones de desarrollador.
