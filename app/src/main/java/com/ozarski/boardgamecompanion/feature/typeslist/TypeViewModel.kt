package com.ozarski.boardgamecompanion.feature.typeslist

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
import com.ozarski.boardgamecompanion.feature.typeslist.TypeContract.Effect.ShowError
import com.ozarski.boardgamecompanion.mvicore.MviViewModel
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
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
class TypeViewModel @Inject constructor(
    private val pointTypeRepo: PointTypeRepository,
    private val gameTypeRepo: GameTypeRepository
) : MviViewModel<TypeContract.State, TypeContract.Intent, TypeContract.Effect>() {
    override fun initialState(): TypeContract.State = TypeContract.State(isLoading = true)

    private val selectedGameTypeId = state.map {
        it.activeGameType?.id
    }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            try {
                gameTypeRepo.observeGameTypes().collectLatest { gameTypes ->
                    val sorted = gameTypes.sortedBy { it.name.lowercase() }
                    updateState {
                        copy(
                            gameTypeList = sorted,
                            activeGameType = activeGameType ?: sorted.firstOrNull(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        gameTypeList = emptyList(),
                        activeGameType = null
                    )
                }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }

        viewModelScope.launch {
            try {
                selectedGameTypeId.flatMapLatest { id ->
                    if (id != null) pointTypeRepo.observePointTypes(id)
                    else flowOf(emptyList())
                }.collectLatest { pointTypes ->
                    updateState {
                        copy(
                            pointTypeList = pointTypes.sortedBy { pointType -> pointType.name },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState { copy(isLoading = false, pointTypeList = emptyList()) }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    override fun processIntent(intent: TypeContract.Intent) {
        when (intent) {
            is TypeContract.Intent.AddPointType -> addPointType(
                intent.name,
                intent.color,
                intent.iconKey
            )

            is TypeContract.Intent.DeletePointType -> deletePointType(intent.pointType)
            is TypeContract.Intent.EditPointType -> editPointType(intent.pointType)
            is TypeContract.Intent.AddGameType -> addGameType(intent.name)
            is TypeContract.Intent.DeleteGameType -> deleteGameType(intent.gameType)
            is TypeContract.Intent.EditGameType -> editGameType(intent.gameType)
            is TypeContract.Intent.ChangeActiveGameType -> selectGameType(intent.gameType)
            is TypeContract.Intent.ToggleGameTypeDropdown -> {
                updateState {
                    copy(gameTypeDropdownExpanded = intent.value)
                }
            }

            TypeContract.Intent.OnlyOnePointTypeDeletionError -> emitEffect(
                ShowError(
                    "Game has to have at least one point type!"
                )
            )

            TypeContract.Intent.DismissDeleteDialog -> updateState {
                copy(showDeleteDialog = false, selectedGameType = null, selectedPointType = null)
            }

            TypeContract.Intent.DismissEditDialog -> updateState {
                copy(showEditDialog = false, selectedGameType = null, selectedPointType = null)
            }

            is TypeContract.Intent.DeleteGameTypeAction -> updateState {
                copy(selectedGameType = intent.gameType, showDeleteDialog = true)

            }

            is TypeContract.Intent.DeletePointTypeAction -> updateState {
                copy(selectedPointType = intent.pointType, showDeleteDialog = true)

            }

            is TypeContract.Intent.EditGameTypeAction -> updateState {
                copy(selectedGameType = intent.gameType, showEditDialog = true)

            }

            is TypeContract.Intent.EditPointTypeAction -> updateState {
                copy(selectedPointType = intent.pointType, showEditDialog = true)

            }
        }
    }

    private fun addPointType(name: String, color: Color, iconKey: String) {
        viewModelScope.launch {
            try {
                state.value.activeGameType?.let { game ->
                    pointTypeRepo.addPointType(
                        PointTypeModel(
                            gameTypeId = game.id,
                            name = name,
                            iconKey = iconKey,
                            color = color
                        )
                    )
                }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun editPointType(pointType: PointTypeModel) {
        viewModelScope.launch {
            try {
                pointTypeRepo.editPointType(pointType)
                updateState {
                    copy(showEditDialog = false, selectedPointType = null)
                }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun deletePointType(pointType: PointTypeModel) {
        viewModelScope.launch {
            try {
                pointTypeRepo.deletePointType(pointType.id)
                updateState { copy(selectedPointType = null, showDeleteDialog = false) }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun addGameType(name: String) {
        viewModelScope.launch {
            try {
                val id = gameTypeRepo.addGameType(GameTypeModel(name = name))
                pointTypeRepo.addPointType(
                    PointTypeModel(
                        gameTypeId = id,
                        name = "points",
                        iconKey = "game-icons/star",
                        color = BaseColors.textPrimary
                    )
                )
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun editGameType(gameType: GameTypeModel) {
        viewModelScope.launch {
            try {
                gameTypeRepo.editGameType(gameType)
                updateState { copy(selectedGameType = null, showEditDialog = false) }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun deleteGameType(gameType: GameTypeModel) {
        viewModelScope.launch {
            try {
                gameTypeRepo.deleteGameType(gameType.id)
                if (state.value.activeGameType?.id == gameType.id) {
                    updateState { copy(activeGameType = null) }
                }
                updateState { copy(selectedGameType = null, showDeleteDialog = false) }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun selectGameType(gameType: GameTypeModel) {
        updateState { copy(activeGameType = gameType) }
    }
}