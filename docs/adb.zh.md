# 不用屏幕使用 ChessBOT：adb 分步指南

<a id="need"></a>
## adb 是什么、什么时候需要
adb（Android Debug Bridge）是让电脑通过 USB 与 Android 手机通信的官方工具。ChessBOT 并不需要它：
所有权限都可以在应用和 Android 设置里授予。当系统隐藏了无障碍列表、想查看识别日志，或者更喜欢
用终端时，adb 才有用。

<a id="install-adb"></a>
## 在电脑上安装 adb
- Windows：安装 Android SDK Platform Tools，并把该文件夹加入 `PATH`。
- macOS：`brew install android-platform-tools`。
- Linux：`sudo apt install adb`（或你发行版的软件包）。
用 `adb version` 检查。

<a id="usb-debug"></a>
## 在手机上开启 USB 调试
1. 设置 → 关于手机 → 连续点击 **版本号** 七次。
2. 设置 → 系统 → 开发者选项 → 打开 **USB 调试**。
3. 连接数据线，并在手机上同意 **允许 USB 调试吗？**。

<a id="check"></a>
## 检查连接
```bash
adb devices
```

这一行必须以 `device` 结尾。`unauthorized` 表示没有同意授权弹窗；`offline` 表示需要重新插拔数据线。

<a id="install-app"></a>
## 从电脑安装 ChessBOT
```bash
adb install -r ChessBOT.apk
```

`-r` 在已安装时保留设置。重新安装会关闭触控服务，装好后需要重新开启。

<a id="permissions"></a>
## 在终端里授予权限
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

屏幕捕获无法用 adb 授予：打开应用，点 **开始对局**，同意一次系统弹窗即可。

<a id="start-match"></a>
## 从电脑开始对局
```bash
adb shell am start -n com.piboh.chessbot/.MainActivity
```

快捷方式 `com.piboh.chessbot.StartMatchActivity` 可以不打开应用直接开始对局。

<a id="read-log"></a>
## 查看日志
```bash
adb logcat -s ChessBOT
```

`grid=` 是找到的棋盘，`fen=` 是读到的局面，`turn=` 轮到谁，`move=` 引擎的回答。如果只看到
`no board`，说明棋盘不可见或棋子样式不受支持。

<a id="problems"></a>
## 常见问题
- 日志出现 `Skipping enabling service disallowed by device admin policy`：先允许受限设置，再重新开启服务。
- 重新安装后服务消失：再执行两行 `settings put`。
- 对局中应用被杀死：使用上面的电池白名单，以及应用里的 **电池** 一行。
- 什么也识别不到：在国际象棋应用里换成扁平 2D 棋子，并让悬浮条避开棋盘。

<a id="cleanup"></a>
## 用完后关闭访问
```bash
adb shell settings put secure enabled_accessibility_services ''
adb shell settings put secure accessibility_enabled 0
```

然后在开发者选项里关闭 **USB 调试**。
