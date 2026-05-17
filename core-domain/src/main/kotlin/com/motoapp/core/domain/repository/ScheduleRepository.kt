package com.motoapp.core.domain.repository

import com.motoapp.core.domain.model.RaceEvent
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun getEvents(): Flow<List<RaceEvent>>
    suspend fun refreshSchedule()
}
