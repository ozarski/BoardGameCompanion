package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PointTypeDao {

    @Query("SELECT * FROM PointType WHERE gameTypeId = :gameTypeId AND isDeleted = 0")
    fun observePointTypesForGameType(gameTypeId: Long): Flow<List<PointTypeEntity>>

    @Insert
    suspend fun insertPointType(pointType: PointTypeEntity): Long

    @Insert
    suspend fun insertPointTypes(pointTypes: List<PointTypeEntity>): List<Long>

    @Query("UPDATE PointType SET isDeleted = 1 WHERE id = :pointTypeId")
    suspend fun deletePointType(pointTypeId: Long)

    @Update
    suspend fun updatePointType(pointType: PointTypeEntity)
}