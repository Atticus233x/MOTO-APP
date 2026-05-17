package com.motoapp.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultSeriesPriorityTest {

    @Test
    fun `default priority contains exactly ten series`() {
        assertEquals(10, DefaultSeriesPriority.size)
    }

    @Test
    fun `default priority contains all known series identifiers`() {
        assertTrue(DefaultSeriesPriority.containsAll(Series.all))
    }

    @Test
    fun `F1 is highest priority`() {
        assertEquals(Series.F1, DefaultSeriesPriority.first())
    }

    @Test
    fun `NASCAR is lowest priority`() {
        assertEquals(Series.NASCAR, DefaultSeriesPriority.last())
    }

    @Test
    fun `MotoGP is second priority`() {
        assertEquals(Series.MOTOGP, DefaultSeriesPriority[1])
    }

    @Test
    fun `WEC is third priority`() {
        assertEquals(Series.WEC, DefaultSeriesPriority[2])
    }

    @Test
    fun `default priority has no duplicates`() {
        assertEquals(DefaultSeriesPriority.size, DefaultSeriesPriority.toSet().size)
    }

    @Test
    fun `UserPreferences defaults to DefaultSeriesPriority`() {
        val prefs = UserPreferences()
        assertEquals(DefaultSeriesPriority, prefs.seriesPriority)
    }

    @Test
    fun `UserPreferences defaults to Los Angeles timezone`() {
        val prefs = UserPreferences()
        assertEquals("America/Los_Angeles", prefs.displayTimezone)
    }
}
