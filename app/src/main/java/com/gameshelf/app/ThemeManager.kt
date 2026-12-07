package com.gameshelf.app

import android.content.Context
import androidx.compose.ui.graphics.Color

data class GameShelfTheme(
    val id: String,
    val name: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val text: Color
)

object ThemeManager {

    private val themes = listOf(

        GameShelfTheme(
            id = "purple",
            name = "Neon Purple",
            primary = Color(0xFF9B5CFF),
            secondary = Color(0xFF5426A8),
            background = Color(0xFF090711),
            surface = Color(0xFF171321),
            text = Color(0xFFFFFFFF)
        ),

        GameShelfTheme(
            id = "blue",
            name = "Cyber Blue",
            primary = Color(0xFF36A9FF),
            secondary = Color(0xFF1765B5),
            background = Color(0xFF07101B),
            surface = Color(0xFF111E2D),
            text = Color(0xFFFFFFFF)
        ),

        GameShelfTheme(
            id = "red",
            name = "Crimson",
            primary = Color(0xFFFF4D6D),
            secondary = Color(0xFFB51F42),
            background = Color(0xFF16090D),
            surface = Color(0xFF26131A),
            text = Color(0xFFFFFFFF)
        ),

        GameShelfTheme(
            id = "green",
            name = "Toxic Green",
            primary = Color(0xFF56E39F),
            secondary = Color(0xFF168653),
            background = Color(0xFF07130E),
            surface = Color(0xFF12241A),
            text = Color(0xFFFFFFFF)
        ),

        GameShelfTheme(
            id = "orange",
            name = "Solar Orange",
            primary = Color(0xFFFFA43A),
            secondary = Color(0xFFC66A16),
            background = Color(0xFF170F08),
            surface = Color(0xFF291C10),
            text = Color(0xFFFFFFFF)
        ),

        GameShelfTheme(
            id = "cyan",
            name = "Electric Cyan",
            primary = Color(0xFF35E0D0),
            secondary = Color(0xFF168F91),
            background = Color(0xFF061414),
            surface = Color(0xFF102626),
            text = Color(0xFFFFFFFF)
        )
    )

    fun getAllThemes(): List<GameShelfTheme> {
        return themes
    }

    fun getTheme(id: String): GameShelfTheme {
        return themes.firstOrNull {
            it.id.equals(id, ignoreCase = true)
        } ?: themes.first()
    }

    fun getSavedTheme(context: Context): GameShelfTheme {

        val prefs = context.getSharedPreferences(
            "gameshelf_settings",
            Context.MODE_PRIVATE
        )

        val savedId = prefs.getString(
            "theme_id",
            "purple"
        ) ?: "purple"

        return getTheme(savedId)
    }

    fun saveTheme(
        context: Context,
        themeId: String
    ) {

        val validTheme = getTheme(themeId)

        context.getSharedPreferences(
            "gameshelf_settings",
            Context.MODE_PRIVATE
        ).edit()
            .putString("theme_id", validTheme.id)
            .apply()
    }
}
