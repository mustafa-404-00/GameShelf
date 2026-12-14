package com.gameshelf.app.core.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import com.gameshelf.app.core.model.PlaySession
import org.json.JSONArray

@Entity(
    tableName = "games",
    indices = [
        Index(value = ["packageName"], unique = true),
        Index(value = ["rawgId", "platform"], unique = true),
        Index(value = ["status"]),
        Index(value = ["platform"]),
        Index(value = ["normalizedTitle"])
    ]
)
data class GameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val normalizedTitle: String,
    val status: GameStatus,
    val platform: Platform,
    val platformLabel: String?,
    val packageName: String?,
    val rawgId: Long?,
    val rawgSlug: String?,
    val coverUrl: String?,
    val releaseYear: Int?,
    val userRating: Float?,
    val notes: String,
    val manualPlaytimeMinutes: Long,
    val autoPlaytimeMinutes: Long,
    val isInstalled: Boolean,
    val source: GameSource,
    val addedAt: Long,
    val updatedAt: Long,
    val completedAt: Long?,
    val description: String?,
    val genres: List<String>,
    val developers: List<String>,
    val publishers: List<String>,
    val metacritic: Int?,
    val rawgRating: Double?,
    val screenshots: List<String>,
    val lastPlayedAt: Long?,
    val lastSyncedAt: Long?
) {
    fun toGame(): Game = Game(
        id = id,
        title = title,
        normalizedTitle = normalizedTitle,
        status = status,
        platform = platform,
        platformLabel = platformLabel,
        packageName = packageName,
        rawgId = rawgId,
        rawgSlug = rawgSlug,
        coverUrl = coverUrl,
        releaseYear = releaseYear,
        userRating = userRating,
        notes = notes,
        manualPlaytimeMinutes = manualPlaytimeMinutes,
        autoPlaytimeMinutes = autoPlaytimeMinutes,
        isInstalled = isInstalled,
        source = source,
        addedAt = addedAt,
        updatedAt = updatedAt,
        completedAt = completedAt,
        description = description,
        genres = genres,
        developers = developers,
        publishers = publishers,
        metacritic = metacritic,
        rawgRating = rawgRating,
        screenshots = screenshots,
        lastPlayedAt = lastPlayedAt,
        lastSyncedAt = lastSyncedAt
    )

    companion object {
        fun fromGame(game: Game): GameEntity = GameEntity(
            id = game.id,
            title = game.title,
            normalizedTitle = game.normalizedTitle,
            status = game.status,
            platform = game.platform,
            platformLabel = game.platformLabel,
            packageName = game.packageName?.takeIf { it.isNotBlank() },
            rawgId = game.rawgId,
            rawgSlug = game.rawgSlug,
            coverUrl = game.coverUrl,
            releaseYear = game.releaseYear,
            userRating = game.userRating,
            notes = game.notes,
            manualPlaytimeMinutes = game.manualPlaytimeMinutes.coerceAtLeast(0),
            autoPlaytimeMinutes = game.autoPlaytimeMinutes.coerceAtLeast(0),
            isInstalled = game.isInstalled,
            source = game.source,
            addedAt = game.addedAt,
            updatedAt = game.updatedAt,
            completedAt = game.completedAt,
            description = game.description,
            genres = game.genres,
            developers = game.developers,
            publishers = game.publishers,
            metacritic = game.metacritic,
            rawgRating = game.rawgRating,
            screenshots = game.screenshots,
            lastPlayedAt = game.lastPlayedAt,
            lastSyncedAt = game.lastSyncedAt
        )
    }
}

@Entity(tableName = "play_sessions", primaryKeys = ["gameId", "dayEpoch"])
data class PlaySessionEntity(
    val gameId: String,
    val dayEpoch: Long,
    val minutes: Long
) {
    fun toPlaySession(): PlaySession = PlaySession(gameId, dayEpoch, minutes)
}

class GameConverters {
    @TypeConverter fun statusToString(value: GameStatus): String = value.name
    @TypeConverter fun stringToStatus(value: String): GameStatus =
        runCatching { GameStatus.valueOf(value) }.getOrDefault(GameStatus.WISHLIST)

    @TypeConverter fun platformToString(value: Platform): String = value.name
    @TypeConverter fun stringToPlatform(value: String): Platform =
        runCatching { Platform.valueOf(value) }.getOrDefault(Platform.OTHER)

    @TypeConverter fun sourceToString(value: GameSource): String = value.name
    @TypeConverter fun stringToSource(value: String): GameSource =
        runCatching { GameSource.valueOf(value) }.getOrDefault(GameSource.MANUAL)

    @TypeConverter
    fun stringListToJson(value: List<String>): String =
        JSONArray().apply { value.forEach { put(it) } }.toString()

    @TypeConverter
    fun jsonToStringList(value: String): List<String> = try {
        val array = JSONArray(value)
        List(array.length()) { array.optString(it) }.filter { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyList()
    }
}
