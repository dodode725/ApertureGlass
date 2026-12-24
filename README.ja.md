# ApertureGlass

**Androidで自分のアプリの背景に屈折するガラスを描く、Kotlin／AGSLライブラリ。**

[English](README.md) · [デモの配布](https://github.com/dodode725/ApertureGlass/releases) · [不具合報告](https://github.com/dodode725/ApertureGlass/issues/new/choose)

![MIT license](https://img.shields.io/badge/license-MIT-blue) ![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-green) ![Preview](https://img.shields.io/badge/status-preview-orange)

[ApertureLauncher](https://github.com/dodode725/ApertureLauncher)から抽出した描画ライブラリです。アプリ自身が用意したBitmapを背景として、屈折、光沢、ぼかし、色収差を持つレンズを描画します。他アプリやシステム全体の表示を取得するものではありません。

![デスクトップで実際のシェーダーを描画した比較](docs/preview/shader-preview.gif)

※ Android実機動画ではなく、同じAGSLソースをデスクトップSkiaで描画した比較です。[再現方法](docs/preview/README.md)


[![Android CI](https://img.shields.io/badge/Android%20build%20%26%20lint-passed-brightgreen)](https://github.com/dodode725/ApertureGlass/actions/runs/51562025549) — [公開ソース `c40c16d` のビルド・Lint成功（2026-12-24）](https://github.com/dodode725/ApertureGlass/actions/runs/51562025549)。Android実機動作とは別の検証です。

## 特徴

- カプセル、円、角丸長方形、非対称形状。
- 屈折量、厚み、色、ぼかし、縁の柔らかさ、照明、色収差の調整。
- 回転、2つ目の形状との融合（AGSL）、タッチ位置に応じた光沢。
- 透明、くもり、暗色、描画負荷重視などのプリセット。
- 背景とガラスを別々に描画可能。AGSLでの比較・診断表示。

他アプリの画面をキャプチャする権限やシステム壁紙の取得は不要です。呼び出すアプリが背景を用意します。Appleの製品・私的APIの実装ではなく、独立したプロジェクトです。

## デモを試す

[Glass Signal](demo/) はガラスのレンズを指で動かし、地形図に隠れた5つの信号を探すオフラインのデモアプリです。信号の上で長押しして集めます。通信・写真・カメラへのアクセスやホームアプリの変更は不要です。

[Releases](https://github.com/dodode725/ApertureGlass/releases) でプレビュー版のAPKとAARを配布します。以前の私用Glass Signalと署名が異なる場合があるため、無理に既存アプリをアンインストールしないでください。ソースからのビルドも可能です。

## 組み込み方

ソース利用では、`glass/` モジュールを既存Gradleプロジェクトに組み込み、設定に `include(":glass")`、アプリ側依存に `implementation(project(":glass"))` を追加してください。AGP、Kotlinプラグインが必要です。

AARをリリースからダウンロードし、アプリモジュールの `libs/` に置いて使えます。

```kotlin
dependencies {
    implementation(files("libs/aperture-glass.aar")) // ダウンロードしたAARをこの名前に変更
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.25") // Kotlinランタイムが未提供なら追加
}
```

AAR単体にはMavenの依存関係メタデータがないため、Kotlinランタイムが必要です。このリポジトリからMaven Centralへの公開は行っていません。

[基本のView実装例](README.md#draw-a-lens) では、アプリのBitmapを `BackdropSource` で管理し、`GlassRenderer`、`GlassScene`、`GlassPreset.REGULAR.config()` を使って描画します。背景とレンズは同じCanvas上のピクセル座標で扱い、これらのオブジェクトをUIスレッドで再利用してください。既に対応する背景を描画している場合は `drawSurface(...)` でガラスだけ重ねられます。

値の変更は `GlassConfig.with(Parameter, value)`、Glass Labのversion 1 JSON読み込みは `ConfigJson.decode(json).config` を使います。

### Jetpack Compose

現状はCompose専用Modifierではなく、AndroidのView／Canvas APIです。[AndroidViewを使う組み込み例](docs/compose.md) を用意しました。ソース確認済みですが、Composeアプリでのコンパイル・実機検証は未実施です。

## 対応環境

| 環境 | 描画方式 |
| --- | --- |
| Android 13以降、ハードウェア描画・AGSL利用可能 | AGSLによる屈折、光沢、色収差、ぼかし |
| Android 12/12L、またはAGSL利用不可 | 条件によりRenderEffectのぼかし、簡易着色・縁の光沢 |
| API 26–30、ソフトウェアCanvas | 簡易着色・縁の光沢 |

Compatibility設定も用意されています。フォールバックはAGSLと同じ光学表現ではありません。描画方式の確認には `renderer.backend(canvas.isHardwareAccelerated, material.quality)` を使えますが、この表示は描画能力の目安でありFPSなどの実測結果ではありません。

## ビルド

JDK 17または21、Gradle 8.9、Android SDK Platform 35を準備してください。

```sh
git clone https://github.com/dodode725/ApertureGlass.git
cd ApertureGlass
gradle :glass:assembleRelease :demo:assembleDebug :glass:lintRelease :demo:lintDebug
GRADLE_LIB=/path/to/gradle-8.9/lib bash demo/qa/check.sh
```

- AAR: `glass/build/outputs/aar/glass-release.aar`
- APK: `demo/build/outputs/apk/debug/demo-debug.apk`
- 最小API: 26

## 公開状況

プレビュー版です。端末ごとの互換性、フレーム時間・消費電力、Compose組み込みは未検証です。端末で試した結果は、Androidバージョン・機種・描画方式・再現手順を添えてIssueに投稿してもらえると助かります。個人情報や無関係な画面を含めないようご注意ください。

[貢献ガイド](CONTRIBUTING.md) · [MITライセンス](LICENSE) · [ライセンス注記](LICENSE-NOTES.md)

ApertureLauncher v0.4.2 (`a385765`) の描画モジュールとGlass Signal 0.1.0のソースを使用し、デモはバイナリではなく `:glass` ソースに依存しています。BackdropとHazeは技術調査の参照先であり、このプロジェクトにコードや依存関係を同梱していません。

初回の配布版はKotlin／Android SDKツールによる手動ビルドのデバッグプレビューです。203マップのロジックQA・View使用例コンパイル・署名・APK構造を確認済み。Gradle/Lint・Android実機・Compose実行は未確認です。[検証記録](docs/release/0.1.0-preview.md)
