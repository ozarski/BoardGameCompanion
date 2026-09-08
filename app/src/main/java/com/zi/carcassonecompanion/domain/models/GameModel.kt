package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.GameEntity

data class GameModel (
    val id: Long,
    val date: Long,
    val playersWithPoints: Map<PlayerModel, PlayerPointResultModel> = emptyMap()
) {
    fun toEntity(): GameEntity {
        return GameEntity(
            id = id,
            date = date
        )
    }
}