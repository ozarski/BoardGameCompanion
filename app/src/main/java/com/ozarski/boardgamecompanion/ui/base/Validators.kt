package com.ozarski.boardgamecompanion.ui.base

import com.ozarski.boardgamecompanion.domain.models.PlayerModel

object Validators {

    const val MIN_PLAYERS_PER_GAME = 2

    fun validateName(name: String) = name.isNotBlank()

    fun canStartGame(pickedPlayers: List<PlayerModel>) = pickedPlayers.size >= MIN_PLAYERS_PER_GAME
}
