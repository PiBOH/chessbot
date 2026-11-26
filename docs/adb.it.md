# ChessBOT senza schermo: adb, passo per passo

<a id="need"></a>
## Cos'è adb e quando serve
adb (Android Debug Bridge) è lo strumento ufficiale che permette a un computer di parlare con un
telefono Android via USB. ChessBOT non ne ha bisogno: ogni permesso si concede dall'app e dalle
impostazioni Android. adb serve quando un ROM nasconde l'elenco dei servizi di accessibilità, quando
vuoi leggere il log del riconoscimento, o quando preferisci il terminale.

<a id="install-adb"></a>
## Installare adb sul computer
- Windows: installa Android SDK Platform Tools e aggiungi la cartella al `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (o il pacchetto della tua distribuzione).
Verifica con `adb version`.

<a id="usb-debug"></a>
## Attivare il debug USB sul telefono
1. Impostazioni → Info telefono → tocca **Numero build** sette volte.
2. Impostazioni → Sistema → Opzioni sviluppatore → attiva **Debug USB**.
3. Collega il cavo e accetta la richiesta **Consentire il debug USB?** sul telefono.

<a id="check"></a>
## Controllare la connessione
```bash
adb devices
```
La riga deve finire con `device`. `unauthorized` significa che la richiesta non è stata accettata;
`offline` significa che devi staccare e ricollegare il cavo.

<a id="install-app"></a>
## Installare ChessBOT dal computer
```bash
adb install -r ChessBOT.apk
```
`-r` conserva le impostazioni se l'app è già installata. Reinstallare disattiva il servizio tocchi:
riattivalo dopo.

<a id="permissions"></a>
## Concedere i permessi da terminale
```bash
# visualizzare sopra altre app
adb shell appops set com.piboh.chessbot SYSTEM_ALERT_WINDOW allow
# Android 13+: le app installate da fuori store devono permetterlo prima di attivare i tocchi
adb shell cmd appops set com.piboh.chessbot ACCESS_RESTRICTED_SETTINGS allow
# controllo tocchi
adb shell settings put secure enabled_accessibility_services com.piboh.chessbot/com.piboh.chessbot.accessibility.ChessAccessibilityService
adb shell settings put secure accessibility_enabled 1
# tenere l'app viva durante una partita
adb shell cmd deviceidle whitelist +com.piboh.chessbot
```
La cattura schermo non si può concedere da adb: apri l'app, tocca **Inizia partita** e accetta una
volta la finestra di sistema.

<a id="start-match"></a>
## Avviare una partita dal computer
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```
La scorciatoia `com.piboh.chessbot.StartMatchActivity` avvia una partita senza aprire l'app.

<a id="read-log"></a>
## Leggere il log
```bash
adb logcat -s ChessBOT
```
`grid=` è la scacchiera trovata sullo schermo, `fen=` la posizione letta, `turn=` di chi è la mossa e
`move=` la risposta del motore. Se vedi solo `no board`, la scacchiera non è visibile o il set di
pezzi non è supportato.

<a id="problems"></a>
## Problemi comuni
- Nel log compare `Skipping enabling service disallowed by device admin policy`: consenti prima le
  impostazioni con restrizioni, poi riattiva il servizio.
- Il servizio sparisce dopo una reinstallazione: riesegui le due righe `settings put`.
- L'app viene uccisa durante la partita: aggiungi la whitelist batteria qui sopra e usa la riga
  **Batteria** nell'app.
- Non riconosce nulla: usa un set di pezzi piatto 2D nell'app di scacchi e tieni la barra flottante
  fuori dalla scacchiera.

<a id="cleanup"></a>
## Chiudere l'accesso quando hai finito
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```
Poi disattiva **Debug USB** nelle opzioni sviluppatore.
