package com.gameshelf.app.core.data

import com.gameshelf.app.core.data.local.GameDatabase
import com.gameshelf.app.core.data.local.GameEntity
import com.gameshelf.app.core.data.local.PlaySessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single concrete repository (plan section 7: no interface, no Hilt).
 * Screens move onto this Flow API with ViewModels in steps 3-4;
 * until then GameStorage keeps the legacy synchronous API working
 * on top of the same database.
 */
class GameRepository(private val database: GameDatabase) {

    fun observeGames(): Flow<List<GameEntity>> =
        database.gameDao().observeAll()

    fun observeSessions(gameId: String): Flow<List<PlaySessionEntity>> =
        database.playSessionDao().observeForGame(gameId)
}
