package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.entity.PointTypeEntity

data class PointTypeModel(
    val id: Long = 0,
    val gameTypeId: Long,
    val name: String
){
    fun toEntity() = PointTypeEntity(
        id = this.id,
        gameTypeId = this.gameTypeId,
        name = this.name
    )
}