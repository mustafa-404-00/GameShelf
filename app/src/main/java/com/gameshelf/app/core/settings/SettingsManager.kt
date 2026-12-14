package com.gameshelf.app.core.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small user settings backed by SharedPreferences, exposed as StateFlows
 * so Compose can react immediately when a value changes.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeId = MutableStateFlow(
        prefs.getString(KEY_THEME_ID, DEFAULT_THEME_ID) ?: DEFAULT_THEME_ID
    )
    val themeId: StateFlow<String> = _themeId.asStateFlow()

    fun setThemeId(themeId: String) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
        _themeId.value = themeId
    }

    private val _autoTrackPlaytime = MutableStateFlow(prefs.getBoolean(KEY_AUTO_TRACK, false))
    val autoTrackPlaytime: StateFlow<Boolean> = _autoTrackPlaytime.asStateFlow()

    fun setAutoTrackPlaytime(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_TRACK, enabled).apply()
        _autoTrackPlaytime.value = enabled
    }

    private val _confirmBeforeDelete = MutableStateFlow(prefs.getBoolean(KEY_CONFIRM_DELETE, true))
    val confirmBeforeDelete: StateFlow<Boolean> = _confirmBeforeDelete.asStateFlow()

    fun setConfirmBeforeDelete(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CONFIRM_DELETE, enabled).apply()
        _confirmBeforeDelete.value = enabled
    }

    private val _lastScanAt = MutableStateFlow(prefs.getLong(KEY_LAST_SCAN_AT, 0L))
    val lastScanAt: StateFlow<Long> = _lastScanAt.asStateFlow()

    fun setLastScanAt(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SCAN_AT, timestamp).apply()
        _lastScanAt.value = timestamp
    }

    private companion object {
        const val PREFS_NAME = "gameshelf_settings"
        const val KEY_THEME_ID = "theme_id"
        const val KEY_AUTO_TRACK = "auto_track_playtime"
        const val KEY_CONFIRM_DELETE = "confirm_before_delete"
        const val KEY_LAST_SCAN_AT = "last_scan_at"
        const val DEFAULT_THEME_ID = "purple"
    }
}
