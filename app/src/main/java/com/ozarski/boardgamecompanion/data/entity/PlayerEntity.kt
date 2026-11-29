package com.ozarski.boardgamecompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ozarski.boardgamecompanion.core.toComposeColor
import com.ozarski.boardgamecompanion.core.toHexString
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.ui.theme.BaseColors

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