package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ozarski.boardgamecompanion.core.toComposeColor
import com.ozarski.boardgamecompanion.core.toHexString
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.ui.theme.BaseColors

@Entity(tableName = "PointType")
data class PointTypeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameTypeId: Long,
    val name: String,
    val iconKey: String = "game-icons/star",
    val color: String = BaseColors.textSecondary.toHexString(),
    val isDeleted: Boolean = false
) {
    fun toDomainModel() = PointTypeModel(
        id = this.id,
        gameTypeId = this.gameTypeId,
        name = this.name,
        iconKey = iconKey,
        color = color.toComposeColor()
    )
}