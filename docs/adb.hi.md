# स्क्रीन के बिना ChessBOT: adb, कदम दर कदम

<a id="need"></a>
## adb क्या है और कब चाहिए
adb (Android Debug Bridge) वह आधिकारिक टूल है जिससे कंप्यूटर USB के ज़रिए Android फ़ोन से बात करता है।
ChessBOT को इसकी ज़रूरत नहीं: हर अनुमति ऐप और Android सेटिंग्स से दी जा सकती है। adb तब काम आता है जब
ROM एक्सेसिबिलिटी सूची छिपाता है, जब पहचान लॉग पढ़ना हो, या जब आप टर्मिनल पसंद करते हैं।

<a id="install-adb"></a>
## कंप्यूटर पर adb इंस्टॉल करें
- Windows: Android SDK Platform Tools इंस्टॉल करें और फ़ोल्डर को `PATH` में जोड़ें।
- macOS: `brew install android-platform-tools`।
- Linux: `sudo apt install adb` (या अपने डिस्ट्रो का पैकेज)।
`adb version` से जाँचें।

<a id="usb-debug"></a>
## फ़ोन पर USB डीबगिंग चालू करें
1. सेटिंग्स → फ़ोन के बारे में → **बिल्ड नंबर** पर सात बार टैप करें।
2. सेटिंग्स → सिस्टम → डेवलपर विकल्प → **USB डीबगिंग** चालू करें।
3. केबल लगाएँ और फ़ोन पर **USB डीबगिंग की अनुमति दें?** स्वीकार करें।

<a id="check"></a>
## कनेक्शन जाँचें
```bash
adb devices
```

पंक्ति `device` पर खत्म होनी चाहिए। `unauthorized` का मतलब अनुरोध स्वीकार नहीं हुआ; `offline` का
मतलब केबल फिर से लगाएँ।

<a id="install-app"></a>
## कंप्यूटर से ChessBOT इंस्टॉल करें
```bash
adb install -r ChessBOT.apk
```

`-r` पहले से इंस्टॉल ऐप की सेटिंग्स बनाए रखता है। दोबारा इंस्टॉल करने पर टच सेवा बंद हो जाती है,
उसे फिर चालू करें।

<a id="permissions"></a>
## टर्मिनल से अनुमतियाँ दें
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

स्क्रीन कैप्चर adb से नहीं दिया जा सकता: ऐप खोलें, **मैच शुरू करें** दबाएँ और सिस्टम डायलॉग
एक बार स्वीकार करें।

<a id="start-match"></a>
## कंप्यूटर से मैच शुरू करें
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

शॉर्टकट `com.piboh.chessbot.StartMatchActivity` ऐप खोले बिना मैच शुरू करता है।

<a id="read-log"></a>
## लॉग पढ़ें
```bash
adb logcat -s ChessBOT
```

`grid=` मिला हुआ बोर्ड, `fen=` पढ़ी गई स्थिति, `turn=` किसकी चाल और `move=` इंजन का जवाब है।
अगर सिर्फ़ `no board` दिखे तो बोर्ड दिख नहीं रहा या पीस सेट समर्थित नहीं है।

<a id="problems"></a>
## आम समस्याएँ
- `Skipping enabling service disallowed by device admin policy`: पहले प्रतिबंधित सेटिंग्स की अनुमति
  दें, फिर सेवा दोबारा चालू करें।
- दोबारा इंस्टॉल के बाद सेवा गायब: `settings put` की दोनों पंक्तियाँ फिर चलाएँ।
- मैच के बीच ऐप बंद: ऊपर की बैटरी व्हाइटलिस्ट और ऐप की **बैटरी** पंक्ति इस्तेमाल करें।
- कुछ पहचान में नहीं आता: शतरंज ऐप में सपाट 2D पीस चुनें और फ़्लोटिंग बार बोर्ड से दूर रखें।

<a id="cleanup"></a>
## काम खत्म होने पर पहुँच बंद करें
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

फिर डेवलपर विकल्पों में **USB डीबगिंग** बंद करें।
