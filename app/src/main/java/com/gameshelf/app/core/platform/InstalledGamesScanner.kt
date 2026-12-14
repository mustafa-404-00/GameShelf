package com.gameshelf.app.core.platform

import com.gameshelf.app.core.data.GameStorage
import com.gameshelf.app.core.model.Game
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo

object InstalledGamesScanner {

    private const val PREFS = "gameshelf_scanner"
    private const val KEY_SEEN = "seen_packages"

    fun scanAndAdd(context: Context, storage: GameStorage): Int {
        val pm = context.packageManager
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val seen = prefs.getStringSet(KEY_SEEN, emptySet())
            ?.toMutableSet() ?: mutableSetOf()
        val existing = storage.getGames()
        val owned = existing.map { it.packageName }.toSet()

        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        val newGames = mutableListOf<Game>()

        for (r in pm.queryIntentActivities(intent, 0)) {
            val info = r.activityInfo?.applicationInfo ?: continue
            val pkg = info.packageName

            if (pkg == context.packageName) continue
            if (pkg in owned || pkg in seen) continue
            if (!isGame(info)) continue

            val title = pm.getApplicationLabel(info).toString().trim()
            if (title.isEmpty()) continue

            seen.add(pkg)
            newGames.add(Game(title = title, packageName = pkg))
        }

        if (newGames.isNotEmpty()) {
            storage.saveGames(existing + newGames)
            prefs.edit().putStringSet(KEY_SEEN, seen).apply()
        }
        return newGames.size
    }

    @Suppress("DEPRECATION")
    private fun isGame(info: ApplicationInfo): Boolean {
        return info.category == ApplicationInfo.CATEGORY_GAME ||
            (info.flags and ApplicationInfo.FLAG_IS_GAME) != 0
    }
}
