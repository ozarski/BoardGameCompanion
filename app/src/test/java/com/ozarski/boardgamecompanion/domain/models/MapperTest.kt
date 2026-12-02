package com.ozarski.boardgamecompanion.domain.models

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class MapperTest {

    @Test
    fun `player entity round trip preserves fields`() {
        val player = PlayerModel(
            id = 3,
            name = "Alice",
            iconKey = "game-icons/meeple",
            color = Color(0xFF112233),
        )

        val entity = player.toEntity()
        val restored = entity.toDomainModel()

        assertEquals("#FF112233", entity.color)
        assertEquals(player, restored)
    }

    @Test
    fun `point type entity round trip preserves fields`() {
        val pointType = PointTypeModel(
            id = 4,
            gameTypeId = 2,
            name = "Roads",
            iconKey = "game-icons/road",
            color = Color(0xFF445566),
        )

        val entity = pointType.toEntity()
        val restored = entity.toDomainModel()

        assertEquals("#FF445566", entity.color)
        assertEquals(pointType, restored)
    }

    @Test
    fun `game type entity round trip preserves fields`() {
        val gameType = GameTypeModel(id = 5, name = "Carcassonne")

        assertEquals(gameType, gameType.toEntity().toDomainModel())
    }

    @Test
    fun `score entry maps to a result entity with the game id`() {
        val entry = PlayerScoreEntry(playerId = 1, pointTypeId = 2, score = 9)

        val entity = entry.toEntity(gameId = 7)

        assertEquals(7L, entity.gameId)
        assertEquals(1L, entity.playerId)
        assertEquals(2L, entity.pointTypeId)
        assertEquals(9, entity.score)
        assertEquals(PlayerPointResultModel(7, 1, 2, 9), entity.toDomainModel())
    }

    @Test
    fun `game model maps to an entity`() {
        val game = GameModel(
            id = 8,
            gameTypeId = 3,
            gameTypeName = "Carcassonne",
            date = 1234,
        )

        val entity = game.toEntity()

        assertEquals(8L, entity.id)
        assertEquals(3L, entity.gameTypeId)
        assertEquals(1234L, entity.date)
    }
}
