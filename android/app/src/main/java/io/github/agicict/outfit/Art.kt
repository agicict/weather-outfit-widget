// The drawing, ported from widget.js: 1 garment on a hanger, on a rail, words below or beside it.
// Light comes from the upper left. The numbers are the same as in the original.
package io.github.agicict.outfit

import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val INK = "#1E2B48"
private const val SOFT = "#3B4966"
private const val BAD = "#8F1028"

// The color of the wall, from icy to hot
private val WALLS = arrayOf(intArrayOf(203, 228, 248), intArrayOf(203, 240, 222), intArrayOf(255, 239, 188), intArrayOf(255, 208, 179))

fun wallOf(warmth: Double): IntArray {
    val t = warmth * 3
    val i = min(2, t.toInt())
    return IntArray(3) { j -> Math.round(WALLS[i][j] + (WALLS[i + 1][j] - WALLS[i][j]) * (t - i)).toInt() }
}

private val LEN = mapOf("jacket" to 98f, "sweater" to 98f, "tee" to 100f, "raincoat" to 108f, "coat" to 111f)

// Helpers
private fun sym(vararg a: Number): Path {
    val v = FloatArray(a.size) { a[it].toFloat() }
    val p = Path()
    p.moveTo(v[0], v[1])
    var i = 2
    while (i < v.size) { p.cubicTo(v[i], v[i + 1], v[i + 2], v[i + 3], v[i + 4], v[i + 5]); i += 6 }
    i = v.size - 6
    while (i > 0) { p.cubicTo(-v[i + 2], v[i + 3], -v[i], v[i + 1], -v[i - 2], v[i - 1]); i -= 6 }
    p.close()
    return p
}

private fun f(x: Number, y: Number, x2: Number, y2: Number, b: Number, t: Number) =
    floatArrayOf(x.toFloat(), y.toFloat(), x2.toFloat(), y2.toFloat(), b.toFloat(), t.toFloat())

private fun Pen.folds(col: String, vararg list: FloatArray) {
    val p = Path()
    for ((x, y, x2, y2, rest) in list.map { Fold(it) }) {
        val (b, t) = rest
        p.moveTo(x, y)
        p.quadTo((x + x2) / 2 + b, (y + y2) / 2, x2, y2)
        p.quadTo((x + x2) / 2 + b + t, (y + y2) / 2 + t / 3, x, y)
    }
    fill(p, col)
}

private data class Fold(val x: Float, val y: Float, val x2: Float, val y2: Float, val rest: Pair<Float, Float>) {
    constructor(a: FloatArray) : this(a[0], a[1], a[2], a[3], a[4] to a[5])
}

// Cloth: k = [light, base, dark]
private fun Pen.body(p: Path, k: Array<String>, dark: Array<FloatArray>, light: Array<FloatArray>) {
    fill(p, lin(-34, 20, 36, 90, *k))
    saved {
        clip(p)
        folds(k[2] + "66", *dark)
        folds(k[0] + "99", *light)
    }
}

private inline fun Pen.both(draw: (Int) -> Unit) {
    for (m in intArrayOf(-1, 1)) saved { scale(m, 1); draw(m) }
}

private inline fun Pen.sleeves(b: Path, p: Path, k: Array<String>, more: (Int) -> Unit) = both { m ->
    saved { clip(b); translate(-2, 2.5f); fill(p, k[2] + "77") }
    fill(p, if (m < 0) lin(50, 40, 30, 60, k[0], k[1]) else lin(30, 30, 48, 80, k[1], k[2]))
    clip(p)
    more(m)
}

private val ST = floatArrayOf(1.3f, 1f)

private fun Pen.ribs(d: String, a: String, b: String, width: Number) {
    line(d, a, width)
    line(d, b, width, floatArrayOf(0.6f, 1.3f))
}

private fun circles(list: List<Pair<Float, Float>>, r: Float) = Path().apply { for ((x, y) in list) addCircle(x, y, r, Path.Direction.CW) }
private fun at(x: Number, y: Number) = x.toFloat() to y.toFloat()
private fun Pen.dots(list: List<Pair<Float, Float>>, r: Number, col: String) = fill(circles(list, r.toFloat()), col)
private fun Pen.dots(list: List<Pair<Float, Float>>, r: Number, shader: Shader) = fill(circles(list, r.toFloat()), shader)

// The wooden hanger and its hook; y = 0 is the rail
private val WOOD by lazy { sym(0, 14, 4, 14, 5, 17.5, 9, 19, 18, 22, 30, 25, 36, 32, 37, 35, 34, 36, 32, 34.5, 22, 28, 10, 26, 0, 25) }

private fun Pen.wood() {
    fill(WOOD, lin(-10, 14, 8, 34, "#F3C488", "#DFA261", "#BC7B3E"))
    line("M-30 31C-18 25 -8 21 0 20.5S20 25 31 32M-20 28C-10 24 8 22 18 27", "#B4763A66", 0.5f)
}

private fun Pen.hook() {
    val p = svg("M-4.6 1.6C-5.4 -2.6 -2.6 -4.9 .4 -4.8C3.6 -4.7 5.6 -1.8 4.6 1.2C3.6 4.4 0 5.4 0 9V17")
    line(p, "#7D8CA6", 1.7f)
    line(p, "#DCE5F0", 0.6f)
}

// What shows in the neck
private fun Pen.inside(p: Path, shader: Shader? = null, col: String? = null, a: String? = null, b: String? = null, quilt: String? = null) {
    if (shader != null) fill(p, shader) else fill(p, col!!)
    saved {
        clip(p)
        if (quilt != null) {
            val q = StringBuilder()
            for (i in 0 until 15) q.append("M${i * 5 - 55} 10l60 60M${i * 5 - 15} 10l-60 60")
            line(q.toString(), quilt, 0.5f)
        }
    }
    if (a != null && b != null) ribs("M-8.8 17.2Q0 19.4 8.8 17.2", a, b, 4)
    saved {
        val neck = Path(p)
        neck.addRect(RectF(-6f, 12f, 6f, 18f), Path.Direction.CCW)
        clip(neck)
        saved { translate(0.6f, 1.5f); fill(WOOD, "#5A2F1255") }
        wood()
    }
}

// Sleeves, ribbed hem and cuffs
private val LONG by lazy { svg("M30.5 27.5C38 31 43 42 46 55C48.7 66 51 79 50.5 91C46 93.4 41 93.6 36.8 92.4C36.8 76 33 60 28 49.5C26.5 42 28 34 30.5 27.5Z") }
private const val SEAM = "M30.5 27.5C28 34 26.8 42 28.2 50"
private val ARM by lazy { svg("M30.5 27.5C38 31 43 42 45.5 55C47.5 66 50 77 49 85C45 87.4 40 87.4 36 86C36 74 33 60 28 49.5C26.5 42 28 34 30.5 27.5Z") }

private fun Pen.knitted(k: Array<String>, r: String) {
    val hem = sym(0, 85, 10, 85, 20, 85, 29, 83.5, 28.6, 87, 28, 90, 27, 92.5, 18, 94.5, 8, 94.5, 0, 94.5)
    fill(hem, lin(-28, 0, 28, 0, *k))
    line("M-27.5 88.7Q0 92 27.5 88.7", r + "99", 7.6f, floatArrayOf(0.6f, 1.3f))
    both { m ->
        val p = svg("M48.8 84C45 86.5 40 86.5 36.4 85C37 88 37.6 91 38.6 93.4C41 94.8 45 94.4 47.6 93C48.6 90 49 87 48.8 84Z")
        fill(p, k[m + 1])
        clip(p)
        line("M36 89.8Q43 91.4 50 88.4", r + "99", 12, floatArrayOf(0.6f, 1.25f))
    }
}

// Mustard bomber
private fun Pen.jacket() {
    val k = arrayOf("#FFCC69", "#F3B23C", "#D48E24")
    val rib = "#DB9829"
    val r = "#A9660F"
    val b = sym(0, 53, 3, 44, 11, 34, 11.5, 19, 17, 21, 25, 24, 31, 28, 29, 35, 27, 42, 28, 50, 29, 60, 32, 74, 29, 85, 20, 87, 10, 87, 0, 87)
    knitted(arrayOf("#E9A636", rib, "#C98422"), r)
    body(b, k,
        arrayOf(f(-26, 82, -16, 64, 2, 3), f(20, 84, 15, 66, 3, 2.5), f(27, 52, 10, 60, 0, 3), f(-12, 84, -8, 72, -2, 2), f(28, 72, 22, 84, 2, 3)),
        arrayOf(f(-25, 36, -22, 62, -2, 3), f(-6, 60, -9, 82, -1, 1.6), f(8, 58, 7, 78, 1, 1.3)))
    sleeves(b, ARM, k) {
        folds(k[2] + "66", f(31, 54, 43, 51, 0, 3), f(34, 63, 46, 65, 0, 3), f(37, 83, 44, 72, 2, 2.5), f(29, 46, 36, 38, 1, 2))
        folds(k[0] + "99", f(42, 44, 46, 66, 1, 2))
        line(SEAM, r + "AA", 0.9f)
        line("M32.4 28.6C30 35 29 42 30.2 49.5", "#FFE2A0", 0.5f, ST)
    }
    both {
        line("M9 39Q19 43.4 28.4 41", r + "AA", 0.7f); line("M8.6 40.4Q19 44.8 28.2 42.4", "#FFE2A0", 0.45f, ST)
        line("M14 63L20.5 76", r, 3.4f)
        line("M13.2 63.4L19.7 76.4", "#F3B646", 2.2f)
        line("M11.8 62.6L18.6 77.2", "#FFE2A0", 0.45f, ST)
    }
    inside(sym(0, 53, 3, 44, 11, 34, 11.5, 18, 8, 16, 4, 16, 0, 16), col = "#FFF3DC", a = "#C98422", b = r, quilt = "#DDBE90")
    both { m ->
        line("M0 53C3 44 9.4 36 10.4 27", "#8C5410", 2.2f)
        line("M0 53C3 44 9.4 36 10.4 27", "#FFF6E2", 1.2f, floatArrayOf(0.7f, 0.7f))
        val q = svg("M12.4 17.6C16 26 13 35.5 6.6 43L3 40C7.4 33 8.6 25 7.4 16.4Z")
        fill(q, if (m < 0) "#E9A636" else rib)
        saved { clip(q); line("M10 16C12.4 26 10 34 4 42.5", r + "AA", 7, floatArrayOf(0.6f, 1.2f)) }
    }
    line("M0 52V94", "#8C5410", 3)
    line("M0 53V94", "#FFF6E2", 1.5f, floatArrayOf(0.75f, 0.75f))
    line("M-3.4 55V85M3.4 55V85", "#FFE2A0", 0.45f, ST)
    line("M0 51V58", "#5D6B85", 2.4f); line("M0 51.4V57.4", "#E9EFF6", 1.3f)
}

// Coral sweater
private fun Pen.sweater() {
    val k = arrayOf("#FF9C8B", "#F4796B", "#CB4A48")
    val r = "#B83C40"
    val b = sym(0, 26, 6, 26, 10, 23, 11.5, 18.5, 18, 21, 25, 24, 31, 28, 29, 35, 28, 42, 28.5, 50, 29, 62, 31, 76, 29, 85, 20, 87, 10, 87, 0, 87)
    fun knit(x0: Float, x1: Float, y0: Float, y1: Float) {
        val p = StringBuilder()
        var y = y0
        while (y < y1) {
            var x = x0
            while (x < x1) { p.append("M${x - 1.3f} ${y - 1.3f}l1.3 2l1.3 -2"); x += 3.4f }
            y += 3.4f
        }
        line(p.toString(), r + "55", 0.55f)
    }
    fun cable(x: Float, y0: Float, y1: Float) {
        fill("M${x - 4} ${y0}H${x + 4}V${y1}H${x - 4}Z", k[1])
        line("M${x - 4.3f} ${y0}V${y1}M${x + 4.3f} ${y0}V$y1", r + "88", 0.8f)
        val a = StringBuilder()
        val e = StringBuilder()
        var y = y0
        while (y < y1) {
            a.append("M${x - 2.4f} ${y}c0 4 4.8 4 4.8 8")
            e.append("M${x + 2.4f} ${y}c0 4 -4.8 4 -4.8 8")
            y += 8f
        }
        for (q in listOf(a, e)) { line(q.toString(), r + "BB", 3.6f); line(q.toString(), "#FF9585", 2.5f) }
    }
    knitted(arrayOf("#F98D7D", "#E96A60", k[2]), r)
    body(b, k, emptyArray(), emptyArray())
    saved {
        clip(b)
        roundCap = true
        knit(-30f, 31f, 22f, 88f)
        for (x in floatArrayOf(-14f, 0f, 14f)) cable(x, 20f, 88f)
        folds(k[2] + "55", f(-27, 86, -18, 62, 2, 4), f(27, 52, 12, 62, 0, 4), f(24, 86, 17, 66, 3, 3))
    }
    sleeves(b, ARM, k) {
        saved { rotate(-0.13); translate(-7, 3); knit(26f, 50f, 26f, 92f); cable(38.5f, 24f, 92f) }
        folds(k[2] + "55", f(31, 54, 43, 51, 0, 3), f(34, 64, 46, 66, 0, 3))
        line(SEAM, r + "AA", 1.1f)
    }
    inside(sym(0, 26, 6, 26, 10, 23, 11.5, 18, 8, 16, 4, 16, 0, 16), col = "#C24A49", a = "#D85C55", b = r)
    ribs("M-8.8 17C-12.4 17 -11.8 20.4 -10.4 23C-8 26.6 -4.6 28 0 28S8 26.6 10.4 23C11.8 20.4 12.4 17 8.8 17", "#F98474", r + "99", 4.6f)
}

// White tee with blue stripes
private fun Pen.tee() {
    val k = arrayOf("#FFFFFF", "#FBFAF6", "#BCC8DE")
    val blue = "#3F7FDB"
    val r = "#2B5FB2"
    val b = sym(0, 28, 6, 28, 10.5, 24, 12, 18.5, 18, 21, 25, 24, 31, 28, 29, 35, 28, 42, 28.5, 50, 29, 66, 29, 80, 30, 94, 20, 96.4, 8, 96.4, 0, 96.4)
    body(b, k, emptyArray(), emptyArray())
    saved {
        clip(b)
        val s = StringBuilder()
        var y = 33f
        while (y < 92) { s.append("M-32 ${y - 1}Q0 ${y + 2.4f} 32 ${y - 1}"); y += 7.4f }
        line(s.toString(), blue, 3.3f)
        folds("#5A74A84D", f(-27, 92, -17, 64, 3, 4), f(27, 51, 8, 62, 0, 4), f(22, 94, 15, 68, 3, 3.5), f(-5, 94, -8, 76, -2, 2.5), f(-27, 51, -14, 57, 0, 2.5))
        line("M-30 92.2Q0 95.6 30 92.2M-30 91Q0 94.4 30 91", "#7E93BC", 0.4f, ST)
    }
    sleeves(b, svg("M30.5 27.5C40 31 48 42 54 53C50 58 43 61.5 38.5 62C35 57 31 53 28.5 50C27 42 28 34 30.5 27.5Z"), k) { m ->
        val q = StringBuilder()
        for (i in 0 until 5) q.append("M${55 - i * 4.6f} ${47.4f - i * 5.8f}Q${46 - i * 4.6f} ${56 - i * 5.8f} ${33 - i * 4.6f} ${60 - i * 5.8f}")
        line(q.toString(), blue, 3.3f)
        folds("#5A74A84D", f(29, 47, 42, 46, 0, 3.5), f(36, 58, 46, 50, 1, 2.5))
        line("M52.6 51.4Q46 58 37.4 60", "#7E93BC", 0.4f, ST)
        line(SEAM, "#8296BE", if (m > 0) 1f else 0.7f)
    }
    inside(sym(0, 28, 6, 28, 10.5, 24, 12, 18, 8, 16, 4, 16, 0, 16), col = "#DCE4F1", a = "#3670C8", b = r)
    ribs("M-8.8 17.8C-12 17.8 -12 21 -10.8 24C-8.6 27.8 -5 29.4 0 29.4S8.6 27.8 10.8 24C12 21 12 17.8 8.8 17.8", blue, r + "88", 3)
}

// Yellow raincoat
private fun Pen.raincoat() {
    val k = arrayOf("#FFE36B", "#FFD234", "#E39A0C")
    val r = "#C67F06"
    val b = sym(0, 26, 5, 25, 10, 23, 12, 19, 18, 21, 25, 24, 31, 28, 29, 35, 27.5, 42, 28, 50, 29, 68, 33, 86, 35, 101, 24, 104.6, 10, 104.6, 0, 104.6)
    body(b, k,
        arrayOf(f(-30, 102, -20, 66, 2, 4), f(31, 102, 22, 68, 2, 4), f(26, 52, 9, 60, 0, 3), f(-11, 103, -8, 82, -2, 2.4)),
        arrayOf(f(-24, 40, -24, 68, -2, 4), f(10, 60, 9, 98, 1, 1.8)))
    line("M-29 43Q0 50 29 43", r, 0.7f); line("M-29 44.4Q0 51.4 29 44.4M-34 98.8Q0 104 34 98.8", "#FFF3B5", 0.5f, ST)
    both { m ->
        fill("M11 70.4L26.6 68.6L29 89C23 90.6 17 91 12 91Z", if (m < 0) "#F9C825" else "#EFB41B")
        line("M11 70.4L12 91C17 91 23 90.6 29 89L26.6 68.6", r, 0.6f)
        fill("M10 69.6L27.4 67.6L28.4 75L10.4 77Z", if (m < 0) "#FFDF5E" else "#FFD032")
        line("M10.4 77L28.4 75", r, 0.9f)
        dots(listOf(at(19.3, 72.6)), 1.3f, "#FFF8DC")
    }
    sleeves(b, LONG, k) { m ->
        folds(k[2] + "77", f(31, 54, 44, 51, 0, 3), f(34, 64, 47, 67, 0, 3), f(38, 83, 46, 74, 2, 2.5))
        if (m < 0) folds("#FFFFFFB0", f(40, 38, 47, 62, 2, 2), f(48, 68, 49, 80, 0.5, 1.2))
        else folds("#FFFFFFB0", f(36, 36, 42, 52, 2, 1.5))
        line(SEAM + "M36 85.6Q44 87.4 52 84.4", r, 0.9f)
    }
    fill("M-4.4 40H4.4V104.4H-4.4Z", "#FFDB52"); line("M4.4 44V104.4", r, 1); line("M-3.2 46V104M3.2 46V104", "#FFF3B5", 0.5f, ST)
    val hood = sym(0, 8.6, 10, 8.6, 17, 15, 18.4, 25, 19, 34, 10, 41, 0, 46)
    saved { translate(1, 2); fill(hood, r + "88") }
    fill(hood, lin(-16, 12, 16, 40, *k))
    folds(r + "66", f(17, 24, 6, 41, 3, 2), f(-17, 25, -8, 40, -3, 2))
    inside(sym(0, 12.4, 7, 12.4, 12, 17, 12.6, 24, 12, 32, 5, 37, 0, 39.4), shader = lin(0, 12, 0, 40, "#B9780C", "#DD9A14"))
    line(sym(0, 11, 8, 11, 13.4, 16, 14, 24, 13, 33, 6, 38, 0, 41), "#FFF3B5", 0.5f, ST)
    roundCap = true
    line("M-5 38.4C-8 45 -6 50 -7.4 57M5 38.4C8 45 7 48 8 54", "#FFFDF2", 1.2f); line("M-7.4 57V60M8 54V57", INK, 2)
    val snap = listOf(at(0, 52), at(0, 65), at(0, 78), at(0, 91))
    val drop = listOf(at(-20, 54), at(-24, 61), at(15, 56), at(21, 62), at(-42, 60), at(43, 47), at(16, 97), at(-18, 96), at(45, 72), at(-12, 36))
    dots(snap, 1.9f, r); dots(snap, 1.5f, "#FFF8DC")
    dots(drop.map { at(it.first + 0.4f, it.second + 0.5f) }, 1.2f, r + "88"); dots(drop, 1, "#FFFFFFDD")
}

// Navy wool coat
private fun Pen.coat() {
    val k = arrayOf("#4565A8", "#2D4680", "#182850")
    val r = "#111D3E"
    val st = "#7F9AD0"
    val b = sym(0, 60, 4, 48, 10, 36, 11.5, 18.5, 18, 21, 25, 24, 31, 28, 29, 35, 27.5, 42, 28, 50, 28, 68, 32, 88, 34, 104, 24, 107.4, 10, 107.4, 0, 107.4)
    body(b, k,
        arrayOf(f(-29, 106, -21, 70, 2, 4), f(30, 106, 22, 72, 2, 4), f(27, 52, 12, 62, 0, 3), f(3, 107, 1, 90, 2, 2)),
        arrayOf(f(-25, 40, -24, 68, -1, 3), f(-16, 70, -18, 100, -1, 2), f(14, 60, 15, 70, 1, 1.4)))
    line("M0 60Q-11 64 -11.6 70V107", r, 1); line("M1 62Q-9 65.4 -10 71V106", st, 0.4f, ST)
    both {
        fill("M13.6 76.6L28 74.6L29 81.4L14.2 83.4Z", r); fill("M13 75.4L28 73.4L28.8 79.6L13.8 81.8Z", "#38548F")
        line("M14.4 80.7L28 78.7", st, 0.4f, ST)
    }
    sleeves(b, LONG, k) { m ->
        folds(r + "77", f(31, 54, 43, 51, 0, 3), f(34, 64, 46, 67, 0, 3))
        folds(k[0] + (if (m < 0) "CC" else "66"), f(41, 40, 46, 66, 1, 2.4))
        line(SEAM + "M36 84.6Q44 86.6 51 84", r, 1)
        line("M32 28.4C29.8 35 28.6 42 30 49M36 86Q44 88 51 85.4", st, 0.4f, ST)
        dots(listOf(at(40.3, 89.4)), 1.3f, "#F3D9B4")
    }
    inside(sym(0, 60, 4, 48, 10, 36, 11.5, 18, 8, 16, 4, 16, 0, 16), col = "#CFE0F7", a = "#21356A", b = "#182850", quilt = "#93B1DC")
    both { m ->
        val lapel = svg("M9 24L15.4 35L25 33.4C23 46 11 55 0 62C3.6 49 8.6 38 9 24Z")
        val collar = svg("M7.6 16C12 16.6 15 19.4 17 23.6L22.6 33L15.4 36.2C11 30 7.8 24 7.6 16Z")
        saved { translate(0.6f, 1.8f); fill(lapel, r + "99") }
        fill(lapel, if (m < 0) "#4C6DB2" else "#3A5696"); fill(collar, if (m < 0) "#3C5A9E" else "#2B4480")
        line("M7.6 16C7.8 24 11 30 15.4 36.2", r, 0.6f)
        line("M23.4 34.8C21.4 45 11 53 2.4 58.6M16 24L21 32.6", st, 0.45f, ST)
    }
    for (y in floatArrayOf(68.6f, 82f, 95.4f)) for (x in floatArrayOf(-6.6f, 7.6f)) {
        dots(listOf(at(x + 0.5f, y + 0.9f)), 2.5f, r)
        dots(listOf(at(x, y)), 2.4f, lin(x - 2, y - 2, x + 2, y + 2, color("#FFF0D8"), color("#DDB27E")))
        dots(listOf(at(x - 0.7f, y - 0.7f), at(x + 0.7f, y - 0.7f), at(x - 0.7f, y + 0.7f), at(x + 0.7f, y + 0.7f)), 0.35f, "#7A5430")
    }
}

// No data: the whole hanger with its bar
private fun Pen.bare() {
    line("M-31 33V42M31 33V42", "#7D8CA6", 1.2f); line("M-33 42H33", "#D79C5E", 3.4f); line("M-33 41.2H33", "#F6CD98", 0.9f); wood()
}

private fun Pen.garment(main: String) = when (main) {
    "coat" -> coat()
    "jacket" -> jacket()
    "sweater" -> sweater()
    "tee" -> tee()
    "raincoat" -> raincoat()
    else -> bare()
}

// Furled umbrella
private fun Pen.umbrella() {
    roundCap = true
    val s = svg("M-8 5V0A4 4 0 0 1 0 0V28")
    line(s, "#B4763A", 3.2f); line("M-8.5 5V0A4.4 4.4 0 0 1 -3 -4.2M-.5 3V26", "#F2C48C", 1)
    line("M0 86V94", INK, 1.8f)
    val p = svg("M0 21L-3.6 26.6L-7.2 24.6C-8.6 34 -7 50 -4.8 66C-3.4 76 -2 83 -1.2 89H1.2C2 83 3.4 76 4.8 66C7 50 8.6 34 7.2 24.6L3.6 26.6Z")
    fill(p, lin(-7, 0, 7, 0, "#FF9A86", "#F26B5C", "#C9433F"))
    saved {
        clip(p)
        folds("#B7343899", f(-3.4, 27, 0, 88, 1, 2), f(3.4, 27, 1, 88, -1, 2), f(6, 40, -3, 62, 1, 1.4), f(5, 56, -2, 76, 1, 1.2))
        folds("#FFC4B4AA", f(-5.6, 30, -2, 78, -1.4, 1.2))
        line("M-8 44L8 48", "#FFE9DC", 2.2f)
    }
}

private fun Pen.beanie() {
    line("M0 -2V8", "#7D8CA6", 0.8f)
    val p = svg("M-11.4 30C-12 18 -7 12.6 0 12.6S12 18 11.4 30Z")
    fill(p, lin(-10, 14, 10, 30, "#FFD46A", "#F4B037", "#CF8420"))
    line("M-8 30C-8.6 20 -5 14 -1 13M-4 30C-4.4 20 -2 15 0 13M0 30V13M4 30C4.4 20 2 15 0 13M8 30C8.6 20 5 14 1 13", "#B56E1499", 0.7f)
    val band = svg("M-12.6 27.6Q0 30.4 12.6 27.6V34.6Q0 37.6 -12.6 34.6Z")
    fill(band, lin(-12, 0, 12, 0, "#FFFDF4", "#F3E6CE")); line("M-12.6 31.2Q0 34 12.6 31.2", "#D3B98E", 6.4f, floatArrayOf(0.6f, 1.5f))
    val t = Path()
    for (i in 0 until 30) {
        val r = 5 + (i % 3) / 2f
        t.moveTo(0f, 8.6f)
        t.lineTo(cos(i * 0.21f) * r, 8.6f + sin(i * 0.21f) * r)
    }
    line(t, "#FFF8EA", 1.5f); line("M-2 10l-1 2M1 9l2 2M2 6l2 -1M-1 6l-1 -2M0 11v2", "#D9C19A", 0.6f)
}

// Scarf, 2 ends in front
private fun Pen.scarf(main: String) {
    val k = if (main == "coat" || main == "sweater") arrayOf("#FFD46A", "#F4B037", "#C67B1A") else arrayOf("#7FC4EE", "#4796D6", "#2A66A6")
    fill("M-14 19C-9 12.6 9 12.6 14 19C9 26 -9 26 -14 19Z", k[2])
    fun tail(x: Float, y: Float, n: Float, angle: Double) = saved {
        translate(x, y); rotate(angle)
        fill("M-4 2H8V${n}H-4Z", "#0F1A3855")
        val p = svg("M-4.6 0H4.6L5.4 ${n}H-5.4Z")
        val s = StringBuilder()
        val g = StringBuilder()
        for (o in intArrayOf(5, 9, 18)) s.append("M-6 ${n - o}H6")
        var i = -5f
        while (i < 6) { g.append("M$i ${n}l${(i % 2) * 0.3f} 4"); i += 1.25f }
        line(g.toString(), k[1], 0.8f); fill(p, lin(-5, 0, 5, 0, *k)); line(s.toString(), "#FFFBEF", 2)
        folds(k[2] + "99", f(1.6, 0, 1, n, 0.6, 1.4), f(-2, 2, -2.6, n * 0.7f, 0, 0.8))
    }
    tail(6f, 28f, 30f, -0.1); tail(-4f, 28f, 42f, 0.12)
    val p = svg("M-14.4 17C-9 25.6 9 25.6 14.4 17C18.4 20 18.6 26 15 29.4C7 36.6 -7 36.6 -15 29.4C-18.6 26 -18.4 20 -14.4 17Z")
    fill(p, lin(-14, 18, 12, 36, *k))
    saved {
        clip(p)
        folds(k[2] + "99", f(-16, 22, 14, 25, 0, 9), f(-13, 29, 8, 33, 0, 3)); line("M-12 14L-17 32M-8.4 16L-12 36M12 14L17 32", "#FFFBEF", 2)
    }
}

// Gas mask, strapped over the hanger: fine dust is bad
private fun Pen.gasmask() {
    roundCap = true
    line("M-26 29L-19 46M26 29L19 46M0 13V36", "#2A3142", 3.2f)
    line("M-26 29L-19 46M26 29L19 46M0 13V36", "#8C96AC", 0.6f, floatArrayOf(1.4f, 2f))
    val face = svg("M0 32C16 32 27 40 27 52C27 63 20 66 16 73C12 81 7 85 0 85S-12 81 -16 73C-20 66 -27 63 -27 52C-27 40 -16 32 0 32Z")
    saved { translate(1.6f, 2.6f); fill(face, "#0F1A3866") }
    fill(face, lin(-22, 34, 22, 82, "#8E9C7C", "#5A6850", "#333D2F"))
    line(face, "#F6F2E2", 1.6f)
    folds("#FFFFFF55", f(-19, 40, -22, 60, -3, 2.4))
    both {
        dots(listOf(at(11.5, 49)), 10, "#1E2B48"); dots(listOf(at(11.5, 49)), 8.4f, "#B9C4D6")
        dots(listOf(at(11.5, 49)), 7, lin(6, 42, 17, 56, "#E3F6FF", "#86B7D6", "#3D6488"))
    }
    line("M-16 47Q-14.5 44 -11 43.6M7 47Q8.5 44 12 43.6", "#FFFFFF", 1.8f)
    dots(listOf(at(0, 71)), 12.4f, "#1E2B48"); dots(listOf(at(0, 71)), 11, lin(-10, 60, 10, 82, "#E4E9F1", "#97A4BA", "#5A6782"))
    dots(listOf(at(0, 71)), 8, "#2A3142")
    line("M-5.6 66.4H5.6M-7.2 70H7.2M-7 73.6H7M-4.6 77H4.6", "#A9B4C8", 1.3f)
}

private fun Pen.sunglasses() = saved {
    translate(0.5f, 36.5f); rotate(-0.1); roundCap = true
    line("M-14.6 -3C-13 -8 -9 -11.4 -5 -11", INK, 1.5f)
    saved { translate(1.6f, 2.6f); fill("M-16 -5H16V3Q8 12 1 0H-1Q-8 12 -16 3Z", "#22407A44") }
    val l = svg("M-14.6 -4.6H-3.4C-1.4 -4.6 -1.6 -1 -2.6 1.6C-4 5.4 -6.4 6.6 -9 6.6C-12.6 6.6 -14.6 4 -15.2 .6C-15.6 -2 -16.4 -4.6 -14.6 -4.6Z")
    both { m ->
        saved {
            fill(l, lin(0, -5, 0, 7, "#39508A", "#F58B6E"))
            clip(l)
            folds("#FFFFFF99", if (m < 0) f(-6, -5, -12, 6, -1, 2.4) else f(-12, -5, -8, 7, 1, 2.4))
        }
        line(l, INK, 1.9f)
    }
    line("M-2.4 -2.6Q0 -4.4 2.4 -2.6", INK, 1.9f)
}

// Rain and snow stay off the words. keep: boxes of words (left, top, right, bottom) in the units of the shapes.
// A shape on one moves up or aside, whichever is shortest, and stays on the card (lo to hi). l, t, r, b: its reach
private fun clear(keep: List<FloatArray>, lo: Float, hi: Float, x: Float, y: Float, l: Float, t: Float, r: Float, b: Float): Pair<Float, Float> {
    var fx = x
    var fy = y
    for ((x0, y0, x1, y1) in keep) {
        if (fx + r <= x0 || fx - l >= x1 || fy + b <= y0 || fy - t >= y1) continue
        val up = fy + b - y0
        val left = fx + r - x0
        val right = x1 - (fx - l)
        val west = if (fx - left - l * 0.7f >= lo) left else Float.POSITIVE_INFINITY
        val east = if (fx + right + r * 0.7f <= hi) right else Float.POSITIVE_INFINITY
        val least = minOf(up, west, east)
        if (least == up) fy -= up else fx += if (least == west) -left else right
    }
    return fx to fy
}

// Falling snow, behind the clothes: x from the hanger, y below the rail, radius
private val FLAKES = arrayOf(
    floatArrayOf(-58f, 63f, 11f), floatArrayOf(-63f, 101f, 12f), floatArrayOf(63f, 54f, 12f), floatArrayOf(62f, 101f, 10f),
    floatArrayOf(-49f, 84f, 4f), floatArrayOf(-46f, 109f, 4f), floatArrayOf(33f, 11f, 3f), floatArrayOf(63f, 28f, 4f),
    floatArrayOf(60f, 79f, 4.5f), floatArrayOf(41f, 114f, 3f),
)

private fun Pen.snowfall(x: Float, y: Float, s: Float, w: Float, mix: Boolean, keep: List<FloatArray>) = saved {
    translate(x, y); scale(s); roundCap = true
    FLAKES.forEachIndexed { i, (at0, at1, r) ->
        if (mix && !(if (i < 4) i == 0 || i == 3 else i % 2 == 0)) return@forEachIndexed
        // kept on the card: at most 30% of the radius past an edge
        val held = min(max(at0, r * 0.7f - x / s), (w - x) / s - r * 0.7f)
        val (fx, fy) = clear(keep, -x / s, (w - x) / s, held, at1, r, r, r, r)
        val q = Path()
        for (n in 0 until 6) {
            val a = n * Math.PI.toFloat() / 3
            fun px(d: Float, t: Float, b: Float) = fx + cos(a) * d + cos(b) * t
            fun py(d: Float, t: Float, b: Float) = fy + sin(a) * d + sin(b) * t
            q.moveTo(fx, fy); q.lineTo(px(r, 0f, a), py(r, 0f, a))
            q.moveTo(px(r * 0.55f, r * 0.35f, a + 0.8f), py(r * 0.55f, r * 0.35f, a + 0.8f))
            q.lineTo(px(r * 0.55f, 0f, a), py(r * 0.55f, 0f, a))
            q.lineTo(px(r * 0.55f, r * 0.35f, a - 0.8f), py(r * 0.55f, r * 0.35f, a - 0.8f))
        }
        line(q, "#5E8CC7", r * 0.36f); line(q, "#FFFFFF", r * 0.17f)
    }
}

// Falling rain, behind the clothes
private val DROPS = arrayOf(floatArrayOf(-61f, 57f, 7f), floatArrayOf(-66f, 99f, 7.5f), floatArrayOf(71f, 47f, 7f), floatArrayOf(70f, 94f, 7.5f))
private val STREAKS = arrayOf(
    floatArrayOf(-45f, 24f, 11f), floatArrayOf(-53f, 75f, 13f), floatArrayOf(-69f, 70f, 12f), floatArrayOf(-46f, 95f, 11f),
    floatArrayOf(40f, 14f, 10f), floatArrayOf(72f, 16f, 12f), floatArrayOf(70f, 66f, 13f), floatArrayOf(47f, 111f, 11f), floatArrayOf(61f, 117f, 9f),
)
private const val SLANT = 0.22f

private fun Pen.rainfall(x: Float, y: Float, s: Float, w: Float, mix: Boolean, keep: List<FloatArray>) = saved {
    fun held(at: Float, r: Float) = min(max(at, r * 0.7f - x / s), (w - x) / s - r * 0.7f)
    translate(x, y); scale(s); roundCap = true
    STREAKS.forEachIndexed { i, (at, at1, n) ->
        if (mix && i % 2 != 1) return@forEachIndexed
        val (fx, fy) = clear(keep, -x / s, (w - x) / s, held(at, n * SLANT), at1, n * SLANT, 0f, 0f, n)
        line(Path().apply { moveTo(fx, fy); rLineTo(-n * SLANT, n) }, "#4E86C4", 2.2f)
    }
    DROPS.forEachIndexed { i, (at, fy, r) ->
        if (mix && i != 1 && i != 2) return@forEachIndexed
        saved {
            val (fx, at1) = clear(keep, -x / s, (w - x) / s, held(at, r), fy, r, 2.2f * r, r, r)
            translate(fx, at1); rotate(SLANT.toDouble())
            val q = Path()
            q.moveTo(0f, -2.2f * r)
            q.cubicTo(0.25f * r, -1.5f * r, r, -0.75f * r, r, 0f)
            q.arcTo(RectF(-r, -r, r, r), 0f, 180f, false)
            q.cubicTo(-r, -0.75f * r, -0.25f * r, -1.5f * r, 0f, -2.2f * r)
            fill(q, lin(-r, -r, r, r, color("#BFE0FA"), color("#5C9BD8")))
            line(q, "#3F74B5", r * 0.2f)
            line("M${-r * 0.55f} ${-r * 0.1f}Q${-r * 0.5f} ${r * 0.45f} ${-r * 0.05f} ${r * 0.6f}", "#FFFFFF", r * 0.22f)
        }
    }
}

// The scene: ground, rail, garment and extras in 1 shadow. unit: pixels per dp of the frame
private fun Pen.scene(w: Float, h: Float, d: Look, x: Float, y: Float, s: Float, unit: Float, words: List<FloatArray> = emptyList()) {
    val mix = wallOf(d.warmth)
    val light = IntArray(3) { Math.round(mix[it] * 0.45 + 140).toInt() }
    val ground = radial(w * 0.2f, 0f, hypot(w, h) * 0.8f, rgba(light[0], light[1], light[2]), rgba(mix[0], mix[1], mix[2]))
    var i = 40
    while (i >= 0) {
        alpha = if (i > 0) 0.24f else 1f
        rect(-i.toFloat(), -i.toFloat(), w + 2 * i, h + 2 * i, ground)
        i -= 4
    }
    fun dk(a: Double) = rgba(Math.round(mix[0] * 0.5).toInt(), Math.round(mix[1] * 0.5).toInt(), Math.round(mix[2] * 0.5).toInt(), a)
    fun bar(q: Float, n: Float, vararg k: Int) = rect(-40f, q, w + 80, n, lin(0f, q, 0f, q + n, *k))
    bar(y + s, 12 * s, dk(0.05), dk(0.26), dk(0.08), dk(0.0))
    bar(y - 1.8f * s, 3.6f * s, color("#8296BA"), color("#3A4E76"), color("#1F2D4C"))
    val keep = words.map { floatArrayOf((it[0] - 5 - x) / s, (it[1] - 3 - y) / s, (it[2] + 5 - x) / s, (it[3] - y) / s) }
    if (d.snow) snowfall(x, y, s, w, d.rain, keep)
    if (d.rain) rainfall(x, y, s, w, d.snow, keep)
    layer(dk(0.42), 7 * s, 4.5f * s, 6 * s, unit) {
        fun put(q: Float, u: Float, draw: Pen.() -> Unit) = saved { translate(x + q * s, y + u * s); scale(s); draw() }
        if ("umbrella" in d.extras) put(55f, 0f) { umbrella() }
        put(0f, 4f) { garment(d.main) }
        if ("scarf" in d.extras) put(0f, 4f) { scarf(d.main) }
        put(0f, 2f) { hook() }
        if ("sunglasses" in d.extras) put(0f, 4f) { sunglasses() }
        if (d.mask) put(0f, 4f) { gasmask() }
        if ("beanie" in d.extras) put(36f, 0f) { beanie() }
    }
}

// Words
private class Fit(val size: Float, val lines: MutableList<String>, val weight: Int) {
    val step = size * 1.04f
    val up get() = (lines.size - 1) * step
    val cap = size * 0.74f
}

private fun Pen.fit(t: String, w: Float, max: Int, min: Int, one: Int = min, weight: Int = 700, two: Int = max): Fit {
    fun wide(q: String, z: Int) = measure(q.trimEnd(), z.toFloat(), weight)
    fun end(z: Int, lines: List<String>) = Fit(z.toFloat(), lines.map { it.trim() }.toMutableList(), weight)
    var lines = mutableListOf(t)
    for (z in max downTo one) if (wide(t, z) <= w) return end(z, lines)
    val bits = t.split(Regex("(?<= )"))
    for (z in min(max, two) downTo min) {
        lines = mutableListOf("")
        for (q in bits) {
            val n = lines.size - 1
            if (lines[n].isEmpty() || wide(lines[n] + q, z) <= w) lines[n] = lines[n] + q else lines.add(q)
        }
        if (lines.size < 3 && lines.all { wide(it, z) <= w }) return end(z, lines)
    }
    // up to 1.2 w: writing presses it
    val cut = (if (one > min) listOf(lines[0], lines.drop(1).joinToString("")) else listOf(t)).filter { it.isNotEmpty() }.map {
        var q = it
        if (wide(q, min) <= w * 1.2f || q.contains('°')) q
        else {
            while (q.isNotEmpty() && wide("$q…", min) > w) q = q.dropLast(1)
            q.trim() + "…"
        }
    }
    return end(min, cut)
}

private fun Pen.say(f: Fit, x: Float, y: Float, maxWidth: Float, col: String = INK, right: Boolean = false) {
    f.lines.forEachIndexed { i, q -> if (q.isNotEmpty()) write(q, x, y + i * f.step, maxWidth, f.size, f.weight, color(col), right) }
}

// Names or numbers of the day parts in 1 size: the longest's
private fun Pen.even(texts: List<String>, max: Int, weight: Int, width: (Int) -> Float): List<Fit> {
    val z = texts.mapIndexed { i, t -> fit(t, width(i), max, 12, 12, weight, 0).size }.fold(max.toFloat(), ::min)
    return texts.map { Fit(z, mutableListOf(it), weight) }
}

private fun Pen.heat(temp: String, w: Float, max: Int, min: Int, x: Float, y: Float) = say(fit(temp, w, max, min), x, y, w * 1.1f)

/** Everything a frame writes, ready to draw. */
class Sheet(val look: Look, val age: String) {
    val big = look.advice.ifEmpty { look.place }
    val temp = look.temp + look.unit
    val len = LEN[look.main] ?: 50f
    val known = look.main in LEN
    val ext = if ("umbrella" in look.extras) 63f else if (known) 54f else 37f
    val k = if (known) 1f else 1.45f
}

// The box of some texts: from x, between y0 and y1, as wide as the widest of them
private fun Pen.box(x: Float, y0: Float, y1: Float, vararg fits: Fit) =
    floatArrayOf(x, y0, x + (fits.flatMap { f -> f.lines.map { measure(it, f.size, f.weight) } }.maxOrNull() ?: 0f), y1)

private fun dusted(d: Look) = Fit(13f, d.dust.map { it.full }.toMutableList(), 700)

private fun placed(o: Sheet, size: Float) =
    Fit(size, mutableListOf(if (o.age.isEmpty()) o.look.place else "${o.look.place} · ${o.age}"), 600)

// The place. Only the name is cut, never the age
private fun Pen.town(o: Sheet, z: Int, x: Float, y: Float, w: Float) {
    if (o.look.advice.isEmpty()) return
    val age = if (o.age.isEmpty()) "" else " · ${o.age}"
    val f = fit(o.look.place, w - measure(age, z.toFloat(), 600), z, 13, 13, 600, 0)
    f.lines[0] = f.lines[0] + age
    say(f, x, y, w, SOFT)
}

// Fine dust, 1 line each; a bad grade in dark red
private fun Pen.dust(d: Look, x: Float, y: Float, w: Float, gap: Float, max: Int = 13) = d.dust.forEachIndexed { i, q ->
    say(fit(q.full, w, max, 12, 12, if (q.bad) 700 else 600, 0), x, y + i * gap, w, if (q.bad) BAD else INK)
}

private fun Pen.line1(t: String, w: Float, max: Int) = fit(t, w, max, 12, 12, 600, 0)

private fun Pen.small(w: Float, h: Float, o: Sheet, unit: Float) {
    val d = o.look
    val cw = w - 32
    val a = fit(o.big, cw, 22, 13, 13)
    val n = line1(d.note, cw, 13)
    val s = min((h - 88 - a.cap) / o.len, w / 138 * o.k)
    scene(w, h, d, min(w * 0.6f, w - 9 - o.ext * s), 10f, s, unit, listOf(box(16f, h - 64 - a.up - a.size * 0.85f, h, a, n, dusted(d))))
    heat(o.temp, 50f, 21, 16, 16f, 35f)
    say(a, 16f, h - 64 - a.up, cw)
    say(n, 16f, h - 48, cw, SOFT)
    dust(d, 16f, h - 32, cw, 15f)
}

private fun Pen.wide(w: Float, h: Float, o: Sheet, unit: Float) {
    val d = o.look
    val cw = 133f
    val s = min((h - 30) / o.len, 1.5f * o.k)
    val n = line1(d.note, cw, 14)
    val t = min(24f, h * 0.14f)
    val top = 12 + t
    val a = fit(o.big, cw, 24, 13, 13)
    scene(w, h, d, w - 16 - o.ext * s, 15f, s, unit, listOf(box(18f, h - 70 - a.up - a.size * 0.85f, h, a, n, dusted(d)), box(18f, top + 7, top + 24, placed(o, 13f))))
    heat(o.temp, 90f, t.toInt(), 18, 18f, top + 3)
    town(o, 13, 18f, top + 20, cw)
    say(a, 18f, h - 70 - a.up, cw)
    say(n, 18f, h - 51, cw, SOFT)
    dust(d, 18f, h - 33, cw, 16f)
}

private fun Pen.large(w: Float, h: Float, o: Sheet, unit: Float) {
    val d = o.look
    val hi = h > 350
    val cw = if (d.parts.isNotEmpty()) 198f else w - 40
    val a = fit(o.big, cw, if (hi) 46 else 36, 13, 18)
    val n = line1(d.note, cw, 16)
    val y = h * 0.06f
    val top = h - 86 - a.up
    val s = min((top - y - a.cap - 28) / o.len, 2.2f * o.k)
    val words = mutableListOf(box(20f, top - a.size * 0.85f, h, a, n, dusted(d)), box(20f, top - a.cap - 23, top - a.cap - 6, placed(o, 15f)))
    if (d.parts.isNotEmpty()) words.add(floatArrayOf(w - 110, h - 36 - (d.parts.size - 1) * 24, w - 20, h))
    scene(w, h, d, min(w * 0.6f, w - 14 - o.ext * s), y, s, unit, words)
    heat(o.temp, 96f, 40, 24, 20f, y + 45)
    town(o, 15, 20f, top - a.cap - 10, cw)
    say(a, 20f, top, cw)
    say(n, 20f, h - 62, cw, SOFT)
    dust(d, 20f, h - 41, cw, 20f, 16)
    // the day in 3 rows
    if (d.parts.isEmpty()) return
    val temps = even(d.parts.map { it.temp }, 16, 700) { 38f }
    val m = 80 - temps.maxOf { measure(it.lines[0], it.size, 700) }
    val names = even(d.parts.map { it.name }, 14, 500) { m }
    temps.forEachIndexed { i, t ->
        val q = h - 22 - (temps.size - 1 - i) * 24
        say(names[i], w - 110, q, m, SOFT)
        say(t, w - 20, q, 38f, INK, right = true)
    }
}

private fun Pen.tall(w: Float, h: Float, o: Sheet, unit: Float) {
    val d = o.look
    val cw = w - 32
    val a = fit(o.big, cw, if (h > 350) 40 else 30, 13, 13)
    val n = if (d.parts.isNotEmpty()) 44f else 0f
    val f2 = line1(d.note, cw, 15)
    val y = h * 0.055f
    val top = h - n - 72 - a.up
    val s = min((top - y - a.cap - 28) / o.len, w / 134 * o.k)
    scene(w, h, d, min(w * 0.6f, w - 9 - o.ext * s), y, s, unit, listOf(box(16f, top - a.size * 0.85f, h, a, f2, dusted(d)), box(16f, top - a.cap - 22, top - a.cap - 5, placed(o, 14f))))
    heat(o.temp, 50f, 21, 16, 16f, y + 26)
    town(o, 14, 16f, top - a.cap - 9, cw)
    say(a, 16f, top, cw)
    say(f2, 16f, h - n - 50, cw, SOFT)
    dust(d, 16f, h - n - 32, cw, 16f)
    // the day in 3 columns, the names whole
    if (d.parts.isEmpty()) return
    val names = even(d.parts.map { it.name }, 12, 500) { cw }
    val widths = names.map { max(30f, measure(it.lines[0], it.size, 500) + 1) }
    val sum = widths.sum()
    val shrink = min(1f, (cw - 12) / sum)
    val temps = even(d.parts.map { it.temp }, 16, 700) { widths[it] * shrink }
    var x = 16f
    widths.forEachIndexed { i, wide ->
        val q = wide * shrink
        say(names[i], x, h - 35, q, SOFT)
        say(temps[i], x, h - 17, q)
        x += q + if (widths.size > 1) (cw - sum * shrink) / (widths.size - 1) else 0f
    }
}

private fun Pen.flat(w: Float, h: Float, o: Sheet, unit: Float) {
    val d = o.look
    val s = min((h - 14) / o.len, 1.3f)
    val a = fit(o.big, 126f, 16, 12, 12)
    scene(w, h, d, w - 16 - o.ext * s, 8f, s, unit)
    heat(o.temp, 80f, 18, 16, 16f, 27f)
    say(a, 16f, h - 49 - a.up, 126f)
    say(line1(d.note, 126f, 12), 16f, h - 31, 126f, SOFT)
    if (d.dust.isNotEmpty()) {
        say(line1(d.dust.joinToString(" · ") { it.short }, 126f, 13), 16f, h - 13, 126f, if (d.dust.any { it.bad }) BAD else INK)
    }
}

/** The frames: width, least and most height, in dp. */
fun frameName(w: Float, h: Float): String = when {
    h < 135 && w > 1.6f * h -> "flat"
    (if (w > 1.6f * h) 285 else 300) > w -> if (h > 1.5f * w) "tall" else "small"
    h > 0.72f * w -> "large"
    else -> "wide"
}

private val FRAMES = mapOf(
    "small" to Triple(170f, 160f, 200f), "wide" to Triple(340f, 160f, 200f), "tall" to Triple(170f, 300f, 400f),
    "large" to Triple(340f, 300f, 400f), "flat" to Triple(260f, 96f, 96f),
)

/**
 * Draws the widget for a cell of [width] x [height] dp on a canvas that has [density] pixels per dp.
 */
fun Pen.widget(sheet: Sheet, width: Float, height: Float, density: Float) {
    val name = frameName(width, height)
    val (w, least, most) = FRAMES.getValue(name)
    val k = min(width / w, height / least)
    val h = Math.round(min(height / k, most)).toFloat()
    val left = (width / k - w) / 2
    val top = (height / k - h) / 2
    val unit = k * density
    val mix = wallOf(sheet.look.warmth)
    val ground = rgba(mix[0], mix[1], mix[2])
    scale(unit)
    rect(0f, 0f, width / k, height / k, ground)
    translate(left, top)
    saved {
        when (name) {
            "small" -> small(w, h, sheet, unit)
            "wide" -> wide(w, h, sheet, unit)
            "tall" -> tall(w, h, sheet, unit)
            "large" -> large(w, h, sheet, unit)
            else -> flat(w, h, sheet, unit)
        }
    }
    alpha = 1f
    // What is left of the cell fades into the ground color
    val clear = ground and 0x00FFFFFF
    if (left > 30) {
        rect(-left, 0f, left, h, lin(-8f, 0f, -38f, 0f, clear, ground))
        rect(w, 0f, left, h, lin(w + 8, 0f, w + 38, 0f, clear, ground))
    } else if (top > 30) {
        rect(0f, -top, w, top, lin(0f, -8f, 0f, -38f, clear, ground))
        rect(0f, h, w, top + 1, lin(0f, h + 8, 0f, h + 38, clear, ground))
    }
}
