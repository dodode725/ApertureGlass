package jp.aperture.signal

fun main() {
    val field = SignalField()
    check(field.total == 5 && field.found == 0 && !field.solved)
    check(field.near(0f,0f,360f,780f,10f) == -1)
    check(!field.collect(-1))
    val original = field.marks
    for ((i,point) in original.withIndex()) {
        check(field.near(point.x*360,point.y*780,360f,780f,20f) == i)
        check(field.collect(i) && !field.collect(i))
        check(field.near(point.x*360,point.y*780,360f,780f,20f) == -1)
        check(SignalField(field.pass, field.mask).found == i+1)
    }
    check(field.solved)
    field.next()
    check(field.pass == 2 && field.found == 0 && !field.solved && field.marks != original)
    for (i in 2..204) {
        check(field.marks.size == 5)
        check(field.marks.all { it.x in .19f.. .80f && it.y in .23f.. .79f })
        check(field.marks == SignalField(field.pass).marks)
        field.next()
    }
    println("PASS: target hit test and misses, no double collection, five-signal clear, saved mask, reset and deterministic layouts for 203 maps")
}
