# Aperture Glass

Aperture Launcher v0.4.2（a385765）の描画部品を取り出したAndroidライブラリです。背景画像を入力に、屈折・光沢・ぼかし・色収差・レンズの融合を描画します。ガラスの形状と描画領域は呼び出すアプリが指定します。

## 使用例

以下のViewに背景Bitmapを渡し、アプリのレイアウトへ追加します。`BackdropSource`、`GlassRenderer`、`GlassScene` はUIスレッドで再利用し、画像や描画サイズが変わったときに背景を更新します。

```kotlin
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.view.View
import jp.aperture.glass.BackdropSource
import jp.aperture.glass.GlassPreset
import jp.aperture.glass.GlassRenderer
import jp.aperture.glass.GlassScene
import jp.aperture.glass.GlassShape

class GlassExample(context: Context, private val background: Bitmap) : View(context) {
    private val renderer = GlassRenderer(context)
    private val backdrop = BackdropSource()
    private val scene = GlassScene(RectF()).apply { shape = GlassShape.ROUNDED }
    private val material = GlassPreset.REGULAR.config()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        backdrop.update(background, w, h, panX = 0f, panY = 0f)
        scene.lens.set(w * 0.12f, h * 0.44f, w * 0.88f, h * 0.64f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        renderer.draw(canvas, backdrop, width, height, scene, material)
    }
}
```

既に背景を描画した画面では `drawSurface(...)` でガラスだけを重ねられます。背景とレンズの座標は同じCanvas上のピクセル座標に揃えてください。背景には呼び出すアプリが用意したBitmapを渡します。透明度や屈折量は `GlassConfig.with(parameter, value)` で調整できます。

## Glass Labの設定を使う

Glass Labが出力するバージョン1のJSONは、`ConfigJson.decode(json).config` で読み込めます。プリセットは `GlassPreset` からも取得できます。

Android 13以降のハードウェア描画ではAGSLを使います。Android 12/12Lは対応条件でRenderEffectのぼかし、それ以前やソフトウェア描画では色と縁の光沢で表示します。`renderer.backend(canvas.isHardwareAccelerated, material.quality)` で利用可能な描画方式を確認できます。

## Glass Signal デモ

地形図に隠れた信号を、指で動くレンズで5つ探すオフラインゲームです。
通信権限や写真へのアクセスは使いません。背景・信号・アイコンはこのプロジェクトで描画しています。

## ビルド

JDK 17 または 21、Gradle 8.9、Android SDK Platform 35 を用意してください。

```sh
gradle :demo:assembleDebug :demo:lintDebug :glass:lintRelease
GRADLE_LIB=/path/to/gradle-8.9/lib bash demo/qa/check.sh
```

APK は `demo/build/outputs/apk/debug/demo-debug.apk` に出ます。最小対応は API 26。
Android 13 以降の屈折にはハードウェア描画とアプリが指定する背景画像が必要です。他アプリの画面やシステム壁紙は取得しません。

## 出所と公開状態

- `:glass` は Aperture Launcher v0.4.2 (`a385765`) の描画モジュールを切り出したソースです。
- `:demo` は Glass Signal 0.1.0 のソースです。バイナリ AAR の代わりに、このディレクトリの `:glass` に依存します。
- Backdrop と Haze は技術調査の参照先で、この構成の依存関係には含まれません。
- MITライセンスのプレビュー版です。実機での動作、描画速度、機種間の互換性は未確認です。
