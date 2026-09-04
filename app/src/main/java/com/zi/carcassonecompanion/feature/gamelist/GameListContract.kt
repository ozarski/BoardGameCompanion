package com.zi.carcassonecompanion.feature.gamelist

import com.zi.carcassonecompanion.domain.models.GameListModel

object GameListContract {

    data class State(
        val games: List<GameListModel> = emptyList(),
        val isLoading: Boolean = false,
        val showEditDialog: Boolean = false,
        val shouldRefresh: Boolean = false
    )

    sealed class Intent {
        data class DeleteGame(val gameId: Long) : Intent()
    }

    sealed class Effect {}
}