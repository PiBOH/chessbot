# Ekransız ChessBOT: adb, adım adım

<a id="need"></a>
## adb nedir, ne zaman gerekir
adb (Android Debug Bridge), bilgisayarın USB üzerinden Android telefonla konuşmasını sağlayan resmî
araçtır. ChessBOT için zorunlu değildir: her izin uygulamadan ve Android ayarlarından verilebilir. adb,
ROM erişilebilirlik listesini gizlediğinde, tanıma günlüğünü okumak istediğinde veya terminali tercih
ettiğinde işe yarar.

<a id="install-adb"></a>
## Bilgisayara adb kurma
- Windows: Android SDK Platform Tools kurun ve klasörü `PATH`'e ekleyin.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (dağıtımınızın paketi).
`adb version` ile kontrol edin.

<a id="usb-debug"></a>
## Telefonda USB hata ayıklamayı açma
1. Ayarlar → Telefon hakkında → **Yapı numarası**'na yedi kez dokunun.
2. Ayarlar → Sistem → Geliştirici seçenekleri → **USB hata ayıklama**'yı açın.
3. Kabloyu takın ve telefondaki **USB hata ayıklamaya izin verilsin mi?** sorusunu onaylayın.

<a id="check"></a>
## Bağlantıyı kontrol etme
```bash
adb devices
```

Satır `device` ile bitmelidir. `unauthorized` istek onaylanmadı demektir; `offline` kabloyu çıkarıp
yeniden takmanız gerekir.

<a id="install-app"></a>
## ChessBOT'u bilgisayardan kurma
```bash
adb install -r ChessBOT.apk
```

`-r` uygulama kuruluysa ayarları korur. Yeniden kurmak dokunma hizmetini kapatır: sonra tekrar açın.

<a id="permissions"></a>
## İzinleri terminalden verme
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

Ekran yakalama adb ile verilemez: uygulamayı açın, **Maçı başlat**'a dokunun ve sistem penceresini bir
kez onaylayın.

<a id="start-match"></a>
## Bilgisayardan maç başlatma
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

`com.piboh.chessbot.StartMatchActivity` kısayolu uygulamayı açmadan maç başlatır.

<a id="read-log"></a>
## Günlüğü okuma
```bash
adb logcat -s ChessBOT
```

`grid=` bulunan tahta, `fen=` okunan konum, `turn=` sıra kimde, `move=` motorun cevabıdır. Yalnızca
`no board` görüyorsanız tahta görünmüyor veya taş seti desteklenmiyor.

<a id="problems"></a>
## Sık görülen sorunlar
- `Skipping enabling service disallowed by device admin policy`: önce kısıtlı ayarlara izin verin,
  sonra hizmeti yeniden açın.
- Yeniden kurulumdan sonra hizmet kayboldu: iki `settings put` satırını tekrar çalıştırın.
- Maç sırasında uygulama kapanıyor: yukarıdaki pil beyaz listesini ve uygulamadaki **Pil** satırını kullanın.
- Hiçbir şey tanınmıyor: satranç uygulamasında düz 2D taş seti seçin ve yüzen çubuğu tahtadan uzak tutun.

<a id="cleanup"></a>
## İşiniz bitince erişimi kapatma
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

Ardından geliştirici seçeneklerinde **USB hata ayıklama**'yı kapatın.
