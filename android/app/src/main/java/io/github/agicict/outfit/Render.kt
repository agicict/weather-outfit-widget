// From the kept forecast to the picture and the words that TalkBack reads.
package io.github.agicict.outfit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.text.format.DateFormat
import android.util.Log
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

object Render {
    // The countries that use Fahrenheit
    private val FAHRENHEIT = setOf("US", "BS", "BZ", "KY", "LR", "PW", "FM", "MH")

    fun locale(context: Context): Locale = context.resources.configuration.locales[0]

    fun words(context: Context): Words = if (locale(context).language == "ko") Words.KO else Words.EN

    fun fahrenheit(context: Context, unit: String): Boolean =
        unit == "f" || (unit == "auto" && locale(context).country in FAHRENHEIT)

    /** "4 PM" or "16:00" in the place's zone, never broken. */
    fun sayHour(context: Context, zone: ZoneId): (Long) -> String = { at ->
        val locale = locale(context)
        val korean = locale.language == "ko"
        val time = Instant.ofEpochMilli(at).atZone(zone)
        val pattern = when {
            DateFormat.is24HourFormat(context) -> "HH:mm"
            korean -> if (time.minute == 0) "a h시" else "a h:mm"
            else -> if (time.minute == 0) "h a" else "h:mm a"
        }
        DateTimeFormatter.ofPattern(pattern, if (korean) Locale.KOREAN else Locale.US).format(time).replace(' ', '\u00a0')
    }

    fun current(context: Context, now: Long = System.currentTimeMillis()): Look {
        val store = Store(context)
        val data = store.forecast?.takeIf { store.here == store.key } ?: return Look(store.name)
        return try {
            val (zone, hours) = Weather.hours(data, now)
            val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate().toEpochDay()
            look(
                store.name, words(context), hours, Weather.air(store.air, now), now, today,
                fahrenheit(context, store.unit), store.loaded, sayHour(context, zone),
            )
        } catch (e: Exception) {
            Log.w("Outfit", "kept forecast: $e")
            Look(store.name)
        }
    }

    private fun age(context: Context, look: Look): String =
        if (look.ageHours < 1) "" else context.getString(R.string.ago, look.ageHours.toInt())

    fun sheet(context: Context, look: Look) = Sheet(look, age(context, look))

    fun spoken(context: Context, look: Look): String {
        val about = context.getString(R.string.spoken_about, look.place)
        if (look.advice.isEmpty()) return "$about. ${words(context).waiting}"
        val names = mapOf("umbrella" to R.string.umbrella, "scarf" to R.string.scarf, "beanie" to R.string.beanie, "sunglasses" to R.string.sunglasses)
        val extras = look.extras.mapNotNull { names[it] }.joinToString(", ") { context.getString(it) }
        return listOf(
            about, age(context, look), look.advice,
            if (look.mask) context.getString(R.string.gasmask) else "",
            look.dust.joinToString(", ") { it.full },
            context.getString(R.string.spoken_now, look.temp + look.unit), look.note,
            if (extras.isEmpty()) "" else context.getString(R.string.spoken_extras, extras),
        ).filter { it.isNotEmpty() }.joinToString(". ")
    }

    /** The widget as a bitmap, for a cell of [width] x [height] dp. */
    fun picture(context: Context, sheet: Sheet, width: Float, height: Float): Bitmap {
        var density = context.resources.displayMetrics.density
        // A home screen takes only so many bytes of pictures
        density *= min(1f, sqrt(1_000_000f / (width * height * density * density)))
        val bitmap = Bitmap.createBitmap((width * density).roundToInt(), (height * density).roundToInt(), Bitmap.Config.ARGB_8888)
        Pen(Canvas(bitmap)).widget(sheet, width, height, density)
        round(bitmap, 24 * density)
        return bitmap
    }

    private fun round(bitmap: Bitmap, radius: Float) {
        val corners = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            val all = RectF(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
            addRect(all, Path.Direction.CW)
            addRoundRect(all, radius, radius, Path.Direction.CW)
        }
        val clear = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
        Canvas(bitmap).drawPath(corners, clear)
    }
}
