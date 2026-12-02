@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.ozarski.boardgamecompanion.mvicore

import app.cash.turbine.test
import com.ozarski.boardgamecompanion.testutil.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MviViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private sealed class TestIntent {
        data class Increment(val by: Int) : TestIntent()
        data class Emit(val value: String) : TestIntent()
    }

    private sealed class TestEffect {
        data class Message(val value: String) : TestEffect()
    }

    private class TestViewModel : MviViewModel<Int, TestIntent, TestEffect>() {
        override fun initialState(): Int = 0

        override fun processIntent(intent: TestIntent) {
            when (intent) {
                is TestIntent.Increment -> updateState { this + intent.by }
                is TestIntent.Emit -> emitEffect(TestEffect.Message(intent.value))
            }
        }
    }

    @Test
    fun `sendIntent updates state through the reducer`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = TestViewModel()

        viewModel.sendIntent(TestIntent.Increment(3))
        viewModel.sendIntent(TestIntent.Increment(4))

        assertEquals(7, viewModel.state.value)
    }

    @Test
    fun `emitEffect delivers an effect`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = TestViewModel()

        viewModel.effect.test {
            viewModel.sendIntent(TestIntent.Emit("hello"))
            advanceUntilIdle()

            assertEquals(TestEffect.Message("hello"), awaitItem())
        }
    }
}
