package com.ozarski.boardgamecompanion.data.repository

import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.testutil.FakeGameTypeDao
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameTypeRepositoryImplTest {

    private val dao = FakeGameTypeDao()
    private val repository = GameTypeRepositoryImpl(dao)

    @Test
    fun `observeGameTypes maps entities to domain models`() = runTest {
        dao.allGameTypes.value = listOf(
            GameTypeEntity(id = 1, name = "Carcassonne"),
            GameTypeEntity(id = 2, name = "Wingspan"),
        )

        val gameTypes = repository.observeGameTypes().first()

        assertEquals(
            listOf(
                TestData.gameType(id = 1, name = "Carcassonne"),
                TestData.gameType(id = 2, name = "Wingspan"),
            ),
            gameTypes,
        )
    }

    @Test
    fun `observeGameTypes returns an empty list when there are no types`() = runTest {
        assertEquals(emptyList<GameTypeModel>(), repository.observeGameTypes().first())
    }

    @Test
    fun `getGameTypeById returns the matching type or null`() = runTest {
        dao.allGameTypes.value = listOf(GameTypeEntity(id = 3, name = "Carcassonne"))

        assertEquals(
            TestData.gameType(id = 3, name = "Carcassonne"),
            repository.getGameTypeById(3L).first(),
        )
        assertNull(repository.getGameTypeById(99L).first())
    }

    @Test
    fun `addGameType maps the model to an entity`() = runTest {
        val id = repository.addGameType(TestData.gameType(id = 0, name = "Carcassonne"))

        assertEquals(100L, id)
        assertEquals("Carcassonne", dao.insertedGameTypes.single().name)
    }

    @Test
    fun `editGameType updates the mapped entity`() = runTest {
        val gameType = TestData.gameType(id = 4, name = "Wingspan")

        repository.editGameType(gameType)

        assertEquals(4L, dao.updatedGameTypes.single().id)
        assertEquals("Wingspan", dao.updatedGameTypes.single().name)
    }

    @Test
    fun `deleteGameType deletes its point types as well`() = runTest {
        repository.deleteGameType(8L)

        assertEquals(listOf(8L), dao.deletedGameTypeIds)
        assertEquals(listOf(8L), dao.deletedPointTypesForGameTypeIds)
    }
}
