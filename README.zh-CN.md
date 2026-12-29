<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Spotify Connect on Legacy 应用图标" width="112">
</p>

# Spotify Connect on Legacy

[한국어](README.md) · [English](README.en.md) · [日本語](README.ja.md) · **简体中文** · [繁體中文](README.zh-TW.md) · [Español](README.es.md)

这是一款非官方的实验性应用，可将 ARM Android 设备用作 Spotify Connect 接收器。应用运行 Spotify Soloist，并将 PulseAudio 的 PCM 输出传给 Android 的 `AudioTrack`。

> **0.29 Beta.** Legacy32 和 Universal 在 ARMv7 设备上的最低 SDK 均为 Android 2.2（API 8）。 已在 Motorola RAZR XT910（Android 2.3，Linux 2.6.35）上确认 Soloist 可以播放。Android 2.2 真机播放尚未验证，请在 Android 2.2 上手动输入 API 密钥。

## 下载

从 [GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases) 下载已签名的 APK。两个版本都需要单独下载 Spotify Soloist，然后在**设备设置**中导入。

| APK | 支持的 ABI |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

## 开始使用

1. 安装 APK 后，打开**设备设置 → 为此设备导入 Soloist**。选择从 [Spotify 官方下载页面](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates) 下载的 Linux `.tar.gz` 或 `.tar.gz.tar` 文件，无需改名。也可以直接选择解压后的 `soloist` 可执行文件。
2. Legacy32 使用 `soloist_release_arm32.tar.gz`。Universal 用户请在**设备设置**中查看当前 ABI，再选择 ARM32 或 ARM64 文件。
3. 设置 Spotify Connect 中显示的设备名称。前往 [Spotify Soloist API 密钥页面](https://developer.spotify.com/dashboard/soloist) 获取自己的密钥，手动输入或选择**扫描二维码输入 API 密钥**。二维码中应只有一行密钥文本。
4. 点击**启动 Soloist 接收器**以保存密钥。在同一 Wi-Fi 网络下打开 Spotify 的设备选择器，选择你设置的接收器名称。

获取 Soloist 密钥需要 Spotify Premium。该密钥与 Spotify Web API 的客户端凭据不同。请勿在公开问题、截图或日志中分享密钥及其二维码。扫描在设备上完成，应用不保存摄像头画面。Android 6.0 及以上版本通过 Android Keystore 加密保存密钥，较早版本使用应用专用存储。

## 应用语言

应用默认**跟随系统**。打开 **⋮ → 语言**可选择简体中文、繁体中文、韩语、英语、日语或西班牙语。重新选择**跟随系统**即可恢复使用 Android 的语言设置。设备没有受支持的语言时，会显示英语。

## 功能

- 在应用和 Android 通知中显示曲目信息、封面及播放控制，应用内也显示播放进度和待播队列。
- 支持横屏和竖屏底座模式、全屏可视化，以及背景和播放面板透明度调整。
- 提供 Afterimage、WMP 8 效果、WMP 9 Alchemy 与 Rhythm and Waves、WMP 10 Energy Bliss，以及七种 Sony Visualizer 主题和 Random。
- 约 10 秒的 OpenGL ES 2.0 性能测试、FPS 上限、实时 FPS 显示以及 60 Hz 至 12 kHz 的 9 段均衡器。
- 网络恢复后重新连接并还原 Spotify Connect 音量。Android 8–9 的 ARM64 设备支持直接启动 Soloist 和 PulseAudio。

## 底座模式与睡眠定时器

通过 **⋮** 可选择**全屏**、**仅显示可视化**或**图形性能测试**。全屏时长按封面或可视化画面可打开选项，按两次返回键可退出。部分 WMP 效果来自[公开移植项目](https://github.com/ryancircelli/wmp-legacy-visualizers)。Sony 原始渲染器基于 ARM32。在支持 32 位应用的 ARM64 上，可同时安装用相同密钥签名的 Legacy32，再选择**底座背景 → Sony Visualizer**，无需单独启动接收器。

启动接收器后，在 **⋮ → 睡眠定时器**选择停止时间或延迟分钟数。如果今天的指定时间已过，会安排在次日。定时结束后会暂停播放并停止接收器。

## 从源码构建

安装 Git LFS，克隆仓库，并在项目根目录执行 `git lfs pull`。用 Android Studio 打开项目配置 SDK，然后从根目录运行 Gradle Wrapper。默认的 APK 不包含 Soloist 可执行文件。项目采用 `minSdk 8`、`targetSdk 36` 和 `compileSdk 37`。不支持 x86。Legacy32 与 Universal 可以同时安装在同一设备上。

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

调试 APK 位于 `app/build/outputs/apk/<variant>/debug/`。

### 构建包含 Soloist 的个人 APK

将 [Spotify 官方 Linux 压缩包](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates)中的可执行文件解压到项目根目录的 `local-soloist/`，命名为 `soloist-arm32` 或 `soloist-arm64`。若需在两种 ABI 上运行 Universal，请同时准备两个文件。请随原压缩包保留许可证文档，勿再分发个人 APK 或 `local-soloist/` 中的文件。

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

## 音频与限制

`Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`。优先使用 44.1 kHz 的立体声 16 位 PCM，必要时回退到 48 kHz。音频经过 Android 混音器，无法保证比特完美播放。遇到问题时，打开**查看日志**，分享前请检查其中是否含密钥或账户信息。

## 更新记录

- 0.29 Beta – Android 4.3 及以上版本即使出现掉帧也会保留内置的 WMP 8 原版效果。连续同色像素采用无损压缩，减少传输量。Android 4.2 及更早版本或引擎出错时使用 Java 渲染。

<details>
<summary>查看早期版本的更新记录</summary>

- 0.28 Beta – Android 4.4 及更早版本直接使用 Java 绘制 WMP 8 效果以加快启动。Android 5.0–7.1 在连续多帧渲染超时时切换到 Java。部分效果的外观可能会有所不同。

- 0.27 Beta – WMP 8 的六类可视化效果会铺满底座模式和纯可视化模式的画面。Android 4.3 及更高版本通过 QuickJS 运行原有的渲染器。旧设备或引擎不可用时会改用 Java 渲染，部分效果可能有所不同。

- 0.26 Beta – Rhythm and Waves 在底座画面底部的蓝色面板中显示专辑封面、曲目信息和播放控件。Bars and Waves 已恢复原有布局。
- 修复了 Bars and Waves 在 Android 4.3 等系统的旧版 WebView 上无法启动的问题。

- 0.25 Beta – Bars and Waves 底座模式将紧凑的专辑封面、曲目信息及播放控件放在屏幕底部，为可视化效果留出更多空间。宽横屏上的播放控件位于曲目信息旁，较窄屏幕则显示在下方。
- 在底座选项中切换 **显示远程音量地址**，可显示或隐藏屏幕右上角的地址。

- 0.24 Beta – 如果更新或重启应用后旧的 Soloist 进程仍占用数据目录，接收器会结束该进程并使用保存的 Spotify 会话重新启动。

- 0.23 Beta – 在同一局域网的另一部手机上打开 `http://IP:端口`。首次连接时点击 **Connect**，确认浏览器与接收器显示的代码一致，然后在接收器上批准。远程音量开启期间，已批准的浏览器可以重新连接。

- 0.22 Beta – 启动接收器，然后选择 **⋮ → 远程音量 → 开启**。在同一局域网的另一部手机上扫描二维码，或在浏览器中打开完整的 HTTP 链接，即可在播放期间调节接收器的媒体音量。此功能需要 Android 2.3（API 9）或更高版本。 地址会显示在播放区域下方以及全屏界面的右上角。可以在 **远程音量 → 更改端口** 中指定端口，输入 `0` 则自动分配。
- 选择 **⋮ → 应用字体 → 选择 TTF 文件**，即可更换整个应用的字体。选择 **使用系统字体** 可恢复默认字体。

- 0.21 Beta – 按 Android 版本调整专辑封面的 HTTPS 连接，并加入缓存和重试。
- 0.20 Beta – 修复 ARM32 Linux 2.6 上直接运行 Soloist 时的文件信息查询。
- 0.19 Beta – 在 Linux 2.6 的 ARM32 设备上无法使用优先级继承时，PulseAudio 会回退到普通互斥锁。
- 0.18 Beta – 为旧版 Android 增加主题、菜单、设置保存和播放通知兼容处理。
- 0.17 Beta – 优化了可视化效果的像素混合、音频分析、水面渲染和帧调度。
- 0.16 Beta – 自动识别设备语言，应用内可在六种语言之间切换，README 也提供相同的六种语言。
- 0.15 Beta – 使用内置 gzip 解码器，可直接导入 `.tar.gz.tar`。下载不完整时会保留原有执行文件。
- 0.14 Beta – 新增应用内 Soloist 导入和 ABI 检查，改进 Android 4.x 链接、Android 10 及以上的 PRoot 启动及旧版图标兼容性。
- 0.13 Beta – 修复 Android 4.0.3 的 Energy Bliss 和底座设置，从默认 APK 移出 Soloist 可执行文件。
- 0.12 Beta – 改进 Android 4.0 上的封面 HTTPS 兼容性和无 `memfd` 内核上的 PulseAudio 输出。
- 0.11 Beta – 支持用摄像头扫描二维码输入 API 密钥。
- 0.10 Beta – 修复 Alpine TAR 字符集问题，并添加 Rhythm and Waves 与 Sony 主题。

</details>

## Spotify Soloist 与商标

本项目独立于 Spotify，未获 Spotify 背书。Spotify Soloist 由 Spotify 提供，其使用和分发以 Spotify 的条款和[官方说明](https://developer.spotify.com/documentation/soloist)为准。
