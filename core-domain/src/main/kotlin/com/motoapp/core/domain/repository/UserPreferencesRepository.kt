package com.motoapp.core.domain.repository

import com.motoapp.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updateSeriesPriority(priority: List<String>)
    suspend fun updateDisplayTimezone(timezone: String)
}
