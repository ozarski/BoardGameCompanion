package com.zi.carcassonecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zi.carcassonecompanion.domain.models.PointTypeModel

@Entity(tableName = "PointType")
data class PointTypeEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameTypeId: Long,
    val name: String,
    val isDeleted: Boolean = false
) {
    fun toDomainModel() = PointTypeModel(
        id = this.id,
        gameTypeId = this.gameTypeId,
        name = this.name
    )
}