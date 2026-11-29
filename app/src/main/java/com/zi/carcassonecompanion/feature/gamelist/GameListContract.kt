package com.zi.carcassonecompanion.feature.gamelist

import com.zi.carcassonecompanion.domain.models.GameModel

object GameListContract {

    data class State(
        val games: List<GameModel> = emptyList(),
        val isLoading: Boolean = false,
        val showEditDialog: Boolean = false,
    )

    sealed class Intent {
        data class DeleteGame(val game: GameModel) : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String): Effect()
    }
}