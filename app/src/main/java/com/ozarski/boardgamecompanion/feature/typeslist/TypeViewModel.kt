package com.ozarski.boardgamecompanion.feature.typeslist

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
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
) : com.ozarski.boardgamecompanion.mvicore.MviViewModel<TypeContract.State, TypeContract.Intent, TypeContract.Effect>() {
    override fun initialState(): TypeContract.State = TypeContract.State(isLoading = true)

    private val selectedGameTypeId = state.map {
        it.selectedGameType?.id
    }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            try {
                gameTypeRepo.observeGameTypes().collectLatest { gameTypes ->
                    val sorted = gameTypes.sortedBy { it.name }
                    updateState {
                        copy(
                            gameTypeList = sorted,
                            selectedGameType = selectedGameType ?: sorted.firstOrNull(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                updateState {
                    copy(
                        isLoading = false,
                        gameTypeList = emptyList(),
                        selectedGameType = null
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
            is TypeContract.Intent.SelectGameType -> selectGameType(intent.gameType)
            is TypeContract.Intent.ToggleGameTypeDropdown -> {
                updateState {
                    copy(gameTypeDropdownExpanded = intent.value)
                }
            }

            TypeContract.Intent.OnlyOnePointTypeDeletionError -> emitEffect(
                TypeContract.Effect.ShowError(
                    "Game has to have at least one point type!"
                )
            )
        }
    }

    private fun addPointType(name: String, color: Color, iconKey: String) {
        viewModelScope.launch {
            try {
                state.value.selectedGameType?.let { game ->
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
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun editPointType(pointType: PointTypeModel) {
        viewModelScope.launch {
            try {
                pointTypeRepo.editPointType(pointType)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun deletePointType(pointType: PointTypeModel) {
        viewModelScope.launch {
            try {
                pointTypeRepo.deletePointType(pointType.id)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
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
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun editGameType(gameType: GameTypeModel) {
        viewModelScope.launch {
            try {
                gameTypeRepo.editGameType(gameType)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun deleteGameType(gameType: GameTypeModel) {
        viewModelScope.launch {
            try {
                gameTypeRepo.deleteGameType(gameType.id)
                if (state.value.selectedGameType?.id == gameType.id) {
                    updateState { copy(selectedGameType = null) }
                }
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(TypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    private fun selectGameType(gameType: GameTypeModel) {
        updateState { copy(selectedGameType = gameType) }
    }
}