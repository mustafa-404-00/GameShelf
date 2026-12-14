package com.gameshelf.app.core.model

/**
 * The four final game statuses (foundation plan, section 4).
 * Legacy values are converted once, during migration / import.
 */
enum class GameStatus {
    PLAYING,
    COMPLETED,
    WISHLIST,
    PAUSED
}

enum class GamePlatform {
    ANDROID,
    PC,
    PS5,
    PS4,
    XBOX,
    SWITCH,
    OTHER
}

enum class GameSource {
    MANUAL,
    INSTALLED_SCAN,
    RAWG_SEARCH,
    IMPORT
}
