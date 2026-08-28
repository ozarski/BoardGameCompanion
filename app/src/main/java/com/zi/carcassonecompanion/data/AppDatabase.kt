package com.zi.carcassonecompanion.data

import androidx.room.Database

@Database(
    entities = [PlayerEntity::class, GameEntity::class, PlayerResultEntity::class],
    version = 1,
    exportSchema = false //TODO("set to true later for migration purposes")
)
class AppDatabase {

}