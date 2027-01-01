// Compares the Kotlin rules with what widget.js answered (see android/tools/make-fixtures.js).
package io.github.agicict.outfit

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Returns "cases, mismatches, what differed". */
fun checkFixtures(text: String): Triple<Int, Int, List<String>> {
    val time = DateTimeFormatter.ofPattern("HH:mm", Locale.US).withZone(ZoneId.of("Asia/Seoul"))
    var cases = 0
    var bad = 0
    val report = mutableListOf<String>()
    var head = listOf<String>()
    val hours = mutableListOf<Hour>()
    val air = mutableListOf<Air>()
    fun num(s: String) = if (s == "null" || s.isEmpty()) null else s.toDouble()
    for (line in text.lineSequence()) {
        val f = line.split('\t')
        when (f[0]) {
            "CASE" -> { head = f; hours.clear(); air.clear() }
            "H" -> hours += Hour(f[1].toLong(), f[2].toLong(), f[3].toInt(), f[4].toDouble(), f[5].toDouble(), num(f[6]), f[7].toInt(), f[8].toDouble(), num(f[9]), f[10].toDouble())
            "A" -> air += Air(f[1].toLong(), num(f[2]), num(f[3]))
            "E" -> {
                cases++
                val now = head[2].toLong()
                val d = look("서울", Words.KO, hours, air, now, head[3].toLong(), head[4] == "1", now) { time.format(Instant.ofEpochMilli(it)) }
                fun bit(b: Boolean) = if (b) "1" else "0"
                val got = listOf(
                    d.main, d.temp, d.advice, d.note, d.extras.joinToString(","), bit(d.snow), bit(d.rain), bit(d.mask),
                    String.format(Locale.US, "%.6f", d.warmth), d.parts.joinToString(",") { "${it.name} ${it.temp}" },
                    d.dust.joinToString(",") { it.full + if (it.bad) "!" else "" },
                )
                val want = f.drop(1)
                if (got != want) {
                    bad++
                    if (report.size < 8) report += "case ${head[1]}\n  want $want\n  got  $got"
                }
            }
        }
    }
    return Triple(cases, bad, report)
}
