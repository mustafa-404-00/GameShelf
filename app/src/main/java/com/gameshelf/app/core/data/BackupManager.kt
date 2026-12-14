package com.gameshelf.app.core.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.IOException

object BackupManager {

    private const val BACKUP_FILE_NAME = "gameshelf_backup.json"

    private const val MAX_BACKUP_SIZE = 10 * 1024 * 1024 // 10 MB

    fun createBackup(context: Context): File? {
        return try {
            val storage = GameStorage(context)
            val json = storage.exportData()

            val backupFile = File(
                context.applicationContext.filesDir,
                BACKUP_FILE_NAME
            )

            backupFile.writeText(json, Charsets.UTF_8)

            backupFile.takeIf { it.exists() && it.length() > 0L }
        } catch (_: Exception) {
            null
        }
    }

    fun readBackup(context: Context): String? {
        return try {
            val backupFile = File(
                context.applicationContext.filesDir,
                BACKUP_FILE_NAME
            )

            if (!backupFile.exists() || backupFile.length() > MAX_BACKUP_SIZE) {
                return null
            }

            backupFile.readText(Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun restoreBackup(context: Context, file: File): Boolean {
        return try {
            if (!file.exists() || !file.isFile) return false
            if (file.length() <= 0L || file.length() > MAX_BACKUP_SIZE) {
                return false
            }

            val json = file.readText(Charsets.UTF_8)
            restoreFromJson(context, json)
        } catch (_: Exception) {
            false
        }
    }

    fun restoreFromJson(context: Context, json: String): Boolean {
        if (json.isBlank() || json.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_SIZE) {
            return false
        }

        return try {
            // Validate the backup before changing any existing data.
            val root = JSONObject(json)

            if (root.optString("app") != "GameShelf") {
                return false
            }

            val version = root.optInt("version", -1)
            if (version != 1) return false

            val games = root.optJSONArray("games") ?: return false

            // Reject malformed records instead of silently wiping the library.
            for (i in 0 until games.length()) {
                val item = games.optJSONObject(i) ?: return false

                if (item.optString("title").isBlank()) {
                    return false
                }

                val playtime = item.optInt("playtimeMinutes", 0)
                if (playtime < 0) return false
            }

            val storage = GameStorage(context)
            storage.importData(json)
        } catch (_: Exception) {
            false
        }
    }

    fun deleteBackup(context: Context): Boolean {
        return try {
            val backupFile = File(
                context.applicationContext.filesDir,
                BACKUP_FILE_NAME
            )

            !backupFile.exists() || backupFile.delete()
        } catch (_: Exception) {
            false
        }
    }

    fun hasBackup(context: Context): Boolean {
        val backupFile = File(
            context.applicationContext.filesDir,
            BACKUP_FILE_NAME
        )

        return backupFile.exists() && backupFile.length() > 0L
    }
}
