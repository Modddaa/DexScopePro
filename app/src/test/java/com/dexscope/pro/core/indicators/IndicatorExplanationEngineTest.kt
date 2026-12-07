package com.dexscope.pro.core.indicators

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicatorExplanationEngineTest {
    @Test
    fun secretWithMultipleLocationsGetsMeaningfulRiskScore() {
        val record = IndicatorRecord(
            value = "api_key",
            kind = IndicatorKind.SECRET,
            severity = Severity.HIGH,
            locations = listOf(
                IndicatorLocation("classes.dex", "A", "one"),
                IndicatorLocation("classes.dex", "B", "two")
            )
        )
        val explanation = IndicatorExplanationEngine.explain(record)
        assertEquals("نمط قد يكون حساسًا", explanation.title)
        assertTrue(explanation.meaning.contains("مفتاح"))
        assertEquals(78, explanation.riskScore)
    }
}
