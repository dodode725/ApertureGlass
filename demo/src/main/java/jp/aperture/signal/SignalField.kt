package jp.aperture.signal

import kotlin.random.Random
import kotlin.math.hypot

internal data class Mark(val x: Float, val y: Float)
internal class SignalField(var pass: Int = 1, var mask: Int = 0) {
    var marks: List<Mark> = layout(pass)
        private set
    val total get() = marks.size
    val found get() = Integer.bitCount(mask and ((1 shl total) - 1))
    val solved get() = found == total
    fun has(index: Int) = (mask and (1 shl index)) != 0
    fun near(x: Float, y: Float, width: Float, height: Float, limit: Float): Int {
        var nearest = -1
        var best = limit
        for (i in marks.indices) {
            if (has(i)) continue
            val m = marks[i]
            val d = hypot(x - m.x * width, y - m.y * height)
            if (d <= best) { nearest = i; best = d }
        }
        return nearest
    }
    fun collect(i: Int): Boolean {
        if (i !in marks.indices || has(i)) return false
        mask = mask or (1 shl i)
        return true
    }
    fun next() {
        pass = if (pass == Int.MAX_VALUE) 1 else pass + 1
        mask = 0
        marks = layout(pass)
    }
    private companion object {
        fun layout(pass: Int): List<Mark> {
            if (pass == 1) return listOf(Mark(.44f,.45f), Mark(.76f,.31f), Mark(.30f,.66f),
                Mark(.71f,.73f), Mark(.25f,.26f))
            val e = Random(pass)
            val slots = listOf(Mark(.24f,.29f), Mark(.75f,.32f), Mark(.47f,.48f),
                Mark(.26f,.69f), Mark(.74f,.72f), Mark(.52f,.74f)).shuffled(e).take(5)
            return slots.map { Mark(it.x + e.nextFloat() * .08f - .04f, it.y + e.nextFloat() * .05f - .025f) }
        }
    }
}
