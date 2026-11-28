package com.zi.carcassonecompanion.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zi.carcassonecompanion.data.dao.GameDao
import com.zi.carcassonecompanion.data.dao.GameTypeDao
import com.zi.carcassonecompanion.data.dao.PlayerDao
import com.zi.carcassonecompanion.data.dao.PlayerResultDao
import com.zi.carcassonecompanion.data.dao.PointTypeDao
import com.zi.carcassonecompanion.data.entity.GameEntity
import com.zi.carcassonecompanion.data.entity.GameTypeEntity
import com.zi.carcassonecompanion.data.entity.PlayerEntity
import com.zi.carcassonecompanion.data.entity.PlayerPointResultEntity
import com.zi.carcassonecompanion.data.entity.PointTypeEntity

@Database(
    entities = [
        PlayerEntity::class,
        GameEntity::class,
        PlayerPointResultEntity::class,
        PointTypeEntity::class,
        GameTypeEntity::class
    ],
    version = 2,
    exportSchema = false //TODO("set to true later for migration purposes")
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun playerResultDao(): PlayerResultDao

    abstract fun pointTypeDao(): PointTypeDao

    abstract fun gameTypeDao(): GameTypeDao

    companion object DatabseConstants {
        const val DATABASE_NAME = "games.db"
    }
}