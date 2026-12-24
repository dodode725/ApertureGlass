# Shader preview

![Refraction preview](shader-preview.png)

![Merged lens preview](shader-merge.png)

The animated comparison on the README is generated with desktop Skia RuntimeEffect from the repository's **unmodified** `glass.agsl`, not a screenshot, an Android runtime test, a GPU benchmark or an imitation drawn with CSS. A procedural bitmap and two animated lens bounds are supplied to the shader. Uniforms use the High Refraction preset at illustrative density 1.6, with five texture sampling taps and the same parameter-to-uniform mapping as `GlassRenderer.kt`. The graphic on the left is the exact same source bitmap, without effects. Animation coordinates are a demonstration, not Glass Signal input capture. Desktop Skia is not a substitute for Android hardware/fallback tests.

Reproduce from the repository root (Python 3; `skia-python==144.1`, Pillow, NumPy; DejaVu Sans available on Linux):

```sh
python -m pip install 'skia-python==144.1' Pillow NumPy
python docs/preview/render_preview.py glass/src/main/assets/aperture-glass/glass.agsl docs/preview
```

The preview and reproduction script are project-owned material under MIT. No third-party artwork is included in the bitmap. The Python packages are development-time tools, not distributed with the Android artifacts.
