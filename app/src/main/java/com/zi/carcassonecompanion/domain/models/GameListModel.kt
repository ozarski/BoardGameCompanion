package com.zi.carcassonecompanion.domain.models

class GameListModel (
    val id: Long = 0,
    val playersWithPoints: MutableMap<PlayerModel, Int> = mutableMapOf(),
)