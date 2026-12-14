package com.gameshelf.app.core.settings

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Arabic UI labels and small formatters shared across screens. */
object Strings {

    fun statusLabel(status: GameStatus): String = when (status) {
        GameStatus.PLAYING -> "بلعبها"
        GameStatus.COMPLETED -> "خلّصتها"
        GameStatus.WISHLIST -> "عايز ألعبها"
        GameStatus.PAUSED -> "وقّفتها"
    }

    fun platformLabel(platform: Platform): String = when (platform) {
        Platform.ANDROID -> "أندرويد"
        Platform.PC -> "PC"
        Platform.PS5 -> "PS5"
        Platform.PS4 -> "PS4"
        Platform.XBOX -> "Xbox"
        Platform.SWITCH -> "Switch"
        Platform.OTHER -> "أخرى"
    }

    /** Display label for a game's platform, honoring a custom label for OTHER/retro. */
    fun platformLabel(game: Game): String =
        game.platformLabel?.takeIf { it.isNotBlank() } ?: platformLabel(game.platform)

    fun themeArabicName(themeId: String): String = when (themeId) {
        "purple" -> "ليالي النيون"
        "blue" -> "شبكة سايبر"
        "red" -> "ساحة قرمزية"
        "green" -> "ماتريكس"
        "orange" -> "أركيد كلاسيك"
        "cyan" -> "سينثويف"
        else -> themeId
    }

    fun formatPlaytime(totalMinutes: Long): String {
        if (totalMinutes <= 0L) return "لسه ما لعبتش"
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours == 0L -> "$minutes دقيقة"
            minutes == 0L -> "$hours ساعة"
            else -> "$hours ساعة و$minutes دقيقة"
        }
    }

    fun formatDate(epochMillis: Long?): String {
        if (epochMillis == null || epochMillis <= 0L) return "—"
        return SimpleDateFormat("d MMMM yyyy", Locale("ar")).format(Date(epochMillis))
    }

    /** Lowercase, punctuation-free form used for local search and de-duplication. */
    fun normalizeTitle(title: String): String =
        title.lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
