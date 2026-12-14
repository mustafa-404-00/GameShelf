package com.gameshelf.app.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM games ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id")
    fun observeById(id: String): Flow<GameEntity?>

    @Query("SELECT * FROM play_sessions WHERE gameId = :gameId ORDER BY dayEpoch DESC")
    fun observeSessions(gameId: String): Flow<List<PlaySessionEntity>>

    @Query("SELECT * FROM games ORDER BY updatedAt DESC")
    suspend fun allOnce(): List<GameEntity>

    @Query("SELECT * FROM play_sessions ORDER BY gameId, dayEpoch")
    suspend fun allSessionsOnce(): List<PlaySessionEntity>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun byIdOnce(id: String): GameEntity?

    @Query("SELECT * FROM games WHERE packageName = :packageName LIMIT 1")
    suspend fun byPackageName(packageName: String): GameEntity?

    @Query("SELECT * FROM games WHERE rawgId = :rawgId AND platform = :platform LIMIT 1")
    suspend fun byRawgIdAndPlatform(rawgId: Long, platform: String): GameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(game: GameEntity)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM play_sessions WHERE gameId = :gameId")
    suspend fun deleteSessions(gameId: String)

    @Query("SELECT * FROM play_sessions WHERE gameId = :gameId AND dayEpoch = :dayEpoch")
    suspend fun sessionOnce(gameId: String, dayEpoch: Long): PlaySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceSession(session: PlaySessionEntity)

    @Query(
        "UPDATE games SET autoPlaytimeMinutes = autoPlaytimeMinutes + :delta, " +
            "lastPlayedAt = :lastPlayedAt, lastSyncedAt = :syncedAt WHERE id = :id"
    )
    suspend fun addAutoPlaytime(id: String, delta: Long, lastPlayedAt: Long, syncedAt: Long)

    @Query("UPDATE games SET isInstalled = 1 WHERE packageName IN (:packageNames)")
    suspend fun markInstalledIn(packageNames: List<String>)

    @Query(
        "UPDATE games SET isInstalled = 0 WHERE packageName IS NOT NULL " +
            "AND packageName NOT IN (:packageNames)"
    )
    suspend fun markNotInstalledOutside(packageNames: List<String>)

    @Query("UPDATE games SET isInstalled = 0 WHERE packageName IS NOT NULL")
    suspend fun markAllNotInstalled()
}
