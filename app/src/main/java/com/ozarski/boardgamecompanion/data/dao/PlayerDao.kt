package com.ozarski.boardgamecompanion.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    @Query("SELECT * FROM players WHERE isDeleted = 0")
    fun getAllPlayers(): Flow<List<PlayerEntity>>

    @Insert
    suspend fun insertPlayer(player: PlayerEntity): Long

    @Insert
    suspend fun insertPlayers(players: List<PlayerEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun countPlayers(): Int

    @Update
    suspend fun updatePlayer(player: PlayerEntity)

    @Query("UPDATE players SET isDeleted = 1 WHERE id = :playerId")
    suspend fun deletePlayer(playerId: Long)
}