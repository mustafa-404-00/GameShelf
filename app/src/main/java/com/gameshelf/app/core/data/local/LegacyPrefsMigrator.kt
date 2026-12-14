package com.gameshelf.app.core.data.local

import android.content.Context
import android.util.Log
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * One-time, safe migration from the legacy SharedPreferences JSON
 * ("gameshelf_data" / "games") into Room v1. Plan section 6:
 *
 * - Everything is inserted in one transaction and the inserted row
 *   count is verified; on any mismatch the transaction rolls back
 *   and the legacy data is untouched.
 * - The migrated flag lives in a separate prefs file and is set
 *   only after verified success.
 * - The legacy key is kept for a full release as a rollback copy.
 * - Corrupt legacy JSON deletes nothing: the error is logged, the
 *   app continues with an empty database, and the legacy copy stays
 *   available for manual recovery/export.
 */
class LegacyPrefsMigrator(
    context: Context,
    private val database: GameDatabase
) {
    private val appContext = context.applicationContext

    fun migrateIfNeeded() {
        val flagPrefs = appContext.getSharedPreferences(
            FLAG_PREFS, Context.MODE_PRIVATE
        )
        if (flagPrefs.getBoolean(KEY_MIGRATED_V1, false)) return

        try {
            val legacyPrefs = appContext.getSharedPreferences(
                LEGACY_PREFS, Context.MODE_PRIVATE
            )
            val saved = legacyPrefs.getString(KEY_GAMES, null)
            if (saved.isNullOrBlank()) {
                markMigrated(flagPrefs)
                return
            }

            val array = JSONArray(saved)
            val entities = mutableListOf<GameEntity>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val game = parseLegacyGame(item) ?: continue
                entities.add(
                    LegacyGameConverter.legacyToEntity(
                        game, GameSource.IMPORT
                    )
                )
            }
            val deduped = LegacyGameConverter.dedupe(entities)

            database.runInTransaction {
                val dao = database.gameDao()
                if (deduped.isNotEmpty()) {
                    dao.insertAllIgnore(deduped)
                    val inserted = dao.countByIds(deduped.map { it.id })
                    check(inserted == deduped.size) {
                        "Migration verification failed: " +
                            "$inserted of ${deduped.size} rows present"
                    }
                }
            }
            markMigrated(flagPrefs)
            Log.i(TAG, "Migrated ${deduped.size} games to Room v1")
        } catch (e: Exception) {
            // Keep the legacy data exactly as it is; retry next launch.
            Log.e(TAG, "Legacy migration failed, keeping legacy data", e)
        }
    }

    private fun markMigrated(
        flagPrefs: android.content.SharedPreferences
    ) {
        // commit(), not apply(): process death before an async flush
        // would re-run migration over the user's newer edits.
        flagPrefs.edit().putBoolean(KEY_MIGRATED_V1, true).commit()
    }

    /** Same parsing rules the legacy GameStorage used. */
    private fun parseLegacyGame(item: JSONObject): Game? {
        val title = item.optString("title", "").trim()
        if (title.isEmpty()) return null
        return Game(
            id = item.optString("id")
                .takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString(),
            title = title,
            platform = item.optString("platform", "Android")
                .ifBlank { "Android" },
            status = item.optString("status", "Playing")
                .ifBlank { "Playing" },
            playtimeMinutes = item.optInt("playtimeMinutes", 0)
                .coerceAtLeast(0),
            packageName = item.optString("packageName", ""),
            addedAt = item.optLong("addedAt", System.currentTimeMillis())
                .coerceAtLeast(0L),
            lastPlayedAt = item.optLong("lastPlayedAt", 0L)
                .coerceAtLeast(0L)
        )
    }

    companion object {
        private const val TAG = "LegacyPrefsMigrator"
        private const val LEGACY_PREFS = "gameshelf_data"
        private const val KEY_GAMES = "games"
        private const val FLAG_PREFS = "gameshelf_migration"
        private const val KEY_MIGRATED_V1 = "migrated_v1"
    }
}
