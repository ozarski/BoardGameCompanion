package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.ozarski.boardgamecompanion.data.entity.TemporaryPlayerResultEntity

@Dao
interface TemporaryPlayerResultDao {

    @Query("SELECT * FROM temporary_game")
    suspend fun getAll(): List<TemporaryPlayerResultEntity>

    @Insert
    suspend fun insertTemporaryPlayerResult(playerResult: TemporaryPlayerResultEntity): Long

    @Insert
    suspend fun insertTemporaryPlayerResults(results: List<TemporaryPlayerResultEntity>)

    @Delete
    suspend fun deleteTemporaryPlayerResult(playerResult: TemporaryPlayerResultEntity)

    @Query("DELETE FROM temporary_game")
    suspend fun deleteAll()

    @Query("SELECT EXISTS(SELECT 1 FROM temporary_game LIMIT 1)")
    suspend fun hasResults(): Boolean

    @Query("SELECT gameTypeId FROM temporary_game LIMIT 1")
    suspend fun getGameTypeId(): Long?

}