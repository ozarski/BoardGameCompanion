package com.zi.carcassonecompanion.feature.pointtypelist

import com.zi.carcassonecompanion.domain.models.PointTypeModel

object PointTypeContract {

    data class State(
        val pointTypeList: List<PointTypeModel> = emptyList(),
        val isLoading: Boolean = false,
        val showAddDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val showEditDialog: Boolean = false,
    )

    sealed class Intent {
        data class addPointType(val name: String): Intent()
        data class deletePointType(val pointType: PointTypeModel): Intent()
        data class updatePointType(val pointType: PointTypeModel): Intent()
    }

    sealed class Effect {
        data class showError(val message: String): Effect()
    }
}