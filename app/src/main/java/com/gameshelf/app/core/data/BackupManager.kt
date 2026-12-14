package com.gameshelf.app.core.data

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import com.gameshelf.app.core.model.PlaySession
import com.gameshelf.app.core.model.legacyPlatformToPlatform
import com.gameshelf.app.core.model.legacyStatusToGameStatus
import com.gameshelf.app.core.model.normalizeTitle
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object BackupManager {

    const val SCHEMA_VERSION = 1

    data class ImportBundle(val games: List<Game>, val sessions: List<PlaySession>)

    fun exportJson(games: List<Game>, sessions: List<PlaySession> = emptyList()): String {
        val array = JSONArray()
        games.forEach { array.put(gameToJson(it)) }
        val sessionsArray = JSONArray()
        sessions.forEach { session ->
            sessionsArray.put(JSONObject().apply {
                put("gameId", session.gameId)
                put("dayEpoch", session.dayEpoch)
                put("minutes", session.minutes)
            })
        }
        return JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("app", "GameShelf")
            put("exportedAt", System.currentTimeMillis())
            put("games", array)
            put("playSessions", sessionsArray)
        }.toString(2)
    }

    /**
     * Accepts the current schema (schemaVersion=1) and the legacy export
     * (version=1 with legacy fields). Returns null on any corruption.
     */
    fun parseImport(json: String): List<Game>? = parseImportBundle(json)?.games

    fun parseImportBundle(json: String): ImportBundle? {
        if (json.isBlank()) return null
        return try {
            val root = JSONObject(json)
            val schemaVersion = if (root.has("schemaVersion")) {
                root.optInt("schemaVersion", -1)
            } else {
                root.optInt("version", -1)
            }
            if (schemaVersion != SCHEMA_VERSION) return null
            val array = root.optJSONArray("games") ?: return null

            val games = mutableListOf<Game>()
            val seenIds = mutableSetOf<String>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: return null
                var game = parseGame(item) ?: return null
                if (game.id in seenIds) game = game.copy(id = UUID.randomUUID().toString())
                seenIds.add(game.id)
                games.add(game)
            }
            val sessions = mutableListOf<PlaySession>()
            val sessionsArray = root.optJSONArray("playSessions")
            if (sessionsArray != null) {
                for (i in 0 until sessionsArray.length()) {
                    val item = sessionsArray.optJSONObject(i) ?: continue
                    val gameId = item.optString("gameId", "")
                    val minutes = item.optLong("minutes", 0L)
                    if (gameId.isBlank() || minutes <= 0) continue
                    sessions.add(
                        PlaySession(gameId, item.optLong("dayEpoch", 0L), minutes)
                    )
                }
            }
            ImportBundle(games, sessions)
        } catch (_: Exception) {
            null
        }
    }

    private fun gameToJson(game: Game): JSONObject = JSONObject().apply {
        put("id", game.id)
        put("title", game.title)
        put("normalizedTitle", game.normalizedTitle)
        put("status", game.status.name)
        put("platform", game.platform.name)
        put("platformLabel", game.platformLabel ?: JSONObject.NULL)
        put("packageName", game.packageName ?: JSONObject.NULL)
        put("rawgId", game.rawgId ?: JSONObject.NULL)
        put("rawgSlug", game.rawgSlug ?: JSONObject.NULL)
        put("coverUrl", game.coverUrl ?: JSONObject.NULL)
        put("releaseYear", game.releaseYear ?: JSONObject.NULL)
        put("userRating", game.userRating?.toDouble() ?: JSONObject.NULL)
        put("notes", game.notes)
        put("manualPlaytimeMinutes", game.manualPlaytimeMinutes)
        put("autoPlaytimeMinutes", game.autoPlaytimeMinutes)
        put("isInstalled", game.isInstalled)
        put("source", game.source.name)
        put("addedAt", game.addedAt)
        put("updatedAt", game.updatedAt)
        put("completedAt", game.completedAt ?: JSONObject.NULL)
        put("description", game.description ?: JSONObject.NULL)
        put("genres", JSONArray(game.genres))
        put("developers", JSONArray(game.developers))
        put("publishers", JSONArray(game.publishers))
        put("metacritic", game.metacritic ?: JSONObject.NULL)
        put("rawgRating", game.rawgRating ?: JSONObject.NULL)
        put("screenshots", JSONArray(game.screenshots))
        put("lastPlayedAt", game.lastPlayedAt ?: JSONObject.NULL)
        put("lastSyncedAt", game.lastSyncedAt ?: JSONObject.NULL)
    }

    private fun parseGame(item: JSONObject): Game? {
        val title = item.optString("title", "").trim()
        if (title.isEmpty()) return null

        // Legacy rows carry playtimeMinutes and none of the new fields.
        val isLegacy = item.has("playtimeMinutes") && !item.has("manualPlaytimeMinutes")
        if (isLegacy) return GameStorage.parseLegacyGame(item)

        val now = System.currentTimeMillis()
        val addedAt = item.optLong("addedAt", 0L).takeIf { it > 0 } ?: now
        val status = parseStatus(item.optString("status", ""))
        return Game(
            id = item.optString("id").takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString(),
            title = title,
            normalizedTitle = normalizeTitle(title),
            status = status,
            platform = parsePlatform(item.optString("platform", "")),
            platformLabel = item.optNullableString("platformLabel"),
            packageName = item.optNullableString("packageName")?.takeIf { it.isNotBlank() },
            rawgId = item.optNullableLong("rawgId"),
            rawgSlug = item.optNullableString("rawgSlug"),
            coverUrl = item.optNullableString("coverUrl"),
            releaseYear = item.optNullableInt("releaseYear"),
            userRating = item.optNullableDouble("userRating")?.toFloat(),
            notes = item.optString("notes", ""),
            manualPlaytimeMinutes = item.optLong("manualPlaytimeMinutes", 0L).coerceAtLeast(0),
            autoPlaytimeMinutes = item.optLong("autoPlaytimeMinutes", 0L).coerceAtLeast(0),
            isInstalled = item.optBoolean("isInstalled", false),
            source = runCatching {
                GameSource.valueOf(item.optString("source", ""))
            }.getOrDefault(GameSource.IMPORT),
            addedAt = addedAt,
            updatedAt = item.optLong("updatedAt", 0L).takeIf { it > 0 } ?: addedAt,
            completedAt = item.optNullableLong("completedAt")
                ?.takeIf { status == GameStatus.COMPLETED },
            description = item.optNullableString("description"),
            genres = item.optStringList("genres"),
            developers = item.optStringList("developers"),
            publishers = item.optStringList("publishers"),
            metacritic = item.optNullableInt("metacritic"),
            rawgRating = item.optNullableDouble("rawgRating"),
            screenshots = item.optStringList("screenshots"),
            lastPlayedAt = item.optNullableLong("lastPlayedAt")?.takeIf { it > 0 },
            lastSyncedAt = item.optNullableLong("lastSyncedAt")?.takeIf { it > 0 }
        )
    }

    private fun parseStatus(raw: String): GameStatus =
        runCatching { GameStatus.valueOf(raw.trim().uppercase()) }
            .getOrElse { legacyStatusToGameStatus(raw) }

    private fun parsePlatform(raw: String): Platform =
        runCatching { Platform.valueOf(raw.trim().uppercase()) }
            .getOrElse { legacyPlatformToPlatform(raw) }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else optInt(key)

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key).takeIf { !it.isNaN() }

    private fun JSONObject.optStringList(key: String): List<String> {
        val array = optJSONArray(key) ?: return emptyList()
        return List(array.length()) { array.optString(it) }.filter { it.isNotEmpty() }
    }
}
