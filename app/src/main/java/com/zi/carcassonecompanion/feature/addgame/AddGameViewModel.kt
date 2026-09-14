package com.zi.carcassonecompanion.feature.addgame

import androidx.lifecycle.viewModelScope
import com.zi.carcassonecompanion.domain.repository.GameRepository
import com.zi.carcassonecompanion.domain.repository.GameTypeRepository
import com.zi.carcassonecompanion.domain.repository.PlayerRepository
import com.zi.carcassonecompanion.domain.repository.PointTypeRepository
import com.zi.carcassonecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddGameViewModel @Inject constructor(
    private val gameRepo: GameRepository,
    private val pointTypeRepo: PointTypeRepository,
    private val gameTypeRepo: GameTypeRepository,
    private val playerRepo: PlayerRepository
) : MviViewModel<AddGameContract.State, AddGameContract.Intent, AddGameContract.Effect>() {
    override fun initialState(): AddGameContract.State = AddGameContract.State(
        isLoading = true,
        players = emptyMap(),
        playersWithPoints = emptyList(),
        availablePointTypes = emptyList(),
        selectedPointType = null,
        phase = AddGameContract.Phase.ADDING_PLAYERS
    )

    val selectedGameTypeId = state.map {
        it.selectedGameType?.id
    }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            try {
                gameTypeRepo.observeGameTypes().collectLatest {
                    updateState {
                        copy(
                            availableGameTypes = it,
                            selectedGameType = selectedGameType ?: it.firstOrNull(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        availableGameTypes = emptyList(),
                        selectedGameType = null
                    )
                }
                emitEffect(AddGameContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
        viewModelScope.launch {
            try {
                selectedGameTypeId.flatMapLatest {
                    if (it != null) pointTypeRepo.observePointTypes(it)
                    else flowOf(emptyList())
                }.collectLatest {
                    updateState {
                        copy(
                            availablePointTypes = it,
                            selectedPointType = selectedPointType ?: it.firstOrNull(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        availablePointTypes = emptyList(),
                        selectedPointType = null
                    )
                }
                emitEffect(AddGameContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
        viewModelScope.launch {
            try {
                playerRepo.observePlayers().collectLatest { playerList ->
                    updateState {
                        copy(
                            players = players.ifEmpty {
                                playerList.associateWith { false }
                            },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        players = emptyMap()
                    )
                }
                emitEffect(AddGameContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    override fun processIntent(intent: AddGameContract.Intent) {
        when (intent) {
            is AddGameContract.Intent.TogglePlayer -> {
                updateState {
                    copy(players = players.toMutableMap().apply {
                        put(intent.player, !(players[intent.player] ?: false))
                    })
                }
            }

            is AddGameContract.Intent.AddPoints -> {
                updateState {
                    copy(playersWithPoints = playersWithPoints + intent.points)
                }
            }

            is AddGameContract.Intent.SelectPointType -> {
                updateState {
                    copy(selectedPointType = intent.pointType)
                }
            }

            is AddGameContract.Intent.SelectGameType -> {
                updateState {
                    copy(selectedGameType = intent.gameType)
                }
            }

            is AddGameContract.Intent.NextPhase -> {
                updateState {
                    copy(
                        phase = when (phase) {
                            AddGameContract.Phase.ADDING_PLAYERS -> AddGameContract.Phase.ADDING_POINTS
                            AddGameContract.Phase.ADDING_POINTS -> AddGameContract.Phase.FINAL_RESULTS
                            else -> AddGameContract.Phase.FINAL_RESULTS
                        }
                    )
                }
            }

            is AddGameContract.Intent.PreviousPhase -> {
                updateState {
                    copy(
                        phase = when (phase) {
                            AddGameContract.Phase.ADDING_POINTS -> AddGameContract.Phase.ADDING_PLAYERS
                            AddGameContract.Phase.FINAL_RESULTS -> AddGameContract.Phase.ADDING_POINTS
                            else -> AddGameContract.Phase.ADDING_PLAYERS
                        }
                    )
                }
            }

            is AddGameContract.Intent.FinishGame -> {
                viewModelScope.launch {
                    try {
                        gameRepo.addGame(
                            date = System.currentTimeMillis(),
                            gameTypeId = state.value.selectedGameType?.id
                                ?: throw IllegalStateException("No game type selected"),
                            points = state.value.playersWithPoints.ifEmpty {
                                throw IllegalStateException(
                                    "No points added"
                                )
                            }
                        )
                        emitEffect(
                            AddGameContract.Effect.ShowSuccess(
                                message = "Game finished"
                            )
                        )
                        //navigate back to game list screen
                    } catch (e: Exception) {
                        emitEffect(
                            AddGameContract.Effect.ShowError(
                                message = e.message ?: "Unknown error"
                            )
                        )
                    }
                }
            }
        }
    }

}