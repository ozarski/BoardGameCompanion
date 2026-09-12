package com.zi.carcassonecompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import com.zi.carcassonecompanion.data.entity.PlayerPointResultEntity

@Dao
interface PlayerResultDao {

    @Insert
    suspend fun insertPlayerPointResult(playerResult: PlayerPointResultEntity): Long

    @Delete
    suspend fun deletePlayerPointResult(playerResult: PlayerPointResultEntity)
}