package com.motoapp.core.domain.model

fun List<SessionSegment>.resolvedWatchState(): WatchState = when {
    isEmpty() -> WatchState.UNWATCHED
    all { it.watched } -> WatchState.WATCHED
    any { it.watched } -> WatchState.PARTIAL
    else -> WatchState.UNWATCHED
}
