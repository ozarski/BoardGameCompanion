package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity

@Dao
interface PlayerResultDao {

    @Insert
    suspend fun insertPlayerPointResult(playerResult: PlayerPointResultEntity): Long

    @Insert
    suspend fun insertPlayerPointResults(playerResults: List<PlayerPointResultEntity>)

    @Delete
    suspend fun deletePlayerPointResult(playerResult: PlayerPointResultEntity)
}