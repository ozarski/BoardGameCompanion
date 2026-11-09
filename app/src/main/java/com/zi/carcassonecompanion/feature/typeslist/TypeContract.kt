package com.zi.carcassonecompanion.feature.typeslist

import com.zi.carcassonecompanion.domain.models.GameTypeModel
import com.zi.carcassonecompanion.domain.models.PointTypeModel

object TypeContract {

    data class State(
        val pointTypeList: List<PointTypeModel> = emptyList(),
        val gameTypeList: List<GameTypeModel> = emptyList(),
        val selectedGameType: GameTypeModel? = null,
        val isLoading: Boolean = false,
        val showAddDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
    )

    sealed class Intent {
        data class AddPointType(val name: String) : Intent()
        data class DeletePointType(val pointType: PointTypeModel) : Intent()
        data class EditPointType(val pointType: PointTypeModel) : Intent()

        data class AddGameType(val name: String) : Intent()
        data class DeleteGameType(val gameType: GameTypeModel) : Intent()
        data class EditGameType(val gameType: GameTypeModel) : Intent()

        data class SelectGameType(val gameType: GameTypeModel) : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}