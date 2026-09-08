package com.zi.carcassonecompanion.domain.models

import com.zi.carcassonecompanion.data.PointTypeEntity

data class PointTypeModel(
    val id: Long = 0,
    val name: String
){
    fun toEntity() = PointTypeEntity(
        id = this.id,
        name = this.name
    )
}