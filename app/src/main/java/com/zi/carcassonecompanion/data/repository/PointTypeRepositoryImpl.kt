package com.zi.carcassonecompanion.data.repository

import com.zi.carcassonecompanion.data.PointTypeDao
import com.zi.carcassonecompanion.domain.models.PointTypeModel
import com.zi.carcassonecompanion.domain.repository.PointTypeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PointTypeRepositoryImpl @Inject constructor(
    private val pointTypeDao: PointTypeDao
) : PointTypeRepository {
    override fun observePointTypes(): Flow<List<PointTypeModel>> {
        return pointTypeDao.getAllPointTypes().map { points ->
            points.map {
                it.toDomainModel()
            }
        }
    }

    override suspend fun addPointType(pointType: PointTypeModel): Long {
        return pointTypeDao.insertPointType(pointType.toEntity())
    }

    override suspend fun editPointType(pointType: PointTypeModel) {
        pointTypeDao.updatePointType(pointType.toEntity())
    }

    override suspend fun deletePointType(pointTypeId: Long) {
        pointTypeDao.deletePointType(pointTypeId)
    }
}