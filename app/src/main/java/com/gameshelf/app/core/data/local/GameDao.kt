package com.gameshelf.app.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM games ORDER BY addedAt ASC")
    fun getAll(): List<GameEntity>

    @Query("SELECT * FROM games ORDER BY addedAt ASC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id")
    fun getById(id: String): GameEntity?

    @Query("SELECT COUNT(*) FROM games WHERE id IN (:ids)")
    fun countByIds(ids: List<String>): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(games: List<GameEntity>)

    /** Migration only: never overwrite rows the user already edited. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertAllIgnore(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(game: GameEntity)

    @Update
    fun update(game: GameEntity)

    @Query("DELETE FROM games WHERE id = :id")
    fun deleteById(id: String)

    @Query("DELETE FROM games")
    fun deleteAll()
}

@Dao
interface PlaySessionDao {

    @Query(
        "SELECT * FROM play_sessions WHERE gameId = :gameId ORDER BY day DESC"
    )
    fun observeForGame(gameId: String): Flow<List<PlaySessionEntity>>

    @Query(
        "SELECT COALESCE(SUM(minutes), 0) FROM play_sessions " +
            "WHERE gameId = :gameId AND day >= :fromDay"
    )
    fun minutesSince(gameId: String, fromDay: String): Long

    @Query(
        "SELECT * FROM play_sessions WHERE gameId = :gameId AND day = :day"
    )
    fun getForDay(gameId: String, day: String): PlaySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(session: PlaySessionEntity)
}
