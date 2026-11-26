# ChessBOT sans écran : adb, pas à pas

<a id="need"></a>
## À quoi sert adb
adb (Android Debug Bridge) est l'outil officiel qui permet à un ordinateur de parler à un
téléphone Android par USB. ChessBOT n'en a pas besoin : chaque autorisation se donne depuis l'app
et les réglages Android. adb aide quand une ROM cache la liste d'accessibilité, quand tu veux lire
le journal de reconnaissance, ou quand tu préfères le terminal.

<a id="install-adb"></a>
## Installer adb sur l'ordinateur
- Windows : installe Android SDK Platform Tools et ajoute le dossier au `PATH`.
- macOS : `brew install android-platform-tools`.
- Linux : `sudo apt install adb` (ou le paquet de ta distribution).
Vérifie avec `adb version`.

<a id="usb-debug"></a>
## Activer le débogage USB sur le téléphone
1. Paramètres → À propos du téléphone → appuie sept fois sur **Numéro de build**.
2. Paramètres → Système → Options pour les développeurs → active **Débogage USB**.
3. Branche le câble et accepte **Autoriser le débogage USB ?** sur le téléphone.

<a id="check"></a>
## Vérifier la connexion
```bash
adb devices
```

La ligne doit finir par `device`. `unauthorized` signifie que l'invite n'a pas été acceptée ;
`offline` signifie qu'il faut débrancher puis rebrancher le câble.

<a id="install-app"></a>
## Installer ChessBOT depuis l'ordinateur
```bash
adb install -r ChessBOT.apk
```

`-r` conserve les réglages si l'app est déjà installée. Réinstaller désactive le service tactile :
réactive-le ensuite.

<a id="permissions"></a>
## Accorder les autorisations depuis le terminal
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

La capture d'écran ne peut pas être accordée par adb : ouvre l'app, touche **Commencer la partie**
et accepte une fois la boîte de dialogue système.

<a id="start-match"></a>
## Lancer une partie depuis l'ordinateur
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

Le raccourci `com.piboh.chessbot.StartMatchActivity` lance une partie sans ouvrir l'app.

<a id="read-log"></a>
## Lire le journal
```bash
adb logcat -s ChessBOT
```

`grid=` est l'échiquier trouvé, `fen=` la position lue, `turn=` à qui de jouer et `move=` la réponse du
moteur. Si tu ne vois que `no board`, l'échiquier n'est pas visible ou le jeu de pièces n'est pas
pris en charge.

<a id="problems"></a>
## Problèmes courants
- `Skipping enabling service disallowed by device admin policy` : autorise d'abord les paramètres
  restreints, puis réactive le service.
- Le service disparaît après une réinstallation : relance les deux lignes `settings put`.
- L'app est tuée en pleine partie : utilise la liste blanche de batterie ci-dessus et la ligne
  **Batterie**.
- Rien n'est reconnu : choisis un jeu de pièces 2D plat et garde la barre flottante hors de
  l'échiquier.

<a id="cleanup"></a>
## Couper l'accès une fois terminé
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Désactive ensuite **Débogage USB** dans les options pour les développeurs.
