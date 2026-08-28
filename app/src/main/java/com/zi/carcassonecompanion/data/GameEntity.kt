package com.zi.carcassonecompanion.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
class GameEntity (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long
)