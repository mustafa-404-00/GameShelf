
package com.gameshelf.app

data class GamingPlatform(
    val id: String,
    val name: String,
    val category: String,
    val description: String
)

object PlatformManager {

    private val platforms = listOf(
        GamingPlatform(
            id = "android",
            name = "Android",
            category = "Mobile",
            description = "Android mobile games"
        ),
        GamingPlatform(
            id = "ios",
            name = "iOS",
            category = "Mobile",
            description = "iPhone and iPad games"
        ),
        GamingPlatform(
            id = "pc",
            name = "PC",
            category = "Computer",
            description = "Windows and Linux games"
        ),
        GamingPlatform(
            id = "steam",
            name = "Steam",
            category = "Computer",
            description = "Steam library"
        ),
        GamingPlatform(
            id = "playstation",
            name = "PlayStation",
            category = "Console",
            description = "PlayStation consoles"
        ),
        GamingPlatform(
            id = "xbox",
            name = "Xbox",
            category = "Console",
            description = "Xbox consoles"
        ),
        GamingPlatform(
            id = "switch",
            name = "Nintendo Switch",
            category = "Console",
            description = "Nintendo Switch games"
        ),
        GamingPlatform(
            id = "other",
            name = "Other",
            category = "Other",
            description = "Other gaming platforms"
        )
    )

    fun getAll(): List<GamingPlatform> {
        return platforms
    }

    fun getNames(): List<String> {
        return platforms.map { it.name }
    }

    fun find(name: String): GamingPlatform? {
        val searchName = name.trim()

        return platforms.firstOrNull {
            it.name.equals(searchName, ignoreCase = true) ||
            it.id.equals(searchName, ignoreCase = true)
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
            it.platform.equals(platform.trim(), ignoreCase = true)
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
