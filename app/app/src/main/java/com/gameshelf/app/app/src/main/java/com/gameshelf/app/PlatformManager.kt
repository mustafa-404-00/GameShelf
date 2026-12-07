
package com.gameshelf.app

data class GamingPlatform(
    val id: String,
    val name: String,
    val category: String,
    val description: String
)

object PlatformManager {

    val platforms = listOf(
        GamingPlatform("android", "Android", "Mobile", "Android mobile games"),
        GamingPlatform("ios", "iOS", "Mobile", "iPhone and iPad games"),
        GamingPlatform("pc", "PC", "Computer", "Windows and Linux games"),
        GamingPlatform("steam", "Steam", "Computer", "Steam library"),
        GamingPlatform("playstation", "PlayStation", "Console", "PlayStation consoles"),
        GamingPlatform("xbox", "Xbox", "Console", "Xbox consoles"),
        GamingPlatform("switch", "Nintendo Switch", "Console", "Nintendo Switch games"),
        GamingPlatform("other", "Other", "Other", "Other gaming platforms")
    )

    fun getAll(): List<GamingPlatform> = platforms

    fun getNames(): List<String> = platforms.map { it.name }

    fun find(name: String): GamingPlatform? {
        return platforms.firstOrNull {
            it.name.equals(name.trim(), ignoreCase = true) ||
            it.id.equals(name.trim(), ignoreCase = true)
        }
    }

    fun filterGames(
        games: List<Game>,
        platform: String
    ): List<Game> {
        if (platform.equals("All", ignoreCase = true)) {
            return games
        }

        return games.filter {
            it.platform.equals(platform, ignoreCase = true)
        }
    }

    fun countGames(
        games: List<Game>,
        platform: String
    ): Int {
        return filterGames(games, platform).size
    }

    fun groupGames(
        games: List<Game>
    ): Map<String, List<Game>> {
        return games.groupBy { it.platform }
    }
}
