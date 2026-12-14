package com.gameshelf.app.core.model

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
