package com.ozarski.boardgamecompanion.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.ozarski.boardgamecompanion.data.dao.GameDao
import com.ozarski.boardgamecompanion.data.dao.GameTypeDao
import com.ozarski.boardgamecompanion.data.dao.PlayerDao
import com.ozarski.boardgamecompanion.data.dao.PlayerResultDao
import com.ozarski.boardgamecompanion.data.dao.PointTypeDao
import com.ozarski.boardgamecompanion.data.dao.TemporaryPlayerResultDao
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import com.ozarski.boardgamecompanion.data.entity.TemporaryPlayerResultEntity

@Database(
    entities = [
        PlayerEntity::class,
        GameEntity::class,
        PlayerPointResultEntity::class,
        PointTypeEntity::class,
        GameTypeEntity::class,
        TemporaryPlayerResultEntity::class
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun playerResultDao(): PlayerResultDao

    abstract fun pointTypeDao(): PointTypeDao

    abstract fun gameTypeDao(): GameTypeDao

    abstract fun temporaryGameDao(): TemporaryPlayerResultDao

    companion object DatabaseConstants {
        const val DATABASE_NAME = "games.db"
    }
}