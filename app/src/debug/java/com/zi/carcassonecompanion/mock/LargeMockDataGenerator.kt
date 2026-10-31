package com.zi.carcassonecompanion.mock

import com.zi.carcassonecompanion.core.toHexString
import com.zi.carcassonecompanion.ui.playerstab.PlayerIcons
import com.zi.carcassonecompanion.ui.theme.PlayerColorPalette
import kotlin.math.roundToInt
import kotlin.random.Random

data class MockPlayer(
    val name: String,
    val iconKey: String,
    val color: String
)

data class MockPointType(val name: String, val maxScore: Int)

data class MockGameType(val name: String, val pointTypes: List<MockPointType>)

data class MockPlayerScore(
    val playerIndex: Int,
    val pointScores: List<Int>
)

data class MockGame(
    val gameTypeIndex: Int,
    val date: Long,
    val scores: List<MockPlayerScore>
)

data class MockDataSet(
    val players: List<MockPlayer>,
    val gameTypes: List<MockGameType>,
    val games: List<MockGame>
)

/**
 * Generates a large, deterministic set of sample data so the UI can be exercised
 * with a realistic amount of content. Only used by the debug database seeder.
 */
object LargeMockDataGenerator {

    private const val GAME_COUNT = 120
    private const val SEED = 42L

    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    private const val MAX_DAYS_AGO = 730L

    private val playerNames = listOf(
        "Kalina", "Kamil", "Justyna", "Szymon", "Wojtek",
        "Ania", "Marek", "Zofia", "Piotr", "Magda",
        "Tomek", "Ola", "Bartek", "Natalia", "Michał",
        "Kasia", "Łukasz", "Ewa", "Damian", "Iwona"
    )

    private val gameTypes = listOf(
        MockGameType(
            name = "Carcassonne",
            pointTypes = listOf(
                MockPointType("Road", 30),
                MockPointType("City", 50),
                MockPointType("Monastery", 20),
                MockPointType("Farm", 45),
                MockPointType("Shield", 15)
            )
        ),
        MockGameType(
            name = "Carcassonne: Hunters & Gatherers",
            pointTypes = listOf(
                MockPointType("Road", 30),
                MockPointType("City", 45),
                MockPointType("Monastery", 20),
                MockPointType("Meadow", 40),
                MockPointType("Hunting", 25),
                MockPointType("River", 15)
            )
        ),
        MockGameType(
            name = "Carcassonne: South Seas",
            pointTypes = listOf(
                MockPointType("Island", 40),
                MockPointType("Pirate", 20),
                MockPointType("Fish", 35),
                MockPointType("Market", 30),
                MockPointType("Boat", 15)
            )
        ),
        MockGameType(
            name = "Carcassonne: Amazonas",
            pointTypes = listOf(
                MockPointType("Village", 35),
                MockPointType("River", 30),
                MockPointType("Jungle", 45),
                MockPointType("Temple", 25)
            )
        ),
        MockGameType(
            name = "Carcassonne: Gold Rush",
            pointTypes = listOf(
                MockPointType("City", 45),
                MockPointType("Mountain", 30),
                MockPointType("Railway", 35),
                MockPointType("Mine", 40),
                MockPointType("River", 20)
            )
        )
    )

    fun generate(): MockDataSet {
        val random = Random(SEED)
        val now = System.currentTimeMillis()

        // Newest first so the games list shows recent games at the top on first launch.
        val dates = (1..GAME_COUNT)
            .map { now - random.nextLong(0, MAX_DAYS_AGO) * DAY_MILLIS }
            .sortedDescending()

        // Give each player a stable skill factor so the same names tend to place
        // similarly across games, making the generated data look less uniform.
        val skills = playerNames.indices.map { random.nextDouble(0.65, 1.35) }

        val games = dates.map { date ->
            val gameTypeIndex = random.nextInt(gameTypes.size)
            val gameType = gameTypes[gameTypeIndex]
            val playerCount = random.nextInt(2, 6)
            val playerIndices = playerNames.indices.shuffled(random).take(playerCount)

            val scores = playerIndices.map { playerIndex ->
                MockPlayerScore(
                    playerIndex = playerIndex,
                    pointScores = gameType.pointTypes.map { pointType ->
                        val base = random.nextInt(0, pointType.maxScore + 1)
                        (base * skills[playerIndex]).roundToInt()
                    }
                )
            }

            MockGame(
                gameTypeIndex = gameTypeIndex,
                date = date,
                scores = scores
            )
        }

        // Shuffle the palette so the 20 demo players get 20 distinct colors,
        // which makes it easier to tell them apart in the UI.
        val playerColors = PlayerColorPalette.colors.shuffled(random)

        return MockDataSet(
            players = playerNames.mapIndexed { index, name ->
                MockPlayer(
                    name = name,
                    iconKey = PlayerIcons.allKeys.random(random),
                    color = playerColors[index % playerColors.size].toHexString()
                )
            },
            gameTypes = gameTypes,
            games = games
        )
    }
}
