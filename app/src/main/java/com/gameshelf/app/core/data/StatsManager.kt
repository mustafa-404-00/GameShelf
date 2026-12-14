package com.gameshelf.app.core.data

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform

data class LibraryStats(
    val total: Int,
    val byStatus: Map<GameStatus, Int>,
    val byPlatform: Map<Platform, Int>,
    val totalPlaytimeMinutes: Long,
    val averageRating: Float?,
    val topRated: List<Game>,
    val mostPlayed: List<Game>
)

object StatsManager {

    fun compute(games: List<Game>): LibraryStats {
        val rated = games.mapNotNull { it.userRating }
        return LibraryStats(
            total = games.size,
            byStatus = GameStatus.entries.associateWith { status ->
                games.count { it.status == status }
            },
            byPlatform = Platform.entries.associateWith { platform ->
                games.count { it.platform == platform }
            },
            totalPlaytimeMinutes = games.sumOf { it.totalPlaytimeMinutes },
            averageRating = if (rated.isEmpty()) null
            else (rated.sum() / rated.size),
            topRated = games
                .filter { it.userRating != null }
                .sortedByDescending { it.userRating }
                .take(5),
            mostPlayed = games
                .filter { it.totalPlaytimeMinutes > 0 }
                .sortedByDescending { it.totalPlaytimeMinutes }
                .take(5)
        )
    }
}
