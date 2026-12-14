package com.gameshelf.app.core.settings

import android.content.Context
import java.util.Locale

data class AppLanguage(
    val code: String,
    val name: String,
    val nativeName: String
)

object LanguageManager {

    private val languages = listOf(
        AppLanguage(
            code = "en",
            name = "English",
            nativeName = "English"
        ),
        AppLanguage(
            code = "ar",
            name = "Arabic",
            nativeName = "العربية"
        )
    )

    fun getAllLanguages(): List<AppLanguage> {
        return languages
    }

    fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(
            "gameshelf_settings",
            Context.MODE_PRIVATE
        )

        return prefs.getString("language_code", "en") ?: "en"
    }

    fun saveLanguage(
        context: Context,
        languageCode: String
    ) {
        val validCode = languages.firstOrNull {
            it.code == languageCode
        }?.code ?: "en"

        context.getSharedPreferences(
            "gameshelf_settings",
            Context.MODE_PRIVATE
        ).edit()
            .putString("language_code", validCode)
            .apply()
    }

    fun getLanguageName(languageCode: String): String {
        return languages.firstOrNull {
            it.code == languageCode
        }?.nativeName ?: "English"
    }

    fun isArabic(context: Context): Boolean {
        return getSavedLanguage(context) == "ar"
    }

    fun getLocale(context: Context): Locale {
        return Locale.forLanguageTag(
            getSavedLanguage(context)
        )
    }

    fun applyLanguage(
        context: Context,
        languageCode: String
    ) {
        saveLanguage(context, languageCode)

        val locale = Locale.forLanguageTag(languageCode)

        Locale.setDefault(locale)
    }
}
