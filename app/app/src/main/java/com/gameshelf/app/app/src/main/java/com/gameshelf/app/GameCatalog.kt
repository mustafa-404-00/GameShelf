
package com.gameshelf.app

data class CatalogGame(
    val title: String,
    val platform: String,
    val genre: String,
    val description: String,
    val packageName: String = ""
)

object GameCatalog {

    private val games = listOf(
        CatalogGame(
            "Minecraft",
            "Android",
            "Sandbox",
            "Explore, build and survive in an open world.",
            "com.mojang.minecraftpe"
        ),
        CatalogGame(
            "PUBG Mobile",
            "Android",
            "Battle Royale",
            "A competitive multiplayer survival shooter.",
            "com.tencent.ig"
        ),
        CatalogGame(
            "Call of Duty Mobile",
            "Android",
            "Action",
            "Multiplayer combat and battle royale.",
            "com.activision.callofduty.shooter"
        ),
        CatalogGame(
            "Genshin Impact",
            "Android",
            "RPG",
            "Explore a fantasy world with elemental powers.",
            "com.miHoYo.GenshinImpact"
        ),
        CatalogGame(
            "Stardew Valley",
            "Android",
            "Simulation",
            "Build a farm and discover a peaceful town.",
            "com.chucklefish.stardewvalley"
        ),
        CatalogGame(
            "Terraria",
            "Android",
            "Adventure",
            "Dig, fight, explore and build.",
            "com.and.games505.TerrariaPaid"
        ),
        CatalogGame(
            "Dead Cells",
            "Android",
            "Action",
            "A challenging roguevania adventure.",
            "com.playdigious.deadcells.mobile"
        ),
        CatalogGame(
            "Among Us",
            "Android",
            "Party",
            "Find the impostor among your crew.",
            "com.innersloth.spacemafia"
        ),
        CatalogGame(
            "Roblox",
            "Android",
            "Platform",
            "Play and create experiences with others.",
            "com.roblox.client"
        ),
        CatalogGame(
            "Asphalt 9",
            "Android",
            "Racing",
            "High-speed arcade racing.",
            "com.gameloft.android.ANMP.GloftA9HM"
        ),
        CatalogGame(
            "Elden Ring",
            "PlayStation",
            "Action RPG",
            "Explore the Lands Between.",
        ),
        CatalogGame(
            "God of War",
            "PlayStation",
            "Action Adventure",
            "A journey through Norse mythology."
        ),
        CatalogGame(
            "Red Dead Redemption 2",
            "PlayStation",
            "Open World",
            "An open-world western adventure."
        ),
        CatalogGame(
            "The Last of Us Part II",
            "PlayStation",
            "Survival",
            "A story-driven post-apocalyptic adventure."
        ),
        CatalogGame(
            "Forza Horizon 5",
            "Xbox",
            "Racing",
            "Explore an open-world racing festival."
        ),
        CatalogGame(
            "Halo Infinite",
            "Xbox",
            "Shooter",
            "A science-fiction action shooter."
        ),
        CatalogGame(
            "Cyberpunk 2077",
            "PC",
            "RPG",
            "Explore the futuristic Night City."
        ),
        CatalogGame(
            "Baldur's Gate 3",
            "PC",
            "RPG",
            "A fantasy role-playing adventure."
        ),
        CatalogGame(
            "The Witcher 3",
            "PC",
            "RPG",
            "A fantasy open-world adventure."
        ),
        CatalogGame(
            "Hades",
            "PC",
            "Roguelike",
            "Fight your way out of the Underworld."
        )
    )

    fun search(query: String): List<CatalogGame> {
        if (query.isBlank()) return emptyList()

        return games.filter {
            it.title.contains(query.trim(), ignoreCase = true) ||
            it.genre.contains(query.trim(), ignoreCase = true) ||
            it.platform.contains(query.trim(), ignoreCase = true)
        }
    }

    fun getAll(): List<CatalogGame> = games

    fun getByPlatform(platform: String): List<CatalogGame> {
        return games.filter {
            it.platform.equals(platform, ignoreCase = true)
        }
    }

    fun getByTitle(title: String): CatalogGame? {
        return games.firstOrNull {
            it.title.equals(title.trim(), ignoreCase = true)
        }
    }

    fun getPlatforms(): List<String> {
        return games.map { it.platform }.distinct()
    }
}
