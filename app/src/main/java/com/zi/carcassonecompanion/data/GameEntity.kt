package com.zi.carcassonecompanion.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zi.carcassonecompanion.domain.models.GameModel

@Entity(tableName = "games")
class GameEntity (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long
) {
    fun toDomainModel() = GameModel(
        id = this.id,
        date = this.date,
    )
}