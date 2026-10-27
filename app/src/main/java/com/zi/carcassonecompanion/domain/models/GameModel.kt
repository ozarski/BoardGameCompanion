package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.entity.GameEntity

data class GameModel (
    val id: Long,
    val gameTypeId: Long,
    val gameTypeName: String,
    val date: Long,
    val playersWithPoints: Map<PlayerModel, Int> = emptyMap()
) {
    fun toEntity(): GameEntity {
        return GameEntity(
            id = id,
            gameTypeId = gameTypeId,
            date = date
        )
    }
}