package com.motoapp.core.domain.model

data class UserPreferences(
    val seriesPriority: List<String> = DefaultSeriesPriority,
    val displayTimezone: String = "America/Los_Angeles",
)
