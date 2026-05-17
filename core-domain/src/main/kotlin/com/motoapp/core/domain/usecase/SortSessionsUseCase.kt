package com.motoapp.core.domain.usecase

import com.motoapp.core.domain.model.RaceSession
import com.motoapp.core.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SortSessionsUseCase(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(sessions: Flow<List<RaceSession>>): Flow<List<RaceSession>> =
        userPreferencesRepository.getUserPreferences()
            .combine(sessions) { prefs, sessionList ->
                val priority = prefs.seriesPriority
                sessionList.sortedWith(
                    compareBy<RaceSession> { it.scheduledUtc }
                        .thenBy { priority.indexOf(it.series).let { i -> if (i >= 0) i else Int.MAX_VALUE } }
                )
            }
}
