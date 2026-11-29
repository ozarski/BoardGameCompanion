package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Embedded

data class GamePlayerScore
    (
    @Embedded(prefix = "game_") val game: GameEntity,
    @Embedded(prefix = "player_") val player: PlayerEntity,
    val gameTypeName: String,
    val score: Int
)