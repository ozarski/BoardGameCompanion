package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GamePlayerScore
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query(
        """
SELECT games.id AS game_id, games.date AS game_date,
players.id AS player_id, players.name AS player_name, 
players.isDeleted AS player_isDeleted, games.gameTypeId AS game_gameTypeId,
game_types.name AS gameTypeName,
players.iconKey as player_iconKey,
players.color as player_color,
SUM(results.score) AS score
FROM games
INNER JOIN player_results results ON results.gameId = games.id
INNER JOIN players ON players.id = results.playerId
INNER JOIN game_types ON game_types.id = games.gameTypeId
GROUP BY games.id, players.id"""
    )
    fun getAllGames(): Flow<List<GamePlayerScore>>

    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGameById(gameId: Long): GameEntity

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Insert
    suspend fun insertGames(games: List<GameEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun countGames(): Int

    @Delete
    suspend fun deleteGame(game: GameEntity)
}