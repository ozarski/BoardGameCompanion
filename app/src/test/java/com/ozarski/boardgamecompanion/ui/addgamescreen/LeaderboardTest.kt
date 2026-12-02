package com.ozarski.boardgamecompanion.ui.addgamescreen

import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.testutil.TestData
import org.junit.Assert.assertEquals
import org.junit.Test

class LeaderboardTest {

    @Test
    fun `buildLeaderboard sums scores per player and sorts descending`() {
        val alice = TestData.player(id = 1, name = "Alice")
        val bob = TestData.player(id = 2, name = "Bob")

        val leaderboard = buildLeaderboard(
            players = listOf(alice, bob),
            scores = listOf(
                PlayerScoreEntry(playerId = 1, pointTypeId = 10, score = 5),
                PlayerScoreEntry(playerId = 2, pointTypeId = 10, score = 9),
                PlayerScoreEntry(playerId = 1, pointTypeId = 11, score = 5),
            ),
        )

        assertEquals(
            listOf(alice.id to 10, bob.id to 9),
            leaderboard.map { it.first.id to it.second },
        )
    }

    @Test
    fun `buildLeaderboard returns only players that have score entries`() {
        val alice = TestData.player(id = 1, name = "Alice")
        val bob = TestData.player(id = 2, name = "Bob")

        val leaderboard = buildLeaderboard(
            players = listOf(alice, bob),
            scores = listOf(PlayerScoreEntry(playerId = 2, pointTypeId = 10, score = 3)),
        )

        assertEquals(listOf(bob), leaderboard.map { it.first })
    }
}
