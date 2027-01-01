// What the app remembers: the place, the unit and the last forecast. It stays on the phone.
package io.github.agicict.outfit

import android.content.Context
import java.util.Locale

// Seoul City Hall
private const val DEFAULT_LAT = 37.57
private const val DEFAULT_LON = 126.98

class Store(private val context: Context) {
    private val p = context.getSharedPreferences("outfit", Context.MODE_PRIVATE)

    /** Follow the phone's location. */
    var follow: Boolean
        get() = p.getBoolean("follow", false)
        set(v) = p.edit().putBoolean("follow", v).apply()

    /** "auto", "c" or "f". */
    var unit: String
        get() = p.getString("unit", null) ?: "auto"
        set(v) = p.edit().putString("unit", v).apply()

    val lat: Double get() = p.getString("lat", null)?.toDoubleOrNull() ?: DEFAULT_LAT
    val lon: Double get() = p.getString("lon", null)?.toDoubleOrNull() ?: DEFAULT_LON
    val name: String get() = p.getString("name", null) ?: context.getString(R.string.default_place)

    /** Coordinates are rounded to 2 decimals (about 1 km) before they are kept or sent. */
    fun setPlace(name: String, lat: Double, lon: Double) = p.edit()
        .putString("name", name).putString("lat", round(lat).toString()).putString("lon", round(lon).toString()).apply()

    fun round(v: Double): Double = Math.round(v * 100) / 100.0

    /** Tells which place the kept forecast is for. */
    val key: String get() = String.format(Locale.US, "%.2f,%.2f", lat, lon)

    val here: String? get() = p.getString("here", null)
    val forecast: String? get() = p.getString("forecast", null)
    val air: String? get() = p.getString("air", null)
    val loaded: Long get() = p.getLong("loaded", 0)

    fun keep(here: String, forecast: String, air: String?, loaded: Long) = p.edit()
        .putString("here", here).putString("forecast", forecast).putString("air", air).putLong("loaded", loaded).apply()
}
