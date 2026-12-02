package com.ozarski.boardgamecompanion.data.repository

import com.ozarski.boardgamecompanion.data.dao.TemporaryPlayerResultDao
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.repository.TemporaryGameRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemporaryGameRepositoryImpl @Inject constructor(
    val dao: TemporaryPlayerResultDao
) : TemporaryGameRepository {

    override suspend fun getAll(): List<PlayerScoreEntry> {
        return dao.getAll().map {
            it.toScoreEntry()
        }
    }

    override suspend fun addPlayerResults(results: List<PlayerScoreEntry>, gameTypeId: Long) {
        dao.insertTemporaryPlayerResults(results.map { it.toTemporaryEntity(gameTypeId) })
    }

    override suspend fun addPlayerResult(playerResult: PlayerScoreEntry, gameTypeId: Long) {
        dao.insertTemporaryPlayerResult(playerResult.toTemporaryEntity(gameTypeId))
    }

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun hasResults(): Boolean = dao.hasResults()

    override suspend fun getGameTypeId(): Long? = dao.getGameTypeId()
}