package com.motoapp.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RaceSessionTest {

    private val baseSession = RaceSession(
        id = "F1_2026_MONACO_RACE",
        eventId = "F1_2026_MONACO",
        series = Series.F1,
        sessionType = SessionType.RACE,
        scheduledUtc = Instant.parse("2026-05-24T13:00:00Z"),
        venue = "Circuit de Monaco",
        roundName = "Monaco Grand Prix",
        ianaTimezone = "Europe/Monaco",
        watchState = WatchState.UNWATCHED,
    )

    @Test
    fun `non-endurance session has empty segments by default`() {
        assertTrue(baseSession.segments.isEmpty())
    }

    @Test
    fun `endurance session watch state reflects segment resolution`() {
        val segments = listOf(
            SessionSegment("seg1", "Hours 1–6", true),
            SessionSegment("seg2", "Hours 7–12", false),
        )
        val session = baseSession.copy(
            sessionType = SessionType.ENDURANCE_RACE,
            segments = segments,
            watchState = segments.resolvedWatchState(),
        )
        assertEquals(WatchState.PARTIAL, session.watchState)
    }

    @Test
    fun `session scheduledUtc is stored as Instant`() {
        val expected = Instant.parse("2026-05-24T13:00:00Z")
        assertEquals(expected, baseSession.scheduledUtc)
    }

    @Test
    fun `sprint weekend session types are individually representable`() {
        val sprintTypes = listOf(
            SessionType.SPRINT_QUALIFYING,
            SessionType.SPRINT_RACE,
            SessionType.QUALIFYING,
            SessionType.RACE,
        )
        val sessions = sprintTypes.mapIndexed { i, type ->
            baseSession.copy(id = "F1_2026_MIAMI_$i", sessionType = type)
        }
        assertEquals(4, sessions.size)
        assertEquals(SessionType.SPRINT_QUALIFYING, sessions[0].sessionType)
        assertEquals(SessionType.RACE, sessions[3].sessionType)
    }
}
