package com.gameshelf.app.core.settings

import android.content.Context
import androidx.compose.ui.graphics.Color

data class GameShelfTheme(
    val id: String,
    val name: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val text: Color,
    val gradient: List<Color> = listOf(background, background),
    val shape: String = "round",
    val corner: Int = 16,
    val mono: Boolean = false
)

object ThemeManager {

    private val themes = listOf(

        GameShelfTheme(
            id = "purple",
            name = "Neon Nights",
            primary = Color(0xFFB26BFF),
            secondary = Color(0xFF5426A8),
            background = Color(0xFF090711),
            surface = Color(0xFF1A1330),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF2D0F5C), Color(0xFF090711)),
            shape = "round",
            corner = 20
        ),

        GameShelfTheme(
            id = "blue",
            name = "Cyber Grid",
            primary = Color(0xFF00B7FF),
            secondary = Color(0xFF0B4F8A),
            background = Color(0xFF050B14),
            surface = Color(0xFF0E1D30),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF0A2A4A), Color(0xFF050B14)),
            shape = "cut",
            corner = 14
        ),

        GameShelfTheme(
            id = "red",
            name = "Crimson Arena",
            primary = Color(0xFFFF3B57),
            secondary = Color(0xFF8E1128),
            background = Color(0xFF0D0508),
            surface = Color(0xFF241017),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF3B0A14), Color(0xFF0D0508)),
            shape = "cut",
            corner = 18
        ),

        GameShelfTheme(
            id = "green",
            name = "Matrix",
            primary = Color(0xFF00FF7F),
            secondary = Color(0xFF0A7A3E),
            background = Color(0xFF020A05),
            surface = Color(0xFF0A1F12),
            text = Color(0xFFE6FFF0),
            gradient = listOf(Color(0xFF0B2A16), Color(0xFF020A05)),
            shape = "cut",
            corner = 10,
            mono = true
        ),

        GameShelfTheme(
            id = "orange",
            name = "Retro Arcade",
            primary = Color(0xFFFFC400),
            secondary = Color(0xFFFF4081),
            background = Color(0xFF120B2E),
            surface = Color(0xFF231750),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF3A1B6E), Color(0xFF120B2E)),
            shape = "square",
            corner = 4,
            mono = true
        ),

        GameShelfTheme(
            id = "cyan",
            name = "Synthwave",
            primary = Color(0xFF35F2E0),
            secondary = Color(0xFFFF4FD8),
            background = Color(0xFF0F0826),
            surface = Color(0xFF241046),
            text = Color(0xFFFFFFFF),
            gradient = listOf(
                Color(0xFF4A1060),
                Color(0xFF1A0B3D),
                Color(0xFF0F0826)
            ),
            shape = "round",
            corner = 26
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
