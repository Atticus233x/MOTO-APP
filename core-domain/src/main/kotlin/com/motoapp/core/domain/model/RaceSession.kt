package com.motoapp.core.domain.model

import java.time.Instant

data class RaceSession(
    val id: String,
    val eventId: String,
    val series: String,
    val sessionType: SessionType,
    val scheduledUtc: Instant,
    val venue: String,
    val roundName: String,
    val ianaTimezone: String,
    val watchState: WatchState,
    val segments: List<SessionSegment> = emptyList(),
)
