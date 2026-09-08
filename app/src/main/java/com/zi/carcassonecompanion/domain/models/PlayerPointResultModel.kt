package com.zi.carcassonecompanion.domain.models

data class PlayerPointResultModel(
    val gameId: Long,
    val playerId: Long,
    val pointTypeId: Long,
    val score: Int
)