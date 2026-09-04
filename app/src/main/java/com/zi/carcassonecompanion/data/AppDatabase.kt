package com.zi.carcassonecompanion.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, GameEntity::class, PlayerResultEntity::class],
    version = 1,
    exportSchema = false //TODO("set to true later for migration purposes")
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun playerResultDao(): PlayerResultDao

    companion object DatabseConstants {
        const val DATABASE_NAME = "games.db"
    }
}