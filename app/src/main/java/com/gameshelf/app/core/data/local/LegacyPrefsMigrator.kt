package com.gameshelf.app.core.data.local

import android.content.Context
import androidx.room.withTransaction
import com.gameshelf.app.core.data.GameStorage
import com.gameshelf.app.core.model.dedupeGames

/**
 * One-time migration of the legacy SharedPreferences JSON into Room v1.
 * The old key stays in place as a rollback copy; only the flag marks completion.
 */
class LegacyPrefsMigrator(
    context: Context,
    private val database: GameDatabase
) {
    private val appContext = context.applicationContext
    private val migrationPrefs = appContext.getSharedPreferences(
        MIGRATION_PREFS,
        Context.MODE_PRIVATE
    )

    /**
     * @return number of games newly inserted; 0 when already migrated, when there is
     * nothing to migrate, or when the legacy JSON is corrupt. On corrupt JSON nothing
     * is deleted and the flag is deliberately NOT set, so a fixed/retried migration
     * can still recover the data later.
     */
    suspend fun migrateIfNeeded(): Int {
        if (migrationPrefs.getBoolean(KEY_MIGRATED_V1, false)) return 0

        val legacy = GameStorage(appContext).readLegacyGames() ?: return 0
        if (legacy.isEmpty()) {
            setMigratedFlag()
            return 0
        }

        val deduped = dedupeGames(legacy)
        val dao = database.gameDao()
        var inserted = 0
        database.withTransaction {
            for (game in deduped) {
                // Skip rows a previous crashed attempt already inserted (same id or package).
                val existing = dao.byIdOnce(game.id)
                    ?: game.packageName?.let { dao.byPackageName(it) }
                if (existing == null) {
                    dao.insertOrReplace(GameEntity.fromGame(game))
                    inserted++
                }
            }
            // Verify every deduped game is present before flagging success;
            // a mismatch throws and rolls the whole transaction back.
            for (game in deduped) {
                val present = dao.byIdOnce(game.id)
                    ?: game.packageName?.let { dao.byPackageName(it) }
                check(present != null) { "Legacy migration verification failed for ${game.id}" }
            }
        }
        setMigratedFlag()
        return inserted
    }

    private fun setMigratedFlag() {
        migrationPrefs.edit().putBoolean(KEY_MIGRATED_V1, true).apply()
    }

    companion object {
        const val MIGRATION_PREFS = "gameshelf_migration"
        const val KEY_MIGRATED_V1 = "migrated_v1"
    }
}
