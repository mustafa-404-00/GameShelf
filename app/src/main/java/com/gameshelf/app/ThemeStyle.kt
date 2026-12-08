package com.gameshelf.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ThemeStyle(
    val cardShape: Shape = RoundedCornerShape(16.dp),
    val bigShape: Shape = RoundedCornerShape(22.dp),
    val glow: Color = Color.Transparent,
    val borderWidth: Dp = 1.dp,
    val fontFamily: FontFamily = FontFamily.Default
)

val LocalThemeStyle = compositionLocalOf { ThemeStyle() }

@Composable
fun Modifier.themedCard(surface: Color, big: Boolean = false): Modifier {
    val style = LocalThemeStyle.current
    val shape = if (big) style.bigShape else style.cardShape
    return this
        .background(surface, shape)
        .border(style.borderWidth, style.glow, shape)
}

fun GameShelfTheme.toStyle(): ThemeStyle {
    val small = corner.dp
    val large = (corner + 6).dp

    val card: Shape
    val big: Shape

    when (shape) {
        "cut" -> {
            card = CutCornerShape(topStart = small, bottomEnd = small)
            big = CutCornerShape(topStart = large, bottomEnd = large)
        }
        "square" -> {
            card = RoundedCornerShape(4.dp)
            big = RoundedCornerShape(6.dp)
        }
        else -> {
            card = RoundedCornerShape(small)
            big = RoundedCornerShape(large)
        }
    }

    return ThemeStyle(
        cardShape = card,
        bigShape = big,
        glow = primary.copy(alpha = 0.55f),
        borderWidth = if (shape == "square") 2.dp else 1.dp,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
    )
}
