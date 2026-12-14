package com.gameshelf.app

import com.gameshelf.app.core.data.local.LegacyGameConverter
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.model.GamePlatform
import com.gameshelf.app.core.model.GameSource
import com.gameshelf.app.core.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyGameConverterTest {

    @Test
    fun `legacy statuses convert per plan rules`() {
        assertEquals(
            GameStatus.PLAYING, LegacyGameConverter.mapStatus("Playing")
        )
        assertEquals(
            GameStatus.COMPLETED,
            LegacyGameConverter.mapStatus("Completed")
        )
        assertEquals(
            GameStatus.WISHLIST,
            LegacyGameConverter.mapStatus("Wishlist")
        )
        assertEquals(
            GameStatus.WISHLIST,
            LegacyGameConverter.mapStatus("Backlog")
        )
        assertEquals(
            GameStatus.PAUSED, LegacyGameConverter.mapStatus("Dropped")
        )
        assertEquals(
            GameStatus.PAUSED, LegacyGameConverter.mapStatus("On Hold")
        )
        assertEquals(
            GameStatus.WISHLIST, LegacyGameConverter.mapStatus("???")
        )
        assertEquals(
            GameStatus.WISHLIST, LegacyGameConverter.mapStatus("")
        )
        assertEquals(
            GameStatus.WISHLIST, LegacyGameConverter.mapStatus(null)
        )
    }

    @Test
    fun `legacy platforms convert and keep unknown labels`() {
        assertEquals(
            GamePlatform.ANDROID,
            LegacyGameConverter.mapPlatform("Android").first
        )
        assertEquals(
            GamePlatform.PC, LegacyGameConverter.mapPlatform("Steam").first
        )
        assertEquals(
            GamePlatform.SWITCH,
            LegacyGameConverter.mapPlatform("Nintendo Switch").first
        )
        val (platform, label) =
            LegacyGameConverter.mapPlatform("PlayStation")
        assertEquals(GamePlatform.OTHER, platform)
        assertEquals("PlayStation", label)
    }

    @Test
    fun `normalize title strips punctuation and keeps arabic`() {
        assertEquals(
            "the witcher 3 wild hunt",
            LegacyGameConverter.normalizeTitle("The Witcher 3: Wild-Hunt!")
        )
        assertEquals(
            "لعبة المغامرات",
            LegacyGameConverter.normalizeTitle("  لعبة المغامرات!  ")
        )
    }

    @Test
    fun `completed game gets completedAt, others do not`() {
        val done = LegacyGameConverter.legacyToEntity(
            Game(
                title = "Done Game", status = "Completed",
                addedAt = 1000L, lastPlayedAt = 2000L
            ),
            GameSource.IMPORT, now = 3000L
        )
        assertEquals(2000L, done.completedAt)

        val playing = LegacyGameConverter.legacyToEntity(
            Game(title = "Now Game", status = "Playing", addedAt = 1000L),
            GameSource.IMPORT, now = 3000L
        )
        assertNull(playing.completedAt)
    }

    @Test
    fun `round trip preserves legacy fields`() {
        val legacy = Game(
            id = "abc",
            title = "Hades",
            platform = "PC",
            status = "Playing",
            playtimeMinutes = 90,
            packageName = "",
            addedAt = 1000L,
            lastPlayedAt = 5000L
        )
        val back = LegacyGameConverter.entityToLegacy(
            LegacyGameConverter.legacyToEntity(
                legacy, GameSource.MANUAL, now = 6000L
            )
        )
        assertEquals(legacy, back)
    }

    @Test
    fun `dedupe by package keeps newer row and max playtime`() {
        val older = LegacyGameConverter.legacyToEntity(
            Game(
                id = "1", title = "Game", packageName = "com.x.game",
                playtimeMinutes = 300, addedAt = 1000L,
                lastPlayedAt = 2000L
            ),
            GameSource.IMPORT, now = 9000L
        )
        val newer = LegacyGameConverter.legacyToEntity(
            Game(
                id = "2", title = "Game", packageName = "com.x.game",
                playtimeMinutes = 120, addedAt = 1000L,
                lastPlayedAt = 8000L
            ),
            GameSource.IMPORT, now = 9000L
        )
        val result = LegacyGameConverter.dedupe(listOf(older, newer))
        assertEquals(1, result.size)
        assertEquals("2", result[0].id)
        assertEquals(300L, result[0].manualPlaytimeMinutes)
        assertEquals(1000L, result[0].addedAt)
    }

    @Test
    fun `dedupe by title and platform, different platform stays`() {
        fun entity(id: String, platform: String) =
            LegacyGameConverter.legacyToEntity(
                Game(
                    id = id, title = "Hades!", platform = platform,
                    addedAt = 1000L
                ),
                GameSource.IMPORT, now = 9000L
            )
        val result = LegacyGameConverter.dedupe(
            listOf(
                entity("1", "PC"),
                entity("2", "PC"),
                entity("3", "Nintendo Switch")
            )
        )
        assertEquals(2, result.size)
        assertTrue(result.any { it.platform == "SWITCH" })
    }

    @Test
    fun `every platform survives a legacy round trip`() {
        for (platform in listOf(
            "Android", "PC", "PS5", "PS4", "Xbox",
            "Nintendo Switch", "PlayStation", "iOS"
        )) {
            val entity = LegacyGameConverter.legacyToEntity(
                Game(title = "Game", platform = platform, addedAt = 1L),
                GameSource.MANUAL, now = 2L
            )
            val back = LegacyGameConverter.legacyToEntity(
                LegacyGameConverter.entityToLegacy(entity),
                GameSource.MANUAL, now = 3L
            )
            assertEquals(
                "platform $platform downgraded",
                entity.platform, back.platform
            )
            assertEquals(entity.platformLabel, back.platformLabel)
        }
    }

    @Test
    fun `dedupe keeps distinct other labels and empty titles`() {
        fun entity(id: String, title: String, platform: String) =
            LegacyGameConverter.legacyToEntity(
                Game(
                    id = id, title = title, platform = platform,
                    addedAt = 1000L
                ),
                GameSource.IMPORT, now = 9000L
            )
        val result = LegacyGameConverter.dedupe(
            listOf(
                entity("1", "Hades", "iOS"),
                entity("2", "Hades", "PlayStation"),
                entity("3", "!!!", "PC"),
                entity("4", "???", "PC")
            )
        )
        assertEquals(4, result.size)
    }

    @Test
    fun `merge keeps metadata and automatic playtime`() {
        val existing = LegacyGameConverter.legacyToEntity(
            Game(
                id = "1", title = "Hades", status = "Playing",
                playtimeMinutes = 60, addedAt = 1000L
            ),
            GameSource.RAWG_SEARCH, now = 2000L
        ).copy(
            coverUrl = "https://example.com/cover.jpg",
            autoPlaytimeMinutes = 45L,
            manualPlaytimeMinutes = 15L
        )
        val edited = Game(
            id = "1", title = "Hades", status = "Completed",
            playtimeMinutes = 120, addedAt = 1000L
        )
        val merged = LegacyGameConverter.mergeLegacyIntoEntity(
            existing, edited, now = 5000L
        )
        assertEquals("https://example.com/cover.jpg", merged.coverUrl)
        assertEquals(45L, merged.autoPlaytimeMinutes)
        assertEquals(75L, merged.manualPlaytimeMinutes)
        assertEquals(GameStatus.COMPLETED.name, merged.status)
        assertEquals(5000L, merged.completedAt)
    }
}
