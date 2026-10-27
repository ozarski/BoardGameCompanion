package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.entity.GameTypeEntity

data class GameTypeModel(
    val id: Long = 0,
    val name: String
) {
    fun toEntity() = GameTypeEntity(
        id = this.id,
        name = this.name
    )

}