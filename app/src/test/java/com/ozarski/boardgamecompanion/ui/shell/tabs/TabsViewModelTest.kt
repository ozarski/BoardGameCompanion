@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.ui.shell.tabs

import app.cash.turbine.test
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TabsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `selecting a tab updates state`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = TabsViewModel()

        viewModel.sendIntent(TabsContract.Intent.SelectTab(TabsContract.Tabs.Players))

        assertEquals(TabsContract.Tabs.Players, viewModel.state.value.selectedTab)
    }

    @Test
    fun `add game emits navigation effect`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = TabsViewModel()

        viewModel.effect.test {
            viewModel.sendIntent(TabsContract.Intent.AddGame)
            advanceUntilIdle()

            assertEquals(TabsContract.Effect.NavigateToAddGameScreen, awaitItem())
        }
    }
}
