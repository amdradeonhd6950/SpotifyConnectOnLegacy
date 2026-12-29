<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Spotify Connect on Legacy 應用程式圖示" width="112">
</p>

# Spotify Connect on Legacy

[한국어](README.md) · [English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · **繁體中文** · [Español](README.es.md)

這是一款非官方的實驗性應用程式，可將 ARM Android 裝置用作 Spotify Connect 接收器。它會執行 Spotify Soloist，再將 PulseAudio 的 PCM 輸出傳給 Android 的 `AudioTrack`。

> **0.29 Beta.** Legacy32 和 Universal 在 ARMv7 裝置上的最低 SDK 均為 Android 2.2（API 8）。 已在 Motorola RAZR XT910（Android 2.3，Linux 2.6.35）上確認 Soloist 可以播放。Android 2.2 實機播放尚未驗證，請在 Android 2.2 上手動輸入 API 金鑰。

## 下載

從 [GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases) 下載已簽署的 APK。兩個版本都需要另外下載 Spotify Soloist，再從**裝置設定**匯入。

| APK | 支援的 ABI |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

## 開始使用

1. 安裝 APK 後，開啟**裝置設定 → 為此裝置匯入 Soloist**。選取從 [Spotify 官方下載頁面](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates) 下載的 Linux `.tar.gz` 或 `.tar.gz.tar` 檔案，無須重新命名，也可以直接選取解壓縮後的 `soloist` 執行檔。
2. Legacy32 使用 `soloist_release_arm32.tar.gz`。如使用 Universal，請在**裝置設定**查看目前的 ABI，再選取 ARM32 或 ARM64 檔案。
3. 設定 Spotify Connect 上顯示的裝置名稱。前往 [Spotify Soloist API 金鑰頁面](https://developer.spotify.com/dashboard/soloist) 取得自己的金鑰，可手動輸入或選擇**掃描 QR 碼輸入 API 金鑰**。QR 碼內應只有一行金鑰文字。
4. 點選**啟動 Soloist 接收器**以儲存金鑰。在同一 Wi-Fi 網路的 Spotify 開啟裝置選擇器，選取你所設定的接收器名稱。

取得 Soloist 金鑰需要 Spotify Premium。此金鑰與 Spotify Web API 的用戶端憑證不同。請勿在公開議題、螢幕截圖或執行記錄中分享金鑰或 QR 碼。應用程式在裝置上掃描，且不會儲存相機畫面。Android 6.0 以上版本會透過 Android Keystore 加密儲存金鑰，較早的版本使用應用程式專用的儲存空間。

## 應用程式語言

應用程式預設**跟隨系統**。從 **⋮ → 語言**可切換繁體中文、簡體中文、韓文、英文、日文或西班牙文。選回**跟隨系統**即可套用 Android 語言設定。若裝置沒有支援的語言，應用程式會以英文顯示。

## 功能

- 在應用程式和 Android 通知中顯示曲目資訊、封面與播放控制。應用程式也會顯示播放進度和接下來的曲目。
- 支援橫向和直向底座模式、全螢幕視覺效果，以及背景和播放面板透明度的調整。
- 提供 Afterimage、WMP 8 效果、WMP 9 Alchemy 與 Rhythm and Waves、WMP 10 Energy Bliss，以及七種 Sony Visualizer 主題和 Random。
- 約 10 秒的 OpenGL ES 2.0 效能測試、FPS 上限、即時 FPS 顯示及 60 Hz 至 12 kHz 的 9 頻段等化器。
- 網路恢復後重新連線並還原 Spotify Connect 音量。在 Android 8–9 的 ARM64 裝置可直接啟動 Soloist 和 PulseAudio。

## 底座模式與睡眠計時器

在 **⋮** 中選擇**全螢幕**、**只顯示視覺效果**或**圖形效能測試**。全螢幕時長按封面或視覺效果畫面可開啟選項，按兩次返回鍵可離開。部分 WMP 效果來自[公開移植專案](https://github.com/ryancircelli/wmp-legacy-visualizers)。Sony 原始繪圖器使用 ARM32。若 ARM64 裝置支援 32 位元應用程式，可一併安裝以相同金鑰簽署的 Legacy32，再選取**底座背景 → Sony Visualizer**，無須啟動另一個接收器。

啟動接收器後，開啟 **⋮ → 睡眠計時器**並選取停止時刻或延遲分鐘數。如果當天已超過指定時間，將安排在隔天。計時結束後會暫停播放並停止接收器。

## 從原始碼建置

安裝 Git LFS，複製存放庫，然後從專案根目錄執行 `git lfs pull`。以 Android Studio 開啟專案並設定 SDK，再從根目錄執行 Gradle Wrapper。預設 APK 不含 Soloist 執行檔。專案使用 `minSdk 8`、`targetSdk 36` 和 `compileSdk 37`。目前不支援 x86。Legacy32 和 Universal 可以安裝在同一裝置。

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

偵錯 APK 會輸出至 `app/build/outputs/apk/<variant>/debug/`。

### 建置包含 Soloist 的個人 APK

從 [Spotify 官方 Linux 壓縮檔](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates)解壓縮執行檔，放入專案根目錄的 `local-soloist/`，並命名為 `soloist-arm32` 或 `soloist-arm64`。若要在兩種 ABI 上使用 Universal，請同時準備這兩個檔案。請將授權文件與原始壓縮檔一起保留，且勿再散布個人 APK 或 `local-soloist/` 中的檔案。

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

## 音訊與限制

`Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`。優先使用 44.1 kHz 立體聲 16 位元 PCM，並在需要時改用 48 kHz。音訊經過 Android 混音器，因此無法保證位元完美播放。如果發生問題，請**檢視記錄**，分享前請先確認其中沒有憑證或帳戶資訊。

## 更新記錄

- 0.29 Beta – Android 4.3 以上版本即使掉幀也會保留內建的 WMP 8 原版效果。連續同色像素採用無損壓縮，減少傳輸量。Android 4.2 及更早版本或引擎出錯時使用 Java 繪製。

<details>
<summary>查看舊版更新記錄</summary>

- 0.28 Beta – Android 4.4 及更早版本直接使用 Java 繪製 WMP 8 效果以加快啟動。Android 5.0–7.1 在連續多幀繪製逾時時切換至 Java。部分效果的外觀可能會有所不同。

- 0.27 Beta – WMP 8 的六類視覺效果會填滿底座模式與純視覺效果模式的畫面。Android 4.3 以上版本透過 QuickJS 執行原有的繪圖引擎。較舊的裝置或無法使用引擎時會改用 Java 繪製，部分效果可能有所不同。

- 0.26 Beta – Rhythm and Waves 將專輯封面、曲目資訊和播放控制項集中在底座畫面下方的藍色面板。Bars and Waves 已恢復原本的配置。
- 修正 Bars and Waves 在 Android 4.3 等系統的舊版 WebView 上無法啟動的問題。

- 0.25 Beta – Bars and Waves 底座模式將精簡的專輯封面、曲目資訊及播放控制項放在螢幕底部，為視覺效果保留更多空間。寬橫向螢幕的控制項位於曲目資訊旁，較窄的螢幕則顯示在下方。
- 在底座選項中切換 **顯示遠端音量網址**，即可顯示或隱藏螢幕右上角的網址。

- 0.24 Beta – 如果更新或重新啟動應用程式後，舊的 Soloist 行程仍在使用資料目錄，接收器會結束該行程並使用已儲存的 Spotify 工作階段重新啟動。

- 0.23 Beta – 在同一區域網路的另一支手機上開啟 `http://IP:連接埠`。首次連線時點選 **Connect**，確認瀏覽器與接收器顯示的代碼相同後，在接收器上核准。遠端音量開啟期間，已核准的瀏覽器可以重新連線。

- 0.22 Beta – 啟動接收器後選擇 **⋮ → 遠端音量 → 開啟**。在同一區域網路的另一支手機上掃描 QR 碼，或在瀏覽器開啟完整 HTTP 連結，即可在播放時調整接收器的媒體音量。此功能需要 Android 2.3（API 9）以上。 網址會顯示在播放區域下方和全螢幕畫面右上角。可在 **遠端音量 → 變更連接埠** 指定連接埠，輸入 `0` 則自動分配。
- 選擇 **⋮ → 應用程式字型 → 選擇 TTF 檔案**，即可變更整個應用程式的字型。選擇 **使用系統字型** 可恢復預設字型。

- 0.21 Beta – 依 Android 版本調整專輯封面的 HTTPS 連線，並加入快取與重試。
- 0.20 Beta – 修正 ARM32 Linux 2.6 上直接執行 Soloist 時的檔案資訊查詢。
- 0.19 Beta – 在 Linux 2.6 的 ARM32 裝置上無法使用優先級繼承時，PulseAudio 會改用一般互斥鎖。
- 0.18 Beta – 為舊版 Android 增加佈景主題、選單、設定儲存與播放通知的相容處理。
- 0.17 Beta – 最佳化視覺效果的像素混合、音訊分析、水面繪製與影格排程。
- 0.16 Beta – 自動偵測裝置語言，並可在應用程式內切換六種語言。README 提供相同的六種語言。
- 0.15 Beta – 內附 gzip 解碼器，可直接匯入 `.tar.gz.tar`。若下載中斷，會保留既有的執行檔。
- 0.14 Beta – 新增應用程式內 Soloist 匯入與 ABI 檢查，改善 Android 4.x 連結建立、Android 10 以上的 PRoot 啟動和舊版圖示支援。
- 0.13 Beta – 修正 Android 4.0.3 的 Energy Bliss 和底座設定，並從預設 APK 移出 Soloist 執行檔。
- 0.12 Beta – 改善 Android 4.0 封面 HTTPS 相容性，以及無 `memfd` 核心的 PulseAudio 輸出。
- 0.11 Beta – 支援以相機掃描 QR 碼輸入 API 金鑰。
- 0.10 Beta – 修正 Alpine TAR 字元集問題，加入 Rhythm and Waves 與 Sony 主題。

</details>

## Spotify Soloist 與商標

本專案獨立於 Spotify，未獲 Spotify 背書。Spotify Soloist 是 Spotify 的軟體，其使用及散布受 Spotify 條款及[官方指南](https://developer.spotify.com/documentation/soloist)規範。
