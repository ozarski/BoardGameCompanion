@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.feature.gamelist

import app.cash.turbine.test
import com.ozarski.boardgamecompanion.testutil.FakeGameRepository
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class GameListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `games are sorted newest first`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakeGameRepository()
        val older = TestData.game(id = 1, date = 100)
        val newer = TestData.game(id = 2, date = 200)
        repository.games.value = listOf(older, newer)

        val viewModel = GameListViewModel(repository)
        advanceUntilIdle()

        assertEquals(listOf(newer, older), viewModel.state.value.games)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `observe failure clears games and emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeGameRepository().apply {
                observeError = IllegalStateException("boom")
            }

            val viewModel = GameListViewModel(repository)

            viewModel.effect.test {
                advanceUntilIdle()

                assertEquals(GameListContract.Effect.ShowError("boom"), awaitItem())
            }
            assertEquals(emptyList<Any>(), viewModel.state.value.games)
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `delete game delegates to the repository`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakeGameRepository()
        val viewModel = GameListViewModel(repository)
        advanceUntilIdle()
        val game = TestData.game(id = 7, date = 300)

        viewModel.sendIntent(GameListContract.Intent.DeleteGame(game))
        advanceUntilIdle()

        assertEquals(listOf(game), repository.deletedGames)
    }

    @Test
    fun `delete failure emits an error`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakeGameRepository()
        val viewModel = GameListViewModel(repository)
        advanceUntilIdle()
        repository.deleteError = IllegalStateException("delete failed")

        viewModel.effect.test {
            viewModel.sendIntent(GameListContract.Intent.DeleteGame(TestData.game(id = 1, date = 1)))
            advanceUntilIdle()

            assertEquals(GameListContract.Effect.ShowError("delete failed"), awaitItem())
        }
    }
}
