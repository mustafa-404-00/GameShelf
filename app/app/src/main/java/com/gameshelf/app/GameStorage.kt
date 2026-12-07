
package com.gameshelf.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Game(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val platform: String = "Android",
    val status: String = "Playing",
    val playtimeMinutes: Int = 0,
    val packageName: String = "",
    val addedAt: Long = System.currentTimeMillis(),
    val lastPlayedAt: Long = 0L
)

class GameStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "gameshelf_data",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_GAMES = "games"
    }

    fun getGames(): List<Game> {
        return try {
            val saved = prefs.getString(KEY_GAMES, "[]") ?: "[]"
            val array = JSONArray(saved)
            val games = mutableListOf<Game>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val game = parseGame(item) ?: continue
                games.add(game)
            }

            games
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseGame(item: JSONObject): Game? {
        val title = item.optString("title", "").trim()
        if (title.isEmpty()) return null

        return Game(
            id = item.optString("id")
                .takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString(),
            title = title,
            platform = item.optString("platform", "Android")
                .ifBlank { "Android" },
            status = item.optString("status", "Playing")
                .ifBlank { "Playing" },
            playtimeMinutes = item.optInt("playtimeMinutes", 0)
                .coerceAtLeast(0),
            packageName = item.optString("packageName", ""),
            addedAt = item.optLong("addedAt", System.currentTimeMillis())
                .coerceAtLeast(0L),
            lastPlayedAt = item.optLong("lastPlayedAt", 0L)
                .coerceAtLeast(0L)
        )
    }

    private fun gameToJson(game: Game): JSONObject {
        return JSONObject().apply {
            put("id", game.id)
            put("title", game.title)
            put("platform", game.platform)
            put("status", game.status)
            put("playtimeMinutes", game.playtimeMinutes.coerceAtLeast(0))
            put("packageName", game.packageName)
            put("addedAt", game.addedAt)
            put("lastPlayedAt", game.lastPlayedAt)
        }
    }

    fun saveGames(games: List<Game>) {
        val array = JSONArray()

        games.forEach { game ->
            if (game.title.isNotBlank()) {
                array.put(gameToJson(game))
            }
        }

        prefs.edit()
            .putString(KEY_GAMES, array.toString())
            .apply()
    }

    fun addGame(game: Game) {
        val games = getGames().toMutableList()
        games.removeAll { it.id == game.id }
        games.add(game)
        saveGames(games)
    }

    fun updateGame(updatedGame: Game) {
        val games = getGames().toMutableList()
        val index = games.indexOfFirst { it.id == updatedGame.id }

        if (index == -1) {
            games.add(updatedGame)
        } else {
            games[index] = updatedGame
        }

        saveGames(games)
    }

    fun deleteGame(id: String) {
        saveGames(getGames().filterNot { it.id == id })
    }

    fun getGame(id: String): Game? {
        return getGames().firstOrNull { it.id == id }
    }

    fun addPlaytime(id: String, minutes: Int) {
        if (minutes <= 0) return

        val games = getGames().toMutableList()
        val index = games.indexOfFirst { it.id == id }

        if (index == -1) return

        val oldGame = games[index]

        games[index] = oldGame.copy(
            playtimeMinutes = (
                oldGame.playtimeMinutes.toLong() + minutes
            ).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            lastPlayedAt = System.currentTimeMillis()
        )

        saveGames(games)
    }

    fun getTotalPlaytime(): Int {
        return getGames().sumOf {
            it.playtimeMinutes.coerceAtLeast(0)
        }
    }

    fun clearAllGames() {
        prefs.edit()
            .remove(KEY_GAMES)
            .apply()
    }

    fun exportData(): String {
        val gamesArray = JSONArray()

        getGames().forEach { game ->
            gamesArray.put(gameToJson(game))
        }

        return JSONObject().apply {
            put("app", "GameShelf")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("games", gamesArray)
        }.toString(2)
    }

    fun importData(json: String): Boolean {
        return try {
            if (json.isBlank()) return false

            val root = JSONObject(json)
            val array = root.optJSONArray("games") ?: return false

            val imported = mutableListOf<Game>()
            val importedIds = mutableSetOf<String>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: return false
                val game = parseGame(item) ?: return false

                // Ensure every imported game has a unique ID.
                val uniqueGame = if (game.id in importedIds) {
                    game.copy(id = UUID.randomUUID().toString())
                } else {
                    game
                }

                importedIds.add(uniqueGame.id)
                imported.add(uniqueGame)
            }

            // Save only after the complete backup has been validated.
            saveGames(imported)
            true
        } catch (_: Exception) {
            false
        }
    }
}
