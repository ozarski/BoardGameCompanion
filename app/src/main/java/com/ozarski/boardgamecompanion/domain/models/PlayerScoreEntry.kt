package com.ozarski.boardgamecompanion.domain.models

import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity
import com.ozarski.boardgamecompanion.data.entity.TemporaryPlayerResultEntity

data class PlayerScoreEntry(
    val playerId: Long,
    val pointTypeId: Long,
    val score: Int
) {
    fun toEntity(gameId: Long) = PlayerPointResultEntity(
        gameId = gameId,
        playerId = this.playerId,
        pointTypeId = this.pointTypeId,
        score = this.score
    )

    fun toTemporaryEntity(gameTypeId: Long) = TemporaryPlayerResultEntity(
        gameTypeId = gameTypeId,
        playerId = this.playerId,
        pointTypeId = this.pointTypeId,
        score = this.score
    )
}
