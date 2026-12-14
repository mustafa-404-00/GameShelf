package com.gameshelf.app.di

import android.content.Context
import com.gameshelf.app.core.data.GameRepository
import com.gameshelf.app.core.data.local.GameDatabase
import com.gameshelf.app.core.data.local.LegacyPrefsMigrator
import com.gameshelf.app.core.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Manual dependency container: one database, one repository, one settings
 * store. The legacy SharedPreferences library is migrated into Room once,
 * in the background, the first time the app runs on the new storage.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: GameDatabase by lazy { GameDatabase.getInstance(appContext) }

    val repository: GameRepository by lazy { GameRepository(database) }

    val settingsStore: SettingsStore by lazy { SettingsStore(appContext) }

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                LegacyPrefsMigrator(appContext, database).migrateIfNeeded()
            }
        }
    }
}
