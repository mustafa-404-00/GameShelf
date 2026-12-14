package com.gameshelf.app.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room v1 with the final target schema directly (no intermediate
 * version). Any future schema change ships as a numbered migration
 * with a migration test; v1 is never edited after release.
 */
@Database(
    entities = [GameEntity::class, PlaySessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(GameConverters::class)
abstract class GameDatabase : RoomDatabase() {

    abstract fun gameDao(): GameDao
    abstract fun playSessionDao(): PlaySessionDao

    companion object {
        @Volatile
        private var instance: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "gameshelf.db"
                )
                    // Transitional: the current UI reads synchronously
                    // through GameStorage. Removed when screens move to
                    // ViewModels + Flow (plan steps 3-4).
                    .allowMainThreadQueries()
                    .build()
                    .also { instance = it }
            }
    }
}
