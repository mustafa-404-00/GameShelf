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
    val addedAt: Long = System.currentTimeMillis()
)

class GameStorage(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("gameshelf_data", Context.MODE_PRIVATE)

    fun getGames(): List<Game> {
        val saved = prefs.getString("games", "[]") ?: "[]"
        val array = JSONArray(saved)
        val games = mutableListOf<Game>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)

            games.add(
                Game(
                    id = item.optString("id"),
                    title = item.optString("title"),
                    platform = item.optString("platform", "Android"),
                    status = item.optString("status", "Playing"),
                    playtimeMinutes = item.optInt("playtimeMinutes", 0),
                    addedAt = item.optLong("addedAt", 0L)
                )
            )
        }

        return games
    }

    fun saveGames(games: List<Game>) {
        val array = JSONArray()

        games.forEach { game ->
            val item = JSONObject().apply {
                put("id", game.id)
                put("title", game.title)
                put("platform", game.platform)
                put("status", game.status)
                put("playtimeMinutes", game.playtimeMinutes)
                put("addedAt", game.addedAt)
            }
            array.put(item)
        }

        prefs.edit()
            .putString("games", array.toString())
            .apply()
    }

    fun addGame(game: Game) {
        val games = getGames().toMutableList()
        games.add(game)
        saveGames(games)
    }

    fun deleteGame(id: String) {
        saveGames(getGames().filterNot { it.id == id })
    }

    fun updateGame(updatedGame: Game) {
        val games = getGames().map {
            if (it.id == updatedGame.id) updatedGame else it
        }
        saveGames(games)
    }
}
