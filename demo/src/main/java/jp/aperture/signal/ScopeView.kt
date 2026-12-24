package jp.aperture.signal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import jp.aperture.glass.BackdropSource
import jp.aperture.glass.EffectQuality
import jp.aperture.glass.GlassConfig
import jp.aperture.glass.GlassRenderer
import jp.aperture.glass.GlassScene
import jp.aperture.glass.GlassShape
import jp.aperture.glass.Parameter
import jp.aperture.glass.SamplingQuality
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

internal class ScopeView @JvmOverloads constructor(context: Context, val field: SignalField = SignalField()) : View(context) {
    private val d = resources.displayMetrics.density
    private val renderer by lazy(LazyThreadSafetyMode.NONE) { GlassRenderer(context) }
    private val display = BackdropSource()
    private val spectral = BackdropSource()
    private val s = GlassScene(RectF()).apply { shape = GlassShape.CIRCLE }
    private val clip = Path()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val mapTypeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    private val mono = Typeface.create("monospace", Typeface.NORMAL)
    private val material = GlassConfig(tint = Color.rgb(205, 234, 249), quality = EffectQuality.PERFORMANCE,
        sampling = SamplingQuality.LOW)
        .with(Parameter.TINT_ALPHA, .08f).with(Parameter.SATURATION, 1.07f)
        .with(Parameter.BRIGHTNESS, .012f).with(Parameter.CONTRAST, 1.04f)
        .with(Parameter.BEZEL, 14f).with(Parameter.THICKNESS, 21f)
        .with(Parameter.DISPLACEMENT, 22f).with(Parameter.STRENGTH, 1.15f)
        .with(Parameter.SPECULAR, .55f).with(Parameter.RIM, .72f)
        .with(Parameter.BLUR, 0f).with(Parameter.DISPERSION, 0f)
    private val button = RectF()
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f
    private var pointer = -1
    private var buttonDown = false
    private var tracked = -1
    private var trackedSince = 0L
    private var pulseIndex = -1
    private var pulseSince = 0L
    private var ready = false
    private val holdMs = 420f

    init {
        isClickable = true
        isFocusable = true
        isFocusableInTouchMode = true
        updateAccessibility()
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) return
        radius = min(min(w, h) * .155f, 64 * d)
        centerX = .47f * w
        centerY = .46f * h
        button.set(w - min(133*d, w * .38f), h - 62*d, w - 19*d, h - 15*d)
        rebuild(w, h)
    }

    private fun rebuild(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        val scale = min(1f, 820f / maxOf(w, h))
        val bw = (w * scale).roundToInt().coerceAtLeast(1)
        val bh = (h * scale).roundToInt().coerceAtLeast(1)
        val base = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        Canvas(base).apply {
            scale(bw.toFloat() / w, bh.toFloat() / h)
            paintField(this, w.toFloat(), h.toFloat())
        }
        val buried = base.copy(Bitmap.Config.ARGB_8888, true)
        Canvas(buried).apply {
            scale(bw.toFloat() / w, bh.toFloat() / h)
            for ((i,m) in field.marks.withIndex()) {
                glyph(this, i, m.x * w, m.y * h, 18*d, 0xffa7f0f1.toInt(), false)
            }
        }
        display.update(base, w, h, 0f, 0f)
        spectral.update(buried, w, h, 0f, 0f)
        ready = true
    }

    private fun paintField(c: Canvas, w: Float, h: Float) {
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, 0f, w * .82f, h,
            intArrayOf(0xff071019.toInt(),0xff122b36.toInt(),0xff0d202a.toInt(),0xff080f18.toInt()),
            floatArrayOf(0f,.40f,.67f,1f), Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,w,h,p)
        p.shader = null
        val random = Random(1201 + field.pass)
        val dotStep = maxOf(10f*d,w*.028f)
        p.color = 0x366ba5ad
        var y = h * .18f
        while (y < h * .86f) {
            var x = w * .058f
            while (x < w * .96f) {
                c.drawCircle(x + random.nextFloat()*d,y, .46f*d,p)
                x += dotStep
            }
            y += dotStep
        }
        p.style = Paint.Style.STROKE
        val line = Path()
        val phase = field.pass * .47f
        for (j in 0 until 25) {
            line.rewind()
            val rx = .10f + j * .038f
            val ry = .06f + j * .025f
            for (k in 0..160) {
                val a = (k * 2 * PI / 160).toFloat()
                val ripple = 1f + .08f * sin(4*a + phase + j*.115f) + .045f * cos(7*a - phase)
                val px = w * (.47f + cos(a) * rx*ripple + .07f*sin(a))
                val py = h * (.52f + sin(a) * ry*ripple + .06f*cos(a))
                if (k == 0) line.moveTo(px,py) else line.lineTo(px,py)
            }
            line.close()
            p.color = if (j % 4 == 0) 0x725a989d else 0x48558088
            p.strokeWidth = (if (j % 4 == 0) .90f else .56f)*d
            c.drawPath(line,p)
        }
        p.style = Paint.Style.FILL
    }
    private fun glyph(c: Canvas, index: Int, x: Float, y: Float, size: Float, color: Int, filled: Boolean) {
        val vertices = when (index % 5) { 0 -> 4; 1 -> 3; 2 -> 6; 3 -> 8; else -> 5 }
        val path = Path()
        for (i in 0 until vertices) {
            val a = (i * 2 * PI / vertices - PI/2).toFloat()
            val r = if (index % 5 == 3 && i % 2 != 0) size * .55f else size
            val px=x+cos(a)*r; val py=y+sin(a)*r
            if (i == 0) path.moveTo(px,py) else path.lineTo(px,py)
        }
        path.close()
        p.color = color
        p.style = if (filled) Paint.Style.FILL else Paint.Style.STROKE
        p.strokeWidth = maxOf(1f, size*.12f)
        c.drawPath(path,p)
        p.style = Paint.Style.FILL
        if (!filled) c.drawCircle(x,y,size*.11f,p)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!ready) return
        val now = SystemClock.uptimeMillis()
        if (pointer >= 0 && tracked >= 0 && (now-trackedSince)>=holdMs) {
            if (field.collect(tracked)) {
                pulseIndex = tracked
                pulseSince = now
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                updateAccessibility()
                if (isAccessibilityFocused) announceForAccessibility(contentDescription)
            }
            tracked = -1
        }
        display.draw(canvas,width,height)
        for ((i,m) in field.marks.withIndex()) {
            if (field.has(i)) glyph(canvas,i,m.x*width,m.y*height,8*d,0xff81d8db.toInt(),true)
        }
        s.lens.set(centerX-radius,centerY-radius,centerX+radius,centerY+radius)
        s.touchX = centerX
        s.touchY = centerY + radius*.6f
        s.touchInfluence = if (pointer >= 0) .28f else 0f
        p.color = 0x80000206.toInt()
        canvas.drawCircle(centerX,centerY+4*d,radius,p)
        // Without AGSL the AAR draws a simplified finish. Keep the game playable by
        // revealing the same bitmap through the same circular clip on that path.
        if (renderer.backend(canvas.isHardwareAccelerated, material.quality) != "AGSL") {
            clip.rewind()
            clip.addCircle(centerX,centerY,radius,Path.Direction.CW)
            val save = canvas.save()
            canvas.clipPath(clip)
            spectral.draw(canvas,width,height)
            canvas.restoreToCount(save)
        }
        renderer.drawSurface(canvas,spectral,width,height,s,material)
        val near = field.near(centerX,centerY,width.toFloat(),height.toFloat(),radius*.95f)
        val lock = if (tracked >= 0) ((now-trackedSince)/holdMs).coerceIn(0f,1f) else 0f
        if (near >= 0 && !field.solved) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.4f*d
            p.color = 0xa0bdedef.toInt()
            canvas.drawArc(s.lens.left-3*d,s.lens.top-3*d,s.lens.right+3*d,s.lens.bottom+3*d,
                -90f, maxOf(lock*360f,30f),false,p)
            p.style = Paint.Style.FILL
        }
        if (pulseIndex >= 0) {
            val t = (now-pulseSince)/560f
            if (t < 1f) {
                val m = field.marks[pulseIndex]
                p.style = Paint.Style.STROKE
                p.strokeWidth = (2f-t)*d
                p.color = Color.argb(((1f-t)*210).toInt(),153,238,243)
                canvas.drawCircle(m.x*width,m.y*height,(12f + t*42f)*d,p)
                p.style = Paint.Style.FILL
                postInvalidateOnAnimation()
            } else pulseIndex = -1
        }
        drawHud(canvas, near >= 0)
        if (pointer >= 0 && tracked >= 0) postInvalidateOnAnimation()
    }

    private fun text(c: Canvas, value: String, x: Float, y: Float, sp: Float, color: Int, type: Typeface, bold: Boolean = false) {
        p.typeface = type
        p.textSize = sp*d
        p.color = color
        p.isFakeBoldText = bold
        c.drawText(value,x,y,p)
        p.isFakeBoldText = false
    }
    private fun drawHud(c: Canvas, near: Boolean) {
        val left = 22*d
        val active = 0xffa9ebed.toInt()
        val paper = 0xffe9f3f2.toInt()
        val muted = 0xff81a6ae.toInt()
        p.shader = LinearGradient(0f,0f,0f,145*d,0xf108111a.toInt(),0x0008111a,Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,width.toFloat(),145*d,p)
        p.shader = null
        p.shader = LinearGradient(0f,height - 108*d,0f,height.toFloat(),0x00080f18,0xff080f18.toInt(),Shader.TileMode.CLAMP)
        c.drawRect(0f,height-108*d,width.toFloat(),height.toFloat(),p)
        p.shader = null
        text(c,"O P T I C A L   F I E L D   /   " + field.pass.toString().padStart(2,'0'),left,29*d,10f,active,mono)
        text(c,"Glass Signal",left,68*d,min(35f,width/d*.105f),paper,mapTypeface,true)
        text(c,"指でレンズを動かして、隠れた信号を探す",left,92*d,min(12f,width/d*.035f),muted,mapTypeface)
        p.color = 0x52659aa0
        c.drawRect(left,105*d,width-left,105*d+1f,p)
        val footer = if (field.solved) "全信号を採集" else if (near) "信号あり · 止めて採集" else "反応を探しています"
        val progress = "SIGNALS   " + field.found.toString().padStart(2,'0') + " / 05"
        text(c,progress,left,height-46*d,11f,active,mono)
        text(c,footer,left,height-26*d,12f,if(near || field.solved) paper else muted,mapTypeface)
        p.color = if (field.solved) 0xffa6e8ec.toInt() else 0xe51b2e36.toInt()
        c.drawRoundRect(button,6*d,6*d,p)
        val label = if (field.solved) "次の海図" else "別の海図"
        p.textAlign = Paint.Align.CENTER
        text(c,label,button.centerX(),button.centerY()+4*d,12f,
            if(field.solved) 0xff10252a.toInt() else paper,mapTypeface,true)
        p.textAlign = Paint.Align.LEFT
    }

    private fun aim(x: Float,y: Float, acquiring: Boolean) {
        centerX = x.coerceIn(radius, maxOf(radius,width-radius))
        centerY = (y - min(57*d,height*.1f)).coerceIn(radius, maxOf(radius,height-radius))
        val next = if (acquiring) field.near(centerX,centerY,width.toFloat(),height.toFloat(),radius*.52f) else -1
        if (next != tracked) {
            tracked = next
            trackedSince = SystemClock.uptimeMillis()
        }
        invalidate()
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!ready) return false
                pointer = e.getPointerId(0)
                buttonDown = button.contains(e.x,e.y)
                if (!buttonDown) aim(e.x,e.y,true)
            }
            MotionEvent.ACTION_MOVE -> {
                val index = e.findPointerIndex(pointer)
                if (index >= 0 && !buttonDown) aim(e.getX(index),e.getY(index),true)
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (e.getPointerId(e.actionIndex) == pointer) clearPress()
            }
            MotionEvent.ACTION_UP -> {
                val index = e.findPointerIndex(pointer)
                if (buttonDown && index >= 0 && button.contains(e.getX(index),e.getY(index))) performClick()
                clearPress()
            }
            MotionEvent.ACTION_CANCEL -> clearPress()
        }
        return true
    }
    private fun clearPress() {
        pointer = -1
        tracked = -1
        buttonDown = false
        invalidate()
    }
    override fun performClick(): Boolean {
        super.performClick()
        field.next()
        pulseIndex = -1
        clearPress()
        rebuild(width,height)
        centerX = .47f*width
        centerY = .46f*height
        updateAccessibility()
        invalidate()
        return true
    }
    private fun updateAccessibility() {
        contentDescription = "Glass Signal。海図 ${field.pass}、${field.found} / ${field.total} 信号を採集。ダブルタップで別の海図。"
    }
}
