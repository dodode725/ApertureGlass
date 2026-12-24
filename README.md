# ApertureGlass

**A configurable glass lens for Android, drawn with Kotlin and AGSL.**

[日本語](README.ja.md) · [Try the demo](https://github.com/dodode725/ApertureGlass/releases) · [Report an issue](https://github.com/dodode725/ApertureGlass/issues/new/choose)

![MIT license](https://img.shields.io/badge/license-MIT-blue) ![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-green) ![Preview](https://img.shields.io/badge/status-preview-orange)

ApertureGlass draws a refractive glass surface over a bitmap supplied by your own app. It supports edge highlights, blur, chromatic dispersion and customizable lens shapes. It is a small rendering library extracted from [ApertureLauncher](https://github.com/dodode725/ApertureLauncher), not a system-wide screen effect.

![Desktop shader preview: a bitmap, compared to the same bitmap refracted by moving and merging glass lenses](docs/preview/shader-preview.gif)

*Desktop Skia preview of the unmodified project shader with the High Refraction preset; not an Android device recording or a performance benchmark. [Still image and reproduction details](docs/preview/README.md).*


[![Android CI](https://img.shields.io/badge/Android%20build%20%26%20lint-passed-brightgreen)](https://github.com/dodode725/ApertureGlass/actions/runs/51562025549) — [Verified source commit `c40c16d` (2026-12-24)](https://github.com/dodode725/ApertureGlass/actions/runs/51562025549). Device execution not covered.

## What it does

- Rounded rectangles, capsules, circles and asymmetric lens shapes.
- Configurable refraction strength, thickness, tint, blur, edge softness, lighting and dispersion.
- Shape rotation, a second lens with a configurable merge effect on AGSL, and touch-responsive lighting.
- Clear, frosted, dark, performance and other material presets.
- Separate background and surface drawing, comparison modes and diagnostic layers on AGSL.

No screen capture, wallpaper access, native compositor hooks or permission to see another app are required. Your app owns the pixels that the shader samples. ApertureGlass is an independent project, not an Apple product or implementation of Apple's private APIs.

## Try it

[Glass Signal](demo/) is a standalone offline demo: drag a lens around a procedural map, reveal five hidden signals and hold over each one to collect it. It does not require Internet, camera, photo access or a launcher replacement.

Download a preview APK and AAR from [Releases](https://github.com/dodode725/ApertureGlass/releases). The first release is a manually compiled debug preview; see its [build verification](docs/release/0.1.0-preview.md) for exactly what was tested. If you have an earlier private Glass Signal build, its signing certificate may differ; do not uninstall it merely to install the preview. You can also build from source below.

## Add to an app

**From the source module:** include the `glass/` Android library module in your Gradle project (AGP and Kotlin plugins as needed), add `include(":glass")` in settings and `implementation(project(":glass"))` in the app's dependencies.

**From an AAR:** download the preview AAR, place it in your app module's `libs/` directory, then use:

```kotlin
dependencies {
    implementation(files("libs/aperture-glass.aar")) // rename the downloaded AAR
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.25") // if not already provided
}
```

The standalone AAR has no Maven metadata, so supply Kotlin's runtime yourself if your app does not already use Kotlin. No Maven Central package is published by this repository.

## Draw a lens

The view below draws its own background and a glass panel on one Canvas. Supply a regular, non-recycled Bitmap owned by your app.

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
        scene.lens.set(w * .12f, h * .44f, w * .88f, h * .64f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        renderer.draw(canvas, backdrop, width, height, scene, material)
    }
}
```

Reuse the renderer, backdrop and scene on the UI thread. Update the bitmap/backdrop when its contents or dimensions change. The lens bounds and backdrop must use the same Canvas pixel coordinates. If you already draw the corresponding background, call `drawSurface(...)` instead of `draw(...)` to draw only the lens.

Tune individual values with `GlassConfig.with(Parameter, value)` (use the documented ranges in [GlassConfig.kt](glass/src/main/kotlin/jp/aperture/glass/GlassConfig.kt)). Glass Lab version 1 JSON configuration can be read with `ConfigJson.decode(json).config`.

### Jetpack Compose

ApertureGlass currently exposes an Android View/Canvas rendering API rather than a native Compose modifier. See the [AndroidView integration example](docs/compose.md). The adapter is source-reviewed, but has not been compiled in a Compose app or tested on a device.

## Android compatibility

| Environment | Rendering |
| --- | --- |
| Android 13+ (API 33+) with hardware Canvas and working AGSL shader | AGSL refraction, lighting, dispersion and blur |
| Android 12/12L (API 31–32) or AGSL unavailable | RenderEffect blur where supported and enabled; simpler tint and edge highlight |
| API 26–30 or software Canvas | Simplified tint and edge highlight |

The renderer also has a compatibility quality setting. Full optical effects are not available on the fallback paths. `renderer.backend(canvas.isHardwareAccelerated, material.quality)` reports the selected rendering capability; do not interpret the string alone as a measured frame rate or a guaranteed visual match.

## Build

JDK 17 or 21, Gradle 8.9 and Android SDK Platform 35 are required. This repository currently uses an installed Gradle distribution.

```sh
git clone https://github.com/dodode725/ApertureGlass.git
cd ApertureGlass
gradle :glass:assembleRelease :demo:assembleDebug :glass:lintRelease :demo:lintDebug
GRADLE_LIB=/path/to/gradle-8.9/lib bash demo/qa/check.sh
```

- Library: `glass/build/outputs/aar/glass-release.aar`
- Demo: `demo/build/outputs/apk/debug/demo-debug.apk`
- Minimum Android API: 26

## Preview status and contributions

Preview software. The initial manual preview compiled and passed the 203-map deterministic QA; the classic View example compiled as well. Full Gradle/lint and Android runtime tests were not completed in the cloud. [Verification details](docs/release/0.1.0-preview.md). Device coverage, frame-time/power benchmarks, compatibility across manufacturers, and the Compose integration are not established. If you test it, a report with Android version, device model, backend, and a minimal reproduction is especially useful. Please remove personal pixels, paths, identifiers and screenshots unrelated to the issue before sharing.

[Contributing](CONTRIBUTING.md) · [License](LICENSE) · [License notes](LICENSE-NOTES.md)

The library was extracted from ApertureLauncher v0.4.2 (`a385765`); the standalone sample comes from Glass Signal 0.1.0. The demo depends on the source `:glass` module. Backdrop and Haze were research references, not bundled code or project dependencies.
