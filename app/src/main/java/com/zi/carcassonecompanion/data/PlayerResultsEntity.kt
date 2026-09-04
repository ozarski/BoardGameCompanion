package com.zi.carcassonecompanion.data

import androidx.room.Entity


@Entity(tableName = "player_results", primaryKeys = ["gameId", "playerId"])
class PlayerResultEntity(
    val gameId: Long,
    val playerId: Long,
    val finalScore: Int
)