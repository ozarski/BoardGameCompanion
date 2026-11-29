package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ozarski.boardgamecompanion.domain.models.PlayerPointResultModel


@Entity(
    tableName = "player_results",
    indices = [Index("gameId"), Index("playerId"), Index("pointTypeId")],
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = PointTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["pointTypeId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ]
)
class PlayerPointResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Long,
    val playerId: Long,
    val pointTypeId: Long,
    val score: Int
) {
    fun toDomainModel() = PlayerPointResultModel(
        gameId = this.gameId,
        playerId = this.playerId,
        pointTypeId = this.pointTypeId,
        score = this.score
    )
}