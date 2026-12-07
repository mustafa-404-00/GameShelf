package com.gameshelf.app

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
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

        } catch (e: Exception) {
            false
        }
    }

    fun openUsageAccessSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_USAGE_ACCESS_SETTINGS
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            appContext.startActivity(intent)

        } catch (e: Exception) {
            // Settings screen unavailable
        }
    }

    fun getTodayUsageMinutes(
        games: List<Game>
    ): Map<String, Int> {

        if (!hasUsageAccess()) return emptyMap()

        val trackedPackages = games
            .filter { it.packageName.isNotBlank() }
            .associateBy { it.packageName }

        if (trackedPackages.isEmpty()) return emptyMap()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        return try {
            val manager = appContext.getSystemService(
                Context.USAGE_STATS_SERVICE
            ) as UsageStatsManager

            val events = manager.queryEvents(
                startTime,
                endTime
            )

            val event = UsageEvents.Event()

            val foregroundStarts = mutableMapOf<String, Long>()
            val totalTime = mutableMapOf<String, Long>()

            while (events.hasNextEvent()) {

                events.getNextEvent(event)

                val packageName = event.packageName ?: continue

                if (!trackedPackages.containsKey(packageName)) {
                    continue
                }

                val timestamp = event.timeStamp

                when (event.eventType) {

                    UsageEvents.Event.MOVE_TO_FOREGROUND,
                    UsageEvents.Event.ACTIVITY_RESUMED -> {

                        if (!foregroundStarts.containsKey(packageName)) {
                            foregroundStarts[packageName] = timestamp
                        }
                    }

                    UsageEvents.Event.MOVE_TO_BACKGROUND,
                    UsageEvents.Event.ACTIVITY_PAUSED -> {

                        val start = foregroundStarts.remove(packageName)

                        if (start != null && timestamp > start) {
                            val duration = timestamp - start

                            totalTime[packageName] =
                                (totalTime[packageName] ?: 0L) + duration
                        }
                    }
                }
            }

            // حساب وقت اللعبة التي ما زالت مفتوحة
            foregroundStarts.forEach { (packageName, start) ->

                if (endTime > start) {
                    val duration = endTime - start

                    totalTime[packageName] =
                        (totalTime[packageName] ?: 0L) + duration
                }
            }

            val result = mutableMapOf<String, Int>()

            trackedPackages.forEach { (packageName, game) ->

                val minutes = (
                    (totalTime[packageName] ?: 0L) / 60000L
                ).toInt()

                result[game.id] = minutes
            }

            result

        } catch (e: SecurityException) {
            emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    /**
     * مزامنة وقت اللعب اليومي مع إجمالي وقت كل لعبة.
     * تتم إضافة الزيادة الجديدة فقط لتجنب تكرار احتساب الوقت.
     */
    fun syncTodayPlaytime(storage: GameStorage): Boolean {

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

                val previousMinutes = syncPrefs.getInt(
                    key,
                    0
                )

                if (currentMinutes > previousMinutes) {

                    val difference = currentMinutes - previousMinutes

                    storage.addPlaytime(
                        gameId,
                        difference
                    )

                    syncPrefs.edit()
                        .putInt(key, currentMinutes)
                        .apply()
                }
            }

            true

        } catch (e: Exception) {
            false
        }
    }
}
