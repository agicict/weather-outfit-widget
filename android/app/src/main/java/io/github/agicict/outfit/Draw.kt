// A thin layer over android.graphics with the few drawing calls that the art uses.
package io.github.agicict.outfit

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

/** "#RRGGBB" or "#RRGGBBAA" (alpha last). */
fun color(hex: String): Int {
    val v = hex.substring(1).toLong(16)
    return if (hex.length == 9) (((v and 0xFF) shl 24) or (v ushr 8)).toInt() else (0xFF000000L or v).toInt()
}

fun rgba(r: Int, g: Int, b: Int, a: Double = 1.0): Int = ((a * 255 + 0.5).toInt() shl 24) or (r shl 16) or (g shl 8) or b

private val NUMBER = Regex("[A-Za-z]|[-+]?(?:\\d*\\.\\d+|\\d+\\.?)(?:[eE][-+]?\\d+)?")

/** The part of SVG path data that the art uses: M L H V C S Q A(circle) Z, absolute and relative. */
fun svg(d: String): Path {
    val tokens = NUMBER.findAll(d).map { it.value }.toList()
    val path = Path()
    var i = 0
    var command = ' '
    var x = 0f; var y = 0f; var startX = 0f; var startY = 0f
    var cx2 = 0f; var cy2 = 0f
    var last = ' '
    fun num() = tokens[i++].toFloat()
    while (i < tokens.size) {
        if (tokens[i][0].isLetter()) command = tokens[i++][0]
        val rel = command.isLowerCase()
        val ox = if (rel) x else 0f
        val oy = if (rel) y else 0f
        when (command.uppercaseChar()) {
            'M' -> {
                x = num() + ox; y = num() + oy; path.moveTo(x, y); startX = x; startY = y
                command = if (rel) 'l' else 'L'
            }
            'L' -> { x = num() + ox; y = num() + oy; path.lineTo(x, y) }
            'H' -> { x = num() + ox; path.lineTo(x, y) }
            'V' -> { y = num() + oy; path.lineTo(x, y) }
            'C' -> {
                val x1 = num() + ox; val y1 = num() + oy
                cx2 = num() + ox; cy2 = num() + oy
                x = num() + ox; y = num() + oy
                path.cubicTo(x1, y1, cx2, cy2, x, y)
            }
            'S' -> {
                val curve = last == 'C' || last == 'S'
                val x1 = if (curve) 2 * x - cx2 else x
                val y1 = if (curve) 2 * y - cy2 else y
                cx2 = num() + ox; cy2 = num() + oy
                x = num() + ox; y = num() + oy
                path.cubicTo(x1, y1, cx2, cy2, x, y)
            }
            'Q' -> {
                val x1 = num() + ox; val y1 = num() + oy
                x = num() + ox; y = num() + oy
                path.quadTo(x1, y1, x, y)
            }
            'A' -> {
                val r = num(); num(); num()
                val large = num() != 0f
                val sweep = num() != 0f
                val ex = num() + ox; val ey = num() + oy
                arc(path, x, y, ex, ey, r, large, sweep)
                x = ex; y = ey
            }
            'Z' -> { path.close(); x = startX; y = startY }
            else -> error("path command $command")
        }
        last = command.uppercaseChar()
    }
    return path
}

private fun arc(path: Path, x1: Float, y1: Float, x2: Float, y2: Float, radius: Float, large: Boolean, sweep: Boolean) {
    val dx = (x1 - x2) / 2
    val dy = (y1 - y2) / 2
    val half = hypot(dx, dy)
    if (half == 0f) return
    val r = maxOf(radius, half)
    val t = sqrt(maxOf(0f, r * r - half * half)) / half * (if (large != sweep) 1 else -1)
    val cx = t * dy + (x1 + x2) / 2
    val cy = -t * dx + (y1 + y2) / 2
    val from = atan2(y1 - cy, x1 - cx) * 180 / PI.toFloat()
    val to = atan2(y2 - cy, x2 - cx) * 180 / PI.toFloat()
    var turn = to - from
    if (sweep && turn < 0) turn += 360f
    if (!sweep && turn > 0) turn -= 360f
    path.arcTo(RectF(cx - r, cy - r, cx + r, cy + r), from, turn, false)
}

private fun stops(colors: IntArray) = FloatArray(colors.size) { it / (colors.size - 1f) }

fun lin(x0: Float, y0: Float, x1: Float, y1: Float, vararg colors: Int): Shader =
    LinearGradient(x0, y0, x1, y1, colors, stops(colors), Shader.TileMode.CLAMP)

fun lin(x0: Int, y0: Int, x1: Int, y1: Int, vararg colors: String): Shader =
    lin(x0.toFloat(), y0.toFloat(), x1.toFloat(), y1.toFloat(), *IntArray(colors.size) { color(colors[it]) })

fun radial(cx: Float, cy: Float, r: Float, inner: Int, outer: Int): Shader =
    RadialGradient(cx, cy, r, inner, outer, Shader.TileMode.CLAMP)

class Pen(val canvas: Canvas) {
    var roundCap = false
    var alpha = 1f
    private val caps = ArrayList<Boolean>()

    fun save() { canvas.save(); caps.add(roundCap) }
    fun restore() { canvas.restore(); roundCap = caps.removeAt(caps.lastIndex) }
    inline fun saved(draw: () -> Unit) { save(); draw(); restore() }

    fun translate(x: Number, y: Number) = canvas.translate(x.toFloat(), y.toFloat())
    fun scale(x: Number, y: Number = x) = canvas.scale(x.toFloat(), y.toFloat())
    /** [angle] in radians. */
    fun rotate(angle: Double) = canvas.rotate((angle * 180 / PI).toFloat())
    fun clip(p: Path) { canvas.clipPath(p) }
    fun clip(d: String) = clip(svg(d))

    private fun paint(style: Paint.Style) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).also { it.style = style }

    fun fill(p: Path, colorInt: Int) = canvas.drawPath(p, paint(Paint.Style.FILL).apply { color = colorInt; alpha = (alpha * this@Pen.alpha).toInt() })
    fun fill(p: Path, hex: String) = fill(p, color(hex))
    fun fill(p: Path, shader: Shader) = canvas.drawPath(p, paint(Paint.Style.FILL).apply { color = -0x1000000; this.shader = shader; alpha = (255 * this@Pen.alpha).toInt() })
    fun fill(d: String, hex: String) = fill(svg(d), hex)
    fun fill(d: String, shader: Shader) = fill(svg(d), shader)

    fun line(p: Path, hex: String, width: Number, dash: FloatArray? = null) {
        canvas.drawPath(p, paint(Paint.Style.STROKE).apply {
            color = io.github.agicict.outfit.color(hex)
            strokeWidth = width.toFloat()
            strokeMiter = 10f
            strokeCap = if (roundCap) Paint.Cap.ROUND else Paint.Cap.BUTT
            if (dash != null) pathEffect = DashPathEffect(dash, 0f)
        })
    }
    fun line(d: String, hex: String, width: Number, dash: FloatArray? = null) = line(svg(d), hex, width, dash)

    fun rect(x: Float, y: Float, w: Float, h: Float, colorInt: Int) =
        canvas.drawRect(x, y, x + w, y + h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorInt; alpha = (alpha * this@Pen.alpha).toInt() })

    fun rect(x: Float, y: Float, w: Float, h: Float, shader: Shader) =
        canvas.drawRect(x, y, x + w, y + h, Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
            color = -0x1000000; this.shader = shader; alpha = (255 * this@Pen.alpha).toInt()
        })

    /**
     * Paints a group and casts 1 shadow from it as a whole. Blur and offset are in the art's units,
     * [unit] is how many pixels 1 such unit has.
     */
    fun layer(shadow: Int, blur: Float, dx: Float, dy: Float, unit: Float, draw: Pen.() -> Unit) {
        val bounds = Rect(0, 0, canvas.width, canvas.height)
        if (bounds.isEmpty) return
        val group = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888)
        val inner = Canvas(group)
        @Suppress("DEPRECATION")
        val matrix: Matrix = canvas.matrix
        inner.setMatrix(matrix)
        Pen(inner).also { it.roundCap = roundCap }.draw()

        val sigma = blur * unit / 2
        val cast = Paint(Paint.ANTI_ALIAS_FLAG)
        if (sigma > 0.5f) cast.maskFilter = BlurMaskFilter(abs(sigma - 0.5f) / 0.57735f, BlurMaskFilter.Blur.NORMAL)
        val at = IntArray(2)
        val silhouette = group.extractAlpha(cast, at)
        canvas.save()
        @Suppress("DEPRECATION")
        canvas.setMatrix(Matrix())
        val tint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadow }
        canvas.drawBitmap(silhouette, at[0] + dx * unit, at[1] + dy * unit, tint)
        canvas.drawBitmap(group, 0f, 0f, null)
        canvas.restore()
        silhouette.recycle()
        group.recycle()
    }

    // Words
    private fun text(size: Float, weight: Int) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG).apply {
        textSize = size
        typeface = if (Build.VERSION.SDK_INT >= 28) Typeface.create(Typeface.SANS_SERIF, weight, false)
        else Typeface.create(Typeface.SANS_SERIF, if (weight >= 600) Typeface.BOLD else Typeface.NORMAL)
        letterSpacing = if (size > 20) -0.022f else 0f
    }

    fun measure(s: String, size: Float, weight: Int): Float = text(size, weight).measureText(s)

    /** Draws at a baseline, pressed to [maxWidth] if it is longer. */
    fun write(s: String, x: Float, y: Float, maxWidth: Float, size: Float, weight: Int, colorInt: Int, right: Boolean = false) {
        val p = text(size, weight).apply { color = colorInt }
        val wide = p.measureText(s)
        if (wide > maxWidth && maxWidth > 0) p.textScaleX = maxWidth / wide
        if (right) p.textAlign = Paint.Align.RIGHT
        canvas.drawText(s, x, y, p)
    }
}
