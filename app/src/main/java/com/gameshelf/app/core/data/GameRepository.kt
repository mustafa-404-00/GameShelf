package com.gameshelf.app.core.data

import androidx.room.withTransaction
import com.gameshelf.app.core.data.local.GameDatabase
import com.gameshelf.app.core.data.local.GameEntity
import com.gameshelf.app.core.data.local.PlaySessionEntity
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.PlaySession
import com.gameshelf.app.core.model.dedupeGames
import com.gameshelf.app.core.model.normalizeTitle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val database: GameDatabase) {

    private val dao = database.gameDao()

    val games: Flow<List<Game>> =
        dao.observeAll().map { entities -> entities.map { it.toGame() } }

    fun game(id: String): Flow<Game?> =
        dao.observeById(id).map { it?.toGame() }

    fun sessions(gameId: String): Flow<List<PlaySession>> =
        dao.observeSessions(gameId).map { entities -> entities.map { it.toPlaySession() } }

    suspend fun allGamesOnce(): List<Game> = dao.allOnce().map { it.toGame() }

    suspend fun gameOnce(id: String): Game? = dao.byIdOnce(id)?.toGame()

    suspend fun findByPackageName(packageName: String): Game? =
        dao.byPackageName(packageName)?.toGame()

    suspend fun upsert(game: Game) {
        database.withTransaction { insertInternal(game, touchUpdatedAt = true) }
    }

    suspend fun delete(id: String) {
        database.withTransaction {
            dao.deleteSessions(id)
            dao.deleteById(id)
        }
    }

    suspend fun setStatus(id: String, status: GameStatus) {
        val existing = gameOnce(id) ?: return
        if (existing.status == status) return
        upsert(existing.copy(status = status))
    }

    suspend fun recordPlaytime(
        gameId: String,
        dayEpoch: Long,
        minutesDelta: Long,
        lastPlayedAt: Long
    ) {
        if (minutesDelta <= 0) return
        database.withTransaction {
            dao.byIdOnce(gameId) ?: return@withTransaction
            val existingSession = dao.sessionOnce(gameId, dayEpoch)
            dao.insertOrReplaceSession(
                PlaySessionEntity(
                    gameId = gameId,
                    dayEpoch = dayEpoch,
                    minutes = (existingSession?.minutes ?: 0) + minutesDelta
                )
            )
            dao.addAutoPlaytime(
                id = gameId,
                delta = minutesDelta,
                lastPlayedAt = lastPlayedAt,
                syncedAt = System.currentTimeMillis()
            )
        }
    }

    /**
     * Dedupes, then merges preserving original timestamps. A row that already
     * exists with a newer updatedAt is kept as-is, so importing an older
     * backup never silently overwrites newer notes/ratings/playtime.
     * Returns how many games were actually inserted or updated.
     */
    suspend fun importGames(games: List<Game>): Int {
        val deduped = dedupeGames(games.filter { it.title.isNotBlank() })
        var applied = 0
        database.withTransaction {
            deduped.forEach {
                if (insertInternal(it, touchUpdatedAt = false)) applied++
            }
        }
        return applied
    }

    suspend fun allSessionsOnce(): List<PlaySession> =
        dao.allSessionsOnce().map { it.toPlaySession() }

    /** Merges imported daily sessions, keeping the larger minutes per day. */
    suspend fun importSessions(sessions: List<PlaySession>): Int {
        var applied = 0
        database.withTransaction {
            sessions.forEach { session ->
                if (session.minutes <= 0) return@forEach
                dao.byIdOnce(session.gameId) ?: return@forEach
                val existing = dao.sessionOnce(session.gameId, session.dayEpoch)
                if (existing == null || session.minutes > existing.minutes) {
                    dao.insertOrReplaceSession(
                        PlaySessionEntity(session.gameId, session.dayEpoch, session.minutes)
                    )
                    applied++
                }
            }
        }
        return applied
    }

    suspend fun markInstalled(packageNames: Set<String>) {
        database.withTransaction {
            if (packageNames.isEmpty()) {
                dao.markAllNotInstalled()
            } else {
                val list = packageNames.toList()
                dao.markInstalledIn(list)
                dao.markNotInstalledOutside(list)
            }
        }
    }

    /**
     * Unique-conflict choice: a conflicting row (same packageName, or same
     * rawgId+platform) is updated in place keeping its existing id and addedAt,
     * instead of crashing or creating a duplicate.
     */
    private suspend fun insertInternal(game: Game, touchUpdatedAt: Boolean): Boolean {
        val now = System.currentTimeMillis()
        val pkg = game.packageName?.trim()?.takeIf { it.isNotEmpty() }
        val byId = dao.byIdOnce(game.id)
        val byPackage = pkg?.let { dao.byPackageName(it) }
        val byRawg = game.rawgId?.let { dao.byRawgIdAndPlatform(it, game.platform.name) }

        val primary = byPackage ?: byRawg ?: byId

        // Import merge guard: never overwrite a newer local row with an
        // older imported copy.
        if (!touchUpdatedAt && primary != null && game.updatedAt <= primary.updatedAt) {
            return false
        }

        // Remove any other conflicting rows (and their sessions, so none are
        // orphaned) so the unique indexes cannot clash.
        listOfNotNull(byId, byPackage, byRawg)
            .distinctBy { it.id }
            .filter { it.id != primary?.id }
            .forEach {
                dao.deleteSessions(it.id)
                dao.deleteById(it.id)
            }

        val completedAt = when {
            game.status != GameStatus.COMPLETED -> null
            game.completedAt != null -> game.completedAt
            primary?.status == GameStatus.COMPLETED -> primary.completedAt ?: now
            else -> now
        }

        val prepared = game.copy(
            id = primary?.id ?: game.id,
            title = game.title.trim(),
            normalizedTitle = normalizeTitle(game.title),
            packageName = pkg,
            manualPlaytimeMinutes = game.manualPlaytimeMinutes.coerceAtLeast(0),
            autoPlaytimeMinutes = game.autoPlaytimeMinutes.coerceAtLeast(0),
            addedAt = primary?.addedAt ?: game.addedAt,
            updatedAt = if (touchUpdatedAt) now else game.updatedAt,
            completedAt = completedAt
        )
        dao.insertOrReplace(GameEntity.fromGame(prepared))
        return true
    }
}
