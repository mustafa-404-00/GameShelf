package com.gameshelf.app.core.settings

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.sin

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
) {
    fun toColorScheme(): ColorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.Black,
        secondary = secondary,
        onSecondary = Color.White,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surface.copy(alpha = 0.85f),
        onSurfaceVariant = text.copy(alpha = 0.75f),
        outline = primary.copy(alpha = 0.35f)
    )
}

object ThemeManager {

    private val themes = listOf(
        GameShelfTheme(
            id = "purple", name = "Neon Nights",
            primary = Color(0xFFB26BFF), secondary = Color(0xFF5426A8),
            background = Color(0xFF090711), surface = Color(0xFF1A1330),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF2D0F5C), Color(0xFF090711)),
            shape = "round", corner = 20
        ),
        GameShelfTheme(
            id = "blue", name = "Cyber Grid",
            primary = Color(0xFF00B7FF), secondary = Color(0xFF0B4F8A),
            background = Color(0xFF050B14), surface = Color(0xFF0E1D30),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF0A2A4A), Color(0xFF050B14)),
            shape = "cut", corner = 14
        ),
        GameShelfTheme(
            id = "red", name = "Crimson Arena",
            primary = Color(0xFFFF3B57), secondary = Color(0xFF8E1128),
            background = Color(0xFF0D0508), surface = Color(0xFF241017),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF3B0A14), Color(0xFF0D0508)),
            shape = "cut", corner = 18
        ),
        GameShelfTheme(
            id = "green", name = "Matrix",
            primary = Color(0xFF00FF7F), secondary = Color(0xFF0A7A3E),
            background = Color(0xFF020A05), surface = Color(0xFF0A1F12),
            text = Color(0xFFE6FFF0),
            gradient = listOf(Color(0xFF0B2A16), Color(0xFF020A05)),
            shape = "cut", corner = 10, mono = true
        ),
        GameShelfTheme(
            id = "orange", name = "Retro Arcade",
            primary = Color(0xFFFFC400), secondary = Color(0xFFFF4081),
            background = Color(0xFF120B2E), surface = Color(0xFF231750),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF3A1B6E), Color(0xFF120B2E)),
            shape = "square", corner = 4, mono = true
        ),
        GameShelfTheme(
            id = "cyan", name = "Synthwave",
            primary = Color(0xFF35F2E0), secondary = Color(0xFFFF4FD8),
            background = Color(0xFF0F0826), surface = Color(0xFF241046),
            text = Color(0xFFFFFFFF),
            gradient = listOf(Color(0xFF4A1060), Color(0xFF1A0B3D), Color(0xFF0F0826)),
            shape = "round", corner = 26
        )
    )

    fun getAllThemes(): List<GameShelfTheme> = themes

    fun getTheme(id: String): GameShelfTheme =
        themes.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: themes.first()

    fun getSavedTheme(context: Context): GameShelfTheme {
        val prefs = context.getSharedPreferences("gameshelf_settings", Context.MODE_PRIVATE)
        return getTheme(prefs.getString("theme_id", "purple") ?: "purple")
    }

    fun saveTheme(context: Context, themeId: String) {
        context.getSharedPreferences("gameshelf_settings", Context.MODE_PRIVATE)
            .edit().putString("theme_id", getTheme(themeId).id).apply()
    }
}

/** True when the system animator duration scale is 0 (reduce motion). */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

// Deterministic pseudo-random in [0,1) so particles are stable across frames.
private fun pseudo(seed: Int): Float {
    var x = seed * 1103515245 + 12345
    x = x xor (x ushr 13)
    x *= 1274126177
    return ((x ushr 8) and 0xFFFF) / 65535f
}

/**
 * Lightweight animated Canvas backdrop per theme world. Draws only a few
 * dozen primitives, freezes when the system asks for reduced motion, and
 * stops with the frame clock when the app is in the background.
 */
@Composable
fun AnimatedThemeBackground(theme: GameShelfTheme, modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val progress: Float = if (reduceMotion) {
        0.3f
    } else {
        val transition = rememberInfiniteTransition(label = "theme-bg")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "theme-bg-progress"
        )
        animated
    }

    Box(modifier.background(Brush.verticalGradient(theme.gradient))) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val t = progress
            when (theme.id) {
                "blue" -> { // cyber grid drifting toward viewer
                    val step = w / 8f
                    for (i in 0..8) {
                        drawLine(
                            theme.primary.copy(alpha = 0.10f),
                            Offset(i * step, 0f), Offset(i * step, h), strokeWidth = 1.5f
                        )
                    }
                    val rows = 10
                    for (i in 0..rows) {
                        val frac = ((i.toFloat() / rows) + t) % 1f
                        val y = frac * frac * h
                        drawLine(
                            theme.primary.copy(alpha = 0.05f + frac * 0.14f),
                            Offset(0f, y), Offset(w, y), strokeWidth = 1.5f
                        )
                    }
                }
                "red" -> { // rising embers
                    repeat(42) { i ->
                        val x = pseudo(i * 3 + 1) * w
                        val speed = 0.4f + pseudo(i * 3 + 2)
                        val y = h - (((pseudo(i * 3 + 3) + t * speed) % 1f) * h)
                        val sway = sin((t * 2f * PI + i).toDouble()).toFloat() * 14f
                        val r = 1.5f + pseudo(i * 7) * 3.5f
                        drawCircle(
                            color = if (i % 4 == 0) Color(0xFFFFB03A) else theme.primary,
                            radius = r,
                            center = Offset(x + sway, y),
                            alpha = 0.25f + pseudo(i * 11) * 0.5f
                        )
                    }
                }
                "green" -> { // matrix rain columns
                    val cols = 18
                    val colW = w / cols
                    for (c in 0 until cols) {
                        val speed = 0.5f + pseudo(c * 5 + 1)
                        val head = ((pseudo(c * 5 + 2) + t * speed) % 1.3f) * h
                        for (k in 0 until 7) {
                            val y = head - k * 26f
                            if (y < -20f || y > h + 20f) continue
                            drawRect(
                                color = theme.primary,
                                topLeft = Offset(c * colW + colW * 0.3f, y),
                                size = Size(colW * 0.4f, 14f),
                                alpha = (0.55f - k * 0.07f).coerceAtLeast(0.05f)
                            )
                        }
                    }
                }
                "orange" -> { // arcade pixels + scanlines
                    repeat(36) { i ->
                        val cell = 14f + pseudo(i * 13) * 18f
                        val x = pseudo(i * 3 + 1) * w
                        val y = ((pseudo(i * 3 + 2) + t * (0.15f + pseudo(i) * 0.25f)) % 1f) * h
                        drawRect(
                            color = if (i % 3 == 0) theme.secondary else theme.primary,
                            topLeft = Offset(x, y),
                            size = Size(cell, cell),
                            alpha = 0.10f + pseudo(i * 17) * 0.22f
                        )
                    }
                    var y = (t * 90f) % 90f
                    while (y < h) {
                        drawLine(Color.Black.copy(alpha = 0.18f), Offset(0f, y), Offset(w, y), 2f)
                        y += 90f
                    }
                }
                "cyan" -> { // synthwave sun + horizon grid
                    val sunR = w * 0.30f
                    val sunCenter = Offset(w / 2f, h * 0.34f + sin(t * 2f * PI).toFloat() * 8f)
                    drawCircle(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFFD319), theme.secondary),
                            startY = sunCenter.y - sunR, endY = sunCenter.y + sunR
                        ),
                        radius = sunR, center = sunCenter, alpha = 0.5f
                    )
                    // sun slits
                    for (i in 0 until 4) {
                        val y = sunCenter.y + sunR * (0.15f + i * 0.22f)
                        drawRect(
                            color = theme.background,
                            topLeft = Offset(sunCenter.x - sunR, y),
                            size = Size(sunR * 2f, 3f + i * 2.5f),
                            alpha = 0.55f
                        )
                    }
                    val horizon = h * 0.62f
                    for (i in -6..6) {
                        drawLine(
                            theme.primary.copy(alpha = 0.22f),
                            Offset(w / 2f + i * w * 0.03f, horizon),
                            Offset(w / 2f + i * w * 0.22f, h), strokeWidth = 1.5f
                        )
                    }
                    for (i in 0..6) {
                        val frac = ((i.toFloat() / 6f) + t) % 1f
                        val y = horizon + frac * frac * (h - horizon)
                        drawLine(
                            theme.primary.copy(alpha = 0.08f + frac * 0.2f),
                            Offset(0f, y), Offset(w, y), strokeWidth = 1.5f
                        )
                    }
                }
                else -> { // purple neon: twinkling stars
                    repeat(70) { i ->
                        val x = pseudo(i * 3 + 1) * w
                        val y = pseudo(i * 3 + 2) * h
                        val twinkle = 0.35f + 0.65f *
                            ((sin((t * 4f * PI + i * 1.7).toDouble()).toFloat() + 1f) / 2f)
                        drawCircle(
                            color = if (i % 5 == 0) theme.primary else Color.White,
                            radius = 1.2f + pseudo(i * 7) * 2.2f,
                            center = Offset(x, y),
                            alpha = 0.15f + twinkle * 0.55f
                        )
                    }
                }
            }
        }
    }
}
