package com.ozarski.boardgamecompanion.domain.models

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.core.toHexString
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.ui.theme.BaseColors

data class PlayerModel(
    val id: Long = 0,
    val name: String,
    val iconKey: String = "game-icons/meeple",
    val color: Color = BaseColors.textPrimary,
) {
    fun toEntity(): PlayerEntity {
        return PlayerEntity(
            id = id,
            name = name,
            iconKey = iconKey,
            color = color.toHexString(

            )
        )
    }
}
