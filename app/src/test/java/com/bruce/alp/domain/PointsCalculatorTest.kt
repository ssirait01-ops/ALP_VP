package com.bruce.alp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointsCalculatorTest {

    @Test
    fun startsAtPemula() {
        val info = PointsCalculator.levelInfo(0)
        assertEquals(PointLevel.PEMULA, info.level)
        assertEquals(0f, info.progress, 0.001f)
        assertEquals(200, info.nextLevelMinPoints)
    }

    @Test
    fun movesToNextLevelAtThreshold() {
        val info = PointsCalculator.levelInfo(500)
        assertEquals(PointLevel.ATLET, info.level)
        assertEquals(1000, info.nextLevelMinPoints)
        assertEquals(0f, info.progress, 0.001f)
    }

    @Test
    fun topLevelIsAlwaysFull() {
        val info = PointsCalculator.levelInfo(1_500)
        assertEquals(PointLevel.LEGENDA, info.level)
        assertEquals(null, info.nextLevelMinPoints)
        assertEquals(1f, info.progress, 0.001f)
        assertTrue(info.pointsToNext == null)
    }
}
