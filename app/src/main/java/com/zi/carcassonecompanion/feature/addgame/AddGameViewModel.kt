package com.zi.carcassonecompanion.feature.addgame

import androidx.lifecycle.viewModelScope
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.domain.repository.GameRepository
import com.zi.carcassonecompanion.domain.repository.GameTypeRepository
import com.zi.carcassonecompanion.domain.repository.PlayerRepository
import com.zi.carcassonecompanion.domain.repository.PointTypeRepository
import com.zi.carcassonecompanion.feature.addgame.AddGameContract.Effect.ShowError
import com.zi.carcassonecompanion.feature.addgame.AddGameContract.Effect.ShowSuccess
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
        players = emptyList(),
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
                            players = playerList.sortedBy { it.name },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        players = emptyList()
                    )
                }
                emitEffect(AddGameContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    fun isPlayerPicked(player: PlayerModel): Boolean {
        return state.value.pickedPlayers.contains(player)
    }

    override fun processIntent(intent: AddGameContract.Intent) {
        when (intent) {
            is AddGameContract.Intent.TogglePlayer -> {
                if (!isPlayerPicked(intent.player)) {
                    updateState {
                        copy(pickedPlayers = state.value.pickedPlayers + intent.player)
                    }
                } else {
                    updateState {
                        copy(
                            pickedPlayers = state.value.pickedPlayers.toMutableList()
                                .apply { this.remove(intent.player) })
                    }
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
                            AddGameContract.Phase.ADDING_PLAYERS -> {
                                AddGameContract.Phase.ADDING_POINTS
                            }

                            AddGameContract.Phase.ADDING_POINTS -> AddGameContract.Phase.FINAL_RESULTS
                            else -> AddGameContract.Phase.FINAL_RESULTS
                        },
                        selectedPointType = if (phase == AddGameContract.Phase.ADDING_PLAYERS) {
                            state.value.availablePointTypes.first()
                        } else {
                            state.value.selectedPointType
                        },
                        playerColors = if (phase == AddGameContract.Phase.ADDING_PLAYERS) {
                            state.value.pickedPlayers.associate {
                                Pair(it.id, it.color)
                            }
                        } else {
                            state.value.playerColors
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
                            ShowSuccess(
                                message = "Game finished"
                            )
                        )
                        //navigate back to game list screen
                    } catch (e: Exception) {
                        emitEffect(
                            ShowError(
                                message = e.message ?: "Unknown error"
                            )
                        )
                    }
                }
            }

            is AddGameContract.Intent.ChangePlayerColor -> {
                updateState {
                    copy(
                        playerColors = playerColors.toMutableMap().apply {
                            this[intent.id] = intent.color
                        }
                    )
                }
            }

            is AddGameContract.Intent.TogglePointTypeDropdown -> updateState {
                copy(
                    pointTypeDropdownVisible = intent.value
                )
            }
        }
    }

}