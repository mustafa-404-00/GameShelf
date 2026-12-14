package com.gameshelf.app.core.data

import com.gameshelf.app.core.model.Game

data class GamingWrappedReport(
    val title: String,
    val totalGames: Int,
    val completedGames: Int,
    val totalPlaytimeMinutes: Int,
    val favoritePlatform: String,
    val mostPlayedGame: String,
    val longestSessionGame: String,
    val completionPercentage: Int,
    val achievements: List<String>
)

object GamingWrapped {

    fun generate(games: List<Game>): GamingWrappedReport {
        val totalGames = games.size
        val completed = games.count {
            it.status.equals("Completed", ignoreCase = true)
        }

        val totalPlaytime = games.sumOf {
            it.playtimeMinutes.coerceAtLeast(0)
        }

        val favoritePlatform = games
            .groupingBy { it.platform }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "None"

        val mostPlayed = games.maxByOrNull {
            it.playtimeMinutes
        }?.title ?: "None"

        val longestSession = mostPlayed

        val percentage = if (totalGames == 0) {
            0
        } else {
            (completed * 100) / totalGames
        }

        val achievements = buildList {
            if (totalGames >= 1) add("First game added")
            if (totalGames >= 10) add("Collector: 10 games")
            if (totalGames >= 25) add("Gaming enthusiast: 25 games")
            if (completed >= 1) add("First game completed")
            if (completed >= 10) add("Completionist: 10 games completed")
            if (totalPlaytime >= 60) add("One hour of gaming")
            if (totalPlaytime >= 600) add("10 hours of gaming")
            if (totalPlaytime >= 3000) add("50 hours of gaming")
        }

        return GamingWrappedReport(
            title = "Your Gaming Wrapped",
            totalGames = totalGames,
            completedGames = completed,
            totalPlaytimeMinutes = totalPlaytime,
            favoritePlatform = favoritePlatform,
            mostPlayedGame = mostPlayed,
            longestSessionGame = longestSession,
            completionPercentage = percentage,
            achievements = achievements
        )
    }

    fun getSummary(report: GamingWrappedReport): String {
        return buildString {
            appendLine(report.title)
            appendLine("Total Games: ${report.totalGames}")
            appendLine("Completed: ${report.completedGames}")
            appendLine(
                "Playtime: ${StatsManager.formatPlaytime(report.totalPlaytimeMinutes)}"
            )
            appendLine("Favorite Platform: ${report.favoritePlatform}")
            appendLine("Most Played: ${report.mostPlayedGame}")
            appendLine("Completion: ${report.completionPercentage}%")
        }
    }
}
