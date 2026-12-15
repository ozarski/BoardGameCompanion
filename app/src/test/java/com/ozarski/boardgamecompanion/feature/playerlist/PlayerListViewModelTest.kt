@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.feature.playerlist

import androidx.compose.ui.graphics.Color
import app.cash.turbine.test
import com.ozarski.boardgamecompanion.testutil.FakePlayerRepository
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import com.ozarski.boardgamecompanion.testutil.TestData
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PlayerListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `players are sorted by name`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val zoe = TestData.player(id = 1, name = "Zoe")
        val alice = TestData.player(id = 2, name = "Alice")
        repository.players.value = listOf(zoe, alice)

        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()

        assertEquals(listOf(alice, zoe), viewModel.state.value.players)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `observe failure clears players and emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository().apply {
                observeError = IllegalStateException("boom")
            }

            val viewModel = PlayerListViewModel(repository)

            viewModel.effect.test {
                advanceUntilIdle()

                assertEquals(PlayerContract.Effect.ShowError("boom"), awaitItem())
            }
            assertEquals(emptyList<Any>(), viewModel.state.value.players)
            assertFalse(viewModel.state.value.isLoading)
        }

    @Test
    fun `add player delegates to the repository`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()

        viewModel.sendIntent(
            PlayerContract.Intent.AddPlayer(
                name = "Alice",
                iconKey = "game-icons/meeple",
                color = Color.Red,
            )
        )
        advanceUntilIdle()

        assertEquals(1, repository.addedPlayers.size)
        assertEquals("Alice", repository.addedPlayers.single().name)
        assertEquals("game-icons/meeple", repository.addedPlayers.single().iconKey)
        assertEquals(Color.Red, repository.addedPlayers.single().color)
    }

    @Test
    fun `edit player delegates to the repository`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()
        val player = TestData.player(id = 3, name = "Bob")

        viewModel.sendIntent(PlayerContract.Intent.EditPlayer(player))
        advanceUntilIdle()

        assertEquals(listOf(player), repository.editedPlayers)
    }

    @Test
    fun `edit player closes the edit dialog and clears selection`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = PlayerListViewModel(repository)
            advanceUntilIdle()
            val player = TestData.player(id = 3, name = "Bob")
            val updated = player.copy(name = "Robert")

            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
            viewModel.sendIntent(PlayerContract.Intent.EditDialogState(true))
            viewModel.sendIntent(PlayerContract.Intent.EditPlayer(updated))
            advanceUntilIdle()

            assertEquals(listOf(updated), repository.editedPlayers)
            assertNull(viewModel.state.value.selectedPlayer)
            assertFalse(viewModel.state.value.showEditDialog)
        }

    @Test
    fun `delete player delegates the id to the repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = PlayerListViewModel(repository)
            advanceUntilIdle()
            val player = TestData.player(id = 9, name = "Eve")

            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
            viewModel.sendIntent(PlayerContract.Intent.DeletePlayer)
            advanceUntilIdle()

            assertEquals(listOf(9L), repository.deletedPlayerIds)
            assertNull(viewModel.state.value.selectedPlayer)
            assertFalse(viewModel.state.value.showDeleteDialog)
        }

    @Test
    fun `select player stores the selected player`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = PlayerListViewModel(FakePlayerRepository())
        advanceUntilIdle()
        val player = TestData.player(id = 1, name = "Alice")

        viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))

        assertEquals(player, viewModel.state.value.selectedPlayer)
    }

    @Test
    fun `dialog state intents update dialog flags`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = PlayerListViewModel(FakePlayerRepository())
            advanceUntilIdle()

            viewModel.sendIntent(PlayerContract.Intent.DeleteDialogState(true))
            viewModel.sendIntent(PlayerContract.Intent.EditDialogState(true))

            assertTrue(viewModel.state.value.showDeleteDialog)
            assertTrue(viewModel.state.value.showEditDialog)

            viewModel.sendIntent(PlayerContract.Intent.DeleteDialogState(false))
            viewModel.sendIntent(PlayerContract.Intent.EditDialogState(false))

            assertFalse(viewModel.state.value.showDeleteDialog)
            assertFalse(viewModel.state.value.showEditDialog)
        }

    @Test
    fun `clear selection clears selection and dialog flags`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = PlayerListViewModel(FakePlayerRepository())
            advanceUntilIdle()
            val player = TestData.player(id = 1, name = "Alice")

            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
            viewModel.sendIntent(PlayerContract.Intent.DeleteDialogState(true))
            viewModel.sendIntent(PlayerContract.Intent.EditDialogState(true))
            viewModel.sendIntent(PlayerContract.Intent.ClearSelection)

            assertNull(viewModel.state.value.selectedPlayer)
            assertFalse(viewModel.state.value.showDeleteDialog)
            assertFalse(viewModel.state.value.showEditDialog)
        }

    @Test
    fun `delete player without a selected player emits an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = PlayerListViewModel(repository)
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.sendIntent(PlayerContract.Intent.DeletePlayer)
                advanceUntilIdle()

                assertEquals(
                    PlayerContract.Effect.ShowError("Failed to delete player!"),
                    awaitItem(),
                )
            }
            assertEquals(emptyList<Long>(), repository.deletedPlayerIds)
        }

    @Test
    fun `add failure emits an error`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()
        repository.addError = IllegalStateException("add failed")

        viewModel.effect.test {
            viewModel.sendIntent(PlayerContract.Intent.AddPlayer("Alice", "icon", Color.Red))
            advanceUntilIdle()

            assertEquals(PlayerContract.Effect.ShowError("add failed"), awaitItem())
        }
    }

    @Test
    fun `edit failure emits an error`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()
        repository.editError = IllegalStateException("edit failed")
        val player = TestData.player(id = 3, name = "Bob")

        viewModel.effect.test {
            viewModel.sendIntent(PlayerContract.Intent.EditPlayer(player))
            advanceUntilIdle()

            assertEquals(PlayerContract.Effect.ShowError("edit failed"), awaitItem())
        }
    }

    @Test
    fun `delete failure emits an error`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePlayerRepository()
        val viewModel = PlayerListViewModel(repository)
        advanceUntilIdle()
        repository.deleteError = IllegalStateException("delete failed")
        val player = TestData.player(id = 9, name = "Eve")

        viewModel.effect.test {
            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
            viewModel.sendIntent(PlayerContract.Intent.DeletePlayer)
            advanceUntilIdle()

            assertEquals(PlayerContract.Effect.ShowError("delete failed"), awaitItem())
        }
    }
}
