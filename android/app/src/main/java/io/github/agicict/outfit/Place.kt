// The phone's location and city search. Uses only what Android has, no Play Services.
package io.github.agicict.outfit

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.util.Log
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

data class Found(val name: String, val detail: String, val lat: Double, val lon: Double)

object Place {
    private fun has(context: Context, permission: String) = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun allowed(context: Context) =
        has(context, Manifest.permission.ACCESS_COARSE_LOCATION) || has(context, Manifest.permission.ACCESS_FINE_LOCATION)

    fun allowedAlways(context: Context) =
        allowed(context) && (Build.VERSION.SDK_INT < 29 || has(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION))

    /** Blocks up to 10 seconds, so call it off the main thread. */
    @SuppressLint("MissingPermission")
    private fun locate(context: Context): Location? {
        val manager = context.getSystemService(LocationManager::class.java)
        val providers = manager.getProviders(true)
        val provider = listOf("fused", LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER).firstOrNull { it in providers }
        var found: Location? = null
        if (provider != null) {
            val done = CountDownLatch(1)
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    val stop = CancellationSignal()
                    manager.getCurrentLocation(provider, stop, { it.run() }) { found = it; done.countDown() }
                    if (!done.await(10, TimeUnit.SECONDS)) stop.cancel()
                } else {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) { found = location; done.countDown() }
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                        @Deprecated("needed before Android 11")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    }
                    @Suppress("DEPRECATION")
                    manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                    if (!done.await(10, TimeUnit.SECONDS)) manager.removeUpdates(listener)
                }
            } catch (e: Exception) {
                Log.w("Outfit", "location: $e")
            }
        }
        return found ?: manager.getProviders(true).mapNotNull {
            try { manager.getLastKnownLocation(it) } catch (e: SecurityException) { null }
        }.maxByOrNull { it.time }
    }

    /** Moves the place to where the phone is. Without "allow all the time" this works only while the app is open. */
    fun update(context: Context, foreground: Boolean): Boolean {
        if (!(if (foreground) allowed(context) else allowedAlways(context))) return false
        val at = locate(context) ?: return false
        val store = Store(context)
        val lat = store.round(at.latitude)
        val lon = store.round(at.longitude)
        val unnamed = context.getString(R.string.my_location)
        if (lat != store.lat || lon != store.lon || store.name == unnamed || store.name == context.getString(R.string.default_place)) {
            store.setPlace(nameOf(context, lat, lon) ?: unnamed, lat, lon)
        }
        return true
    }

    private fun short(a: Address): String? = a.locality ?: a.subAdminArea ?: a.adminArea ?: a.featureName

    @Suppress("DEPRECATION")
    private fun nameOf(context: Context, lat: Double, lon: Double): String? = try {
        Geocoder(context, Render.locale(context)).getFromLocation(lat, lon, 1)?.firstOrNull()?.let(::short)
    } catch (e: Exception) {
        Log.w("Outfit", "place name: $e")
        null
    }

    /** Blocks, so call it off the main thread. */
    @Suppress("DEPRECATION")
    fun search(context: Context, query: String): List<Found> {
        val locale = Render.locale(context)
        try {
            val list = Geocoder(context, locale).getFromLocationName(query, 5).orEmpty()
                .filter { it.hasLatitude() && it.hasLongitude() }
                .map { a ->
                    val name = a.locality ?: a.subAdminArea ?: a.featureName ?: query
                    val detail = listOfNotNull(a.adminArea, a.countryName).filter { it != name }.joinToString(", ")
                    Found(name, detail, a.latitude, a.longitude)
                }
            if (list.isNotEmpty()) return list
        } catch (e: Exception) {
            Log.w("Outfit", "geocoder: $e")
        }
        // Phones without a geocoder: Open-Meteo's
        return try {
            val url = "https://geocoding-api.open-meteo.com/v1/search?count=5&language=${locale.language}&name=" +
                URLEncoder.encode(query, "UTF-8")
            val results = JSONObject(Weather.get(url)).optJSONArray("results") ?: return emptyList()
            (0 until results.length()).map {
                val r = results.getJSONObject(it)
                val detail = listOf(r.optString("admin1"), r.optString("country")).filter(String::isNotEmpty).joinToString(", ")
                Found(r.getString("name"), detail, r.getDouble("latitude"), r.getDouble("longitude"))
            }
        } catch (e: Exception) {
            Log.w("Outfit", "city search: $e")
            emptyList()
        }
    }
}
