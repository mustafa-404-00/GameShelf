package com.gameshelf.app.core.data

import com.gameshelf.app.core.model.Game
data class GamingStats(
    val totalGames: Int = 0,
    val playingGames: Int = 0,
    val completedGames: Int = 0,
    val backlogGames: Int = 0,
    val wishlistGames: Int = 0,
    val onHoldGames: Int = 0,
    val totalPlaytimeMinutes: Int = 0,
    val averagePlaytimeMinutes: Int = 0,
    val platformCounts: Map<String, Int> = emptyMap()
)

object StatsManager {

    fun calculate(games: List<Game>): GamingStats {

        val totalGames = games.size

        val playing = games.count {
            it.status.equals("Playing", true)
        }

        val completed = games.count {
            it.status.equals("Completed", true)
        }

        val backlog = games.count {
            it.status.equals("Backlog", true)
        }

        val wishlist = games.count {
            it.status.equals("Wishlist", true)
        }

        val onHold = games.count {
            it.status.equals("On Hold", true)
        }

        val totalMinutes = games.sumOf {
            it.playtimeMinutes.coerceAtLeast(0)
        }

        val averageMinutes = if (totalGames > 0) {
            totalMinutes / totalGames
        } else {
            0
        }

        val platformCounts = games
            .groupingBy { it.platform }
            .eachCount()

        return GamingStats(
            totalGames = totalGames,
            playingGames = playing,
            completedGames = completed,
            backlogGames = backlog,
            wishlistGames = wishlist,
            onHoldGames = onHold,
            totalPlaytimeMinutes = totalMinutes,
            averagePlaytimeMinutes = averageMinutes,
            platformCounts = platformCounts
        )
    }

    fun formatPlaytime(minutes: Int): String {

        val safeMinutes = minutes.coerceAtLeast(0)

        val days = safeMinutes / 1440
        val hours = (safeMinutes % 1440) / 60
        val remainingMinutes = safeMinutes % 60

        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${remainingMinutes}m"
            else -> "${remainingMinutes}m"
        }
    }

    fun getCompletionPercentage(stats: GamingStats): Int {

        if (stats.totalGames == 0) return 0

        return (
            stats.completedGames * 100 / stats.totalGames
        ).coerceIn(0, 100)
    }

    fun getMostUsedPlatform(stats: GamingStats): String {

        return stats.platformCounts
            .maxByOrNull { it.value }
            ?.key
            ?: "None"
    }

    fun getStatusCount(
        games: List<Game>,
        status: String
    ): Int {
        return games.count {
            it.status.equals(status, true)
        }
    }

    fun getPlatformCount(
        games: List<Game>,
        platform: String
    ): Int {
        return games.count {
            it.platform.equals(platform, true)
        }
    }
}
