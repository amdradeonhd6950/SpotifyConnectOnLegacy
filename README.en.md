<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Spotify Connect on Legacy app icon" width="112">
</p>

# Spotify Connect on Legacy

[한국어](README.md) · **English** · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Español](README.es.md)

An unofficial, experimental app that turns ARM Android devices into Spotify Connect receivers. It runs Spotify Soloist and sends PulseAudio PCM output to Android `AudioTrack`.

> **0.29 Beta.** Legacy32 and Universal both target ARMv7 devices from Android 2.2 (API 8). Soloist playback was confirmed on the Motorola RAZR XT910 (Android 2.3, Linux 2.6.35). Playback on Android 2.2 hardware is unverified. Enter the API key manually on Android 2.2.

## Download

Get a signed APK from [GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases).

| APK | Supported ABIs |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

Both APKs require Spotify Soloist as a separate download. After installing the app, select Spotify’s Linux `.tar.gz` archive in device settings.

## Getting started

1. Install the APK and import the Soloist file in **Device settings**. Skip the import if you included Soloist in a personal build.
2. Set the name that should appear in Spotify Connect.
3. Get your key from the [Spotify Soloist API Key page](https://developer.spotify.com/dashboard/soloist). Enter it manually or select **Scan API key QR code**. This key is separate from Spotify Web API client credentials.
4. Tap **Start Soloist receiver**.
5. In the Spotify app on the same network, open the device picker and select your receiver.

A Spotify Premium account is required to obtain a Soloist key. Keep the key out of public issues, screenshots, and logs. See the [Spotify Soloist documentation](https://developer.spotify.com/documentation/soloist).

### Scanning and storing your API key

Display a QR code containing the key as a single line of text on another screen. Open **Device settings → Scan API key QR code** and scan it. Tap **Start Soloist receiver** to save the populated key. The app scans on-device and does not save camera frames. Treat the QR code as a credential.

On Android 6.0 (API 23) and later, the app encrypts the key using the Android Keystore. On older versions, it stores the key in private app storage. The app keeps the key out of its logs.

## App language

The app follows your **Device language** by default. Open **⋮ → Language** to select Korean, English, Japanese, Simplified Chinese, Traditional Chinese, or Spanish. Select **Device language** to follow Android again. If none of the device languages are supported, the app uses English.

## Features

- A configurable Spotify Connect device name
- Manual API key entry, QR scanning, and local key storage
- Track metadata, artwork, playback controls, elapsed time, and an up-next display
- Playback controls, track metadata, and artwork in the Android notification
- PCM audio output through PulseAudio and Android `AudioTrack`
- Portrait and landscape dock modes, full-screen visualization, and adjustable background and panel transparency
- Afterimage, Windows Media Player 8 effects, WMP 9 Alchemy and Rhythm and Waves, and WMP 10 Energy Bliss
- Seven original Sony Visualizer themes plus Random
- A 10-second OpenGL benchmark, configurable FPS limit, and live FPS display
- A 9-band equalizer from 60 Hz to 12 kHz and Spotify Connect volume restoration after reconnecting
- Reconnection after a network outage and reduced duplicate playback log entries
- A sleep timer that stops playback and the receiver at a specified time or after a set number of minutes
- Direct Soloist and PulseAudio launch paths for ARM64 devices on Android 8–9
- ARM32-only and combined ARM32/ARM64 builds

## 0.29 Beta

- On Android 4.3 and later, WMP 8 keeps the bundled original effects even when frames run late. Repeated pixels are packed without losing color detail. Android 4.2 and earlier, or devices where the engine fails, use the Java fallback.

<details>
<summary>Show changes in earlier versions</summary>

## 0.28 Beta

- WMP 8 uses Java on Android 4.4 and earlier for faster startup. On Android 5.0–7.1 it switches to Java when rendering repeatedly misses the frame budget. Some effects may look different.

## 0.27 Beta

- All six WMP 8 visualizer families fill the dock and visualizer-only screens. Android 4.3 and later run the original bundled renderers with QuickJS. On older devices or when the engine is unavailable, the Java fallback can look different.

## 0.26 Beta

- Rhythm and Waves now groups album art, track details, and playback controls in a blue panel at the bottom of the dock. Bars and Waves uses its original layout again.
- Fixed a startup failure in Bars and Waves on older WebViews, including Android 4.3.

## 0.25 Beta

- The Bars and Waves dock places compact album art, track details, and playback controls at the bottom to leave more room for the visualizer. On wide landscape screens the controls sit beside the track details, and on narrower screens they sit below.
- Use **Show remote volume address** in the dock options to show or hide the address at the top right of the dock.

## 0.24 Beta

- When a previous Soloist process still holds the data directory after an update or app restart, the receiver stops that process and restarts with the saved Spotify session.

## 0.23 Beta

- Open `http://IP:port` from another phone on the same network. Select **Connect** the first time, then approve the request on the receiver if the displayed codes match. An approved browser can reconnect while remote volume remains enabled.

## 0.22 Beta

- Start the receiver and choose **⋮ → Remote volume → Enable**. On another phone on the same local network, scan the QR code or open the full HTTP link in a browser to adjust the receiver’s media volume during playback. Remote volume requires Android 2.3 (API 9) or later. The address appears below Now Playing and at the top right in fullscreen. To choose a port, open **Remote volume → Change port**. Use `0` for an automatically chosen port.
- Choose **⋮ → App font → Choose TTF file** to use a custom font throughout the app. Choose **Use system font** to restore the default.

## 0.21 Beta

- Artwork now uses Android-version-specific HTTPS settings, caching, and retries.

## 0.20 Beta

- Added file metadata compatibility for direct Soloist execution on ARM32 Linux 2.6.

## 0.19 Beta

- On Linux 2.6 ARM32 devices such as the Motorola RAZR XT910, PulseAudio falls back to normal mutexes when priority inheritance is unavailable.

## 0.18 Beta

- Added compatibility paths for themes, menus, preferences and playback notifications on older Android versions.
- Build the `legacy32Debug` variant from the project root in Android Studio.

## 0.17 Beta

- Optimized pixel blending, audio analysis, water rendering and frame scheduling for visualizers.

## 0.16 Beta

- Follow the device language by default or choose an app language from the overflow menu.
- The app and README are available in Korean, English, Japanese, Simplified Chinese, Traditional Chinese, and Spanish.

## 0.15 Beta

- Use the bundled gzip decoder for Soloist imports so earlier Android versions read and verify archives the same way.
- Import `.tar.gz.tar` files without renaming them. If a download is truncated, the app prompts you to download it again and preserves the previously installed executable.

## 0.14 Beta

- Import Spotify’s ARM32 or ARM64 `.tar.gz` archive from device settings. The app extracts the Soloist executable, checks its ABI, and preserves the previous executable if the import fails.
- Use Android 4.x-compatible `ln` syntax when preparing runtime hard links, with a regular file copy as a fallback.
- Use the existing PRoot path to start Soloist and PulseAudio on Android 10 and later, where Android restricts direct execution from writable app storage.
- Use PNG launcher resources compatible with older Android versions. Remove the legacy-only TLS library from the ARM64 package.

## 0.13 Beta

- Fixed Energy Bliss rendering and dock settings on Android 4.0.3.
- Moved the Soloist executable out of the default APK.

## 0.12 Beta

- Improved HTTPS artwork compatibility on Android 4.0 for the current track, next track, and playback notification.
- Routed audio through the PulseAudio socket to support older kernels without `memfd`.

## 0.11 Beta

- Added camera-based QR entry for the Spotify Soloist API key.

## 0.10 Beta

- Fixed a TAR character-set initialization error when unpacking the Alpine runtime on Android 4.0.3.
- Added Rhythm and Waves, adjusted the frequency bars, and updated Energy Bliss to render at the display resolution.
- Added Sony Visualizer themes Gate, Balloon, Glow, Animal, Albums, Graffiti, Ink, and Random.

</details>

## Import Soloist in the app

Download the appropriate Linux archive from the [official Spotify Soloist downloads page](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates). For Legacy32, use `soloist_release_arm32.tar.gz`. For Universal, check the active ABI shown under **Device settings** and download the matching ARM32 or ARM64 archive.

Open **Device settings → Import Soloist for this device** and select the downloaded `.tar.gz` or `.tar.gz.tar` file. The app reads the gzip header and extracts the executable without renaming the download. If you already unpacked the archive, you can also select the `soloist` executable directly.

## Build a personal APK with Soloist included

1. Install Git LFS, clone the repository, and run `git lfs pull` from the project root. Open the project in Android Studio to configure the SDK.
2. Download the appropriate **Linux** archive from the [official Spotify Soloist downloads page](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates).
3. Extract the `soloist` executable and save it under `local-soloist/` at the project root. Keep the accompanying license documentation with the original archive.

| APK | Spotify archive | Local path |
| --- | --- | --- |
| Legacy32 · ARMv7 devices such as the Galaxy S2 | `soloist_release_arm32.tar.gz` | `local-soloist/soloist-arm32` |
| Universal on ARM32 | `soloist_release_arm32.tar.gz` | `local-soloist/soloist-arm32` |
| Universal on ARM64 | `soloist_release_arm64.tar.gz` | `local-soloist/soloist-arm64` |

4. Run the corresponding command in PowerShell from the project root. To use the Universal APK on both ABIs, supply both executables.

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

The APKs are written to `app/build/outputs/apk/legacy32/debug/app-legacy32-debug.apk` and `app/build/outputs/apk/universal/debug/app-universal-debug.apk`, respectively. Keep personal APKs and the files under `local-soloist/` for personal use.

## Dock mode

Use the three-dot menu to enter **Full screen**, switch to **Visualizer only**, or run the **Graphics benchmark**. In full screen, touch and hold the artwork or visualization to open its options. Press Back twice to exit full screen.

The benchmark runs a 640 × 360 OpenGL ES 2.0 workload for about 10 seconds and selects a Basic, Balanced, or High Performance profile. **Visualizer settings** lets you set an FPS limit and enable the live FPS display. Actual frame rates up to 120 FPS depend on the display refresh rate and device performance.

Some WMP effects come from a [public reverse-engineered port](https://github.com/ryancircelli/wmp-legacy-visualizers).

The original Sony renderer uses ARM32. When Universal runs in ARM64 mode on a device that supports 32-bit apps, install Legacy32 signed with the same key and select **Dock background → Sony Visualizer** in Universal. The renderer can use Legacy32 without starting a separate receiver. On Android 7 and later, the app uses bundled compatibility graphics libraries. ARM64-only devices require a separate Sony renderer port.

## Devices and build variants

The minimum SDK is 8 (Android 2.2) for both variants. The supported ABIs are ARMv7 and ARM64.

| Variant | ABI | Use case |
| --- | --- | --- |
| `legacy32` | ARMv7 (`armeabi-v7a`) | Devices that need the app and its runtime to run in 32-bit mode |
| `universal` | ARMv7 and ARM64 | General installation on either ARM ABI |

On an ARM64 device that supports 32-bit apps, use Legacy32 to run the app and its native components in 32-bit mode. Legacy32 has a separate application ID and can be installed alongside Universal.

The build uses `minSdk 8`, `targetSdk 36`, and `compileSdk 37`.

## Sleep timer

Start the receiver, then open **⋮ → Sleep timer**. Choose a clock time or a delay in minutes. A clock time that has already passed today is scheduled for tomorrow. Use the same menu to check or cancel the timer.

When the timer expires, the app pauses playback and stops the receiver. The device’s screen timeout then applies in dock mode as well.

## Audio and known limitations

The audio path is `Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`.

The app first tries 44.1 kHz stereo 16-bit PCM, with 48 kHz as a fallback. Output passes through the Android audio mixer, so bit-perfect or lossless playback is not guaranteed. Startup and playback controls can respond more slowly on older processors.

If you encounter an issue, open **View logs** in the app. Check for account information or credentials before sharing logs.

## Build from source

The offline Linux runtime packages are tracked with Git LFS. After cloning, run `git lfs pull`. The default build excludes the Soloist executable. Import the downloaded Soloist archive in the installed app to enable playback.

Open the project in Android Studio or run the Gradle wrapper from the project root.

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

- `assembleUniversalDebug` builds a combined ARM32/ARM64 debug APK.
- `assembleLegacy32Debug` builds an ARM32-only debug APK.

## Spotify Soloist and trademarks

This project is independent of Spotify and has no Spotify endorsement. Spotify Soloist is Spotify software. Its use and distribution are subject to Spotify’s current terms and [official distribution guidance](https://developer.spotify.com/documentation/soloist). Check that guidance before distributing APKs or Soloist binaries.
