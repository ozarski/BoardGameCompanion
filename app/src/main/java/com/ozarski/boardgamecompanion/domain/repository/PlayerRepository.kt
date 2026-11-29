package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {

    fun observePlayers(): Flow<List<PlayerModel>>
    suspend fun addPlayer(player: PlayerModel): Long
    suspend fun editPlayer(player: PlayerModel)
    suspend fun deletePlayer(playerId: Long)

}