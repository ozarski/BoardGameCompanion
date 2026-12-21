package com.ozarski.boardgamecompanion.feature.playerlist

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerListViewModel @Inject constructor(
    private val repository: PlayerRepository
) : MviViewModel<PlayerContract.State, PlayerContract.Intent, PlayerContract.Effect>() {
    override fun initialState(): PlayerContract.State = PlayerContract.State(isLoading = true)

    init {
        viewModelScope.launch {
            try {
                repository.observePlayers().collectLatest { players ->
                    updateState {
                        copy(
                            players = players.sortedBy { it.name.lowercase() },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState { copy(players = emptyList(), isLoading = false) }
                emitEffect(PlayerContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    override fun processIntent(intent: PlayerContract.Intent) {
        when (intent) {
            is PlayerContract.Intent.AddPlayer -> addPlayer(
                intent.name,
                intent.iconKey,
                intent.color
            )

            is PlayerContract.Intent.EditPlayer -> {
                editPlayer(intent.player)
                updateState {
                    copy(selectedPlayer = null, showEditDialog = false)
                }
            }

            is PlayerContract.Intent.DeletePlayer -> {
                deletePlayer(state.value.selectedPlayer)
                updateState {
                    copy(selectedPlayer = null, showDeleteDialog = false)
                }
            }

            PlayerContract.Intent.ClearSelection ->
                updateState {
                    copy(
                        selectedPlayer = null,
                        showEditDialog = false,
                        showDeleteDialog = false
                    )
                }

            is PlayerContract.Intent.DeleteDialogState -> updateState {
                copy(showDeleteDialog = intent.state)
            }

            is PlayerContract.Intent.EditDialogState -> updateState {
                copy(showEditDialog = intent.state)
            }

            is PlayerContract.Intent.SelectPlayer -> updateState {
                copy(selectedPlayer = intent.player)
            }
        }
    }

    private fun addPlayer(
        name: String,
        iconKey: String,
        color: Color
    ) {
        viewModelScope.launch {
            try {
                repository.addPlayer(PlayerModel(name = name, iconKey = iconKey, color = color))
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PlayerContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun editPlayer(playerModel: PlayerModel) {
        viewModelScope.launch {
            try {
                repository.editPlayer(playerModel)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PlayerContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun deletePlayer(playerModel: PlayerModel?) {
        if (playerModel == null) {
            emitEffect(PlayerContract.Effect.ShowError("Failed to delete player!"))
            return
        }
        viewModelScope.launch {
            try {
                repository.deletePlayer(playerModel.id)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PlayerContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }
}