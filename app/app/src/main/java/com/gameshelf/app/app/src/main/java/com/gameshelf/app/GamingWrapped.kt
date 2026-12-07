package com.gameshelf.app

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

        val stats = StatsManager.calculate(games)

        val mostPlayed = games.maxByOrNull {
            it.playtimeMinutes
        }

        val completed = games.count {
            it.status.equals("Completed", true)
        }

        val favoritePlatform = stats.platformCounts
            .maxByOrNull { it.value }
            ?.key
            ?: "None"

        val achievements = mutableListOf<String>()

        if (games.isNotEmpty()) {
            achievements.add("Your gaming collection has started!")
        }

        if (completed >= 1) {
            achievements.add("First game completed!")
        }

        if (completed >= 5) {
            achievements.add("Completionist: 5 games completed!")
        }

        if (games.size >= 10) {
            achievements.add("Collector: 10 games in your library!")
        }

        if (stats.totalPlaytimeMinutes >= 600) {
            achievements.add("Dedicated Gamer: 10+ hours played!")
        }

        if (stats.totalPlaytimeMinutes >= 3000) {
            achievements.add("Gaming Enthusiast: 50+ hours played!")
        }

        if (games.any { it.platform.equals("PlayStation", true) }) {
            achievements.add("PlayStation player!")
        }

        if (games.any { it.platform.equals("PC", true) }) {
            achievements.add("PC gaming detected!")
        }

        if (games.any { it.platform.equals("Xbox", true) }) {
            achievements.add("Xbox gaming detected!")
        }

        return GamingWrappedReport(
            title = "Your Gaming Wrapped",
            totalGames = stats.totalGames,
            completedGames = stats.completedGames,
            totalPlaytimeMinutes = stats.totalPlaytimeMinutes,
            favoritePlatform = favoritePlatform,
            mostPlayedGame = mostPlayed?.title ?: "No games yet",
            longestSessionGame = mostPlayed?.title ?: "No games yet",
            completionPercentage = StatsManager.getCompletionPercentage(stats),
            achievements = achievements
        )
    }

    fun getSummary(report: GamingWrappedReport): String {

        return buildString {
            appendLine(report.title)
            appendLine()
            appendLine("Games: ${report.totalGames}")
            appendLine("Completed: ${report.completedGames}")
            appendLine(
                "Playtime: ${
                    StatsManager.formatPlaytime(
                        report.totalPlaytimeMinutes
                    )
                }"
            )
            appendLine("Favorite platform: ${report.favoritePlatform}")
            appendLine("Most played game: ${report.mostPlayedGame}")
            appendLine("Completion: ${report.completionPercentage}%")
            appendLine()
            appendLine("Achievements:")

            if (report.achievements.isEmpty()) {
                appendLine("No achievements yet.")
            } else {
                report.achievements.forEach {
                    appendLine("- $it")
                }
            }
        }
    }
}
