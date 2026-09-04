package com.zi.carcassonecompanion.feature.playerlist

import com.zi.carcassonecompanion.domain.models.PlayerModel

object PlayerContract {

    data class State(
        val players: List<PlayerModel> = emptyList(),
        val isLoading: Boolean = false,
        val showAddDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
        val shouldRefresh: Boolean = false
    )

    sealed class Intent {
        data class AddPlayer(val name: String) : Intent()
        data class EditPlayer(val player: PlayerModel) : Intent()
        data class DeletePlayer(val player: PlayerModel) : Intent()
    }

    sealed class Effect {
        data class showError(val message: String) : Effect()
    }
}