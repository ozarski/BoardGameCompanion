package com.zi.carcassonecompanion.domain.repository

import com.zi.carcassonecompanion.domain.models.GameModel
import com.zi.carcassonecompanion.domain.models.PlayerScoreEntry
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    fun observeGames(): Flow<List<GameModel>>
    suspend fun addGame(date: Long, gameTypeId: Long, points: List<PlayerScoreEntry>): Long
    suspend fun deleteGame(game: GameModel)

}