package com.gameshelf.app

import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GameStatus
import com.gameshelf.app.core.model.Platform
import com.gameshelf.app.core.model.dedupeGames
import com.gameshelf.app.core.model.legacyPlatformToPlatform
import com.gameshelf.app.core.model.legacyStatusToGameStatus
import com.gameshelf.app.core.model.normalizeTitle
import org.junit.Assert.assertEquals
import org.junit.Test

class MigrationLogicTest {

    @Test
    fun normalizeTitle_lowercasesStripsPunctuationCollapsesSpaces() {
        assertEquals("the witcher 3 wild hunt", normalizeTitle("  The Witcher 3:  Wild-Hunt! "))
        assertEquals("hades ii", normalizeTitle("Hades II"))
        assertEquals("", normalizeTitle("!!!"))
    }

    @Test
    fun legacyStatus_mapsAllKnownValuesCaseInsensitively() {
        assertEquals(GameStatus.PLAYING, legacyStatusToGameStatus("Playing"))
        assertEquals(GameStatus.PLAYING, legacyStatusToGameStatus("PLAYING"))
        assertEquals(GameStatus.COMPLETED, legacyStatusToGameStatus("Completed"))
        assertEquals(GameStatus.WISHLIST, legacyStatusToGameStatus("Wishlist"))
        assertEquals(GameStatus.PAUSED, legacyStatusToGameStatus("Paused"))
        assertEquals(GameStatus.PAUSED, legacyStatusToGameStatus("On Hold"))
        assertEquals(GameStatus.PAUSED, legacyStatusToGameStatus("Dropped"))
        assertEquals(GameStatus.WISHLIST, legacyStatusToGameStatus("Backlog"))
    }

    @Test
    fun legacyStatus_unknownOrEmptyFallsBackToWishlist() {
        assertEquals(GameStatus.WISHLIST, legacyStatusToGameStatus(null))
        assertEquals(GameStatus.WISHLIST, legacyStatusToGameStatus(""))
        assertEquals(GameStatus.WISHLIST, legacyStatusToGameStatus("something-else"))
    }

    @Test
    fun legacyPlatform_mapsAllKnownValues() {
        assertEquals(Platform.ANDROID, legacyPlatformToPlatform("Android"))
        assertEquals(Platform.PC, legacyPlatformToPlatform("PC"))
        assertEquals(Platform.PC, legacyPlatformToPlatform("Windows"))
        assertEquals(Platform.PS5, legacyPlatformToPlatform("PS5"))
        assertEquals(Platform.PS5, legacyPlatformToPlatform("PlayStation 5"))
        assertEquals(Platform.PS4, legacyPlatformToPlatform("PS4"))
        assertEquals(Platform.XBOX, legacyPlatformToPlatform("Xbox Series X"))
        assertEquals(Platform.SWITCH, legacyPlatformToPlatform("Switch"))
        assertEquals(Platform.SWITCH, legacyPlatformToPlatform("Nintendo"))
        assertEquals(Platform.OTHER, legacyPlatformToPlatform("Sega Genesis"))
        assertEquals(Platform.OTHER, legacyPlatformToPlatform(null))
        assertEquals(Platform.OTHER, legacyPlatformToPlatform(""))
    }

    @Test
    fun dedupe_byPackageName_newestWinsAndKeepsLargestManualPlaytime() {
        val older = Game(
            id = "a", title = "Hades", packageName = "com.hades",
            manualPlaytimeMinutes = 500, updatedAt = 100
        )
        val newer = Game(
            id = "b", title = "Hades (updated)", packageName = "com.hades",
            manualPlaytimeMinutes = 10, updatedAt = 200
        )
        val result = dedupeGames(listOf(older, newer))
        assertEquals(1, result.size)
        assertEquals("b", result[0].id)
        assertEquals(500L, result[0].manualPlaytimeMinutes)
    }

    @Test
    fun dedupe_byNormalizedTitleAndPlatform_whenNoPackage() {
        val a = Game(id = "a", title = "Stardew Valley!", platform = Platform.PC, updatedAt = 1)
        val b = Game(id = "b", title = "stardew valley", platform = Platform.PC, updatedAt = 2)
        val otherPlatform = Game(
            id = "c", title = "Stardew Valley", platform = Platform.SWITCH, updatedAt = 3
        )
        val result = dedupeGames(listOf(a, b, otherPlatform))
        assertEquals(2, result.size)
        assertEquals(setOf("b", "c"), result.map { it.id }.toSet())
    }

    @Test
    fun dedupe_blankPackageFallsBackToTitleKey() {
        val a = Game(id = "a", title = "Celeste", packageName = "  ", updatedAt = 1)
        val b = Game(id = "b", title = "Celeste", packageName = null, updatedAt = 2)
        assertEquals(1, dedupeGames(listOf(a, b)).size)
    }

    @Test
    fun dedupe_keepsDistinctGamesUntouched() {
        val games = listOf(
            Game(id = "a", title = "Hades", packageName = "com.hades"),
            Game(id = "b", title = "Celeste", packageName = "com.celeste"),
            Game(id = "c", title = "Hades", platform = Platform.PC)
        )
        assertEquals(3, dedupeGames(games).size)
    }
}
