package com.zi.carcassonecompanion.domain.models

class AddGameModel {
    val players: MutableList<PlayerModel> = mutableListOf()
    val playersWithPoints: MutableMap<PlayerModel, Int> = mutableMapOf()
}