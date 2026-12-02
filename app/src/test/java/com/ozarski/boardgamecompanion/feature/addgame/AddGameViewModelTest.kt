@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.feature.addgame

import androidx.compose.ui.graphics.Color
import app.cash.turbine.test
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.testutil.FakeGameRepository
import com.ozarski.boardgamecompanion.testutil.FakeGameTypeRepository
import com.ozarski.boardgamecompanion.testutil.FakePlayerRepository
import com.ozarski.boardgamecompanion.testutil.FakePointTypeRepository
import com.ozarski.boardgamecompanion.testutil.FakeTemporaryGameRepository
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddGameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Fixture {
        val gameRepository = FakeGameRepository()
        val pointTypeRepository = FakePointTypeRepository()
        val gameTypeRepository = FakeGameTypeRepository()
        val playerRepository = FakePlayerRepository()
        val temporaryGameRepository = FakeTemporaryGameRepository()

        val gameType = TestData.gameType(id = 1, name = "Carcassonne")
        val roads = TestData.pointType(id = 10, gameTypeId = 1, name = "Roads")
        val cities = TestData.pointType(id = 11, gameTypeId = 1, name = "Cities")
        val alice = TestData.player(id = 1, name = "Alice", color = Color.Red)
        val bob = TestData.player(id = 2, name = "Bob", color = Color.Blue)

        var now: () -> Long = { 1_234L }

        init {
            gameTypeRepository.gameTypes.value = listOf(gameType)
            pointTypeRepository.pointTypes.value = listOf(roads, cities)
            playerRepository.players.value = listOf(bob, alice)
        }

        fun viewModel() = AddGameViewModel(
            gameRepo = gameRepository,
            pointTypeRepo = pointTypeRepository,
            gameTypeRepo = gameTypeRepository,
            playerRepo = playerRepository,
            temporaryGameRepo = temporaryGameRepository,
            now = now,
        )
    }

    @Test
    fun `initial state is populated from repositories`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()

            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(listOf(fixture.gameType), state.availableGameTypes)
            assertEquals(fixture.gameType, state.selectedGameType)
            assertEquals(listOf(fixture.cities, fixture.roads), state.availablePointTypes)
            assertEquals(fixture.cities, state.selectedPointType)
            assertEquals(listOf(fixture.alice, fixture.bob), state.players)
            assertFalse(state.isLoading)
        }

    @Test
    fun `toggling a player picks and unpicks them`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))
            assertTrue(viewModel.isPlayerPicked(fixture.alice))

            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))
            assertFalse(viewModel.isPlayerPicked(fixture.alice))
        }

    @Test
    fun `adding points accumulates per player`() = runTest(mainDispatcherRule.testDispatcher) {
        val fixture = Fixture()
        val viewModel = fixture.viewModel()
        advanceUntilIdle()

        viewModel.sendIntent(
            AddGameContract.Intent.AddPoints(
                PlayerScoreEntry(playerId = 1, pointTypeId = 10, score = 5)
            )
        )
        viewModel.sendIntent(
            AddGameContract.Intent.AddPoints(
                PlayerScoreEntry(playerId = 1, pointTypeId = 11, score = 3)
            )
        )
        advanceUntilIdle()

        assertEquals(8, viewModel.state.value.playersWithPoints.sumOf { it.score })
    }

    @Test
    fun `negative points never take a player below zero`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(
                AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, 5))
            )
            viewModel.sendIntent(
                AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, -8))
            )
            advanceUntilIdle()

            val entries = viewModel.state.value.playersWithPoints
            assertEquals(listOf(5, -5), entries.map { it.score })
            assertEquals(0, entries.sumOf { it.score })
        }

    @Test
    fun `a negative adjustment from zero is recorded as zero`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(
                AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, -3))
            )
            advanceUntilIdle()

            assertEquals(listOf(0), viewModel.state.value.playersWithPoints.map { it.score })
        }

    @Test
    fun `selection and dropdown intents update state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.SelectPointType(fixture.roads))
            assertEquals(fixture.roads, viewModel.state.value.selectedPointType)

            viewModel.sendIntent(AddGameContract.Intent.SelectGameType(fixture.gameType))
            assertEquals(fixture.gameType, viewModel.state.value.selectedGameType)

            viewModel.sendIntent(AddGameContract.Intent.TogglePointTypeDropdown(true))
            assertTrue(viewModel.state.value.pointTypeDropdownVisible)

            viewModel.sendIntent(AddGameContract.Intent.ChangePlayerColor(1, Color.Green))
            assertEquals(Color.Green, viewModel.state.value.playerColors[1])
        }

    @Test
    fun `switching game type selects the new game type's first point type`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val wingspan = TestData.gameType(id = 2, name = "Wingspan")
            val eggs = TestData.pointType(id = 20, gameTypeId = 2, name = "Eggs")
            fixture.gameTypeRepository.gameTypes.value = listOf(fixture.gameType, wingspan)

            val viewModel = fixture.viewModel()
            advanceUntilIdle()
            assertEquals(fixture.cities, viewModel.state.value.selectedPointType)

            viewModel.sendIntent(AddGameContract.Intent.SelectGameType(wingspan))
            fixture.pointTypeRepository.pointTypes.value = listOf(eggs)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(wingspan, state.selectedGameType)
            assertEquals(listOf(eggs), state.availablePointTypes)
            assertEquals(eggs, state.selectedPointType)
        }

    @Test
    fun `re-selecting the same game type keeps the selected point type`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.SelectPointType(fixture.roads))
            viewModel.sendIntent(AddGameContract.Intent.SelectGameType(fixture.gameType))
            fixture.pointTypeRepository.pointTypes.value = listOf(fixture.cities, fixture.roads)
            advanceUntilIdle()

            assertEquals(fixture.roads, viewModel.state.value.selectedPointType)
        }

    @Test
    fun `next phase moves to adding points and captures player colors`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()
            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))

            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.ADDING_POINTS, viewModel.state.value.phase)
            assertEquals(mapOf(1L to Color.Red), viewModel.state.value.playerColors)
        }

    @Test
    fun `previous phase moves back from adding points`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.PreviousPhase)

            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
        }

    @Test
    fun `previous phase from the first step navigates to main`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.sendIntent(AddGameContract.Intent.PreviousPhase)
                advanceUntilIdle()

                assertEquals(AddGameContract.Effect.NavigateToMain, awaitItem())
            }
            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
        }

    @Test
    fun `done navigates to main`() = runTest(mainDispatcherRule.testDispatcher) {
        val fixture = Fixture()
        val viewModel = fixture.viewModel()
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.sendIntent(AddGameContract.Intent.Done)
            advanceUntilIdle()

            assertEquals(AddGameContract.Effect.NavigateToMain, awaitItem())
        }
    }

    @Test
    fun `finishing a game persists it with the injected clock`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture().apply { now = { 1_234L } }
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()
            viewModel.sendIntent(
                AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, 7))
            )
            advanceUntilIdle()
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.FINAL_RESULTS, viewModel.state.value.phase)
            assertFalse(viewModel.state.value.isSaving)
            val saved = fixture.gameRepository.addedGames.single()
            assertEquals(1_234L, saved.date)
            assertEquals(1L, saved.gameTypeId)
            assertEquals(7, saved.points.sumOf { it.score })
            assertTrue(saved.points.contains(PlayerScoreEntry(1, 10, 7)))
        }

    @Test
    fun `next phase while saving saves only once`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            assertEquals(1, fixture.gameRepository.addedGames.size)
            assertEquals(AddGameContract.Phase.FINAL_RESULTS, viewModel.state.value.phase)
            assertFalse(viewModel.state.value.isSaving)
        }

    @Test
    fun `add game failure emits an error and stays on the points phase`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            fixture.gameRepository.addError = IllegalStateException("save failed")
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(fixture.alice))
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.sendIntent(
                    AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, 7))
                )
                viewModel.sendIntent(AddGameContract.Intent.NextPhase)
                advanceUntilIdle()

                assertEquals(
                    AddGameContract.Effect.ShowError("save failed"),
                    awaitItem(),
                )
            }

            assertEquals(
                AddGameContract.Phase.ADDING_POINTS,
                viewModel.state.value.phase,
            )
            assertFalse(viewModel.state.value.isSaving)
            assertTrue(fixture.gameRepository.addedGames.isEmpty())
        }

    @Test
    fun `resuming a game restores it without duplicating stored scores`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            val zeroEntry = PlayerScoreEntry(1, 11, 0)
            val scoredEntry = PlayerScoreEntry(1, 10, 5)
            fixture.temporaryGameRepository.results += listOf(zeroEntry, scoredEntry)
            fixture.temporaryGameRepository.gameTypeId = 1L

            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.CONTINUE_GAME, viewModel.state.value.phase)
            assertEquals(
                listOf(zeroEntry, scoredEntry),
                viewModel.state.value.playersWithPoints
            )

            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()
            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
            assertTrue(viewModel.state.value.pickedPlayers.contains(fixture.alice))

            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.ADDING_POINTS, viewModel.state.value.phase)
            assertEquals(
                listOf(zeroEntry, scoredEntry),
                fixture.temporaryGameRepository.results
            )
            assertEquals(5, viewModel.state.value.playersWithPoints.sumOf { it.score })
        }

    @Test
    fun `starting a new game clears the temporary game and resets state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            fixture.temporaryGameRepository.results += PlayerScoreEntry(1, 10, 5)
            fixture.temporaryGameRepository.gameTypeId = 1L

            val viewModel = fixture.viewModel()
            advanceUntilIdle()
            assertEquals(AddGameContract.Phase.CONTINUE_GAME, viewModel.state.value.phase)

            viewModel.sendIntent(AddGameContract.Intent.ClearTemporaryGame)
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
            assertTrue(fixture.temporaryGameRepository.results.isEmpty())
            assertTrue(viewModel.state.value.playersWithPoints.isEmpty())
            assertTrue(viewModel.state.value.pickedPlayers.isEmpty())
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `temporary game is discarded when a player is missing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            fixture.temporaryGameRepository.results += PlayerScoreEntry(999, 10, 4)
            fixture.temporaryGameRepository.gameTypeId = 1L

            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
            assertTrue(fixture.temporaryGameRepository.results.isEmpty())
            assertTrue(viewModel.state.value.playersWithPoints.isEmpty())
        }

    @Test
    fun `temporary game is discarded when its game type is missing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            fixture.temporaryGameRepository.results += PlayerScoreEntry(1, 10, 4)
            fixture.temporaryGameRepository.gameTypeId = 999L

            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            assertEquals(AddGameContract.Phase.ADDING_PLAYERS, viewModel.state.value.phase)
            assertTrue(fixture.temporaryGameRepository.results.isEmpty())
        }

    @Test
    fun `point persistence failure emits an error and keeps state unchanged`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fixture = Fixture()
            fixture.temporaryGameRepository.addError = IllegalStateException("save failed")
            val viewModel = fixture.viewModel()
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.sendIntent(
                    AddGameContract.Intent.AddPoints(PlayerScoreEntry(1, 10, 7))
                )
                advanceUntilIdle()

                assertEquals(
                    AddGameContract.Effect.ShowError("save failed"),
                    awaitItem(),
                )
            }

            assertTrue(viewModel.state.value.playersWithPoints.isEmpty())
        }

    @Test
    fun `repository failure emits an error`() = runTest(mainDispatcherRule.testDispatcher) {
        val fixture = Fixture()
        fixture.gameTypeRepository.getAllError = IllegalStateException("boom")

        val viewModel = fixture.viewModel()

        viewModel.effect.test {
            advanceUntilIdle()

            assertEquals(AddGameContract.Effect.ShowError("boom"), awaitItem())
        }
        assertFalse(viewModel.state.value.isLoading)
    }
}
