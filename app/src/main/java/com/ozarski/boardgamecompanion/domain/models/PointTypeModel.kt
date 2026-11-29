package com.ozarski.boardgamecompanion.domain.models

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.core.toHexString
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import com.ozarski.boardgamecompanion.ui.theme.BaseColors

data class PointTypeModel(
    val id: Long = 0,
    val gameTypeId: Long,
    val name: String,
    val iconKey: String = "game-icons/star",
    val color: Color = BaseColors.textSecondary
) {
    fun toEntity() = PointTypeEntity(
        id = this.id,
        gameTypeId = this.gameTypeId,
        name = this.name,
        iconKey = iconKey,
        color = color.toHexString()
    )
}