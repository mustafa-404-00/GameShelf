package com.gameshelf.app.core.data

import android.content.Context
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.legacyPlatformToPlatform
import com.gameshelf.app.core.model.legacyStatusToGameStatus
import com.gameshelf.app.core.model.normalizeTitle
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Legacy-only reader for the pre-Room SharedPreferences JSON.
 * Not a live data source anymore; only [com.gameshelf.app.core.data.local.LegacyPrefsMigrator]
 * uses it, and the old key is left untouched as a rollback copy.
 */
class GameStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * @return converted legacy games; empty list when no legacy key exists;
     * null when the stored JSON is corrupt (caller must not delete or flag anything).
     */
    fun readLegacyGames(): List<Game>? {
        val raw = prefs.getString(KEY_GAMES, null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return parseLegacyJson(raw)
    }

    companion object {
        const val PREFS_NAME = "gameshelf_data"
        const val KEY_GAMES = "games"

        /** Parses the legacy JSON array; null on corrupt JSON. Rows without a title are skipped. */
        fun parseLegacyJson(raw: String): List<Game>? = try {
            val array = JSONArray(raw)
            val games = mutableListOf<Game>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                parseLegacyGame(item)?.let { games.add(it) }
            }
            games
        } catch (_: Exception) {
            null
        }

        fun parseLegacyGame(item: JSONObject): Game? {
            val title = item.optString("title", "").trim()
            if (title.isEmpty()) return null
            val now = System.currentTimeMillis()
            val addedAt = item.optLong("addedAt", 0L).takeIf { it > 0 } ?: now
            val lastPlayedAt = item.optLong("lastPlayedAt", 0L).takeIf { it > 0 }
            return Game(
                id = item.optString("id").takeIf { it.isNotBlank() }
                    ?: UUID.randomUUID().toString(),
                title = title,
                normalizedTitle = normalizeTitle(title),
                status = legacyStatusToGameStatus(item.optString("status", "")),
                platform = legacyPlatformToPlatform(item.optString("platform", "")),
                packageName = item.optString("packageName", "").trim().takeIf { it.isNotEmpty() },
                manualPlaytimeMinutes = item.optLong("playtimeMinutes", 0L).coerceAtLeast(0),
                isInstalled = false,
                source = GameSource.IMPORT,
                addedAt = addedAt,
                updatedAt = addedAt,
                lastPlayedAt = lastPlayedAt
            )
        }
    }
}
