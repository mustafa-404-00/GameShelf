package com.gameshelf.app.core.data.local

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GamePlatform
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.GameStatus
import java.util.Locale

/**
 * Pure conversion between the legacy model (SharedPreferences JSON,
 * free-text status/platform) and the Room v1 schema.
 * No Android dependencies, so it is unit-testable on the JVM.
 */
object LegacyGameConverter {

    /** Foundation plan section 4 conversion rules, applied literally. */
    fun mapStatus(raw: String?): GameStatus =
        when (raw?.trim()?.uppercase(Locale.US)?.replace(' ', '_')) {
            "PLAYING" -> GameStatus.PLAYING
            "COMPLETED", "FINISHED" -> GameStatus.COMPLETED
            "WISHLIST", "WANT_TO_PLAY" -> GameStatus.WISHLIST
            // Not started yet.
            "BACKLOG" -> GameStatus.WISHLIST
            "PAUSED", "ON_HOLD", "DROPPED" -> GameStatus.PAUSED
            // Unknown or empty: keep the row, park it in the wishlist.
            else -> GameStatus.WISHLIST
        }

    /** Status string the current UI understands. */
    fun legacyStatusName(status: GameStatus): String = when (status) {
        GameStatus.PLAYING -> "Playing"
        GameStatus.COMPLETED -> "Completed"
        GameStatus.WISHLIST -> "Wishlist"
        GameStatus.PAUSED -> "On Hold"
    }

    fun mapPlatform(raw: String?): Pair<GamePlatform, String?> {
        val value = raw?.trim().orEmpty()
        val lower = value.lowercase(Locale.US)
        return when {
            lower.isEmpty() || lower == "android" ->
                GamePlatform.ANDROID to null
            lower == "pc" || lower == "windows" || lower == "steam" ->
                GamePlatform.PC to null
            lower.contains("ps5") || lower.contains("playstation 5") ->
                GamePlatform.PS5 to null
            lower.contains("ps4") || lower.contains("playstation 4") ->
                GamePlatform.PS4 to null
            lower.contains("xbox") ->
                GamePlatform.XBOX to null
            lower.contains("switch") || lower.contains("nintendo") ->
                GamePlatform.SWITCH to null
            // PlayStation (generic), iOS, retro, anything else: keep the
            // original label so nothing is silently lost.
            else -> GamePlatform.OTHER to value
        }
    }

    /** Platform string the current UI understands. */
    fun legacyPlatformName(entity: GameEntity): String =
        when (entity.platform) {
            GamePlatform.ANDROID.name -> "Android"
            GamePlatform.PC.name -> "PC"
            // Distinct names so a getGames/saveGames cycle can never
            // downgrade PS5/PS4 to OTHER (mapPlatform reads them back).
            GamePlatform.PS5.name -> "PS5"
            GamePlatform.PS4.name -> "PS4"
            GamePlatform.XBOX.name -> "Xbox"
            GamePlatform.SWITCH.name -> "Nintendo Switch"
            else -> entity.platformLabel?.takeIf { it.isNotBlank() }
                ?: "Other"
        }

    /** Lowercase, punctuation removed, spaces collapsed. Arabic-safe. */
    fun normalizeTitle(title: String): String =
        title.lowercase(Locale.US)
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    fun legacyToEntity(
        game: Game,
        source: GameSource,
        now: Long = System.currentTimeMillis()
    ): GameEntity {
        val status = mapStatus(game.status)
        val (platform, platformLabel) = mapPlatform(game.platform)
        val addedAt = game.addedAt.coerceAtLeast(0L)
            .takeIf { it > 0L } ?: now
        val updatedAt = maxOf(addedAt, game.lastPlayedAt)
        return GameEntity(
            id = game.id,
            title = game.title.trim(),
            normalizedTitle = normalizeTitle(game.title),
            status = status.name,
            platform = platform.name,
            platformLabel = platformLabel,
            packageName = game.packageName.trim().ifBlank { null },
            manualPlaytimeMinutes =
                game.playtimeMinutes.coerceAtLeast(0).toLong(),
            isInstalled = source == GameSource.INSTALLED_SCAN,
            source = source.name,
            addedAt = addedAt,
            updatedAt = updatedAt,
            completedAt =
                if (status == GameStatus.COMPLETED) updatedAt else null,
            lastPlayedAt = game.lastPlayedAt.takeIf { it > 0L }
        )
    }

    fun entityToLegacy(entity: GameEntity): Game {
        val totalMinutes =
            (entity.manualPlaytimeMinutes ?: 0L) +
                entity.autoPlaytimeMinutes
        return Game(
            id = entity.id,
            title = entity.title,
            platform = legacyPlatformName(entity),
            status = legacyStatusName(
                runCatching { GameStatus.valueOf(entity.status) }
                    .getOrDefault(GameStatus.WISHLIST)
            ),
            playtimeMinutes = totalMinutes
                .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
            packageName = entity.packageName ?: "",
            addedAt = entity.addedAt,
            lastPlayedAt = entity.lastPlayedAt ?: 0L
        )
    }

    /**
     * Apply legacy-field edits onto an existing row without wiping
     * metadata the legacy model does not know about (cover, RAWG
     * snapshot, rating, notes, automatic playtime).
     */
    fun mergeLegacyIntoEntity(
        existing: GameEntity,
        game: Game,
        now: Long = System.currentTimeMillis()
    ): GameEntity {
        val status = mapStatus(game.status)
        val (platform, platformLabel) = mapPlatform(game.platform)
        val totalMinutes = game.playtimeMinutes.coerceAtLeast(0).toLong()
        return existing.copy(
            title = game.title.trim(),
            normalizedTitle = normalizeTitle(game.title),
            status = status.name,
            platform = platform.name,
            platformLabel = platformLabel,
            // Blank means the user cleared it in the editor.
            packageName = game.packageName.trim().ifBlank { null },
            // The editor edits total playtime; keep the automatic part
            // intact and absorb the difference into the manual part.
            manualPlaytimeMinutes =
                (totalMinutes - existing.autoPlaytimeMinutes)
                    .coerceAtLeast(0L),
            updatedAt = now,
            completedAt = when {
                status != GameStatus.COMPLETED -> null
                existing.status == GameStatus.COMPLETED.name ->
                    existing.completedAt ?: now
                else -> now
            },
            lastPlayedAt = maxOf(
                existing.lastPlayedAt ?: 0L,
                game.lastPlayedAt
            ).takeIf { it > 0L }
        )
    }

    /**
     * De-duplicate during migration/import (plan section 6 step 4):
     * first by packageName, then by normalizedTitle + platform.
     * On conflict the newer updatedAt wins and playtime keeps the max.
     */
    fun dedupe(games: List<GameEntity>): List<GameEntity> {
        val byId = LinkedHashMap<String, GameEntity>()
        for (game in games) {
            val previous = byId[game.id]
            byId[game.id] =
                if (previous == null) game else merge(previous, game)
        }
        val byPackage = LinkedHashMap<String, GameEntity>()
        val withoutPackage = mutableListOf<GameEntity>()
        for (game in byId.values) {
            val pkg = game.packageName
            if (pkg == null) {
                withoutPackage.add(game)
            } else {
                val previous = byPackage[pkg]
                byPackage[pkg] =
                    if (previous == null) game else merge(previous, game)
            }
        }
        val byRawg = LinkedHashMap<String, GameEntity>()
        val withoutRawg = mutableListOf<GameEntity>()
        for (game in byPackage.values + withoutPackage) {
            val rawgId = game.rawgId
            if (rawgId == null) {
                withoutRawg.add(game)
            } else {
                val key = "$rawgId|${game.platform}"
                val previous = byRawg[key]
                byRawg[key] =
                    if (previous == null) game else merge(previous, game)
            }
        }
        val byTitle = LinkedHashMap<String, GameEntity>()
        for (game in byRawg.values + withoutRawg) {
            // Titles that normalize to "" never merge with each other,
            // and OTHER-platform copies keep their distinct labels.
            val key = if (game.normalizedTitle.isEmpty()) {
                "id:${game.id}"
            } else {
                "${game.normalizedTitle}|${game.platform}|" +
                    (game.platformLabel ?: "")
            }
            val previous = byTitle[key]
            byTitle[key] =
                if (previous == null) game else merge(previous, game)
        }
        return byTitle.values.sortedBy { it.addedAt }
    }

    private fun merge(a: GameEntity, b: GameEntity): GameEntity {
        val (winner, loser) =
            if (b.updatedAt >= a.updatedAt) b to a else a to b
        return winner.copy(
            packageName = winner.packageName ?: loser.packageName,
            rawgId = winner.rawgId ?: loser.rawgId,
            rawgSlug = winner.rawgSlug ?: loser.rawgSlug,
            coverUrl = winner.coverUrl ?: loser.coverUrl,
            userRating = winner.userRating ?: loser.userRating,
            notes = winner.notes.ifBlank { loser.notes },
            manualPlaytimeMinutes = maxOf(
                winner.manualPlaytimeMinutes ?: 0L,
                loser.manualPlaytimeMinutes ?: 0L
            ),
            autoPlaytimeMinutes = maxOf(
                winner.autoPlaytimeMinutes,
                loser.autoPlaytimeMinutes
            ),
            platformLabel = winner.platformLabel ?: loser.platformLabel,
            releaseYear = winner.releaseYear ?: loser.releaseYear,
            isInstalled = winner.isInstalled || loser.isInstalled,
            completedAt = winner.completedAt ?: loser.completedAt,
            description = winner.description ?: loser.description,
            genres = winner.genres.ifEmpty { loser.genres },
            developers = winner.developers.ifEmpty { loser.developers },
            publishers = winner.publishers.ifEmpty { loser.publishers },
            metacritic = winner.metacritic ?: loser.metacritic,
            rawgRating = winner.rawgRating ?: loser.rawgRating,
            screenshots = winner.screenshots.ifEmpty { loser.screenshots },
            lastSyncedAt = listOfNotNull(
                winner.lastSyncedAt, loser.lastSyncedAt
            ).maxOrNull(),
            addedAt = minOf(winner.addedAt, loser.addedAt),
            lastPlayedAt = listOfNotNull(
                winner.lastPlayedAt, loser.lastPlayedAt
            ).maxOrNull()
        )
    }
}
