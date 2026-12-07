package com.gameshelf.app

import android.content.Context

data class AppSettings(
    val themeId: String = "purple",
    val languageCode: String = "en",
    val notificationsEnabled: Boolean = true,
    val autoTrackPlaytime: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val showRecentlyPlayed: Boolean = true,
    val compactGameCards: Boolean = false,
    val showPlaytime: Boolean = true
)

object SettingsManager {

    private const val PREFS_NAME = "gameshelf_settings"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    fun getSettings(context: Context): AppSettings {
        val prefs = preferences(context)

        return AppSettings(
            themeId = prefs.getString(
                "theme_id",
                "purple"
            ) ?: "purple",

            languageCode = prefs.getString(
                "language_code",
                "en"
            ) ?: "en",

            notificationsEnabled = prefs.getBoolean(
                "notifications_enabled",
                true
            ),

            autoTrackPlaytime = prefs.getBoolean(
                "auto_track_playtime",
                true
            ),

            confirmBeforeDelete = prefs.getBoolean(
                "confirm_before_delete",
                true
            ),

            showRecentlyPlayed = prefs.getBoolean(
                "show_recently_played",
                true
            ),

            compactGameCards = prefs.getBoolean(
                "compact_game_cards",
                false
            ),

            showPlaytime = prefs.getBoolean(
                "show_playtime",
                true
            )
        )
    }

    fun saveSettings(
        context: Context,
        settings: AppSettings
    ) {
        preferences(context).edit()
            .putString("theme_id", settings.themeId)
            .putString("language_code", settings.languageCode)
            .putBoolean(
                "notifications_enabled",
                settings.notificationsEnabled
            )
            .putBoolean(
                "auto_track_playtime",
                settings.autoTrackPlaytime
            )
            .putBoolean(
                "confirm_before_delete",
                settings.confirmBeforeDelete
            )
            .putBoolean(
                "show_recently_played",
                settings.showRecentlyPlayed
            )
            .putBoolean(
                "compact_game_cards",
                settings.compactGameCards
            )
            .putBoolean(
                "show_playtime",
                settings.showPlaytime
            )
            .apply()
    }

    fun updateSetting(
        context: Context,
        key: String,
        value: Boolean
    ) {
        val prefs = preferences(context)

        val validKeys = setOf(
            "notifications_enabled",
            "auto_track_playtime",
            "confirm_before_delete",
            "show_recently_played",
            "compact_game_cards",
            "show_playtime"
        )

        if (key !in validKeys) return

        prefs.edit()
            .putBoolean(key, value)
            .apply()
    }

    fun updateTheme(
        context: Context,
        themeId: String
    ) {
        ThemeManager.saveTheme(context, themeId)
    }

    fun updateLanguage(
        context: Context,
        languageCode: String
    ) {
        LanguageManager.applyLanguage(
            context,
            languageCode
        )
    }

    fun resetSettings(context: Context) {
        preferences(context).edit()
            .clear()
            .putString("theme_id", "purple")
            .putString("language_code", "en")
            .apply()
    }
}
