# 화면 없이 ChessBOT 사용하기: adb 단계별 안내

<a id="need"></a>
## adb가 무엇이고 언제 필요한가
adb(Android Debug Bridge)는 컴퓨터가 USB로 Android 휴대폰과 통신하는 공식 도구입니다. ChessBOT에는
필수가 아닙니다. 모든 권한은 앱과 Android 설정에서 줄 수 있습니다. ROM이 접근성 목록을 숨기거나,
인식 로그를 보고 싶거나, 터미널을 선호할 때 adb가 도움이 됩니다.

<a id="install-adb"></a>
## 컴퓨터에 adb 설치
- Windows: Android SDK Platform Tools를 설치하고 폴더를 `PATH`에 추가합니다.
- macOS: `brew install android-platform-tools`.
- Linux: `sudo apt install adb`(배포판 패키지).
`adb version`으로 확인합니다.

<a id="usb-debug"></a>
## 휴대폰에서 USB 디버깅 켜기
1. 설정 → 휴대전화 정보 → **빌드 번호**를 일곱 번 탭합니다.
2. 설정 → 시스템 → 개발자 옵션 → **USB 디버깅**을 켭니다.
3. 케이블을 연결하고 휴대폰의 **USB 디버깅을 허용하시겠습니까?**를 수락합니다.

<a id="check"></a>
## 연결 확인
```bash
adb devices
```

줄이 `device`로 끝나야 합니다. `unauthorized`는 요청을 수락하지 않은 것이고, `offline`은 케이블을
다시 연결해야 한다는 뜻입니다.

<a id="install-app"></a>
## 컴퓨터에서 ChessBOT 설치
```bash
adb install -r ChessBOT.apk
```

`-r`은 이미 설치된 경우 설정을 유지합니다. 다시 설치하면 터치 서비스가 꺼지므로 다시 켜야 합니다.

<a id="permissions"></a>
## 터미널에서 권한 부여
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

화면 캡처는 adb로 줄 수 없습니다. 앱을 열고 **대국 시작**을 눌러 시스템 창을 한 번 수락하세요.

<a id="start-match"></a>
## 컴퓨터에서 대국 시작
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

바로가기 `com.piboh.chessbot.StartMatchActivity`는 앱을 열지 않고 대국을 시작합니다.

<a id="read-log"></a>
## 로그 읽기
```bash
adb logcat -s ChessBOT
```

`grid=`는 찾은 보드, `fen=`은 읽은 포지션, `turn=`은 차례, `move=`는 엔진의 수입니다.
`no board`만 보이면 보드가 보이지 않거나 기물 세트가 지원되지 않습니다.

<a id="problems"></a>
## 자주 있는 문제
- `Skipping enabling service disallowed by device admin policy`: 먼저 제한된 설정을 허용한 뒤
  서비스를 다시 켭니다.
- 다시 설치 후 서비스가 사라짐: `settings put` 두 줄을 다시 실행합니다.
- 대국 중 앱이 종료됨: 위의 배터리 화이트리스트와 앱의 **배터리** 줄을 사용합니다.
- 아무것도 인식하지 못함: 체스 앱에서 평면 2D 기물로 바꾸고 플로팅 바를 보드 밖으로 옮깁니다.

<a id="cleanup"></a>
## 끝나면 접근 끄기
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

그다음 개발자 옵션에서 **USB 디버깅**을 끕니다.
