<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Spotify Connect on Legacy 앱 아이콘" width="112">
</p>

# Spotify Connect on Legacy

**한국어** · [English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Español](README.es.md)

구형 ARM Android 기기를 Spotify Connect 재생 기기로 사용하기 위한 비공식 실험 앱입니다. Spotify Soloist를 실행하고, PulseAudio PCM 출력을 Android `AudioTrack`으로 연결합니다.

> **0.29 Beta.** Legacy32와 Universal의 최소 SDK는 Android 2.2(API 8)이며, Android 2.2에서는 ARMv7 기기가 대상입니다. Motorola RAZR XT910(Android 2.3, Linux 2.6.35)에서 Soloist 재생을 확인했습니다. Android 2.2 실기기 재생은 아직 검증되지 않았으며, API 키는 직접 입력합니다.

## 다운로드

[GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases)에서 서명된 APK를 받으세요.

| APK | 지원 ABI |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

두 APK 모두 Soloist 실행 파일을 별도로 가져와야 합니다. 설치 후 기기 설정에서 Spotify가 배포한 Linux `.tar.gz`를 선택하세요.

## 시작하기

1. APK를 기기에 설치한 뒤 **기기 설정**에서 Soloist 파일을 가져옵니다. Soloist를 포함해 빌드했다면 이 파일 가져오기는 건너뛸 수 있습니다.
2. 앱에서 Spotify Connect 표시 이름을 정합니다.
3. [Spotify Soloist API Key 페이지](https://developer.spotify.com/dashboard/soloist)에서 본인의 키를 발급해 직접 입력하거나 **QR 코드로 API 키 입력**을 누릅니다. 일반 Spotify Web API 앱의 Client ID나 Client Secret과는 다른 키입니다.
4. **Soloist 리시버 시작**을 누릅니다.
5. 같은 네트워크의 Spotify 앱에서 기기 선택을 열고 설정한 리시버 이름을 선택합니다.

Soloist 키 발급에는 Premium 계정이 필요합니다. 키는 비밀번호처럼 취급하고 공개 이슈, 스크린샷, 로그에 올리지 마세요. Spotify의 [Soloist 문서](https://developer.spotify.com/documentation/soloist)를 참고하세요.

### API 키 스캔 및 저장

키 텍스트 한 줄을 다른 화면의 QR 코드에 담고 **기기 설정 → QR 코드로 API 키 입력**에서 비춥니다. 키가 입력칸에 채워지면 **Soloist 리시버 시작**을 눌러 저장합니다. QR 코드는 기기에서 읽고 카메라 프레임을 저장하지 않습니다. API 키가 담긴 QR 코드도 비밀번호처럼 취급하세요.

Android 6.0(API 23) 이상에서는 키를 Android Keystore 기반 암호화로 저장합니다. 그보다 오래된 Android에서는 앱 전용 내부 저장소에 저장합니다. 앱 로그에는 키를 기록하지 않습니다.

## 앱 언어

기본 설정은 **기기 언어**입니다. 앱 화면 오른쪽 위의 **⋮ → 언어**에서 한국어, 영어, 일본어, 중국어 간체, 중국어 번체, 스페인어 중 하나를 선택할 수 있습니다. **기기 언어**를 선택하면 Android 설정을 다시 따릅니다. 지원 언어를 찾을 수 없으면 영어로 표시합니다.

## 기능

- Spotify Connect 기기로 표시할 이름 설정
- Spotify Soloist API 키 직접 입력, 카메라 QR 스캔 및 앱 내 저장
- Soloist 재생 상태, 곡 정보, 앨범 아트, 기본 재생 제어 표시
- Soloist의 PulseAudio 출력을 PCM FIFO를 거쳐 Android `AudioTrack`으로 전달
- 알림의 앨범아트, 곡 정보와 재생 제어, 앱의 재생 시간 및 다음 곡 표시
- 가로와 세로 도킹 모드, 비주얼라이저 전용 전체화면 및 배경·패널 투명도
- Afterimage, WMP 8 계열, WMP 9 Alchemy와 Rhythm and Waves, WMP 10 Energy Bliss
- Sony Visualizer 원본 테마 7개와 Random
- 10초 OpenGL 벤치마크, 최대 FPS 설정 및 실시간 FPS 표시
- 60 Hz~12 kHz 9밴드 이퀄라이저와 재연결 시 이전 Spotify Connect 음량 복원
- 네트워크 복구 후 저장된 Spotify 세션을 다시 연결하고, 같은 곡의 반복 재생 로그를 줄임
- 지정 시각 또는 지정한 분 수 뒤에 재생과 리시버를 중지하는 종료 타이머
- Android 8~9의 ARM64 기기를 위한 Soloist 및 PulseAudio 직접 실행 경로
- ARM32 전용과 ARM32/ARM64 통합 빌드 제공

## 0.29 Beta 변경 사항

- Android 4.3 이상에서는 프레임이 늦어져도 앱에 포함된 WMP 8 원본 효과를 유지합니다. 같은 색이 이어지는 픽셀을 묶어 화질 손실 없이 전송량을 줄였습니다. Android 4.2 이하 또는 엔진 오류 시에는 Java 대체 효과가 표시됩니다.

<details>
<summary>이전 버전 변경 사항 보기</summary>

## 0.28 Beta 변경 사항

- Android 4.4 이하에서 WMP 8 효과를 Java로 바로 그립니다. Android 5.0~7.1에서도 프레임이 계속 늦어지면 Java로 전환합니다. 일부 효과는 모양이 달라질 수 있습니다.

## 0.27 Beta 변경 사항

- 도킹 화면과 비주얼라이저 전용 화면에서 WMP 8 비주얼라이저 6종을 화면 전체에 맞춰 표시합니다. Android 4.3 이상에서는 QuickJS로 기존 렌더러를 실행합니다. 이전 기기나 원본 엔진을 불러올 수 없는 기기에서는 Java 렌더러를 사용해 일부 효과가 다르게 보일 수 있습니다.

## 0.26 Beta 변경 사항

- Rhythm and Waves 도킹 화면에서는 앨범아트와 곡 정보, 재생 버튼을 파란색 하단 패널에 표시합니다. Bars and Waves는 기존 배치로 돌아갑니다.
- Android 4.3 등 구형 WebView에서 Bars and Waves가 시작되지 않던 문제를 수정했습니다.

## 0.25 Beta 변경 사항

- Bars and Waves 도킹 화면에서 작은 앨범아트와 곡 정보, 재생 버튼을 화면 하단에 배치해 파형을 더 넓게 볼 수 있습니다. 넓은 가로 화면에서는 버튼이 곡 정보 옆에, 좁은 화면에서는 그 아래에 표시됩니다.
- 도킹 옵션에서 **원격 음량 주소 표시**를 켜거나 끌 수 있습니다. 이 스위치는 도킹 화면 오른쪽 위의 주소 표시만 조절합니다.

## 0.24 Beta 변경 사항

- 업데이트나 앱 프로세스 재시작 뒤 이전 Soloist가 데이터 폴더를 사용 중이면, 이전 프로세스를 종료하고 저장된 Spotify 세션으로 다시 시작합니다.

## 0.23 Beta 변경 사항

- 다른 휴대폰의 브라우저에서 `http://IP:포트`만 입력하면 원격 음량 화면이 열립니다. 처음에는 **Connect**를 누르고, 수신기 앱에서 브라우저와 같은 코드인지 확인한 뒤 승인하세요. 원격 음량이 켜져 있는 동안 승인한 브라우저로 다시 접속할 수 있습니다.

## 0.22 Beta 변경 사항

- 리시버를 시작한 뒤 **⋮ → 원격 음량 → 켜기**를 선택하세요. 같은 내부망에 연결된 다른 휴대폰에서 QR 코드를 스캔하거나 전체 HTTP 주소를 브라우저에 열면, 음악 재생 중 기기의 미디어 음량을 조절할 수 있습니다. 원격 음량은 Android 2.3(API 9) 이상에서 사용할 수 있습니다. 주소는 일반 화면의 재생 영역 아래와 전체화면 오른쪽 위에 표시됩니다. **원격 음량 → 포트 변경**에서 포트 번호를 지정하거나 `0`으로 자동 할당할 수 있습니다.
- **⋮ → 앱 글꼴 → TTF 파일 선택**에서 앱 전체에 적용할 글꼴을 고를 수 있습니다. **기본 글꼴 사용**으로 되돌릴 수 있습니다.

## 0.21 Beta 변경 사항

- Android 버전별 앨범아트 HTTPS 연결 방식을 적용하고 캐시 및 재시도를 추가했습니다.

## 0.20 Beta 변경 사항

- Linux 2.6 ARM32에서 Soloist를 직접 실행할 수 있도록 파일 정보 조회를 보완했습니다.

## 0.19 Beta 변경 사항

- Motorola RAZR XT910 등 Linux 2.6 ARM32 기기에서 PulseAudio가 뮤텍스의 우선순위 상속을 사용할 수 없을 때 일반 뮤텍스로 시작하도록 수정했습니다.

## 0.18 Beta 변경 사항

- 구형 Android의 테마, 메뉴, 설정 저장 및 재생 알림 경로를 추가했습니다.
- Android Studio에서 프로젝트 루트를 열고 `legacy32Debug` 변형으로 빌드할 수 있습니다.

## 0.17 Beta 변경 사항

- 비주얼라이저의 픽셀 혼합, 오디오 분석, 물결 렌더링과 프레임 예약을 최적화했습니다.

## 0.16 Beta 변경 사항

- 기기 언어 자동 적용과 점 세 개 메뉴의 언어 선택을 추가했습니다.
- 앱과 README에 한국어, 영어, 일본어, 중국어 간체·번체, 스페인어를 제공합니다.

## 0.15 Beta 변경 사항

- Soloist 가져오기에 앱에 포함된 gzip 디코더를 사용해 구형 Android에서도 동일하게 압축을 읽고 검사합니다.
- `.tar.gz.tar`를 이름 변경 없이 가져올 수 있습니다. 다운로드가 잘렸으면 파일을 다시 받으라는 안내를 표시하고 기존 실행 파일을 보존합니다.

## 0.14 Beta 변경 사항

- 기기 설정에서 Spotify가 배포한 ARM32 또는 ARM64 `.tar.gz`를 선택하면 Soloist 실행 파일을 추출하고 ABI를 검사합니다. 가져오기에 실패하면 기존 파일을 보존합니다.
- Android 4.x의 런타임 하드 링크 생성에 기본 `ln` 문법을 사용하고, 필요한 경우 일반 파일을 복사합니다.
- Android 10 이상에서 앱 내부 경로의 실행 제한을 고려해 Soloist와 PulseAudio 시작에 PRoot 경로를 사용합니다.
- 구형 Android에서 읽을 수 있는 PNG 런처 리소스를 사용하고, ARM64 패키지에서 구형 Android 전용 TLS 라이브러리를 제외했습니다.

## 0.13 Beta 변경 사항

- Android 4.0.3의 Energy Bliss 렌더링과 도킹 설정 UI를 수정했습니다.
- 기본 APK에서 Soloist 실행 파일을 분리했습니다.

## 0.12 Beta 변경 사항

- Android 4.0에서 현재 곡, 다음 곡 및 재생 알림의 앨범아트 HTTPS 연결 호환성을 개선했습니다.
- 구형 Android 커널에서 지원하지 않는 `memfd`를 사용하지 않고 PulseAudio 소켓으로 오디오를 전달합니다.

## 0.11 Beta 변경 사항

- 기기 설정에서 카메라로 Spotify Soloist API 키 QR 코드를 읽어 입력할 수 있습니다.

## 0.10 Beta 변경 사항

- Android 4.0.3에서 Alpine 런타임 압축을 시작할 때 발생하던 TAR 문자셋 초기화 오류를 수정했습니다.
- Rhythm and Waves를 추가하고 주파수 막대의 반응을 조정했습니다. Energy Bliss는 디스플레이 해상도에 맞춰 렌더링합니다.
- Sony Visualizer에 Gate, Balloon, Glow, Animal, Albums, Graffiti, Ink와 Random을 추가했습니다.

</details>

## 앱에서 Soloist 가져오기

기본 APK에는 Spotify Soloist 실행 파일이 빠져 있습니다. [Spotify 공식 Soloist 다운로드 페이지](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates)에서 기기에 맞는 Linux 파일을 받으세요. Legacy32에는 `soloist_release_arm32.tar.gz`를 사용하고, Universal에서는 앱의 **기기 설정**에 표시된 현재 ABI에 맞춰 ARM32 또는 ARM64 파일을 받으세요.

앱의 **기기 설정 → 이 기기의 Soloist 가져오기**에서 내려받은 `.tar.gz` 또는 `.tar.gz.tar`를 선택하세요. 앱이 gzip 헤더를 읽고 Soloist 실행 파일을 추출하므로 파일 이름을 바꿀 필요가 없습니다. 압축을 이미 풀었다면 그 안의 `soloist` 실행 파일도 선택할 수 있습니다.

## Soloist를 포함한 개인용 APK 빌드

빌드할 때 Soloist를 포함하려면 다음 절차를 따르세요.

1. Git LFS를 설치한 뒤 저장소를 복제하고 프로젝트 루트에서 `git lfs pull`을 실행합니다. Android Studio에서 프로젝트를 한 번 열어 SDK를 설정합니다.
2. [Spotify 공식 Soloist 다운로드 페이지](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates)에서 기기에 맞는 **Linux** 압축 파일을 받습니다.
3. 압축을 풀고 실행 파일 `soloist`를 아래와 같이 이름을 바꿔 프로젝트 루트의 `local-soloist/` 폴더에 넣습니다. 압축에 동봉된 라이선스 안내도 내려받은 원본과 함께 보관하세요.

| APK | Spotify 다운로드 | 프로젝트 내 파일 위치 |
| --- | --- | --- |
| Legacy32 · 갤럭시 S2 등 ARMv7 | `soloist_release_arm32.tar.gz` | `local-soloist/soloist-arm32` |
| Universal · ARM32에서 실행 | `soloist_release_arm32.tar.gz` | `local-soloist/soloist-arm32` |
| Universal · ARM64에서 실행 | `soloist_release_arm64.tar.gz` | `local-soloist/soloist-arm64` |

4. 프로젝트 루트의 PowerShell에서 원하는 APK를 만듭니다. Universal을 두 ABI에서 쓰려면 두 실행 파일을 모두 준비하세요.

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

결과는 `app/build/outputs/apk/legacy32/debug/app-legacy32-debug.apk` 또는 `app/build/outputs/apk/universal/debug/app-universal-debug.apk`입니다. 개인용 APK와 `local-soloist/`의 파일은 재배포하지 마세요.

## 도킹 모드

점 세 개 메뉴에서 **전체화면**, **비주얼라이저만 보기**, **그래픽 성능 확인**을 선택할 수 있습니다. 전체화면에서는 앨범아트 또는 비주얼라이저를 길게 눌러 옵션을 엽니다. 뒤로 버튼을 두 번 누르면 전체화면을 종료합니다.

그래픽 성능 확인은 640 × 360 OpenGL ES 2.0 테스트를 약 10초 동안 실행해 기본, 균형, 고성능 등급을 선택합니다. **비주얼라이저 설정**에서 최대 FPS와 실시간 FPS 표시를 설정할 수 있습니다. 최대 120 FPS 설정은 화면 주사율과 기기 성능에 따라 달라집니다.

WMP 비주얼라이저 일부는 [공개 역공학 포트](https://github.com/ryancircelli/wmp-legacy-visualizers)에서 가져왔습니다.

Sony의 원본 렌더러는 ARM32용입니다. Universal이 ARM64로 실행되면, 32비트 앱을 지원하는 기기에서 같은 키로 서명된 Legacy32를 함께 설치한 뒤 **도킹 배경 → Sony Visualizer**를 선택합니다. Legacy32에서 리시버를 따로 시작할 필요는 없습니다. Android 7 이상에서는 앱에 포함한 호환 그래픽 라이브러리를 사용합니다. ARM64 전용 기기의 Sony 렌더링은 별도 이식이 필요합니다.

## 기기 및 빌드 변형

두 변형의 `minSdk`는 8(Android 2.2)입니다. 지원 ABI는 ARMv7/ARM32와 ARM64입니다. x86 기기는 지원하지 않습니다.

| 변형 | ABI | 용도 |
| --- | --- | --- |
| `legacy32` | ARMv7 (`armeabi-v7a`) | ARM32로 전체 런타임을 실행해야 하는 구형 기기 |
| `universal` | ARMv7 및 ARM64 | 두 ARM ABI를 포함하는 일반 설치 |

ARM64 기기에서 앱과 네이티브 런타임을 모두 32비트로 실행하려면 `legacy32` 빌드를 사용하세요. 이 변형은 별도 application ID를 사용하므로 `universal` 앱과 나란히 설치할 수 있습니다.

빌드 설정은 `minSdk 8`, `targetSdk 36`, `compileSdk 37`입니다.

## 종료 타이머

리시버를 시작한 뒤 **⋮ → 종료 타이머**에서 **지정 시각까지** 또는 **몇 분 후에 종료**를 선택합니다. 오늘 이미 지난 시각을 선택하면 다음 날로 예약됩니다. 같은 메뉴에서 예약 확인과 취소가 가능합니다.

예약이 끝나면 음악을 일시정지하고 리시버를 종료합니다. 도킹 모드에서도 이후에는 휴대폰의 화면 자동 꺼짐 설정이 적용됩니다.

## 오디오 및 알려진 제한

오디오 경로는 다음과 같습니다.

`Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`

출력은 44.1 kHz 스테레오 16-bit PCM을 우선 사용하고, 기기에서 지원하지 않으면 48 kHz를 시도합니다. Android 오디오 믹서를 거치므로 bit-perfect 또는 무손실 출력을 보장하지 않습니다. 구형 CPU에서는 초기 실행과 재생 응답이 느릴 수 있습니다.

문제가 발생하면 앱의 **로그 보기**에서 진단 로그를 확인할 수 있습니다. 로그를 공유하기 전에 API 키나 계정 정보가 포함되지 않았는지 확인하세요.

## 빌드

오프라인 Linux 런타임 패키지는 Git LFS로 추적합니다. 저장소를 복제한 뒤 `git lfs pull`을 실행하세요. 아래 명령은 Soloist 실행 파일을 포함하지 않는 기본 빌드를 만듭니다. 설치한 앱에서 Soloist 파일을 가져오면 재생할 수 있습니다.

Android Studio에서 프로젝트를 열거나 프로젝트 루트에서 Gradle wrapper를 실행합니다.

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

- `assembleUniversalDebug`: ARM32와 ARM64 통합 디버그 APK
- `assembleLegacy32Debug`: ARM32 전용 디버그 APK

## Spotify Soloist 및 상표 안내

이 프로젝트는 Spotify와 제휴하거나 Spotify의 승인을 받은 앱이 아닙니다. Spotify Soloist는 Spotify의 소프트웨어이며, 사용 및 배포에는 Spotify의 현재 약관과 [공식 배포 안내](https://developer.spotify.com/documentation/soloist)가 적용됩니다. APK나 Soloist 바이너리를 배포하기 전에 해당 안내를 확인하세요.
