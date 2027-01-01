package io.github.agicict.outfit

import org.junit.Assert.assertEquals
import org.junit.Test

class RulesTest {
    /** 600 random forecasts, answered by widget.js. */
    @Test
    fun sameAnswersAsWidgetJs() {
        val (cases, mismatches, report) = checkFixtures(javaClass.getResource("/rules-fixtures.tsv")!!.readText())
        assertEquals(600, cases)
        assertEquals(report.joinToString("\n"), 0, mismatches)
    }
}
