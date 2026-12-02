package com.ozarski.boardgamecompanion.data.repository

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.testutil.FakePointTypeDao
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PointTypeRepositoryImplTest {

    private val dao = FakePointTypeDao()
    private val repository = PointTypeRepositoryImpl(dao)

    @Test
    fun `observePointTypes maps entities to domain models`() = runTest {
        dao.allPointTypes.value = listOf(
            PointTypeEntity(
                id = 1,
                gameTypeId = 2,
                name = "Roads",
                iconKey = "game-icons/road",
                color = "#FF445566",
            )
        )

        val pointTypes = repository.observePointTypes(2L).first()

        assertEquals(listOf(2L), dao.requestedGameTypeIds)
        assertEquals(
            listOf(
                TestData.pointType(id = 1, gameTypeId = 2, name = "Roads").copy(
                    iconKey = "game-icons/road",
                    color = Color(0xFF445566),
                )
            ),
            pointTypes,
        )
    }

    @Test
    fun `observePointTypes returns an empty list when there are no types`() = runTest {
        assertEquals(emptyList<PointTypeModel>(), repository.observePointTypes(2L).first())
    }

    @Test
    fun `addPointType maps the model to an entity`() = runTest {
        val id = repository.addPointType(TestData.pointType(id = 0, gameTypeId = 5, name = "Cities"))

        assertEquals(100L, id)
        assertEquals("Cities", dao.insertedPointTypes.single().name)
        assertEquals(5L, dao.insertedPointTypes.single().gameTypeId)
    }

    @Test
    fun `editPointType updates the mapped entity`() = runTest {
        val pointType = TestData.pointType(id = 6, gameTypeId = 2, name = "Fields")

        repository.editPointType(pointType)

        assertEquals(6L, dao.updatedPointTypes.single().id)
        assertEquals("Fields", dao.updatedPointTypes.single().name)
    }

    @Test
    fun `deletePointType forwards the id`() = runTest {
        repository.deletePointType(12L)

        assertEquals(listOf(12L), dao.deletedPointTypeIds)
    }
}
