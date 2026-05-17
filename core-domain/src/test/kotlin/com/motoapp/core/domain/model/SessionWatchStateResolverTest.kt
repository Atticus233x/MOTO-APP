package com.motoapp.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionWatchStateResolverTest {

    @Test
    fun `empty segments list resolves to UNWATCHED`() {
        assertEquals(WatchState.UNWATCHED, emptyList<SessionSegment>().resolvedWatchState())
    }

    @Test
    fun `no segments watched resolves to UNWATCHED`() {
        val segments = listOf(
            SessionSegment("s1", "Hours 1–6", false),
            SessionSegment("s2", "Hours 7–12", false),
        )
        assertEquals(WatchState.UNWATCHED, segments.resolvedWatchState())
    }

    @Test
    fun `some segments watched resolves to PARTIAL`() {
        val segments = listOf(
            SessionSegment("s1", "Hours 1–6", true),
            SessionSegment("s2", "Hours 7–12", false),
        )
        assertEquals(WatchState.PARTIAL, segments.resolvedWatchState())
    }

    @Test
    fun `all segments watched resolves to WATCHED`() {
        val segments = listOf(
            SessionSegment("s1", "Hours 1–6", true),
            SessionSegment("s2", "Hours 7–12", true),
        )
        assertEquals(WatchState.WATCHED, segments.resolvedWatchState())
    }

    @Test
    fun `single unwatched segment resolves to UNWATCHED`() {
        val segments = listOf(SessionSegment("s1", "Hours 1–6", false))
        assertEquals(WatchState.UNWATCHED, segments.resolvedWatchState())
    }

    @Test
    fun `single watched segment resolves to WATCHED`() {
        val segments = listOf(SessionSegment("s1", "Hours 1–6", true))
        assertEquals(WatchState.WATCHED, segments.resolvedWatchState())
    }
}
