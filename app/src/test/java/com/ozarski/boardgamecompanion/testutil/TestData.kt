package com.ozarski.boardgamecompanion.testutil

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GamePlayerScore
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel

object TestData {

    fun player(
        id: Long,
        name: String,
        iconKey: String = "game-icons/meeple",
        color: Color = Color(0xFF112233),
    ) = PlayerModel(id = id, name = name, iconKey = iconKey, color = color)

    fun gameType(id: Long, name: String) = GameTypeModel(id = id, name = name)

    fun pointType(id: Long, gameTypeId: Long, name: String) = PointTypeModel(
        id = id,
        gameTypeId = gameTypeId,
        name = name,
    )

    fun game(
        id: Long,
        date: Long,
        gameTypeId: Long = 1L,
        gameTypeName: String = "Carcassonne",
        playersWithPoints: Map<PlayerModel, Int> = emptyMap(),
    ) = GameModel(
        id = id,
        gameTypeId = gameTypeId,
        gameTypeName = gameTypeName,
        date = date,
        playersWithPoints = playersWithPoints,
    )

    fun gameRow(
        gameId: Long,
        date: Long,
        gameTypeId: Long = 1L,
        gameTypeName: String = "Carcassonne",
        playerId: Long,
        playerName: String,
        playerColor: String = "#FF112233",
        score: Int,
    ) = GamePlayerScore(
        game = GameEntity(id = gameId, gameTypeId = gameTypeId, date = date),
        player = PlayerEntity(id = playerId, name = playerName, color = playerColor),
        gameTypeName = gameTypeName,
        score = score,
    )
}
