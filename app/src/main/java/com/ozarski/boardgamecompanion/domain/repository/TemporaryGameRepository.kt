package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry

interface TemporaryGameRepository {

    suspend fun getAll(): List<PlayerScoreEntry>
    suspend fun addPlayerResult(playerResult: PlayerScoreEntry, gameTypeId: Long)
    suspend fun addPlayerResults(results: List<PlayerScoreEntry>, gameTypeId: Long)
    suspend fun deleteAll()

    suspend fun hasResults(): Boolean
    suspend fun getGameTypeId(): Long?
}