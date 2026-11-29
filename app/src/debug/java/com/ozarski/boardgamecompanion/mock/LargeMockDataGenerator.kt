package com.ozarski.boardgamecompanion.mock

import com.ozarski.boardgamecompanion.core.toHexString
import com.ozarski.boardgamecompanion.ui.theme.PlayerColorPalette
import kotlin.math.roundToInt
import kotlin.random.Random

data class MockPlayer(
    val name: String,
    val iconKey: String,
    val color: String
)

data class MockPointType(
    val name: String,
    val maxScore: Int,
    val iconKey: String,
    val color: String
)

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

    private data class PointTypeTemplate(val name: String, val maxScore: Int)

    private data class GameTypeTemplate(val name: String, val pointTypes: List<PointTypeTemplate>)

    private val playerIcons = listOf(
        "game-icons/meeple",
        "game-icons/3d_meeple",
        "game-icons/meeple_king",
        "game-icons/abbot_meeple",
        "game-icons/knight_banner",
        "game-icons/mounted_knight",
        "game-icons/archer",
        "game-icons/bowman",
        "game-icons/wizard_face",
        "game-icons/witch_face",
        "game-icons/monk_face",
        "game-icons/dwarf_face",
        "game-icons/orc_head",
        "game-icons/viking_head",
        "game-icons/pirate_captain",
        "game-icons/rogue",
        "game-icons/farmer",
        "game-icons/blacksmith",
        "game-icons/woman_elf_face",
        "game-icons/character",
    )

    private val pointTypeIcons = mapOf(
        "Road" to "game-icons/road",
        "City" to "game-icons/castle_lorc",
        "Monastery" to "game-icons/church",
        "Farm" to "game-icons/wheat",
        "Shield" to "game-icons/shield",
        "Meadow" to "game-icons/grass",
        "Hunting" to "game-icons/bow_arrow",
        "River" to "game-icons/river",
        "Island" to "game-icons/island",
        "Pirate" to "game-icons/pirate_flag",
        "Fish" to "game-icons/tropical_fish",
        "Market" to "game-icons/shop",
        "Boat" to "game-icons/sailboat",
        "Village" to "game-icons/village",
        "Jungle" to "game-icons/jungle",
        "Temple" to "game-icons/greek_temple",
        "Mountain" to "game-icons/mountains",
        "Railway" to "game-icons/railway",
        "Mine" to "game-icons/gold_mine",
    )

    private val gameTypeTemplates = listOf(
        GameTypeTemplate(
            name = "Carcassonne",
            pointTypes = listOf(
                PointTypeTemplate("Road", 30),
                PointTypeTemplate("City", 50),
                PointTypeTemplate("Monastery", 20),
                PointTypeTemplate("Farm", 45),
                PointTypeTemplate("Shield", 15)
            )
        ),
        GameTypeTemplate(
            name = "Carcassonne: Hunters & Gatherers",
            pointTypes = listOf(
                PointTypeTemplate("Road", 30),
                PointTypeTemplate("City", 45),
                PointTypeTemplate("Monastery", 20),
                PointTypeTemplate("Meadow", 40),
                PointTypeTemplate("Hunting", 25),
                PointTypeTemplate("River", 15)
            )
        ),
        GameTypeTemplate(
            name = "Carcassonne: South Seas",
            pointTypes = listOf(
                PointTypeTemplate("Island", 40),
                PointTypeTemplate("Pirate", 20),
                PointTypeTemplate("Fish", 35),
                PointTypeTemplate("Market", 30),
                PointTypeTemplate("Boat", 15)
            )
        ),
        GameTypeTemplate(
            name = "Carcassonne: Amazonas",
            pointTypes = listOf(
                PointTypeTemplate("Village", 35),
                PointTypeTemplate("River", 30),
                PointTypeTemplate("Jungle", 45),
                PointTypeTemplate("Temple", 25)
            )
        ),
        GameTypeTemplate(
            name = "Carcassonne: Gold Rush",
            pointTypes = listOf(
                PointTypeTemplate("City", 45),
                PointTypeTemplate("Mountain", 30),
                PointTypeTemplate("Railway", 35),
                PointTypeTemplate("Mine", 40),
                PointTypeTemplate("River", 20)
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

        // Give point types an icon and color too, using the same approach as players.
        val pointTypeColors = PlayerColorPalette.colors.shuffled(random)
        var pointTypeColorIndex = 0
        val mockGameTypes = gameTypeTemplates.map { template ->
            MockGameType(
                name = template.name,
                pointTypes = template.pointTypes.map { pointType ->
                    val color = pointTypeColors[pointTypeColorIndex % pointTypeColors.size]
                    pointTypeColorIndex++
                    MockPointType(
                        name = pointType.name,
                        maxScore = pointType.maxScore,
                        iconKey = pointTypeIcons.getValue(pointType.name),
                        color = color.toHexString()
                    )
                }
            )
        }

        val games = dates.map { date ->
            val gameTypeIndex = random.nextInt(mockGameTypes.size)
            val gameType = mockGameTypes[gameTypeIndex]
            val playerCount = random.nextInt(2, 8)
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
                    iconKey = playerIcons[index % playerIcons.size],
                    color = playerColors[index % playerColors.size].toHexString()
                )
            },
            gameTypes = mockGameTypes,
            games = games
        )
    }
}
