package com.ozarski.boardgamecompanion.domain.repository

import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import kotlinx.coroutines.flow.Flow

interface PointTypeRepository {

    fun observePointTypes(gameTypeId: Long): Flow<List<PointTypeModel>>
    suspend fun addPointType(pointType: PointTypeModel): Long
    suspend fun editPointType(pointType: PointTypeModel)
    suspend fun deletePointType(pointTypeId: Long)

}