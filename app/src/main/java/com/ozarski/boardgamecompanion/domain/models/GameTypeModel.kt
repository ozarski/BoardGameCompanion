package com.ozarski.boardgamecompanion.domain.models

import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity

data class GameTypeModel(
    val id: Long = 0,
    val name: String
) {
    fun toEntity() = GameTypeEntity(
        id = this.id,
        name = this.name
    )

}