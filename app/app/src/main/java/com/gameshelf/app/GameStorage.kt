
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

    fun getGames(): List<Game> {
        return try {
            val saved = prefs.getString("games", "[]") ?: "[]"
            val array = JSONArray(saved)
            val games = mutableListOf<Game>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue

                val title = item.optString("title", "").trim()
                if (title.isEmpty()) continue

                games.add(
                    Game(
                        id = item.optString("id", UUID.randomUUID().toString()),
                        title = title,
                        platform = item.optString("platform", "Android"),
                        status = item.optString("status", "Playing"),
                        playtimeMinutes = item.optInt("playtimeMinutes", 0)
                            .coerceAtLeast(0),
                        packageName = item.optString("packageName", ""),
                        addedAt = item.optLong("addedAt", System.currentTimeMillis()),
                        lastPlayedAt = item.optLong("lastPlayedAt", 0L)
                    )
                )
            }

            games
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveGames(games: List<Game>) {
        val array = JSONArray()

        games.forEach { game ->
            array.put(
                JSONObject().apply {
                    put("id", game.id)
                    put("title", game.title)
                    put("platform", game.platform)
                    put("status", game.status)
                    put("playtimeMinutes", game.playtimeMinutes.coerceAtLeast(0))
                    put("packageName", game.packageName)
                    put("addedAt", game.addedAt)
                    put("lastPlayedAt", game.lastPlayedAt)
                }
            )
        }

        prefs.edit()
            .putString("games", array.toString())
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
        saveGames(
            getGames().filterNot { it.id == id }
        )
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
            .remove("games")
            .apply()
    }

    fun exportData(): String {
        val gamesArray = JSONArray()

        getGames().forEach { game ->
            gamesArray.put(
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

        return JSONObject().apply {
            put("app", "GameShelf")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("games", gamesArray)
        }.toString(2)
    }

    fun importData(json: String): Boolean {
        return try {
            val root = JSONObject(json)
            val array = root.optJSONArray("games") ?: return false
            val imported = mutableListOf<Game>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue

                val title = item.optString("title", "").trim()
                if (title.isEmpty()) continue

                imported.add(
                    Game(
                        id = item.optString(
                            "id",
                            UUID.randomUUID().toString()
                        ),
                        title = title,
                        platform = item.optString("platform", "Android"),
                        status = item.optString("status", "Playing"),
                        playtimeMinutes = item.optInt(
                            "playtimeMinutes",
                            0
                        ).coerceAtLeast(0),
                        packageName = item.optString("packageName", ""),
                        addedAt = item.optLong(
                            "addedAt",
                            System.currentTimeMillis()
                        ),
                        lastPlayedAt = item.optLong("lastPlayedAt", 0L)
                    )
                )
            }

            saveGames(imported)
            true

        } catch (e: Exception) {
            false
        }
    }
}
