package com.gameshelf.app

import android.content.Context
import java.io.File
import java.io.IOException

object BackupManager {

    private const val BACKUP_FILE_NAME = "gameshelf_backup.json"

    /**
     * إنشاء نسخة احتياطية من بيانات الألعاب.
     */
    fun createBackup(context: Context): File? {

        return try {
            val storage = GameStorage(context)
            val backupData = storage.exportData()

            val backupFile = File(
                context.filesDir,
                BACKUP_FILE_NAME
            )

            backupFile.writeText(
                backupData,
                Charsets.UTF_8
            )

            backupFile

        } catch (e: Exception) {
            null
        }
    }

    /**
     * استرجاع البيانات من ملف نسخة احتياطية.
     */
    fun restoreBackup(
        context: Context,
        backupFile: File
    ): Boolean {

        return try {
            if (!backupFile.exists() || !backupFile.isFile) {
                return false
            }

            val content = backupFile.readText(
                Charsets.UTF_8
            )

            if (content.isBlank()) {
                return false
            }

            GameStorage(context).importData(content)

        } catch (e: Exception) {
            false
        }
    }

    /**
     * استرجاع البيانات مباشرة من نص JSON.
     */
    fun restoreFromJson(
        context: Context,
        json: String
    ): Boolean {

        if (json.isBlank()) return false

        return try {
            GameStorage(context).importData(json)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * قراءة النسخة الاحتياطية الموجودة داخل التطبيق.
     */
    fun readBackup(context: Context): String? {

        return try {
            val backupFile = File(
                context.filesDir,
                BACKUP_FILE_NAME
            )

            if (!backupFile.exists()) {
                null
            } else {
                backupFile.readText(Charsets.UTF_8)
            }

        } catch (e: IOException) {
            null
        }
    }

    /**
     * حذف النسخة الاحتياطية الداخلية.
     */
    fun deleteBackup(context: Context): Boolean {

        return try {
            val backupFile = File(
                context.filesDir,
                BACKUP_FILE_NAME
            )

            if (backupFile.exists()) {
                backupFile.delete()
            } else {
                true
            }

        } catch (e: Exception) {
            false
        }
    }

    /**
     * التحقق من وجود نسخة احتياطية.
     */
    fun hasBackup(context: Context): Boolean {

        val backupFile = File(
            context.filesDir,
            BACKUP_FILE_NAME
        )

        return backupFile.exists() && backupFile.length() > 0
    }
}
