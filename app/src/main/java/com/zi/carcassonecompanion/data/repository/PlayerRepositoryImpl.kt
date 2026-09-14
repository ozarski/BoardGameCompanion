package com.zi.carcassonecompanion.data.repository

import com.zi.carcassonecompanion.data.dao.PlayerDao
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerRepositoryImpl @Inject constructor(
    private val playerDao: PlayerDao
): PlayerRepository {
    override fun observePlayers(): Flow<List<PlayerModel>> {
        return playerDao.getAllPlayers().map { players ->
            players.map { it.toDomainModel() }
        }
    }

    override suspend fun addPlayer(player: PlayerModel): Long {
        return playerDao.insertPlayer(player.toEntity())
    }

    override suspend fun editPlayer(player: PlayerModel) {
        playerDao.updatePlayer(player.toEntity())
    }

    override suspend fun deletePlayer(playerId: Long) {
        playerDao.deletePlayer(playerId)
    }

}