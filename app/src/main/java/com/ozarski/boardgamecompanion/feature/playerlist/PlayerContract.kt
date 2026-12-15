package com.ozarski.boardgamecompanion.feature.playerlist

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.domain.models.PlayerModel

object PlayerContract {

    data class State(
        val players: List<PlayerModel> = emptyList(),
        val isLoading: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
        val selectedPlayer: PlayerModel? = null
    )

    sealed class Intent {
        data class AddPlayer(val name: String, val iconKey: String, val color: Color) : Intent()
        data class EditPlayer(val player: PlayerModel) : Intent()
        data object DeletePlayer : Intent()
        data class SelectPlayer(val player: PlayerModel) : Intent()
        data object ClearSelection : Intent()
        data class DeleteDialogState(val state: Boolean) : Intent()
        data class EditDialogState(val state: Boolean) : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}