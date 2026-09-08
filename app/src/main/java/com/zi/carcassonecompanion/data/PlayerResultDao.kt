package com.zi.carcassonecompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert

@Dao
interface PlayerResultDao {

    @Insert
    suspend fun insertPlayerPointResult(playerResult: PlayerPointResultEntity): Long

    @Delete
    suspend fun deletePlayerPointResult(playerResult: PlayerPointResultEntity)
}