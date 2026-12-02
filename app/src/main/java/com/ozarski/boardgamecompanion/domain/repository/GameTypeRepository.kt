package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import kotlinx.coroutines.flow.Flow

interface GameTypeRepository {

    fun observeGameTypes(): Flow<List<GameTypeModel>>

    suspend fun getAllGameTypes(): List<GameTypeModel>
    fun getGameTypeById(gameTypeId: Long): Flow<GameTypeModel?>

    suspend fun addGameType(gameType: GameTypeModel): Long

    suspend fun editGameType(gameType: GameTypeModel)

    suspend fun deleteGameType(gameTypeId: Long)
}