package com.ozarski.boardgamecompanion.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ozarski.boardgamecompanion.data.dao.GameDao
import com.ozarski.boardgamecompanion.data.dao.GameTypeDao
import com.ozarski.boardgamecompanion.data.dao.PlayerDao
import com.ozarski.boardgamecompanion.data.dao.PlayerResultDao
import com.ozarski.boardgamecompanion.data.dao.PointTypeDao
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity

@Database(
    entities = [
        PlayerEntity::class,
        GameEntity::class,
        PlayerPointResultEntity::class,
        PointTypeEntity::class,
        GameTypeEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun playerResultDao(): PlayerResultDao

    abstract fun pointTypeDao(): PointTypeDao

    abstract fun gameTypeDao(): GameTypeDao

    companion object DatabaseConstants {
        const val DATABASE_NAME = "games.db"
    }
}