package com.ozarski.boardgamecompanion.data.repository

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.testutil.FakeGameDao
import com.ozarski.boardgamecompanion.testutil.FakePlayerResultDao
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GameRepositoryImplTest {

    private val gameDao = FakeGameDao()
    private val playerResultDao = FakePlayerResultDao()
    private val repository = GameRepositoryImpl(gameDao, playerResultDao)

    @Test
    fun `observeGames groups rows by game and maps players to scores`() = runTest {
        gameDao.allGames.value = listOf(
            TestData.gameRow(
                gameId = 1,
                date = 100,
                gameTypeId = 7,
                gameTypeName = "Carcassonne",
                playerId = 1,
                playerName = "Alice",
                score = 10,
            ),
            TestData.gameRow(
                gameId = 1,
                date = 100,
                gameTypeId = 7,
                gameTypeName = "Carcassonne",
                playerId = 2,
                playerName = "Bob",
                score = 20,
            ),
            TestData.gameRow(
                gameId = 2,
                date = 200,
                gameTypeId = 7,
                gameTypeName = "Carcassonne",
                playerId = 1,
                playerName = "Alice",
                score = 5,
            ),
        )

        val games = repository.observeGames().first()

        assertEquals(2, games.size)
        val firstGame = games.first { it.id == 1L }
        assertEquals(7L, firstGame.gameTypeId)
        assertEquals("Carcassonne", firstGame.gameTypeName)
        assertEquals(100L, firstGame.date)
        assertEquals(
            mapOf(1L to 10, 2L to 20),
            firstGame.playersWithPoints.entries.associate { it.key.id to it.value },
        )
    }

    @Test
    fun `observeGames returns an empty list when there are no rows`() = runTest {
        assertEquals(emptyList<GameModel>(), repository.observeGames().first())
    }

    @Test
    fun `observeGames maps every game and player fields`() = runTest {
        gameDao.allGames.value = listOf(
            TestData.gameRow(
                gameId = 1,
                date = 100,
                playerId = 1,
                playerName = "Alice",
                playerColor = "#FF112233",
                score = 10,
            ),
            TestData.gameRow(
                gameId = 2,
                date = 200,
                gameTypeId = 2,
                gameTypeName = "Wingspan",
                playerId = 2,
                playerName = "Bob",
                playerColor = "#FF445566",
                score = 5,
            ),
        )

        val games = repository.observeGames().first()

        assertEquals(listOf(1L, 2L), games.map { it.id })
        assertEquals(listOf(100L, 200L), games.map { it.date })
        assertEquals(listOf("Carcassonne", "Wingspan"), games.map { it.gameTypeName })

        val alice = games.first { it.id == 1L }.playersWithPoints.keys.single()
        assertEquals(TestData.player(id = 1, name = "Alice", color = Color(0xFF112233)), alice)
        assertEquals("game-icons/meeple", alice.iconKey)

        val bob = games.first { it.id == 2L }.playersWithPoints.keys.single()
        assertEquals(Color(0xFF445566), bob.color)
    }

    @Test
    fun `addGame inserts the game and every result row`() = runTest {
        val points = listOf(
            PlayerScoreEntry(playerId = 1, pointTypeId = 10, score = 5),
            PlayerScoreEntry(playerId = 2, pointTypeId = 11, score = 9),
        )

        val gameId = repository.addGame(date = 1234L, gameTypeId = 3L, points = points)

        assertEquals(900L, gameId)
        assertEquals(listOf(1234L), gameDao.insertedGames.map { it.date })
        assertEquals(listOf(3L), gameDao.insertedGames.map { it.gameTypeId })
        assertEquals(
            listOf(
                Triple(900L, 1L, 5),
                Triple(900L, 2L, 9),
            ),
            playerResultDao.insertedResults.map { Triple(it.gameId, it.playerId, it.score) },
        )
        assertEquals(listOf(10L, 11L), playerResultDao.insertedResults.map { it.pointTypeId })
    }

    @Test
    fun `addGame with no points still inserts the game`() = runTest {
        val gameId = repository.addGame(date = 1234L, gameTypeId = 3L, points = emptyList())

        assertEquals(900L, gameId)
        assertEquals(1, gameDao.insertedGames.size)
        assertEquals(0, playerResultDao.insertedResults.size)
    }

    @Test
    fun `deleteGame passes the game id to the dao`() = runTest {
        val game = GameModel(
            id = 55L,
            gameTypeId = 4L,
            gameTypeName = "Carcassonne",
            date = 999L,
        )

        repository.deleteGame(game)

        assertEquals(listOf(55L), gameDao.deletedGames.map { it.id })
        assertEquals(listOf(999L), gameDao.deletedGames.map { it.date })
        assertEquals(listOf(4L), gameDao.deletedGames.map { it.gameTypeId })
    }
}
