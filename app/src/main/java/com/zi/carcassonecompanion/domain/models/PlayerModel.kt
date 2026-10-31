package com.zi.carcassonecompanion.domain.models

import android.R.attr.name
import androidx.compose.ui.graphics.Color
import com.zi.carcassonecompanion.core.toHexString
import com.zi.carcassonecompanion.data.entity.PlayerEntity
import com.zi.carcassonecompanion.ui.theme.BaseColors

data class PlayerModel(
    val id: Long = 0,
    val name: String
    val iconKey: String = "filled/Face",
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
