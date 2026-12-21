package com.ozarski.boardgamecompanion.feature.typeslist

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel

object TypeContract {

    data class State(
        val pointTypeList: List<PointTypeModel> = emptyList(),
        val gameTypeList: List<GameTypeModel> = emptyList(),
        val activeGameType: GameTypeModel? = null,
        val selectedPointType: PointTypeModel? = null,
        val selectedGameType: GameTypeModel? = null,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
        val gameTypeDropdownExpanded: Boolean = false,
        val isLoading: Boolean = false
    )

    sealed class Intent {
        data class AddPointType(val name: String, val color: Color, val iconKey: String) : Intent()
        data class DeletePointType(val pointType: PointTypeModel) : Intent()
        data class EditPointType(val pointType: PointTypeModel) : Intent()

        data class AddGameType(val name: String) : Intent()
        data class DeleteGameType(val gameType: GameTypeModel) : Intent()
        data class EditGameType(val gameType: GameTypeModel) : Intent()

        data class ChangeActiveGameType(val gameType: GameTypeModel) : Intent()
        data class EditGameTypeAction(val gameType: GameTypeModel) : Intent()
        data class EditPointTypeAction(val pointType: PointTypeModel) : Intent()
        data class DeleteGameTypeAction(val gameType: GameTypeModel) : Intent()
        data class DeletePointTypeAction(val pointType: PointTypeModel) : Intent()

        data class ToggleGameTypeDropdown(val value: Boolean) : Intent()
        data object OnlyOnePointTypeDeletionError : Intent()
        data object DismissEditDialog : Intent()
        data object DismissDeleteDialog : Intent()

    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}