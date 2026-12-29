<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/cassette_launcher.png" alt="Spotify Connect on Legacy のアプリアイコン" width="112">
</p>

# Spotify Connect on Legacy

[한국어](README.md) · [English](README.en.md) · **日本語** · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Español](README.es.md)

ARM 搭載の旧型 Android デバイスを Spotify Connect レシーバーにする非公式の実験的アプリです。Spotify Soloist を実行し、PulseAudio の PCM 出力を Android の `AudioTrack` に送ります。

> **0.29 Beta.** Legacy32 と Universal は、ARMv7 端末で Android 2.2（API 8）以降を対象とします。 Motorola RAZR XT910（Android 2.3、Linux 2.6.35）で Soloist の再生を確認しました。Android 2.2 の実機での再生は未検証です。Android 2.2 では API キーを手入力してください。

## ダウンロード

[GitHub Releases](https://github.com/amdradeonhd6950/SpotifyConnectOnLegacy/releases) から署名済み APK を入手できます。どちらの APK でも、Spotify が配布する Soloist は別途ダウンロードし、**デバイス設定**から取り込みます。

| APK | 対応 ABI |
| --- | --- |
| `app-universal-release.apk` | ARM32, ARM64 |
| `app-legacy32-release.apk` | ARM32 |

## 使い始める

1. APK をインストールし、**デバイス設定 → このデバイス用の Soloist を取り込む**を開きます。[公式ダウンロードページ](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates) から取得した Linux 用の `.tar.gz` または `.tar.gz.tar` を選択します。名前を変える必要はありません。展開済みの `soloist` 実行ファイルも選べます。
2. Legacy32 には `soloist_release_arm32.tar.gz` を使用します。Universal では **デバイス設定**に表示される ABI に合わせて ARM32 または ARM64 のアーカイブを選びます。
3. Spotify Connect に表示する名前を設定します。[Spotify Soloist API キーのページ](https://developer.spotify.com/dashboard/soloist) で自分のキーを取得し、手入力するか、**QR コードで API キーを入力**から 1 行のキーを記載した QR コードを読み取ります。
4. **Soloist レシーバーを起動**を押してキーを保存します。同じ Wi-Fi の Spotify アプリでデバイス一覧を開き、設定した名前を選びます。

キーの取得には Spotify Premium が必要です。Spotify Web API のクライアント認証情報とは異なります。キーやその QR コードを公開ログやスクリーンショットに含めないでください。QR の読み取りは端末内で行い、カメラ画像は保存しません。Android 6.0 以降では Android Keystore でキーを暗号化して保存し、それ以前はアプリ専用ストレージに保存します。

## アプリの言語

既定では **端末の言語**に従います。**⋮ → 言語**で日本語、韓国語、英語、中国語（簡体字）、中国語（繁体字）、スペイン語を選べます。**端末の言語**に戻すと Android の設定に従います。対応する言語がなければ英語を表示します。

## 主な機能

- 曲名、アルバムアート、再生位置、次の曲を表示。アプリと Android の通知から再生を操作できます。
- 縦画面と横画面のドック表示、全画面ビジュアライザー、背景と再生パネルの透明度調整。
- Afterimage、WMP 8 のエフェクト、WMP 9 の Alchemy と Rhythm and Waves、WMP 10 の Energy Bliss、Sony Visualizer の 7 テーマと Random。
- 約 10 秒の OpenGL ES 2.0 ベンチマーク、FPS 上限とリアルタイム表示、60 Hz～12 kHz の 9 バンドイコライザー。
- ネットワーク復旧時の再接続と Spotify Connect の音量復元。Android 8～9 の ARM64 向けに Soloist と PulseAudio の直接起動経路を用意しています。

## ドック表示とスリープタイマー

**⋮** から **全画面**、**ビジュアライザーのみ**、**グラフィック性能テスト**を開けます。全画面ではアートワークやビジュアライザーを長押しするとオプションが開き、戻る操作を 2 回行うと全画面を終了します。一部の WMP エフェクトは[公開移植版](https://github.com/ryancircelli/wmp-legacy-visualizers)に基づきます。Sony の元のレンダラーは ARM32 用です。32 ビットアプリに対応した ARM64 デバイスでは、同じキーで署名された Legacy32 を一緒にインストールし、**ドックの背景 → Sony Visualizer**を選びます。別のレシーバーを起動する必要はありません。

レシーバーの起動後、**⋮ → スリープタイマー**で停止時刻または何分後に停止するかを設定できます。当日の指定時刻を過ぎている場合は翌日に予約されます。タイマーが切れると再生を一時停止し、レシーバーを停止します。

## ソースからビルド

Git LFS をインストールしてリポジトリを複製し、プロジェクトルートで `git lfs pull` を実行します。Android Studio で SDK のセットアップを済ませ、ルートから Gradle ラッパーを実行します。既定の APK に Soloist 実行ファイルは含まれません。両バリアントの `minSdk` は 8、`targetSdk` は 36、`compileSdk` は 37 です。x86 は対象外です。Legacy32 は Universal と同じ端末にインストールできます。

```powershell
.\gradlew.bat :app:assembleUniversalDebug
.\gradlew.bat :app:assembleLegacy32Debug
.\gradlew.bat :app:assembleUniversalRelease :app:assembleLegacy32Release
```

デバッグ APK は `app/build/outputs/apk/<variant>/debug/` に生成されます。

### Soloist を含む個人用ビルド

[Spotify が配布する Linux アーカイブ](https://developer.spotify.com/personal/documentation/soloist/reference/downloads-and-updates)を展開し、プロジェクトルートの `local-soloist/` に `soloist-arm32` または `soloist-arm64` として実行ファイルを配置します。Universal を両 ABI で使う場合は両方を用意します。元のアーカイブとライセンス文書を保管し、個人用ビルドや `local-soloist/` のファイルは再配布しないでください。

```powershell
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleLegacy32Debug
.\gradlew.bat "-PincludeLocalSoloist=true" :app:assembleUniversalDebug
```

## オーディオと制限

`Spotify Soloist → PulseAudio pipe sink → PCM FIFO → Android AudioTrack`。44.1 kHz のステレオ 16 ビット PCM を優先し、必要に応じて 48 kHz を試します。Android のオーディオミキサーを通すため、ビットパーフェクト再生は保証されません。問題が起きたら **ログを表示**で確認し、共有前にキーやアカウント情報が含まれていないことを確かめてください。

## 更新履歴

- 0.29 Beta – Android 4.3 以降では描画が遅れても同梱の WMP 8 オリジナルエフェクトを維持します。同色の連続する画素をまとめ、画質を保ったまま転送量を削減しました。Android 4.2 以前やエンジンのエラー時は Java で描画します。

<details>
<summary>以前のバージョンの変更を見る</summary>

- 0.28 Beta – Android 4.4 以前では WMP 8 の描画に Java を使い、起動を高速化しました。Android 5.0～7.1 でも描画の遅れが続くと Java に切り替わります。一部の効果は見た目が変わる場合があります。

- 0.27 Beta – WMP 8 の全6系統のビジュアライザーがドック表示と単独表示で画面全体に広がります。Android 4.3 以降では QuickJS で従来の描画エンジンを実行します。古い端末やエンジンを利用できない環境では Java で描画するため、見た目が異なる場合があります。

- 0.26 Beta – Rhythm and Waves のドック画面では、アルバムアート、曲情報、再生ボタンを下部の青いパネルにまとめました。Bars and Waves は元の配置に戻しました。
- Android 4.3 などの古い WebView で Bars and Waves が起動しない問題を修正しました。

- 0.25 Beta – Bars and Waves のドック表示では、コンパクトなアルバムアート、曲情報、再生ボタンを画面下部に配置し、ビジュアライザーを広く表示します。横長の画面ではボタンを曲情報の横に、狭い画面ではその下に表示します。
- ドックのオプションで **リモート音量のアドレスを表示** を切り替え、ドック画面の右上にアドレスを表示できます。

- 0.24 Beta – アップデートやアプリの再起動後に以前の Soloist プロセスがデータフォルダーを使用している場合、そのプロセスを終了して保存済みの Spotify セッションで起動します。

- 0.23 Beta – 同じネットワークの別のスマートフォンで `http://IP:ポート` を開きます。初回は **Connect** を押し、コードが一致することを確認してレシーバーで承認します。リモート音量が有効な間、承認済みのブラウザーは再接続できます。

- 0.22 Beta – レシーバーを起動して **⋮ → リモート音量 → オンにする** を選択します。同じローカルネットワークの別のスマートフォンで QR コードを読み取るか、ブラウザーで HTTP リンク全体を開くと、再生中のレシーバーのメディア音量を調整できます。Android 2.3（API 9）以降が必要です。 アドレスは再生欄の下と全画面表示の右上に表示されます。**リモート音量 → ポートを変更**で番号を指定できます。`0` は自動割り当てです。
- **⋮ → アプリのフォント → TTF ファイルを選択**で、アプリ全体のフォントを変更できます。**システムフォントに戻す**で既定のフォントを使用できます。

- 0.21 Beta – Android のバージョンに応じたアルバムアートの HTTPS 接続、キャッシュ、再試行を追加しました。
- 0.20 Beta – Linux 2.6 の ARM32 端末で Soloist を直接実行するために、ファイル情報の取得を修正しました。
- 0.19 Beta – Linux 2.6 の ARM32 端末で優先度継承が利用できない場合、PulseAudio は通常のミューテックスを使用します。
- 0.18 Beta – 古い Android 向けにテーマ、メニュー、設定の保存、再生通知を調整しました。
- 0.17 Beta – ビジュアライザーのピクセル合成、音声解析、水面描画、フレームのスケジューリングを最適化しました。
- 0.16 Beta – 端末の言語検出と 6 言語のアプリ内切り替えを追加し、README を同じ 6 言語で提供。
- 0.15 Beta – 同梱 gzip デコーダーを使用し、`.tar.gz.tar` を直接取り込み。途中で切れたファイルの場合は既存の実行ファイルを保持。
- 0.14 Beta – アプリからの Soloist 取り込みと ABI 検証を追加し、Android 4.x のリンク処理、Android 10 以降の PRoot 起動、古い端末のアイコンを改善。
- 0.13 Beta – Android 4.0.3 の Energy Bliss とドック設定を修正し、既定の APK から Soloist 実行ファイルを分離。
- 0.12 Beta – Android 4.0 の HTTPS アートワークと `memfd` 非対応カーネルの PulseAudio 出力を改善。
- 0.11 Beta – カメラによる API キー QR 入力を追加。
- 0.10 Beta – Alpine の TAR 文字セット問題を修正し、Rhythm and Waves と Sony のテーマを追加。

</details>

## Spotify Soloist と商標

本プロジェクトは Spotify と提携しておらず、Spotify の承認を受けていません。Soloist の使用と配布には Spotify の規約と[公式案内](https://developer.spotify.com/documentation/soloist)が適用されます。
