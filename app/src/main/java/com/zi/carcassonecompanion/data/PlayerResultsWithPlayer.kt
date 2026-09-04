package com.zi.carcassonecompanion.data

import androidx.room.Embedded

data class PlayerResultsWithPlayer
(
    @Embedded val playerResult: PlayerResultEntity,
    @Embedded(prefix = "player_") val player: PlayerEntity
)