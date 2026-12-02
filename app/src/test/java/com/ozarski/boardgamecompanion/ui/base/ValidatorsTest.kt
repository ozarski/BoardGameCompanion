package com.ozarski.boardgamecompanion.ui.base

import com.ozarski.boardgamecompanion.testutil.TestData
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `validateName rejects blank names`() {
        assertFalse(Validators.validateName(""))
        assertFalse(Validators.validateName("   "))
        assertTrue(Validators.validateName("Alice"))
    }

    @Test
    fun `canStartGame requires the minimum number of players`() {
        assertFalse(Validators.canStartGame(emptyList()))
        assertFalse(Validators.canStartGame(listOf(TestData.player(id = 1, name = "Alice"))))
        assertTrue(
            Validators.canStartGame(
                listOf(
                    TestData.player(id = 1, name = "Alice"),
                    TestData.player(id = 2, name = "Bob"),
                )
            )
        )
    }
}
