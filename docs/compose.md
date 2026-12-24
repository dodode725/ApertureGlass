# Jetpack Compose via AndroidView

A source-level integration example for ApertureGlass. It is not a native Compose effect, and this example has **not yet been compiled in a Compose app or tested on a device**. Add the library following the README and use a Compose project that already has `androidx.compose.ui:ui`.

This View draws an app-provided bitmap and a refractive panel. Give it a non-recycled, regular Bitmap; pass a **new Bitmap instance** when changing the image instead of mutating one in place. The View keeps its renderer and scene alive across recomposition and rebuilds the backdrop only when needed.

```kotlin
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import jp.aperture.glass.BackdropSource
import jp.aperture.glass.GlassPreset
import jp.aperture.glass.GlassRenderer
import jp.aperture.glass.GlassScene
import jp.aperture.glass.GlassShape

private class GlassPanelView(context: Context) : View(context) {
    private val renderer = GlassRenderer(context)
    private val backdrop = BackdropSource()
    private val scene = GlassScene(RectF()).apply { shape = GlassShape.ROUNDED }
    private val material = GlassPreset.REGULAR.config()
    private var image: Bitmap? = null

    fun setBackdrop(bitmap: Bitmap) {
        if (image === bitmap) return
        require(!bitmap.isRecycled)
        image = bitmap
        refreshBackdrop()
        invalidate()
    }

    private fun refreshBackdrop() {
        val bitmap = image ?: return
        if (width <= 0 || height <= 0) return
        backdrop.update(bitmap, width, height, 0f, 0f)
        scene.lens.set(width * .12f, height * .44f,
                       width * .88f, height * .64f)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        refreshBackdrop()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (image == null || width <= 0 || height <= 0) return
        renderer.draw(canvas, backdrop, width, height, scene, material)
    }
}

@Composable
fun ApertureGlassPanel(background: Bitmap, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context -> GlassPanelView(context) },
        update = { view -> view.setBackdrop(background) }
    )
}
```

Use a modifier that assigns the panel a finite size. For instance, `Modifier.fillMaxSize()` inside a bounded container. The view draws both the background and the lens, not pixels from arbitrary Compose siblings. To place native Compose text or controls over the panel, use a layered container such as a Box and put those controls above the AndroidView.

Hardware-accelerated rendering is needed for AGSL on API 33+. Lower/unsupported paths are simplified as described in the README. Test on your target devices rather than assuming identical effects. Do not share a View instance across multiple independently drawn panels.

Official interop guidance: [Using Views in Compose](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose).

## 日本語補足

AndroidのViewを `AndroidView` でホストする例です。Bitmapはアプリが用意し、レンズと同一座標でサンプリングされます。任意のCompose要素や他アプリの背景を自動取得するものではありません。初期化は `factory`、Bitmapの変更は `update` 内で行います。Bitmapを変更するときは新しいBitmapを渡してください。Composeでのコンパイルおよび実機確認はまだ実施していません。
