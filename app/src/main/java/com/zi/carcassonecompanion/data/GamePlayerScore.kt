package com.zi.carcassonecompanion.data

import androidx.room.Embedded

data class GamePlayerScore
(
    @Embedded(prefix = "game_") val game: GameEntity,
    @Embedded(prefix = "player_") val player: PlayerEntity,
    val score: Int
)