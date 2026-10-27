package com.zi.carcassonecompanion.domain.repository

import com.zi.carcassonecompanion.domain.models.PointTypeModel
import kotlinx.coroutines.flow.Flow

interface PointTypeRepository {

    fun observePointTypes(gameTypeId: Long): Flow<List<PointTypeModel>>
    suspend fun addPointType(pointType: PointTypeModel): Long
    suspend fun editPointType(pointType: PointTypeModel)
    suspend fun deletePointType(pointTypeId: Long)

}