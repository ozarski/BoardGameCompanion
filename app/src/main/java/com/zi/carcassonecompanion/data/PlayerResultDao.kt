package com.zi.carcassonecompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PlayerResultDao {

    @Query("""
    SELECT results.*,
           players.id AS player_id,
           players.name AS player_name,
           players.isDeleted AS player_isDeleted
    FROM player_results AS results
    INNER JOIN players ON players.id = results.playerId
    WHERE results.gameId = :gameId
""")
    suspend fun getPlayerResultsByGameId(gameId: Long): List<PlayerResultsWithPlayer>

    @Insert
    suspend fun insertPlayerResult(playerResult: PlayerResultEntity): Long

    @Delete
    suspend fun deletePlayerResult(playerResult: PlayerResultEntity)
}