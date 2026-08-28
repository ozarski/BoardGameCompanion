package com.zi.carcassonecompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PlayerResultDao {

    @Query("SELECT * FROM player_results WHERE gameId = :gameId")
    fun getPlayerResultsByGameId(gameId: Long): List<PlayerResultEntity>

    @Insert
    fun insertPlayerResult(playerResult: PlayerResultEntity): Long

    @Delete
    fun deletePlayerResult(playerResult: PlayerResultEntity)
}