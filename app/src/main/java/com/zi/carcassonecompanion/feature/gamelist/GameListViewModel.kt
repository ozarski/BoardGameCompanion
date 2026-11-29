package com.zi.carcassonecompanion.feature.gamelist

import androidx.lifecycle.viewModelScope
import com.zi.carcassonecompanion.domain.models.GameModel
import com.zi.carcassonecompanion.domain.repository.GameRepository
import com.zi.carcassonecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameListViewModel @Inject constructor(
    private val repository: GameRepository
) : MviViewModel<GameListContract.State, GameListContract.Intent, GameListContract.Effect>() {
    override fun initialState(): GameListContract.State = GameListContract.State(isLoading = true)

    init {
        viewModelScope.launch {
            try {
                repository.observeGames().collectLatest { games ->
                    updateState {
                        copy(
                            games = games.sortedByDescending { it.date },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState { copy(games = emptyList(), isLoading = false) }
                emitEffect(
                    GameListContract.Effect.ShowError(
                        message = e.message ?: "Unknown error"
                    )
                )
            }
        }
    }

    override fun processIntent(intent: GameListContract.Intent) {
        when (intent) {
            is GameListContract.Intent.DeleteGame -> deleteGame(intent.game)
        }
    }

    private fun deleteGame(game: GameModel) {
        viewModelScope.launch {
            try {
                repository.deleteGame(game)
            } catch (e: Exception) {
                emitEffect(
                    GameListContract.Effect.ShowError(
                        message = e.message ?: "Unknown error"
                    )
                )
            }
        }
    }

}