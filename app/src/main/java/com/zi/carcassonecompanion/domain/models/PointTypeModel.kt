package com.zi.carcassonecompanion.domain.models

import androidx.compose.ui.graphics.Color
import com.zi.carcassonecompanion.core.toHexString
import com.zi.carcassonecompanion.data.entity.PointTypeEntity
import com.zi.carcassonecompanion.ui.theme.BaseColors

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