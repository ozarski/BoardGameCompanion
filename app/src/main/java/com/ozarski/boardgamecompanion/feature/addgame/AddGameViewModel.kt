package com.ozarski.boardgamecompanion.feature.addgame

import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.repository.GameRepository
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
import com.ozarski.boardgamecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddGameViewModel @Inject constructor(
    private val gameRepo: GameRepository,
    private val pointTypeRepo: PointTypeRepository,
    private val gameTypeRepo: GameTypeRepository,
    private val playerRepo: PlayerRepository,
    @Named("now") private val now: () -> Long = System::currentTimeMillis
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
                }.collectLatest { pointTypeModels ->
                    val sorted = pointTypeModels.sortedBy { pointType -> pointType.name }
                    updateState {
                        val current = selectedPointType
                        copy(
                            availablePointTypes = sorted,
                            selectedPointType = current
                                ?.takeIf { pointType -> sorted.any { it.id == pointType.id } }
                                ?: sorted.firstOrNull(),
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
                    copy(
                        selectedGameType = intent.gameType
                    )
                }
            }

            is AddGameContract.Intent.NextPhase -> {
                val previousPhase = state.value.phase
                val results = if (previousPhase == AddGameContract.Phase.ADDING_POINTS) {
                    calculateResults(state.value.playersWithPoints.toMutableList())
                } else {
                    state.value.playersWithPoints
                }
                if (previousPhase == AddGameContract.Phase.ADDING_POINTS && state.value.isSaving) {
                    return
                }

                updateState {
                    copy(
                        phase = when (previousPhase) {
                            AddGameContract.Phase.ADDING_PLAYERS ->
                                AddGameContract.Phase.ADDING_POINTS

                            AddGameContract.Phase.ADDING_POINTS ->
                                AddGameContract.Phase.ADDING_POINTS

                            else -> AddGameContract.Phase.FINAL_RESULTS
                        },
                        selectedPointType = if (previousPhase == AddGameContract.Phase.ADDING_PLAYERS) {
                            availablePointTypes.first()
                        } else {
                            selectedPointType
                        },
                        playerColors = if (previousPhase == AddGameContract.Phase.ADDING_PLAYERS) {
                            val colors = playerColors.toMutableMap()
                            pickedPlayers.forEach { player ->
                                if (!playerColors.contains(player.id)) {
                                    colors[player.id] = player.color
                                }
                            }
                            colors
                        } else {
                            playerColors
                        },
                        playersWithPoints = results,
                    )
                }

                if (previousPhase == AddGameContract.Phase.ADDING_POINTS) {
                    if (state.value.isSaving) return
                    updateState { copy(isSaving = true) }
                    viewModelScope.launch {
                        try {
                            val gameTypeId = state.value.selectedGameType?.id
                                ?: throw IllegalStateException("Invalid game type!")
                            gameRepo.addGame(now(), gameTypeId, results)
                            updateState {
                                copy(
                                    phase = AddGameContract.Phase.FINAL_RESULTS,
                                    isSaving = false
                                )
                            }
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            updateState { copy(isSaving = false) }
                            throw e
                        } catch (e: Exception) {
                            updateState { copy(isSaving = false) }
                            emitEffect(
                                AddGameContract.Effect.ShowError(e.message ?: "Unknown error")
                            )
                        }
                    }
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

    private fun calculateResults(playersWithPoints: MutableList<PlayerScoreEntry>): List<PlayerScoreEntry> {
        state.value.pickedPlayers.forEach { player ->
            if (!playersWithPoints.map { it.playerId }.contains(player.id)) {
                playersWithPoints.add(
                    PlayerScoreEntry(
                        playerId = player.id,
                        pointTypeId = state.value.availablePointTypes.first().id,
                        score = 0
                    )
                )
            }
        }
        return playersWithPoints
    }

}