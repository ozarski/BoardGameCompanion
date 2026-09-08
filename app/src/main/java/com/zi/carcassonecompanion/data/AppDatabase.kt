package com.zi.carcassonecompanion.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, GameEntity::class, PlayerPointResultEntity::class, PointTypeEntity::class],
    version = 1,
    exportSchema = false //TODO("set to true later for migration purposes")
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun playerResultDao(): PlayerResultDao

    abstract fun pointTypeDao(): PointTypeDao

    companion object DatabseConstants {
        const val DATABASE_NAME = "games.db"
    }
}