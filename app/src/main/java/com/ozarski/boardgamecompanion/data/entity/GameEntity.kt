package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameTypeId: Long,
    val date: Long
)