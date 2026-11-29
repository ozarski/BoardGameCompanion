package com.ozarski.boardgamecompanion.feature.playerlist

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.domain.models.PlayerModel

object PlayerContract {

    data class State(
        val players: List<PlayerModel> = emptyList(),
        val isLoading: Boolean = false,
        val showAddDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
    )

    sealed class Intent {
        data class AddPlayer(val name: String, val iconKey: String, val color: Color) : Intent()
        data class EditPlayer(val player: PlayerModel) : Intent()
        data class DeletePlayer(val player: PlayerModel) : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}