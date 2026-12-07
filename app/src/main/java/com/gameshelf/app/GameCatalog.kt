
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

        // Android
        CatalogGame("Minecraft", "Android", "Sandbox", "Build and explore unlimited worlds"),
        CatalogGame("PUBG Mobile", "Android", "Battle Royale", "Online multiplayer battle royale"),
        CatalogGame("Call of Duty Mobile", "Android", "FPS", "Mobile first-person shooter"),
        CatalogGame("Genshin Impact", "Android", "RPG", "Open-world action role-playing game"),
        CatalogGame("Stardew Valley", "Android", "Simulation", "Farming and life simulation"),
        CatalogGame("Terraria", "Android", "Sandbox", "Explore, build and fight"),
        CatalogGame("Dead Cells", "Android", "Roguelike", "Action platformer"),
        CatalogGame("Among Us", "Android", "Party", "Social deduction multiplayer"),
        CatalogGame("Roblox", "Android", "Sandbox", "User-created gaming experiences"),
        CatalogGame("Asphalt 9", "Android", "Racing", "Arcade racing game"),

        // PlayStation
        CatalogGame("Elden Ring", "PlayStation", "Action RPG", "Open-world fantasy adventure"),
        CatalogGame("God of War", "PlayStation", "Action", "Norse mythology adventure"),
        CatalogGame("Red Dead Redemption 2", "PlayStation", "Action Adventure", "Open-world western adventure"),
        CatalogGame("The Last of Us Part II", "PlayStation", "Survival", "Story-driven survival adventure"),

        // Xbox
        CatalogGame("Forza Horizon 5", "Xbox", "Racing", "Open-world racing"),
        CatalogGame("Halo Infinite", "Xbox", "FPS", "Sci-fi first-person shooter"),

        // PC
        CatalogGame("Cyberpunk 2077", "PC", "RPG", "Futuristic open-world RPG"),
        CatalogGame("Baldur's Gate 3", "PC", "RPG", "Fantasy role-playing adventure"),
        CatalogGame("The Witcher 3", "PC", "RPG", "Fantasy open-world adventure"),
        CatalogGame("Hades", "PC", "Roguelike", "Fast-paced mythological action")
    )

    fun search(query: String): List<CatalogGame> {
        if (query.isBlank()) return emptyList()

        return games.filter {
            it.title.contains(query.trim(), ignoreCase = true) ||
            it.genre.contains(query.trim(), ignoreCase = true) ||
            it.platform.contains(query.trim(), ignoreCase = true)
        }
    }

    fun getAll(): List<CatalogGame> {
        return games
    }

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

    fun addToLibrary(
        catalogGame: CatalogGame,
        storage: GameStorage
    ): Boolean {

        val existing = storage.getGames().any {
            it.title.equals(catalogGame.title, ignoreCase = true) &&
            it.platform.equals(catalogGame.platform, ignoreCase = true)
        }

        if (existing) return false

        storage.addGame(
            Game(
                title = catalogGame.title,
                platform = catalogGame.platform,
                status = "Backlog",
                packageName = catalogGame.packageName
            )
        )

        return true
    }
}
