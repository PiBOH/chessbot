# ChessBOT بدون الشاشة: adb خطوة بخطوة

<a id="need"></a>
## ما هو adb ومتى تحتاجه
‏adb (Android Debug Bridge) هو الأداة الرسمية التي تتيح للحاسوب التواصل مع هاتف Android عبر USB.
لا يحتاج ChessBOT إليه: كل الأذونات تُمنح من التطبيق ومن إعدادات Android. يفيد adb عندما تُخفي
النسخة قائمة إمكانية الوصول، أو عندما تريد قراءة سجل التعرّف، أو عندما تفضّل الطرفية.

<a id="install-adb"></a>
## تثبيت adb على الحاسوب
- Windows: ثبّت Android SDK Platform Tools وأضف المجلد إلى `PATH`.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb` (أو حزمة توزيعتك).
تحقّق بالأمر `adb version`.

<a id="usb-debug"></a>
## تشغيل تصحيح USB على الهاتف
1. الإعدادات → حول الهاتف → اضغط **رقم البنية** سبع مرات.
2. الإعدادات → النظام → خيارات المطوّرين → فعّل **تصحيح USB**.
3. وصّل الكبل ووافق على **السماح بتصحيح USB؟** على الهاتف.

<a id="check"></a>
## التحقق من الاتصال
```bash
adb devices
```

يجب أن ينتهي السطر بـ `device`. تعني `unauthorized` أن الطلب لم يُقبل، وتعني `offline` أن تعيد
توصيل الكبل.

<a id="install-app"></a>
## تثبيت ChessBOT من الحاسوب
```bash
adb install -r ChessBOT.apk
```

‏`-r` يحافظ على الإعدادات عند إعادة التثبيت. إعادة التثبيت تعطّل خدمة اللمس، فأعد تفعيلها بعدها.

<a id="permissions"></a>
## منح الأذونات من الطرفية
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

لا يمكن منح التقاط الشاشة عبر adb: افتح التطبيق واضغط **بدء المباراة** ووافق على نافذة النظام مرة واحدة.

<a id="start-match"></a>
## بدء مباراة من الحاسوب
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

الاختصار `com.piboh.chessbot.StartMatchActivity` يبدأ مباراة دون فتح التطبيق.

<a id="read-log"></a>
## قراءة السجل
```bash
adb logcat -s ChessBOT
```

‏`grid=` هو الرقعة التي عُثر عليها، و`fen=` الوضعية المقروءة، و`turn=` صاحب الدور، و`move=` رد المحرّك.
إذا ظهر `no board` فقط فالرقعة غير مرئية أو مجموعة القطع غير مدعومة.

<a id="problems"></a>
## مشكلات شائعة
- ظهور `Skipping enabling service disallowed by device admin policy`: اسمح بالإعدادات المقيّدة
  أولاً ثم أعد تفعيل الخدمة.
- اختفاء الخدمة بعد إعادة التثبيت: نفّذ سطري `settings put` مرة أخرى.
- إنهاء التطبيق أثناء المباراة: استخدم قائمة البطارية أعلاه وسطر **البطارية** في التطبيق.
- لا يتعرّف على شيء: استخدم مجموعة قطع 2D مسطّحة وأبعد الشريط العائم عن الرقعة.

<a id="cleanup"></a>
## إيقاف الوصول في النهاية
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

ثم أوقف **تصحيح USB** في خيارات المطوّرين.
