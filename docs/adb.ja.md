# 画面を使わずに ChessBOT: adb の手順

<a id="need"></a>
## adb とは、いつ必要か
adb（Android Debug Bridge）は、パソコンが USB 経由で Android 端末と通信するための公式ツールです。
ChessBOT に必須ではありません。権限はすべてアプリと Android の設定から付与できます。アクセシビリティ
一覧が ROM に隠れている場合、認識ログを読みたい場合、ターミナルを使いたい場合に adb が役立ちます。

<a id="install-adb"></a>
## パソコンに adb を入れる
- Windows: Android SDK Platform Tools を入れ、フォルダーを `PATH` に追加します。
- macOS: `brew install android-platform-tools`。
- Linux: `sudo apt install adb`（ディストリビューションのパッケージ）。
`adb version` で確認します。

<a id="usb-debug"></a>
## 端末で USB デバッグを有効にする
1. 設定 → 端末情報 → **ビルド番号** を 7 回タップ。
2. 設定 → システム → 開発者向けオプション → **USB デバッグ** をオン。
3. ケーブルを接続し、端末の **USB デバッグを許可しますか？** を承認。

<a id="check"></a>
## 接続を確認する
```bash
adb devices
```

行の末尾が `device` である必要があります。`unauthorized` は承認待ち、`offline` はケーブルの再接続が必要です。

<a id="install-app"></a>
## パソコンから ChessBOT を入れる
```bash
adb install -r ChessBOT.apk
```

`-r` は既にインストール済みのとき設定を保持します。再インストールするとタッチサービスが
無効になるので、もう一度有効にします。

<a id="permissions"></a>
## ターミナルから権限を付与する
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

画面キャプチャは adb では付与できません。アプリを開き **対局を開始** をタップし、システムの
ダイアログを一度承認します。

<a id="start-match"></a>
## パソコンから対局を始める
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

ショートカット `com.piboh.chessbot.StartMatchActivity` はアプリを開かずに対局を始めます。

<a id="read-log"></a>
## ログを読む
```bash
adb logcat -s ChessBOT
```

`grid=` は見つけた盤、`fen=` は読み取った局面、`turn=` は手番、`move=` はエンジンの指し手です。
`no board` だけの場合は、盤が見えないか駒セットが未対応です。

<a id="problems"></a>
## よくある問題
- `Skipping enabling service disallowed by device admin policy`: 先に制限付き設定を許可し、
  サービスを再度有効にします。
- 再インストールでサービスが消える: `settings put` の 2 行をもう一度実行します。
- 対局中にアプリが終了する: 上のバッテリー許可とアプリの **バッテリー** 行を使います。
- 何も認識しない: チェスアプリでフラットな 2D 駒に変更し、フローティングバーを盤から離します。

<a id="cleanup"></a>
## 終わったらアクセスを切る
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

最後に開発者向けオプションで **USB デバッグ** をオフにします。
