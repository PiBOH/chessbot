# ChessBOT sem ecrã: adb, passo a passo

<a id="need"></a>
## Para que serve o adb
adb (Android Debug Bridge) é a ferramenta oficial que permite a um computador falar com um
telefone Android por USB. O ChessBOT não precisa dela: todas as permissões se dão na app e nas
definições do Android. O adb ajuda quando uma ROM esconde a lista de acessibilidade, quando queres
ler o registo do reconhecimento ou quando preferes o terminal.

<a id="install-adb"></a>
## Instalar o adb no computador
- Windows: instala as Android SDK Platform Tools e adiciona a pasta ao `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (ou o pacote da tua distribuição).
Confirma com `adb version`.

<a id="usb-debug"></a>
## Ativar a depuração USB no telefone
1. Definições → Acerca do telefone → toca em **Número de compilação** sete vezes.
2. Definições → Sistema → Opções de programador → ativa **Depuração USB**.
3. Liga o cabo e aceita **Permitir depuração USB?** no telefone.

<a id="check"></a>
## Verificar a ligação
```bash
adb devices
```

A linha tem de terminar em `device`. `unauthorized` significa que o pedido não foi aceite; `offline`
significa desligar e voltar a ligar o cabo.

<a id="install-app"></a>
## Instalar o ChessBOT a partir do computador
```bash
adb install -r ChessBOT.apk
```

`-r` mantém as definições se a app já estiver instalada. Reinstalar desativa o serviço de toque:
ativa-o de novo.

<a id="permissions"></a>
## Conceder as permissões no terminal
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

A captura de ecrã não se pode conceder por adb: abre a app, toca em **Iniciar partida** e aceita
uma vez a janela do sistema.

<a id="start-match"></a>
## Iniciar uma partida no computador
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

O atalho `com.piboh.chessbot.StartMatchActivity` inicia uma partida sem abrir a app.

<a id="read-log"></a>
## Ler o registo
```bash
adb logcat -s ChessBOT
```

`grid=` é o tabuleiro encontrado, `fen=` a posição lida, `turn=` de quem é a vez e `move=` a resposta
do motor. Se só aparecer `no board`, o tabuleiro não está visível ou o conjunto de peças não é
suportado.

<a id="problems"></a>
## Problemas comuns
- `Skipping enabling service disallowed by device admin policy`: permite primeiro as definições
  restritas e volta a ativar o serviço.
- O serviço desaparece depois de reinstalar: corre outra vez as duas linhas `settings put`.
- A app é encerrada a meio da partida: usa a lista branca de bateria acima e a linha **Bateria**.
- Não reconhece nada: usa um conjunto de peças 2D plano e mantém a barra flutuante fora do
  tabuleiro.

<a id="cleanup"></a>
## Desligar o acesso no fim
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Depois desativa **Depuração USB** nas opções de programador.
