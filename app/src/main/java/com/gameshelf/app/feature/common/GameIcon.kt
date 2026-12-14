package com.gameshelf.app.feature.common

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.gameshelf.app.core.model.Game
import kotlin.math.abs

/** Stable color derived from a title, used for cover-less games. */
fun titleColor(title: String): Color {
    val hue = (abs(title.hashCode()) % 360).toFloat()
    return Color.hsl(hue, 0.55f, 0.42f)
}

/**
 * Game cover: the remote image when available, otherwise a designed
 * fallback (first letter over a title-derived gradient) — never a gray box.
 */
@Composable
fun GameCover(
    game: Game,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 14
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Box(modifier.clip(shape)) {
        if (!game.coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = game.coverUrl,
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CoverFallback(game.title, Modifier.fillMaxSize())
        }
    }
}

@Composable
fun CoverFallback(title: String, modifier: Modifier = Modifier) {
    val base = titleColor(title)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(base, base.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.65f)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.trim().firstOrNull()?.uppercase() ?: "؟",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 44.sp,
            fontWeight = FontWeight.Black
        )
    }
}

/**
 * Dominant saturated color sampled from the cover bitmap (simple grid
 * sampling through Coil), so the details screen can tint itself from the
 * game's own art. Null while loading or when there is no usable cover.
 */
@Composable
fun rememberDominantColor(coverUrl: String?): State<Color?> {
    val context = LocalContext.current
    val state = remember(coverUrl) { mutableStateOf<Color?>(null) }
    LaunchedEffect(coverUrl) {
        if (coverUrl.isNullOrBlank()) return@LaunchedEffect
        val loader = ImageLoader(context)
        val request = ImageRequest.Builder(context)
            .data(coverUrl)
            .allowHardware(false)
            .size(96, 96)
            .build()
        val result = runCatching { loader.execute(request) }.getOrNull()
        val bitmap = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
        state.value = bitmap?.let { sampleDominantColor(it) }
    }
    return state
}

private fun sampleDominantColor(bitmap: Bitmap): Color? {
    if (bitmap.width == 0 || bitmap.height == 0) return null
    var rSum = 0L; var gSum = 0L; var bSum = 0L; var count = 0
    var rAll = 0L; var gAll = 0L; var bAll = 0L; var allCount = 0
    val stepX = (bitmap.width / 16).coerceAtLeast(1)
    val stepY = (bitmap.height / 16).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val pixel = bitmap.getPixel(x, y)
            val r = android.graphics.Color.red(pixel)
            val g = android.graphics.Color.green(pixel)
            val b = android.graphics.Color.blue(pixel)
            rAll += r; gAll += g; bAll += b; allCount++
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            val saturation = if (max == 0) 0f else (max - min).toFloat() / max
            val value = max / 255f
            if (saturation > 0.28f && value in 0.18f..0.95f) {
                rSum += r; gSum += g; bSum += b; count++
            }
            x += stepX
        }
        y += stepY
    }
    return when {
        count > 0 -> Color(
            (rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt()
        )
        allCount > 0 -> Color(
            (rAll / allCount).toInt(), (gAll / allCount).toInt(), (bAll / allCount).toInt()
        )
        else -> null
    }
}

/** Small square game icon (cover thumbnail or letter fallback). */
@Composable
fun GameIcon(game: Game, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp))) {
        if (!game.coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = game.coverUrl,
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(titleColor(game.title)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = game.title.trim().firstOrNull()?.uppercase() ?: "؟",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
