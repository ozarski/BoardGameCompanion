package com.zi.carcassonecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zi.carcassonecompanion.core.toComposeColor
import com.zi.carcassonecompanion.core.toHexString
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.ui.theme.BaseColors

@Entity(tableName = "players")
class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String = "game-icons/meeple",
    val color: String = BaseColors.textPrimary.toHexString(),
    val isDeleted: Boolean = false
) {
    fun toDomainModel() = PlayerModel(
        id = this.id,
        iconKey = iconKey,
        color = color.toComposeColor(),
        name = this.name
    )
}