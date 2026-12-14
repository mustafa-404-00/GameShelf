package com.gameshelf.app.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import org.json.JSONArray

/**
 * Room v1 schema (foundation plan sections 6 + 13).
 * One row per game copy on one platform: the same title on two
 * platforms is two rows sharing a rawgId, because status and
 * rating differ per platform.
 */
@Entity(
    tableName = "games",
    indices = [
        Index(value = ["normalizedTitle"]),
        Index(value = ["status"]),
        Index(value = ["platform"]),
        // SQLite allows repeated NULLs, so manual entries without a
        // package name never collide.
        Index(value = ["packageName"], unique = true),
        Index(value = ["rawgId", "platform"], unique = true)
    ]
)
data class GameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val normalizedTitle: String,
    /** GameStatus name. */
    val status: String,
    /** GamePlatform name. */
    val platform: String,
    /** Free label for OTHER / retro platforms only. */
    val platformLabel: String? = null,
    val packageName: String? = null,
    val rawgId: Long? = null,
    val rawgSlug: String? = null,
    val coverUrl: String? = null,
    val releaseYear: Int? = null,
    /** 0.5..5.0 in half steps; null = unrated. */
    val userRating: Float? = null,
    val notes: String = "",
    val manualPlaytimeMinutes: Long? = null,
    val isInstalled: Boolean = false,
    /** GameSource name. */
    val source: String,
    val addedAt: Long,
    val updatedAt: Long,
    val completedAt: Long? = null,
    // Details-page snapshot (filled by the RAWG step, shown offline).
    val description: String? = null,
    val genres: List<String> = emptyList(),
    val developers: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
    val metacritic: Int? = null,
    val rawgRating: Double? = null,
    val screenshots: List<String> = emptyList(),
    // Automatic playtime sync (Android installed games only).
    val autoPlaytimeMinutes: Long = 0L,
    val lastPlayedAt: Long? = null,
    val lastSyncedAt: Long? = null
)

/** Daily playtime totals; feeds stats today/week and Wrapped later. */
@Entity(
    tableName = "play_sessions",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["gameId"]),
        Index(value = ["gameId", "day"], unique = true)
    ]
)
data class PlaySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameId: String,
    /** Local day, yyyy-MM-dd. */
    val day: String,
    val minutes: Long
)

class GameConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String =
        JSONArray(value).toString()

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(value)
            List(array.length()) { array.optString(it) }
                .filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
