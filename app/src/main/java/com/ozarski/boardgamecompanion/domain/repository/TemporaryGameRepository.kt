package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry

interface TemporaryGameRepository {

    suspend fun getAll(): List<PlayerScoreEntry>
    suspend fun addPlayerResult(playerResult: PlayerScoreEntry)
    suspend fun addPlayerResults(results: List<PlayerScoreEntry>)
    suspend fun deleteAll()
}