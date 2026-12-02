@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.feature.typeslist

import androidx.compose.ui.graphics.Color
import app.cash.turbine.test
import com.ozarski.boardgamecompanion.testutil.FakeGameTypeRepository
import com.ozarski.boardgamecompanion.testutil.FakePointTypeRepository
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import com.ozarski.boardgamecompanion.testutil.TestData
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TypeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `game types are sorted and the first one is selected`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(
                    TestData.gameType(id = 1, name = "Zeta"),
                    TestData.gameType(id = 2, name = "Alpha"),
                )
            }
            val pointTypes = FakePointTypeRepository().apply {
                this.pointTypes.value = listOf(
                    TestData.pointType(id = 10, gameTypeId = 2, name = "Meeples"),
                    TestData.pointType(id = 11, gameTypeId = 2, name = "Cities"),
                )
            }

            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()

            assertEquals(
                listOf(TestData.gameType(2, "Alpha"), TestData.gameType(1, "Zeta")),
                viewModel.state.value.gameTypeList,
            )
            assertEquals(TestData.gameType(2, "Alpha"), viewModel.state.value.selectedGameType)
            assertEquals(listOf("Cities", "Meeples"), viewModel.state.value.pointTypeList.map { it.name })
            assertEquals(listOf(2L), pointTypes.requestedGameTypeIds)
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `selecting a game type reloads its point types`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val alpha = TestData.gameType(id = 2, name = "Alpha")
            val zeta = TestData.gameType(id = 1, name = "Zeta")
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(zeta, alpha)
            }
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()

            viewModel.sendIntent(TypeContract.Intent.SelectGameType(zeta))
            advanceUntilIdle()

            assertEquals(zeta, viewModel.state.value.selectedGameType)
            assertEquals(listOf(2L, 1L), pointTypes.requestedGameTypeIds)
        }

    @Test
    fun `adding a game type also creates the default point type`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(TestData.gameType(id = 1, name = "Carcassonne"))
                nextId = 42L
            }
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()

            viewModel.sendIntent(TypeContract.Intent.AddGameType("New Game"))
            advanceUntilIdle()

            assertEquals("New Game", gameTypes.addedGameTypes.single().name)
            val defaultPointType = pointTypes.addedPointTypes.single()
            assertEquals(42L, defaultPointType.gameTypeId)
            assertEquals("points", defaultPointType.name)
            assertEquals("game-icons/star", defaultPointType.iconKey)
            assertEquals(BaseColors.textPrimary, defaultPointType.color)
        }

    @Test
    fun `adding a point type uses the selected game type`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val selected = TestData.gameType(id = 1, name = "Carcassonne")
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(selected)
            }
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()

            viewModel.sendIntent(
                TypeContract.Intent.AddPointType(
                    name = "Roads",
                    color = Color.Red,
                    iconKey = "game-icons/road",
                )
            )
            advanceUntilIdle()

            val added = pointTypes.addedPointTypes.single()
            assertEquals(selected.id, added.gameTypeId)
            assertEquals("Roads", added.name)
            assertEquals("game-icons/road", added.iconKey)
            assertEquals(Color.Red, added.color)
        }

    @Test
    fun `deleting the selected game type clears the selection`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val selected = TestData.gameType(id = 2, name = "Alpha")
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(selected)
            }
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()

            viewModel.sendIntent(TypeContract.Intent.DeleteGameType(selected))
            advanceUntilIdle()

            assertEquals(listOf(selected.id), gameTypes.deletedGameTypeIds)
            assertNull(viewModel.state.value.selectedGameType)
        }

    @Test
    fun `only one point type deletion error emits an effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = TypeViewModel(FakePointTypeRepository(), FakeGameTypeRepository())

            viewModel.effect.test {
                viewModel.sendIntent(TypeContract.Intent.OnlyOnePointTypeDeletionError)
                advanceUntilIdle()

                assertEquals(
                    TypeContract.Effect.ShowError("Game has to have at least one point type!"),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `add point type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(TestData.gameType(id = 1, name = "Carcassonne"))
            }
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, gameTypes)
            advanceUntilIdle()
            pointTypes.addError = IllegalStateException("add failed")

            viewModel.effect.test {
                viewModel.sendIntent(
                    TypeContract.Intent.AddPointType("Roads", Color.Red, "game-icons/road")
                )
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("add failed"), awaitItem())
            }
        }

    @Test
    fun `observe failure clears types and emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository().apply {
                observeError = IllegalStateException("boom")
            }

            val viewModel = TypeViewModel(FakePointTypeRepository(), gameTypes)

            viewModel.effect.test {
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("boom"), awaitItem())
            }
            assertEquals(emptyList<Any>(), viewModel.state.value.gameTypeList)
            assertNull(viewModel.state.value.selectedGameType)
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `editing a point type delegates to the repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, FakeGameTypeRepository())
            advanceUntilIdle()
            val pointType = TestData.pointType(id = 10, gameTypeId = 1, name = "Roads")

            viewModel.sendIntent(TypeContract.Intent.EditPointType(pointType))
            advanceUntilIdle()

            assertEquals(listOf(pointType), pointTypes.editedPointTypes)
        }

    @Test
    fun `deleting a point type delegates its id to the repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, FakeGameTypeRepository())
            advanceUntilIdle()

            viewModel.sendIntent(
                TypeContract.Intent.DeletePointType(
                    TestData.pointType(id = 10, gameTypeId = 1, name = "Roads")
                )
            )
            advanceUntilIdle()

            assertEquals(listOf(10L), pointTypes.deletedPointTypeIds)
        }

    @Test
    fun `edit point type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, FakeGameTypeRepository())
            advanceUntilIdle()
            pointTypes.editError = IllegalStateException("edit failed")

            viewModel.effect.test {
                viewModel.sendIntent(
                    TypeContract.Intent.EditPointType(
                        TestData.pointType(id = 10, gameTypeId = 1, name = "Roads")
                    )
                )
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("edit failed"), awaitItem())
            }
        }

    @Test
    fun `delete point type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val pointTypes = FakePointTypeRepository()
            val viewModel = TypeViewModel(pointTypes, FakeGameTypeRepository())
            advanceUntilIdle()
            pointTypes.deleteError = IllegalStateException("delete failed")

            viewModel.effect.test {
                viewModel.sendIntent(
                    TypeContract.Intent.DeletePointType(
                        TestData.pointType(id = 10, gameTypeId = 1, name = "Roads")
                    )
                )
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("delete failed"), awaitItem())
            }
        }

    @Test
    fun `editing a game type delegates to the repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository()
            val viewModel = TypeViewModel(FakePointTypeRepository(), gameTypes)
            advanceUntilIdle()
            val gameType = TestData.gameType(id = 5, name = "Wingspan")

            viewModel.sendIntent(TypeContract.Intent.EditGameType(gameType))
            advanceUntilIdle()

            assertEquals(listOf(gameType), gameTypes.editedGameTypes)
        }

    @Test
    fun `edit game type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository()
            val viewModel = TypeViewModel(FakePointTypeRepository(), gameTypes)
            advanceUntilIdle()
            gameTypes.editError = IllegalStateException("edit game failed")

            viewModel.effect.test {
                viewModel.sendIntent(
                    TypeContract.Intent.EditGameType(TestData.gameType(id = 5, name = "Wingspan"))
                )
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("edit game failed"), awaitItem())
            }
        }

    @Test
    fun `delete game type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository()
            val viewModel = TypeViewModel(FakePointTypeRepository(), gameTypes)
            advanceUntilIdle()
            gameTypes.deleteError = IllegalStateException("delete game failed")

            viewModel.effect.test {
                viewModel.sendIntent(
                    TypeContract.Intent.DeleteGameType(
                        TestData.gameType(id = 5, name = "Wingspan")
                    )
                )
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("delete game failed"), awaitItem())
            }
        }

    @Test
    fun `add game type failure emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository()
            val viewModel = TypeViewModel(FakePointTypeRepository(), gameTypes)
            advanceUntilIdle()
            gameTypes.addError = IllegalStateException("add game failed")

            viewModel.effect.test {
                viewModel.sendIntent(TypeContract.Intent.AddGameType("New Game"))
                advanceUntilIdle()

                assertEquals(TypeContract.Effect.ShowError("add game failed"), awaitItem())
            }
        }

    @Test
    fun `point type observe failure clears the list and emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gameTypes = FakeGameTypeRepository().apply {
                this.gameTypes.value = listOf(TestData.gameType(id = 1, name = "Carcassonne"))
            }
            val pointTypes = FakePointTypeRepository().apply {
                observeError = IllegalStateException("point observe failed")
            }

            val viewModel = TypeViewModel(pointTypes, gameTypes)

            viewModel.effect.test {
                advanceUntilIdle()

                assertEquals(
                    TypeContract.Effect.ShowError("point observe failed"),
                    awaitItem(),
                )
            }
            assertEquals(emptyList<Any>(), viewModel.state.value.pointTypeList)
            assertFalse(viewModel.state.value.isLoading)
        }
}
