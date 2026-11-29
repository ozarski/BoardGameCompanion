package com.ozarski.boardgamecompanion.feature.addgame

import android.icu.util.Calendar
import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.repository.GameRepository
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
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
) : com.ozarski.boardgamecompanion.mvicore.MviViewModel<AddGameContract.State, AddGameContract.Intent, AddGameContract.Effect>() {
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
                    val sorted = it.sortedBy { gameType -> gameType.name }
                    updateState {
                        copy(
                            availableGameTypes = sorted,
                            selectedGameType = selectedGameType ?: sorted.firstOrNull(),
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
                    val sorted = it.sortedBy { pointType -> pointType.name }
                    updateState {
                        copy(
                            availablePointTypes = sorted,
                            selectedPointType = selectedPointType ?: sorted.firstOrNull(),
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
                    val playerPoints =
                        state.value.playersWithPoints
                            .filter { it.playerId == intent.points.playerId }
                            .sumOf { it.score }
                    val pointsToAdd = intent.points.score.coerceAtLeast(-playerPoints)
                    copy(playersWithPoints = playersWithPoints + intent.points.copy(score = pointsToAdd))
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

                            AddGameContract.Phase.ADDING_POINTS -> {
                                viewModelScope.launch {
                                    val results = state.value.playersWithPoints.toMutableList()
                                    state.value.pickedPlayers.forEach { player ->
                                        if (!results.map { it.playerId }.contains(player.id)) {
                                            results.add(
                                                PlayerScoreEntry(
                                                    playerId = player.id,
                                                    pointTypeId = state.value.availablePointTypes.first().id,
                                                    score = 0
                                                )
                                            )
                                        }
                                    }
                                    updateState {
                                        copy(playersWithPoints = results)
                                    }
                                    gameRepo.addGame(
                                        Calendar.getInstance().timeInMillis,
                                        gameTypeId = state.value.selectedGameType?.id
                                            ?: throw Exception("Invalid game type!"),
                                        points = results,
                                    )
                                }
                                AddGameContract.Phase.FINAL_RESULTS
                            }

                            else -> AddGameContract.Phase.FINAL_RESULTS
                        },
                        selectedPointType = if (phase == AddGameContract.Phase.ADDING_PLAYERS) {
                            state.value.availablePointTypes.first()
                        } else {
                            state.value.selectedPointType
                        },
                        playerColors = if (phase == AddGameContract.Phase.ADDING_PLAYERS) {
                            val colors = state.value.playerColors.toMutableMap()
                            state.value.pickedPlayers.forEach { player ->
                                if (!state.value.playerColors.contains(player.id)) {
                                    colors[player.id] = player.color
                                }
                            }
                            colors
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
                            AddGameContract.Phase.FINAL_RESULTS -> {
                                emitEffect(AddGameContract.Effect.NavigateToMain)
                                AddGameContract.Phase.ADDING_POINTS
                            }

                            else -> {
                                emitEffect(AddGameContract.Effect.NavigateToMain)
                                AddGameContract.Phase.ADDING_PLAYERS
                            }
                        }
                    )
                }
            }

            is AddGameContract.Intent.Done -> {
                emitEffect(AddGameContract.Effect.NavigateToMain)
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