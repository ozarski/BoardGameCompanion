package com.ozarski.boardgamecompanion.feature.gamelist

import com.ozarski.boardgamecompanion.domain.models.GameModel

object GameListContract {

    data class State(
        val games: List<com.ozarski.boardgamecompanion.domain.models.GameModel> = emptyList(),
        val isLoading: Boolean = false,
        val showEditDialog: Boolean = false,
    )

    sealed class Intent {
        data class DeleteGame(val game: com.ozarski.boardgamecompanion.domain.models.GameModel) :
            Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}