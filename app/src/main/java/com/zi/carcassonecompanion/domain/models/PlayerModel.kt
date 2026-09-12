package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.entity.PlayerEntity

data class PlayerModel (
    val id: Long = 0,
    val name: String
) {
    fun toEntity(): PlayerEntity {
        return PlayerEntity(
            id = id,
            name = name
        )
    }
}
