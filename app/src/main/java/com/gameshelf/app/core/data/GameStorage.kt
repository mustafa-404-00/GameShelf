package com.gameshelf.app.core.data

import android.content.Context
import com.gameshelf.app.core.data.local.GameDatabase
import com.gameshelf.app.core.data.local.GameEntity
import com.gameshelf.app.core.data.local.LegacyGameConverter
import com.gameshelf.app.core.data.local.LegacyPrefsMigrator
import com.gameshelf.app.core.data.local.PlaySessionEntity
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameSource
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Step 2: storage now lives in Room v1. This class keeps the exact
 * synchronous API the current screens already use, so behavior does
 * not change while the data layer moves underneath. The first
 * creation runs the safe legacy migration (legacy JSON is kept as a
 * rollback copy). Screens migrate to GameRepository + ViewModels in
 * plan steps 3-4, after which this facade shrinks away.
 *
 * Writes are diffs, never delete-all + re-insert: play_sessions
 * cascade on game deletion, so wiping rows would erase history.
 * Unique-index conflicts (packageName, rawgId+platform) merge into
 * the owning row instead of REPLACE-deleting it.
 */
class GameStorage(context: Context) {

    private val database = GameDatabase.getInstance(context)
    private val dao = database.gameDao()

    init {
        LegacyPrefsMigrator(context, database).migrateIfNeeded()
    }

    fun getGames(): List<Game> =
        dao.getAll().map { LegacyGameConverter.entityToLegacy(it) }

    fun saveGames(games: List<Game>) {
        val valid = games.filter { it.title.isNotBlank() }
        database.runInTransaction {
            val existing = dao.getAll()
            val existingById = existing.associateBy { it.id }
            val keepIds = valid.map { it.id }.toSet()
            // Delete only rows the caller actually removed.
            existing.filter { it.id !in keepIds }
                .forEach { dao.deleteById(it.id) }
            valid.forEach { game -> upsertLegacy(game, existingById) }
        }
    }

    fun addGame(game: Game) {
        if (game.title.isBlank()) return
        database.runInTransaction {
            upsertLegacy(game, dao.getAll().associateBy { it.id })
        }
    }

    fun updateGame(updatedGame: Game) {
        if (updatedGame.title.isBlank()) return
        database.runInTransaction {
            upsertLegacy(updatedGame, dao.getAll().associateBy { it.id })
        }
    }

    /**
     * Insert or update one legacy game. If its packageName (or
     * rawgId+platform) already belongs to a different row, the edit
     * merges into that row and keeps its id and history, instead of
     * silently deleting it via a REPLACE conflict.
     */
    private fun upsertLegacy(
        game: Game,
        existingById: Map<String, GameEntity>
    ) {
        val current = dao.getAll()
        val packageName = game.packageName.trim().ifBlank { null }
        val conflict = current.firstOrNull { row ->
            row.id != game.id && packageName != null &&
                row.packageName == packageName
        }
        if (conflict != null) {
            dao.insert(
                LegacyGameConverter.mergeLegacyIntoEntity(conflict, game)
            )
            if (existingById.containsKey(game.id)) {
                dao.deleteById(game.id)
            }
            return
        }
        val existing = existingById[game.id]
        val entity = if (existing != null) {
            LegacyGameConverter.mergeLegacyIntoEntity(existing, game)
        } else {
            LegacyGameConverter.legacyToEntity(game, sourceFor(game))
        }
        val rawgConflict = current.firstOrNull { row ->
            row.id != entity.id && entity.rawgId != null &&
                row.rawgId == entity.rawgId &&
                row.platform == entity.platform
        }
        if (rawgConflict != null) {
            dao.insert(
                LegacyGameConverter.mergeLegacyIntoEntity(
                    rawgConflict, game
                )
            )
            if (existing != null) dao.deleteById(entity.id)
            return
        }
        dao.insert(entity)
    }

    fun deleteGame(id: String) {
        dao.deleteById(id)
    }

    fun getGame(id: String): Game? =
        dao.getById(id)?.let { LegacyGameConverter.entityToLegacy(it) }

    /**
     * Automatic playtime (usage sync): added to the automatic total,
     * stamped as last played, and recorded in today's PlaySession.
     */
    fun addPlaytime(id: String, minutes: Int) {
        if (minutes <= 0) return
        val now = System.currentTimeMillis()
        database.runInTransaction {
            val entity = dao.getById(id) ?: return@runInTransaction
            dao.update(
                entity.copy(
                    autoPlaytimeMinutes =
                        entity.autoPlaytimeMinutes + minutes,
                    lastPlayedAt = now,
                    lastSyncedAt = now,
                    updatedAt = now
                )
            )
            val day = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(Date(now))
            val sessionDao = database.playSessionDao()
            val today = sessionDao.getForDay(id, day)
            sessionDao.upsert(
                PlaySessionEntity(
                    id = today?.id ?: 0L,
                    gameId = id,
                    day = day,
                    minutes = (today?.minutes ?: 0L) + minutes
                )
            )
        }
    }

    fun getTotalPlaytime(): Int =
        getGames().sumOf { it.playtimeMinutes.coerceAtLeast(0) }

    fun clearAllGames() {
        dao.deleteAll()
    }

    fun exportData(): String {
        val gamesArray = JSONArray()
        getGames().forEach { game -> gamesArray.put(gameToJson(game)) }
        return JSONObject().apply {
            put("app", "GameShelf")
            // Kept at 1 for BackupManager compatibility; schemaVersion
            // is the field future importers branch on (plan section 6).
            put("version", 1)
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("games", gamesArray)
        }.toString(2)
    }

    fun importData(json: String): Boolean {
        return try {
            if (json.isBlank()) return false
            val root = JSONObject(json)
            val array = root.optJSONArray("games") ?: return false

            val imported = mutableListOf<Game>()
            val importedIds = mutableSetOf<String>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: return false
                val game = parseGame(item) ?: return false
                val uniqueGame = if (game.id in importedIds) {
                    game.copy(id = UUID.randomUUID().toString())
                } else {
                    game
                }
                importedIds.add(uniqueGame.id)
                imported.add(uniqueGame)
            }

            // Same status conversion + de-duplication as migration,
            // then merged into existing rows so re-importing a backup
            // never destroys covers, ratings, notes, automatic
            // playtime, or session history of games that stay.
            val deduped = LegacyGameConverter.dedupe(
                imported.map {
                    LegacyGameConverter.legacyToEntity(
                        it, GameSource.IMPORT
                    )
                }
            )
            val dedupedIds = deduped.map { it.id }.toSet()
            val importedById = imported.associateBy { it.id }
            database.runInTransaction {
                val existing = dao.getAll()
                val existingById = existing.associateBy { it.id }
                existing.filter { it.id !in dedupedIds }
                    .forEach { dao.deleteById(it.id) }
                deduped.forEach { entity ->
                    val game = importedById[entity.id]
                    val row = existingById[entity.id]
                    when {
                        game != null && row != null -> dao.insert(
                            LegacyGameConverter.mergeLegacyIntoEntity(
                                row, game
                            )
                        )
                        game != null -> upsertLegacy(game, existingById)
                        else -> dao.insert(entity)
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun sourceFor(game: Game): GameSource =
        if (game.packageName.isNotBlank()) {
            GameSource.INSTALLED_SCAN
        } else {
            GameSource.MANUAL
        }

    private fun parseGame(item: JSONObject): Game? {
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

    private fun gameToJson(game: Game): JSONObject =
        JSONObject().apply {
            put("id", game.id)
            put("title", game.title)
            put("platform", game.platform)
            put("status", game.status)
            put("playtimeMinutes", game.playtimeMinutes.coerceAtLeast(0))
            put("packageName", game.packageName)
            put("addedAt", game.addedAt)
            put("lastPlayedAt", game.lastPlayedAt)
        }
}
