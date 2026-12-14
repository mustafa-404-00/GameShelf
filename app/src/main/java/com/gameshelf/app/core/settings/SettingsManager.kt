package com.gameshelf.app.core.settings

import android.content.Context

data class AppSettings(
    val themeId: String = "purple",
    val languageCode: String = "en",
    val notificationsEnabled: Boolean = true,
    val autoTrackPlaytime: Boolean = false,
    val confirmBeforeDelete: Boolean = true,
    val showRecentlyPlayed: Boolean = true,
    val compactGameCards: Boolean = false,
    val showPlaytime: Boolean = true
)

object SettingsManager {

    private const val PREFS_NAME = "gameshelf_settings"

    private const val KEY_THEME = "theme_id"
    private const val KEY_LANGUAGE = "language_code"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"
    private const val KEY_AUTO_TRACK = "auto_track_playtime"
    private const val KEY_CONFIRM_DELETE = "confirm_before_delete"
    private const val KEY_RECENTLY_PLAYED = "show_recently_played"
    private const val KEY_COMPACT_CARDS = "compact_game_cards"
    private const val KEY_SHOW_PLAYTIME = "show_playtime"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    fun getSettings(context: Context): AppSettings {
        val prefs = preferences(context)

        return AppSettings(
            themeId = prefs.getString(KEY_THEME, "purple") ?: "purple",
            languageCode = prefs.getString(KEY_LANGUAGE, "en") ?: "en",
            notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true),
            autoTrackPlaytime = prefs.getBoolean(KEY_AUTO_TRACK, false),
            confirmBeforeDelete = prefs.getBoolean(KEY_CONFIRM_DELETE, true),
            showRecentlyPlayed = prefs.getBoolean(KEY_RECENTLY_PLAYED, true),
            compactGameCards = prefs.getBoolean(KEY_COMPACT_CARDS, false),
            showPlaytime = prefs.getBoolean(KEY_SHOW_PLAYTIME, true)
        )
    }

    fun saveSettings(context: Context, settings: AppSettings) {
        preferences(context).edit()
            .putString(KEY_THEME, settings.themeId)
            .putString(KEY_LANGUAGE, settings.languageCode)
            .putBoolean(KEY_NOTIFICATIONS, settings.notificationsEnabled)
            .putBoolean(KEY_AUTO_TRACK, settings.autoTrackPlaytime)
            .putBoolean(KEY_CONFIRM_DELETE, settings.confirmBeforeDelete)
            .putBoolean(KEY_RECENTLY_PLAYED, settings.showRecentlyPlayed)
            .putBoolean(KEY_COMPACT_CARDS, settings.compactGameCards)
            .putBoolean(KEY_SHOW_PLAYTIME, settings.showPlaytime)
            .apply()
    }

    fun updateSetting(
        context: Context,
        key: String,
        value: Boolean
    ) {
        val prefs = preferences(context)

        when (key) {
            "notifications_enabled" ->
                prefs.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()

            "auto_track_playtime" ->
                prefs.edit().putBoolean(KEY_AUTO_TRACK, value).apply()

            "confirm_before_delete" ->
                prefs.edit().putBoolean(KEY_CONFIRM_DELETE, value).apply()

            "show_recently_played" ->
                prefs.edit().putBoolean(KEY_RECENTLY_PLAYED, value).apply()

            "compact_game_cards" ->
                prefs.edit().putBoolean(KEY_COMPACT_CARDS, value).apply()

            "show_playtime" ->
                prefs.edit().putBoolean(KEY_SHOW_PLAYTIME, value).apply()
        }
    }

    fun updateTheme(context: Context, themeId: String) {
        preferences(context).edit()
            .putString(KEY_THEME, themeId)
            .apply()
    }

    fun updateLanguage(context: Context, languageCode: String) {
        preferences(context).edit()
            .putString(KEY_LANGUAGE, languageCode)
            .apply()
    }

    fun resetSettings(context: Context) {
        preferences(context).edit().clear().apply()
    }
}
