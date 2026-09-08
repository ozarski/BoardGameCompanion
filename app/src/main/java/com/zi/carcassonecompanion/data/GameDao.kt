package com.zi.carcassonecompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("""
SELECT games.id AS game_id, games.date AS game_date,
       players.id AS player_id, players.name AS player_name, players.isDeleted AS player_isDeleted,
       SUM(results.score) AS score
FROM games
INNER JOIN player_results results ON results.gameId = games.id
INNER JOIN players ON players.id = results.playerId
GROUP BY games.id, players.id""")
    fun getAllGames(): Flow<List<GamePlayerScore>>

    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGameById(gameId: Long): GameEntity

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Delete
    suspend fun deleteGame(game: GameEntity)
}