package com.gameshelf.app.core.model

import java.util.UUID

enum class GameStatus { PLAYING, COMPLETED, WISHLIST, PAUSED }

enum class Platform { ANDROID, PC, PS5, PS4, XBOX, SWITCH, OTHER }

enum class GameSource { MANUAL, INSTALLED_SCAN, RAWG_SEARCH, IMPORT }

data class Game(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val normalizedTitle: String = normalizeTitle(title),
    val status: GameStatus = GameStatus.WISHLIST,
    val platform: Platform = Platform.ANDROID,
    val platformLabel: String? = null,
    val packageName: String? = null,
    val rawgId: Long? = null,
    val rawgSlug: String? = null,
    val coverUrl: String? = null,
    val releaseYear: Int? = null,
    val userRating: Float? = null,
    val notes: String = "",
    val manualPlaytimeMinutes: Long = 0,
    val autoPlaytimeMinutes: Long = 0,
    val isInstalled: Boolean = false,
    val source: GameSource = GameSource.MANUAL,
    val addedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val description: String? = null,
    val genres: List<String> = emptyList(),
    val developers: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
    val metacritic: Int? = null,
    val rawgRating: Double? = null,
    val screenshots: List<String> = emptyList(),
    val lastPlayedAt: Long? = null,
    val lastSyncedAt: Long? = null
) {
    val totalPlaytimeMinutes: Long
        get() = manualPlaytimeMinutes.coerceAtLeast(0) + autoPlaytimeMinutes.coerceAtLeast(0)
}

data class PlaySession(
    val gameId: String,
    val dayEpoch: Long,
    val minutes: Long
)

/** Lowercase, punctuation removed, whitespace collapsed. Keeps letters/digits of any script. */
fun normalizeTitle(title: String): String =
    title.lowercase()
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")

fun legacyStatusToGameStatus(raw: String?): GameStatus =
    when (raw?.trim()?.lowercase()?.replace('_', ' ')?.replace(Regex("\\s+"), " ")) {
        "playing" -> GameStatus.PLAYING
        "completed", "complete", "finished" -> GameStatus.COMPLETED
        "wishlist", "wish list", "backlog" -> GameStatus.WISHLIST
        "paused", "on hold", "onhold", "dropped", "hold" -> GameStatus.PAUSED
        else -> GameStatus.WISHLIST
    }

fun legacyPlatformToPlatform(raw: String?): Platform {
    val value = raw?.trim()?.lowercase().orEmpty()
    return when {
        value.isEmpty() -> Platform.OTHER
        value == "android" -> Platform.ANDROID
        value == "pc" || value.contains("windows") -> Platform.PC
        value == "ps5" || value.contains("playstation 5") || value.contains("playstation5") -> Platform.PS5
        value == "ps4" || value.contains("playstation 4") || value.contains("playstation4") -> Platform.PS4
        value.contains("xbox") -> Platform.XBOX
        value.contains("switch") || value.contains("nintendo") -> Platform.SWITCH
        else -> Platform.OTHER
    }
}

/**
 * Dedupe: first by identical id, then by non-blank packageName, otherwise by
 * (normalizedTitle + platform). On conflict the newest updatedAt wins and takes
 * the largest manualPlaytimeMinutes of the group.
 */
fun dedupeGames(games: List<Game>): List<Game> {
    fun collapse(list: List<Game>, key: (Game) -> String): List<Game> {
        val groups = LinkedHashMap<String, MutableList<Game>>()
        for (game in list) groups.getOrPut(key(game)) { mutableListOf() }.add(game)
        return groups.values.map { group ->
            val winner = group.maxByOrNull { it.updatedAt } ?: group.first()
            winner.copy(manualPlaytimeMinutes = group.maxOf { it.manualPlaytimeMinutes })
        }
    }

    val byId = collapse(games) { it.id }
    return collapse(byId) { game ->
        val pkg = game.packageName?.trim().orEmpty()
        if (pkg.isNotEmpty()) "pkg:$pkg"
        else "title:${normalizeTitle(game.title)}|${game.platform.name}"
    }
}
