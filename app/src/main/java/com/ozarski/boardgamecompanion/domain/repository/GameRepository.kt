package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    fun observeGames(): Flow<List<GameModel>>
    suspend fun addGame(date: Long, gameTypeId: Long, points: List<PlayerScoreEntry>): Long
    suspend fun deleteGame(game: GameModel)

}