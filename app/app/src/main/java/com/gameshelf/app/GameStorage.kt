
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

    private val prefs = context.applicationContext
        .getSharedPreferences("gameshelf_data", Context.MODE_PRIVATE)

    fun getGames(): List<Game> {
        val saved = prefs.getString("games", "[]") ?: "[]"
        val array = JSONArray(saved)
        val games = mutableListOf<Game>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue

            games.add(
                Game(
                    id = item.optString("id", UUID.randomUUID().toString()),
                    title = item.optString("title", ""),
                    platform = item.optString("platform", "Android"),
                    status = item.optString("status", "Playing"),
                    playtimeMinutes = item.optInt("playtimeMinutes", 0),
                    packageName = item.optString("packageName", ""),
                    addedAt = item.optLong("addedAt", System.currentTimeMillis()),
                    lastPlayedAt = item.optLong("lastPlayedAt", 0L)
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
                put("packageName", game.packageName)
                put("addedAt", game.addedAt)
                put("lastPlayedAt", game.lastPlayedAt)
            }

            array.put(item)
        }

        prefs.edit()
            .putString("games", array.toString())
            .apply()
    }

    fun addGame(game: Game) {
        val games = getGames().toMutableList()

        if (games.none { it.id == game.id }) {
            games.add(game)
            saveGames(games)
        }
    }

    fun updateGame(updatedGame: Game) {
        val games = getGames().map { game ->
            if (game.id == updatedGame.id) updatedGame else game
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

        val games = getGames().map { game ->
            if (game.id == id) {
                game.copy(
                    playtimeMinutes = game.playtimeMinutes + minutes,
                    lastPlayedAt = System.currentTimeMillis()
                )
            } else {
                game
            }
        }

        saveGames(games)
    }

    fun getTotalPlaytime(): Int {
        return getGames().sumOf { it.playtimeMinutes }
    }

    fun clearAllGames() {
        prefs.edit().remove("games").apply()
    }

    fun exportData(): String {
        return JSONObject().apply {
            put("app", "GameShelf")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("games", JSONArray().apply {
                getGames().forEach { game ->
                    put(
                        JSONObject().apply {
                            put("id", game.id)
                            put("title", game.title)
                            put("platform", game.platform)
                            put("status", game.status)
                            put("playtimeMinutes", game.playtimeMinutes)
                            put("packageName", game.packageName)
                            put("addedAt", game.addedAt)
                            put("lastPlayedAt", game.lastPlayedAt)
                        }
                    )
                }
            })
        }.toString(2)
    }

    fun importData(json: String): Boolean {
        return try {
            val root = JSONObject(json)
            val array = root.getJSONArray("games")
            val imported = mutableListOf<Game>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                val title = item.optString("title", "").trim()
                if (title.isNotEmpty()) {
                    imported.add(
                        Game(
                            id = item.optString("id").ifBlank {
                                UUID.randomUUID().toString()
                            },
                            title = title,
                            platform = item.optString("platform", "Android"),
                            status = item.optString("status", "Playing"),
                            playtimeMinutes = item.optInt("playtimeMinutes", 0),
                            packageName = item.optString("packageName", ""),
                            addedAt = item.optLong("addedAt", System.currentTimeMillis()),
                            lastPlayedAt = item.optLong("lastPlayedAt", 0L)
                        )
                    )
                }
            }

            saveGames(imported)
            true
        } catch (_: Exception) {
            false
        }
    }
}
