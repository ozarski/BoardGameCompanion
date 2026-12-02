package com.ozarski.boardgamecompanion.data.repository

import com.ozarski.boardgamecompanion.data.dao.GameTypeDao
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameTypeRepositoryImpl @Inject constructor(
    private val gameTypeDao: GameTypeDao
) : GameTypeRepository {

    override fun observeGameTypes(): Flow<List<GameTypeModel>> {
        return gameTypeDao.getAllFlow().map { gameTypes ->
            gameTypes.map { it.toDomainModel() }
        }
    }

    override suspend fun getAllGameTypes(): List<GameTypeModel> =
        gameTypeDao.getAll().map { it.toDomainModel() }

    override fun getGameTypeById(gameTypeId: Long): Flow<GameTypeModel?> {
        return gameTypeDao.getGameTypeById(gameTypeId).map { gameTypeEntity ->
            gameTypeEntity?.toDomainModel()
        }
    }

    override suspend fun addGameType(gameType: GameTypeModel): Long {
        return gameTypeDao.insertGameType(gameType.toEntity())
    }

    override suspend fun editGameType(gameType: GameTypeModel) {
        gameTypeDao.updateGameType(gameType.toEntity())
    }

    override suspend fun deleteGameType(gameTypeId: Long) {
        gameTypeDao.deleteGameTypeWithPointTypes(gameTypeId)
    }
}