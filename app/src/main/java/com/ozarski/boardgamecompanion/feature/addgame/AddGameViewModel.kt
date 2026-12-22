package com.ozarski.boardgamecompanion.feature.addgame

import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.domain.repository.GameRepository
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.TemporaryGameRepository
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract.Effect.ShowError
import com.ozarski.boardgamecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Named

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddGameViewModel @Inject constructor(
    private val gameRepo: GameRepository,
    private val pointTypeRepo: PointTypeRepository,
    private val gameTypeRepo: GameTypeRepository,
    private val playerRepo: PlayerRepository,
    private val temporaryGameRepo: TemporaryGameRepository,
    @Named("now") private val now: () -> Long = System::currentTimeMillis
) : MviViewModel<AddGameContract.State, AddGameContract.Intent, AddGameContract.Effect>() {
    override fun initialState(): AddGameContract.State = AddGameContract.State(
        isLoading = true,
        players = emptyList(),
        playersWithPoints = emptyList(),
        availablePointTypes = emptyList(),
        selectedPointType = null,
        phase = AddGameContract.Phase.CONTINUE_GAME
    )

    val selectedGameTypeId = state.map {
        it.selectedGameType?.id
    }.distinctUntilChanged()

    private val pointsMutex = Mutex()

    init {
        viewModelScope.launch {
            try {
                updateState {
                    copy(
                        isLoading = true
                    )
                }
                val sortedGameTypes = gameTypeRepo.getAllGameTypes()
                    .sortedBy { gameType -> gameType.name.lowercase() }
                val players = playerRepo.observePlayers().first()
                    .sortedBy { player -> player.name.lowercase() }
                val tempGameTypeId = temporaryGameRepo.getGameTypeId()
                val tempResults = temporaryGameRepo.getAll()
                val canContinue = checkIfGameIsContinuable(
                    tempGameTypeId = tempGameTypeId,
                    tempResults = tempResults,
                    gameTypes = sortedGameTypes,
                    players = players
                )

                if (!canContinue && tempResults.isNotEmpty()) {
                    temporaryGameRepo.deleteAll()
                }

                val selectedGameType = sortedGameTypes
                    .firstOrNull { gameType -> gameType.id == tempGameTypeId }
                    ?: sortedGameTypes.firstOrNull()
                val sortedPointTypes = selectedGameType
                    ?.let { pointTypeRepo.observePointTypes(it.id).first() }
                    ?.sortedBy { pointType -> pointType.name.lowercase() }
                    .orEmpty()
                val results = if (canContinue) tempResults else emptyList()

                updateState {
                    copy(
                        availableGameTypes = sortedGameTypes,
                        players = players,
                        selectedGameType = selectedGameType,
                        availablePointTypes = sortedPointTypes,
                        selectedPointType = sortedPointTypes.firstOrNull(),
                        playersWithPoints = results,
                        pickedPlayers = emptyList(),
                        phase = if (canContinue) {
                            AddGameContract.Phase.CONTINUE_GAME
                        } else {
                            AddGameContract.Phase.ADDING_PLAYERS
                        },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        players = emptyList(),
                        availableGameTypes = emptyList(),
                        availablePointTypes = emptyList(),
                        selectedGameType = null,
                        selectedPointType = null,
                        phase = AddGameContract.Phase.ADDING_PLAYERS
                    )
                }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
        viewModelScope.launch {
            try {
                playerRepo.observePlayers().collectLatest { playerList ->
                    updateState {
                        copy(players = playerList.sortedBy { it.name.lowercase() })
                    }
                }
            } catch (e: Exception) {
                updateState { copy(players = emptyList()) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
        viewModelScope.launch {
            try {
                selectedGameTypeId.flatMapLatest {
                    if (it != null) pointTypeRepo.observePointTypes(it)
                    else emptyFlow()
                }.collectLatest { pointTypeModels ->
                    val sorted =
                        pointTypeModels.sortedBy { pointType -> pointType.name.lowercase() }
                    updateState {
                        val current = selectedPointType
                        copy(
                            availablePointTypes = sorted,
                            selectedPointType = current
                                ?.takeIf { pointType -> sorted.any { it.id == pointType.id } }
                                ?: sorted.firstOrNull()
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        availablePointTypes = emptyList(),
                        selectedPointType = null
                    )
                }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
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
                viewModelScope.launch {
                    pointsMutex.withLock {
                        try {
                            val playerPoints =
                                state.value.playersWithPoints
                                    .filter { it.playerId == intent.points.playerId }
                                    .sumOf { it.score }
                            val addEntry = intent.points.copy(
                                score = intent.points.score.coerceAtLeast(-playerPoints)
                            )
                            state.value.selectedGameType?.let {
                                temporaryGameRepo.addPlayerResult(addEntry, it.id)
                            }
                            updateState {
                                copy(playersWithPoints = playersWithPoints + addEntry)
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            emitEffect(ShowError(message = e.message ?: "Unknown error"))
                        }
                    }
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

            is AddGameContract.Intent.NextPhase -> viewModelScope.launch {
                val previousPhase = state.value.phase
                val results = when (previousPhase) {
                    AddGameContract.Phase.ADDING_PLAYERS -> {
                        val missing =
                            fillMissingPlayerResults(state.value.playersWithPoints.toMutableList())
                        state.value.selectedGameType?.let { gameTypeModel ->
                            temporaryGameRepo.addPlayerResults(missing, gameTypeModel.id)
                        }
                        state.value.playersWithPoints.toMutableList().apply {
                            addAll(missing)
                        }
                    }

                    else -> {
                        state.value.playersWithPoints
                    }
                }

                val availableTypes = if (temporaryGameRepo.hasResults()) {
                    val gameTypeId = temporaryGameRepo.getGameTypeId()
                    state.value.availableGameTypes.filter { it.id == gameTypeId }
                } else {
                    state.value.availableGameTypes
                }

                if (previousPhase == AddGameContract.Phase.ADDING_POINTS && state.value.isSaving) {
                    return@launch
                }

                updateState {
                    copy(
                        phase = when (previousPhase) {
                            AddGameContract.Phase.CONTINUE_GAME ->
                                AddGameContract.Phase.ADDING_PLAYERS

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
                        pickedPlayers = if (previousPhase == AddGameContract.Phase.CONTINUE_GAME) {
                            state.value.players.filter { playerModel ->
                                results.map { it.playerId }.contains(playerModel.id)
                            }
                        } else {
                            state.value.pickedPlayers
                        },
                        availableGameTypes = availableTypes
                    )
                }

                if (previousPhase == AddGameContract.Phase.ADDING_POINTS) {
                    if (state.value.isSaving) return@launch
                    updateState { copy(isSaving = true) }
                    try {
                        val gameTypeId = state.value.selectedGameType?.id
                            ?: throw IllegalStateException("Invalid game type!")
                        gameRepo.addGame(now(), gameTypeId, results)
                        temporaryGameRepo.deleteAll()
                        updateState {
                            copy(
                                phase = AddGameContract.Phase.FINAL_RESULTS,
                                isSaving = false
                            )
                        }
                    } catch (e: CancellationException) {
                        updateState { copy(isSaving = false) }
                        throw e
                    } catch (e: Exception) {
                        updateState { copy(isSaving = false) }
                        emitEffect(
                            ShowError(e.message ?: "Unknown error")
                        )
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

            is AddGameContract.Intent.ClearTemporaryGame -> {
                viewModelScope.launch {
                    updateState { copy(isLoading = true) }
                    try {
                        temporaryGameRepo.deleteAll()
                        val gameTypes = gameTypeRepo.getAllGameTypes()
                        updateState {
                            copy(
                                playersWithPoints = emptyList(),
                                pickedPlayers = emptyList(),
                                availableGameTypes = gameTypes,
                                phase = AddGameContract.Phase.ADDING_PLAYERS
                            )
                        }
                    } catch (e: Exception) {
                        emitEffect(
                            ShowError(
                                e.message ?: "Unknow exception occurred!"
                            )
                        )
                    }
                    updateState { copy(isLoading = false) }
                }
            }

            is AddGameContract.Intent.AddPointType -> {
                viewModelScope.launch {
                    try {
                        pointTypeRepo.addPointType(
                            PointTypeModel(
                                gameTypeId = state.value.selectedGameType?.id
                                    ?: throw Exception("Invalid game type!"),
                                name = intent.name,
                                color = intent.color,
                                iconKey = intent.iconKey
                            )
                        )
                    } catch (e: Exception) {
                        emitEffect(ShowError(e.message ?: "Unknown error occurred!"))
                    }
                }
            }
        }
    }

    private fun fillMissingPlayerResults(playersWithPoints: List<PlayerScoreEntry>): List<PlayerScoreEntry> {
        val entriesToAdd: MutableList<PlayerScoreEntry> = mutableListOf()
        state.value.pickedPlayers.forEach { player ->
            if (!playersWithPoints.map { it.playerId }.contains(player.id)) {
                entriesToAdd.add(
                    PlayerScoreEntry(
                        playerId = player.id,
                        pointTypeId = state.value.availablePointTypes.first().id,
                        score = 0
                    )
                )
            }
        }
        return entriesToAdd
    }

    private fun checkIfGameIsContinuable(
        tempGameTypeId: Long?,
        tempResults: List<PlayerScoreEntry>,
        gameTypes: List<GameTypeModel>,
        players: List<PlayerModel>
    ): Boolean {
        if (tempGameTypeId == null) return false
        if (gameTypes.none { gameType -> gameType.id == tempGameTypeId }) return false
        val playerIds = players.map { player -> player.id }.toSet()
        return tempResults.all { result -> result.playerId in playerIds }
    }

}