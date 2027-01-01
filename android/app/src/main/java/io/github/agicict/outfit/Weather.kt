// Forecast and fine dust from Open-Meteo (no API key).
package io.github.agicict.outfit

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

object Weather {
    fun forecastUrl(lat: Double, lon: Double) =
        "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&hourly=apparent_temperature,temperature_2m,precipitation_probability,weather_code,wind_speed_10m,wind_gusts_10m,uv_index" +
            "&timezone=auto&timeformat=unixtime&past_days=1&forecast_days=2"

    fun airUrl(lat: Double, lon: Double) =
        "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon" +
            "&hourly=pm10,pm2_5&timezone=auto&timeformat=unixtime&forecast_days=2"

    fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000
        c.readTimeout = 15_000
        try {
            if (c.responseCode !in 200..299) throw IOException("status ${c.responseCode}")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun JSONArray.num(i: Int): Double? = if (isNull(i)) null else getDouble(i)

    private fun zoneOf(reply: JSONObject): ZoneId = try {
        ZoneId.of(reply.getString("timezone"))
    } catch (e: Exception) {
        ZoneOffset.ofTotalSeconds(reply.optInt("utc_offset_seconds"))
    }

    /** The place's time zone, and the hour under way, today and tomorrow. */
    fun hours(json: String, now: Long): Pair<ZoneId, List<Hour>> {
        val reply = JSONObject(json)
        val zone = zoneOf(reply)
        val h = reply.getJSONObject("hourly")
        val time = h.getJSONArray("time")
        val temp = h.getJSONArray("temperature_2m")
        val felt = h.getJSONArray("apparent_temperature")
        val chance = h.getJSONArray("precipitation_probability")
        val code = h.getJSONArray("weather_code")
        val wind = h.getJSONArray("wind_speed_10m")
        val gust = h.optJSONArray("wind_gusts_10m")
        val uv = h.getJSONArray("uv_index")
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate().toEpochDay()
        val list = ArrayList<Hour>()
        for (i in 0 until time.length()) {
            val at = time.getLong(i) * 1000
            val local = Instant.ofEpochMilli(at).atZone(zone)
            val day = local.toLocalDate().toEpochDay()
            if (!(day >= today || at > now - HOUR) || day > today + 1) continue
            val t = temp.num(i) ?: continue
            val f = felt.num(i) ?: continue
            list.add(
                Hour(
                    at, day, local.hour, t, f,
                    // a chance is for the hour before its time
                    chance.num(i + 1) ?: chance.num(i),
                    code.num(i)?.toInt() ?: 0, wind.num(i) ?: 0.0, gust?.num(i), uv.num(i) ?: 0.0,
                )
            )
        }
        return zone to list
    }

    fun air(json: String?, now: Long): List<Air> {
        if (json == null) return emptyList()
        val h = JSONObject(json).getJSONObject("hourly")
        val time = h.getJSONArray("time")
        val pm10 = h.getJSONArray("pm10")
        val pm25 = h.getJSONArray("pm2_5")
        return (0 until time.length()).map { Air(time.getLong(it) * 1000, pm10.num(it), pm25.num(it)) }
            .filter { it.at > now - HOUR }
    }
}
