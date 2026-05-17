package com.motoapp.core.domain.repository

import com.motoapp.core.domain.model.WatchState
import kotlinx.coroutines.flow.Flow

interface WatchStateRepository {
    fun getWatchStates(): Flow<Map<String, WatchState>>
    suspend fun setWatchState(sessionId: String, watchState: WatchState)
    suspend fun setSegmentWatched(sessionId: String, segmentId: String, watched: Boolean)
}
