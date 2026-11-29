package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel

@Entity(tableName = "game_types")
data class GameTypeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val isDeleted: Boolean = false
) {
    fun toDomainModel() = GameTypeModel(
        id = this.id,
        name = this.name
    )
}