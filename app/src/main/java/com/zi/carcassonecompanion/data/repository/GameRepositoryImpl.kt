package com.zi.carcassonecompanion.data.repository

import com.zi.carcassonecompanion.data.dao.GameDao
import com.zi.carcassonecompanion.data.dao.PlayerResultDao
import com.zi.carcassonecompanion.data.entity.GameEntity
import com.zi.carcassonecompanion.domain.models.GameModel
import com.zi.carcassonecompanion.domain.models.PlayerScoreEntry
import com.zi.carcassonecompanion.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepositoryImpl @Inject constructor(
    private val gameDao: GameDao,
    private val playerResultDao: PlayerResultDao
) : GameRepository {
    override fun observeGames(): Flow<List<GameModel>> {
        return gameDao.getAllGames().map { rows ->
            rows.groupBy { it.game.id }.values.map { group ->
                GameModel(
                    id = group.first().game.id,
                    gameTypeId = group.first().game.gameTypeId,
                    gameTypeName = group.first().gameTypeName,
                    date = group.first().game.date,
                    playersWithPoints = group.associate {
                        it.player.toDomainModel() to it.score
                    }
                )
            }
        }
    }

    override suspend fun addGame(
        date: Long,
        gameTypeId: Long,
        points: List<PlayerScoreEntry>
    ): Long {
        val gameId = gameDao.insertGame(GameEntity(date = date, gameTypeId = gameTypeId))
        points.forEach { pointEntry ->
            playerResultDao.insertPlayerPointResult(pointEntry.toEntity(gameId))
        }
        return gameId
    }

    override suspend fun deleteGame(game: GameModel) {
        gameDao.deleteGame(game.toEntity())
    }


}