package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameTypeDao {

    @Query("SELECT * FROM game_types WHERE isDeleted = 0")
    fun getAllFlow(): Flow<List<GameTypeEntity>>

    @Query("SELECT * FROM game_types WHERE isDeleted = 0")
    suspend fun getAll(): List<GameTypeEntity>

    @Query("SELECT * FROM game_types WHERE id = :gameTypeId AND isDeleted = 0")
    fun getGameTypeById(gameTypeId: Long): Flow<GameTypeEntity?>

    @Insert
    suspend fun insertGameType(gameType: GameTypeEntity): Long

    @Insert
    suspend fun insertGameTypes(gameTypes: List<GameTypeEntity>): List<Long>

    @Transaction
    suspend fun deleteGameTypeWithPointTypes(gameTypeId: Long) {
        deleteGameType(gameTypeId)
        deletePointTypesForGameType(gameTypeId)
    }

    @Query("UPDATE game_types SET isDeleted = 1 WHERE id = :gameTypeId")
    suspend fun deleteGameType(gameTypeId: Long)

    @Query("UPDATE PointType SET isDeleted = 1 WHERE gameTypeId = :gameTypeId")
    suspend fun deletePointTypesForGameType(gameTypeId: Long)


    @Update
    suspend fun updateGameType(gameType: GameTypeEntity)
}