package com.ozarski.boardgamecompanion.data.repository

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.testutil.FakePlayerDao
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerRepositoryImplTest {

    private val dao = FakePlayerDao()
    private val repository = PlayerRepositoryImpl(dao)

    @Test
    fun `observePlayers maps entities to domain models`() = runTest {
        dao.allPlayers.value = listOf(
            PlayerEntity(
                id = 1,
                name = "Alice",
                iconKey = "game-icons/meeple",
                color = "#FF112233",
            )
        )

        val players = repository.observePlayers().first()

        assertEquals(
            listOf(
                TestData.player(
                    id = 1,
                    name = "Alice",
                    iconKey = "game-icons/meeple",
                    color = Color(0xFF112233),
                )
            ),
            players,
        )
    }

    @Test
    fun `observePlayers returns an empty list when there are no players`() = runTest {
        assertEquals(emptyList<PlayerModel>(), repository.observePlayers().first())
    }

    @Test
    fun `addPlayer maps the model to an entity`() = runTest {
        val id = repository.addPlayer(
            TestData.player(id = 0, name = "Bob", color = Color(0xFF445566))
        )

        assertEquals(100L, id)
        assertEquals("Bob", dao.insertedPlayers.single().name)
        assertEquals("#FF445566", dao.insertedPlayers.single().color)
    }

    @Test
    fun `editPlayer updates the mapped entity`() = runTest {
        val player = TestData.player(id = 7, name = "Eve")

        repository.editPlayer(player)

        assertEquals(7L, dao.updatedPlayers.single().id)
        assertEquals("Eve", dao.updatedPlayers.single().name)
    }

    @Test
    fun `deletePlayer forwards the id`() = runTest {
        repository.deletePlayer(11L)

        assertEquals(listOf(11L), dao.deletedPlayerIds)
    }
}
