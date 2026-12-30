package com.umadnan.alkhayta

import com.umadnan.alkhayta.domain.engine.PatternMathEngine
import com.umadnan.alkhayta.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class PatternMathEngineTest {

    @Test
    fun all_13_pattern_types_calculate_without_crash() {
        val m = BodyMeasurements()
        for (type in PatternType.entries) {
            val res = PatternMathEngine.calculate(type, m)
            assertTrue("Result must be valid for ${type.name}", res.isValid)
            assertTrue("Metrics must not be empty for ${type.name}", res.metrics.isNotEmpty())
            assertTrue("Fabric meters must be > 0 for ${type.name}", res.recommendedFabricMeters > 0.0)
        }
    }

    @Test
    fun full_circle_skirt_radius_formula_is_accurate() {
        val m = BodyMeasurements(waistCm = 76.0, easeLevel = EaseLevel.STANDARD)
        val res = PatternMathEngine.calculate(PatternType.SKIRT_FULL_CIRCLE, m)
        val expectedRadius = (76.0 + 3.0) / (2.0 * Math.PI)
        assertEquals(expectedRadius, res.canvasPoints.radiusCm, 0.2)
    }

    @Test
    fun invalid_measurements_trigger_validation_warnings() {
        val bad = BodyMeasurements(bustCm = 20.0, waistCm = 200.0)
        val res = PatternMathEngine.calculate(PatternType.BASIC_BODICE, bad)
        assertFalse(res.isValid)
        assertTrue(res.warnings.isNotEmpty())
    }
}