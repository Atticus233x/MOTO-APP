package com.motoapp.core.domain.model

data class RaceEvent(
    val id: String,
    val series: String,
    val roundName: String,
    val venue: String,
    val ianaTimezone: String,
    val sessions: List<RaceSession>,
)
