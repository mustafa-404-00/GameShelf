package com.gameshelf.app.core.platform

import com.gameshelf.app.core.data.GameStorage
import com.gameshelf.app.core.model.Game
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UsageTracker(context: Context) {

    private val appContext = context.applicationContext

    private val syncPrefs = appContext.getSharedPreferences(
        "gameshelf_usage_sync",
        Context.MODE_PRIVATE
    )

    fun hasUsageAccess(): Boolean {
        return try {
            val appOps = appContext.getSystemService(
                Context.APP_OPS_SERVICE
            ) as AppOpsManager

            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                appContext.packageName
            ) == AppOpsManager.MODE_ALLOWED

        } catch (_: Exception) {
            false
        }
    }

    fun openUsageAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            appContext.startActivity(intent)
        } catch (_: Exception) {
            // Settings screen is unavailable on this device.
        }
    }

    fun getTodayUsageMinutes(
        games: List<Game>
    ): Map<String, Int> {

        if (!hasUsageAccess()) return emptyMap()

        val trackedGames = games.filter {
            it.packageName.isNotBlank()
        }

        if (trackedGames.isEmpty()) return emptyMap()

        val packageToGame = trackedGames
            .associateBy { it.packageName }

        val usageManager = appContext.getSystemService(
            Context.USAGE_STATS_SERVICE
        ) as? UsageStatsManager ?: return emptyMap()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val events = try {
            usageManager.queryEvents(startTime, endTime)
        } catch (_: Exception) {
            return emptyMap()
        }

        val event = UsageEvents.Event()

        val sessions = mutableMapOf<String, Long>()
        val durations = mutableMapOf<String, Long>()

        var activePackage: String? = null
        var activeStartTime = 0L

        fun closeActiveSession(timestamp: Long) {
            val currentPackage = activePackage ?: return

            val duration = (timestamp - activeStartTime)
                .coerceAtLeast(0L)

            if (duration > 0L) {
                durations[currentPackage] =
                    (durations[currentPackage] ?: 0L) + duration
            }

            activePackage = null
            activeStartTime = 0L
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            val eventType = event.eventType
            val packageName = event.packageName ?: continue
            val timestamp = event.timeStamp

            val isForeground = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            } else {
                eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            }

            val isBackground = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                eventType == UsageEvents.Event.ACTIVITY_PAUSED ||
                    eventType == UsageEvents.Event.MOVE_TO_BACKGROUND
            } else {
                eventType == UsageEvents.Event.MOVE_TO_BACKGROUND
            }

            if (isForeground) {
                // Close the previous tracked app session.
                closeActiveSession(timestamp)

                if (packageToGame.containsKey(packageName)) {
                    activePackage = packageName
                    activeStartTime = timestamp
                    sessions[packageName] = timestamp
                }
            }

            if (isBackground && activePackage == packageName) {
                closeActiveSession(timestamp)
            }
        }

        // Include the currently running game until now.
        closeActiveSession(endTime)

        val result = mutableMapOf<String, Int>()

        trackedGames.forEach { game ->
            val totalMillis = durations[game.packageName] ?: 0L
            val minutes = (totalMillis / 60_000L)
                .coerceAtMost(Int.MAX_VALUE.toLong())
                .toInt()

            if (minutes > 0) {
                result[game.id] = minutes
            }
        }

        return result
    }

    fun syncTodayPlaytime(
        storage: GameStorage
    ): Boolean {

        if (!hasUsageAccess()) return false

        return try {
            val games = storage.getGames()
            val todayUsage = getTodayUsageMinutes(games)

            val dateKey = SimpleDateFormat(
                "yyyyMMdd",
                Locale.US
            ).format(Date())

            todayUsage.forEach { (gameId, currentMinutes) ->

                val key = "${dateKey}_${gameId}"

                val previousMinutes = syncPrefs.getInt(key, 0)

                if (currentMinutes > previousMinutes) {
                    val difference = currentMinutes - previousMinutes

                    storage.addPlaytime(gameId, difference)
                }

                // Save the latest total for this game today.
                syncPrefs.edit()
                    .putInt(key, currentMinutes)
                    .apply()
            }

            true

        } catch (_: Exception) {
            false
        }
    }

    fun clearSyncHistory() {
        syncPrefs.edit().clear().apply()
    }
}
