// Outfit rules, ported from widget.js. Pure Kotlin: no Android classes here, so it can be tested on its own.
package io.github.agicict.outfit

const val HOUR = 3_600_000L

/** One forecast hour. [day] is the epoch day and [hour] the hour of day, both at the place. */
data class Hour(
    val at: Long, val day: Long, val hour: Int, val temp: Double, val felt: Double,
    val chance: Double?, val code: Int, val wind: Double, val gust: Double?, val uv: Double,
)

data class Air(val at: Long, val pm10: Double?, val pm25: Double?)

object Limits {
    const val COAT = 6.0
    const val JACKET = 13.0
    const val SWEATER = 19.0
    const val SCARF = 4.0
    const val WINDY_SCARF = 10.0
    const val BEANIE = 1.0
    const val WARM = 24.0          // warmest hour feels like this or more: 1 garment lighter
    const val LIKELY = 50.0        // chance in %: wet from here on
    const val MAYBE = 25.0         // wet from here on if rain or snow is forecast
    const val RAIN_HOURS = 3
    const val GUSTS = 55.0
    const val WIND = 40.0
    const val UV = 5.0
    val PM10 = intArrayOf(31, 81, 151)   // Korean grades, µg/m³
    val PM25 = intArrayOf(16, 36, 76)
}

object Times {
    const val FROM = 7
    const val TO = 21
    const val TOMORROW = 20
}

/** What falls. Used for the note line. */
class Falls(
    val from: String, val until: String, val around: String,
    val day: String, val evening: String, val again: String,
)

class Words(
    val coat: String, val jacket: String, val sweater: String, val tee: String, val raincoat: String,
    val tomorrow: String,
    val rain: Falls, val snow: Falls,
    val storm: String, val ice: String, val windy: String, val windyMaybe: String,
    val sunny: String, val mostlyDry: String, val dryDay: String, val dryRest: String,
    val pm10: String, val pm25: String, val grades: List<String>,
    val morning: String, val noon: String, val evening: String,
    val waiting: String,
) {
    fun garment(id: String) = when (id) {
        "coat" -> coat; "jacket" -> jacket; "sweater" -> sweater; "raincoat" -> raincoat; else -> tee
    }

    companion object {
        val KO = Words(
            "따뜻한 코트", "가벼운 재킷", "스웨터", "반팔 티셔츠", "레인코트", "내일: {advice}",
            Falls("{time}부터 비", "{time}까지 비", "{time}쯤 비", "하루 종일 비", "저녁 내내 비", "비가 오락가락"),
            Falls("{time}부터 눈", "{time}까지 눈", "{time}쯤 눈", "하루 종일 눈", "저녁 내내 눈", "눈이 오락가락"),
            "천둥번개", "어는 비", "눈비 없음 · 강풍", "강풍 · 눈비 가능성", "맑음 · 눈비 없음", "대체로 눈비 없음", "종일 눈비 없음", "눈비 소식 없음",
            "미세", "초미세", listOf("좋음", "보통", "나쁨", "매우나쁨"),
            "아침", "낮", "저녁", "예보를 기다리는 중",
        )
        val EN = Words(
            "Warm coat", "Light jacket", "Sweater", "T-shirt", "Raincoat", "Tmrw: {advice}",
            Falls("Rain from {time}", "Rain until {time}", "Rain near {time}", "Rain all day", "Rain tonight", "Rain on and off"),
            Falls("Snow from {time}", "Snow until {time}", "Snow near {time}", "Snow all day", "Snow tonight", "Snow on and off"),
            "Thunderstorms", "Freezing rain", "Dry but windy", "Windy, maybe wet", "Sunny and dry", "Mostly dry", "Dry all day", "No rain or snow",
            "PM10", "PM2.5", listOf("Good", "Fair", "Bad", "Very bad"),
            "AM", "Noon", "PM", "Waiting for forecast",
        )
    }
}

data class Dust(val short: String, val full: String, val bad: Boolean)
data class Part(val name: String, val temp: String)

/** What the picture shows. */
data class Look(
    val place: String,
    val temp: String = "–",
    val unit: String = "",
    val advice: String = "",
    val note: String = "",
    val main: String = "",
    val extras: List<String> = emptyList(),
    val snow: Boolean = false,
    val rain: Boolean = false,
    val mask: Boolean = false,
    val warmth: Double = 0.45,
    val parts: List<Part> = emptyList(),
    val dust: List<Dust> = emptyList(),
    val ageHours: Long = 0,
)

fun isWet(h: Hour): Boolean =
    if (h.chance == null) h.code >= 51
    else h.chance >= Limits.LIKELY || (h.code >= 61 && h.chance >= Limits.MAYBE)

fun kindOf(h: Hour): String = when {
    h.code >= 95 -> "storm"
    h.code == 56 || h.code == 57 || h.code == 66 || h.code == 67 -> "ice"
    h.code in 71..77 || h.code == 85 || h.code == 86 -> "snow"
    h.code >= 51 -> "rain"
    else -> ""
}

fun mainKind(wet: List<Hour>): String {
    val kinds = wet.map(::kindOf).filter { it.isNotEmpty() }
    if (kinds.isEmpty()) return if (wet.isNotEmpty() && wet[0].temp <= 0) "snow" else "rain"
    if (kinds.count { it == "snow" } * 2 > kinds.size) return "snow"
    return listOf("storm", "ice").firstOrNull { it in kinds } ?: "rain"
}

private fun noteOf(words: Words, hours: List<Hour>, kind: String, windy: Boolean, sayHour: (Long) -> String): String {
    val wet = hours.map(::isWet)
    val first = wet.indexOf(true)
    val start = hours[0].hour
    if (first >= 0) {
        if (kind == "storm") return words.storm
        if (kind == "ice") return words.ice
        val w = if (kind == "snow") words.snow else words.rain
        fun at(s: String, i: Int) = s.replace("{time}", sayHour(hours[i].at))
        if (first > 0) return at(if (wet.count { it } > 2) w.from else w.around, first)
        // a single dry hour between 2 wet ones is no end
        val end = wet.indices.firstOrNull { !wet[it] && !(it + 1 < wet.size && wet[it + 1]) }
            ?: return if (start >= 17) w.evening else w.day
        return if (wet.drop(end).contains(true)) w.again else at(w.until, end)
    }
    val maybe = hours.any { (it.chance ?: -1.0) >= Limits.MAYBE }
    if (windy) return if (maybe) words.windyMaybe else words.windy
    if (maybe) return words.mostlyDry
    // the UV index is above 0 only by daylight
    val light = hours.filter { it.uv > 0 }
    if (light.size > 1 && light.count { it.code <= 1 } * 2 >= light.size) return words.sunny
    return if (start <= 9) words.dryDay else words.dryRest
}

fun degrees(celsius: Double, fahrenheit: Boolean): String {
    val n = Math.round(if (fahrenheit) celsius * 1.8 + 32 else celsius)
    return (if (n < 0) "−" + (-n) else n.toString()) + "°"
}

private fun dustOf(words: Words, air: List<Air>, now: Long): List<Dust> {
    val r = air.firstOrNull { it.at <= now && now < it.at + HOUR }
    fun one(name: String, value: Double?, limits: IntArray): Dust {
        val n = value?.let { Math.round(it) }
        val grade = if (n == null) -1 else limits.count { n >= it }
        val s = "$name ${n ?: "–"}"
        return Dust(s, if (grade < 0) s else "$s ${words.grades[grade]}", grade >= 2)
    }
    return listOf(one(words.pm10, r?.pm10, Limits.PM10), one(words.pm25, r?.pm25, Limits.PM25))
}

/**
 * @param hours from today on (and the hour under way), in time order
 * @param today the epoch day of [now] at the place
 */
fun look(
    place: String, words: Words, hours: List<Hour>, air: List<Air>, now: Long, today: Long,
    fahrenheit: Boolean, loaded: Long, sayHour: (Long) -> String,
): Look {
    val none = Look(place)
    val i = hours.indexOfLast { it.at <= now }
    if (i < 0) return none
    val current = hours[i]
    if (now >= current.at + HOUR) return none
    val next = hours.getOrElse(i + 1) { current }
    // the day of the advice and its hours still to come. -1: the hour began yesterday
    val hour = if (current.day < today) -1 else current.hour
    val late = hour >= minOf(Times.TOMORROW, Times.TO)
    val soon = !late && hour >= Times.FROM - 2
    val ofDay = hours.filter { it.day == today + (if (late) 1 else 0) }
    val ahead = ofDay.filter { it.at >= current.at && it.hour < Times.TO && (soon || it.hour >= Times.FROM) }
    if (ahead.isEmpty()) return none

    val felt = ahead.map { it.felt }.sorted()
    val high = felt.last()
    val low = felt.take(3).average()
    val wet = ahead.filter(::isWet)
    val kind = mainKind(wet)
    val rainy = wet.count { kindOf(it).ifEmpty { kind } != "snow" }
    val windy = ahead.any { if (it.gust == null) it.wind >= Limits.WIND else it.gust >= Limits.GUSTS }
    var step = if (low < Limits.COAT) 0 else if (low < Limits.JACKET) 1 else if (low < Limits.SWEATER) 2 else 3
    // a warm day: 1 lighter, but no T-shirt if an hour is cold
    if (high >= Limits.WARM && step < (if (felt[0] < Limits.JACKET) 2 else 3)) step++
    val raincoat = rainy >= (if (windy) 1 else minOf(Limits.RAIN_HOURS, ahead.size)) && low >= Limits.COAT && low < Limits.SWEATER
    val main = if (raincoat) "raincoat" else listOf("coat", "jacket", "sweater", "tee")[step]
    val dust = dustOf(words, air, now)
    val mask = dust.any { it.bad }
    val extras = buildList {
        if (rainy > 0 && !(windy && main == "raincoat")) add("umbrella")
        if (low < Limits.SCARF || (windy && low < Limits.WINDY_SCARF)) add("scarf")
        if (low < Limits.BEANIE) add("beanie")
        // the gas mask covers the eyes
        if (!mask && wet.isEmpty() && ahead.any { it.uv >= Limits.UV }) add("sunglasses")
    }
    val advice = words.garment(main)
    val names = mapOf(8 to words.morning, 13 to words.noon, 19 to words.evening)
    return Look(
        place = place,
        temp = degrees(current.temp + (next.temp - current.temp) * (now - current.at) / HOUR, fahrenheit),
        unit = if (fahrenheit) "F" else "C",
        advice = if (late) words.tomorrow.replace("{advice}", advice) else advice,
        note = noteOf(words, ahead, kind, windy, sayHour),
        main = main,
        extras = extras,
        snow = wet.any { kindOf(it).ifEmpty { kind } == "snow" },
        rain = rainy > 0,
        mask = mask,
        // 0 is icy, 1 is hot
        warmth = (0.1 + (felt[0] + high) / 2 * 0.029).coerceIn(0.0, 1.0),
        parts = ofDay.mapNotNull { h -> names[h.hour]?.let { Part(it, degrees(h.temp, fahrenheit)) } },
        dust = dust,
        ageHours = Math.floorDiv(now - loaded, HOUR),
    )
}
