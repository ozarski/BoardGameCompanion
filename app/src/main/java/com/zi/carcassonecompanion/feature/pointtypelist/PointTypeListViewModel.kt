package com.zi.carcassonecompanion.feature.pointtypelist

import androidx.lifecycle.viewModelScope
import com.zi.carcassonecompanion.domain.models.PointTypeModel
import com.zi.carcassonecompanion.domain.repository.PointTypeRepository
import com.zi.carcassonecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PointTypeListViewModel @Inject constructor(
    private val repository: PointTypeRepository
): MviViewModel<PointTypeContract.State, PointTypeContract.Intent, PointTypeContract.Effect>() {
    override fun initialState(): PointTypeContract.State = PointTypeContract.State(isLoading = true)

    init {
        viewModelScope.launch {
            try{
                repository.observePointTypes().collectLatest { pointTypes ->
                    updateState { copy(pointTypeList = pointTypes, isLoading = false) }
                }
            } catch (e: Exception) {
                updateState { copy(pointTypeList = emptyList(), isLoading = false) }
                emitEffect(PointTypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }

    override fun processIntent(intent: PointTypeContract.Intent) {
        when(intent) {
            is PointTypeContract.Intent.AddPointType -> addPointType(intent.name)
            is PointTypeContract.Intent.DeletePointType -> deletePointType(intent.pointType)
            is PointTypeContract.Intent.EditPointType -> editPointType(intent.pointType)
        }
    }

    private fun addPointType(name: String) {
        viewModelScope.launch{
            try {
                repository.addPointType(PointTypeModel(name = name))
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PointTypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }
    private fun editPointType(pointType: PointTypeModel) {
        viewModelScope.launch{
            try {
                repository.editPointType(pointType)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PointTypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }
    private fun deletePointType(pointType: PointTypeModel) {
        viewModelScope.launch{
            try {
                repository.deletePointType(pointType.id)
            } catch (e: Exception) {
                updateState { copy(isLoading = false) }
                emitEffect(PointTypeContract.Effect.ShowError(message = e.message ?: "Unknown error"))
            }
        }
    }
}