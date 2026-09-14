package com.zi.carcassonecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zi.carcassonecompanion.domain.models.PlayerModel

@Entity(tableName = "players")
class PlayerEntity (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isDeleted: Boolean = false
) {
    fun toDomainModel() = PlayerModel(
        id = this.id,
        name = this.name
    )
}