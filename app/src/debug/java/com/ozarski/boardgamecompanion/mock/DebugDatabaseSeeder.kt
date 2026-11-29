package com.ozarski.boardgamecompanion.mock

import android.util.Log
import androidx.room.withTransaction
import com.ozarski.boardgamecompanion.core.startup.StartupTask
import com.ozarski.boardgamecompanion.data.AppDatabase
import com.ozarski.boardgamecompanion.data.dao.GameDao
import com.ozarski.boardgamecompanion.data.dao.GameTypeDao
import com.ozarski.boardgamecompanion.data.dao.PlayerDao
import com.ozarski.boardgamecompanion.data.dao.PlayerResultDao
import com.ozarski.boardgamecompanion.data.dao.PointTypeDao
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Debug-only startup task that fills an empty database with sample data.
 *
 * It is intentionally idempotent: if any player or game already exists the seed is
 * skipped, so manual test data is never overwritten.
 */
@Singleton
class DebugDatabaseSeeder @Inject constructor(
    private val database: AppDatabase,
    private val playerDao: PlayerDao,
    private val gameDao: GameDao,
    private val gameTypeDao: GameTypeDao,
    private val pointTypeDao: PointTypeDao,
    private val playerResultDao: PlayerResultDao
) : StartupTask {

    override suspend fun run() {
        database.withTransaction {
            if (playerDao.countPlayers() > 0 || gameDao.countGames() > 0) {
                Log.d(TAG, "Database already has data, skipping mock seed")
                return@withTransaction
            }

            val dataSet = LargeMockDataGenerator.generate()

            // Insert order matters because of the foreign keys.
            val gameTypeIds = gameTypeDao.insertGameTypes(
                dataSet.gameTypes.map { GameTypeEntity(name = it.name) }
            )

            val pointTypeIdsByGameType = dataSet.gameTypes.mapIndexed { index, gameType ->
                pointTypeDao.insertPointTypes(
                    gameType.pointTypes.map { pointType ->
                        PointTypeEntity(
                            gameTypeId = gameTypeIds[index],
                            name = pointType.name,
                            iconKey = pointType.iconKey,
                            color = pointType.color
                        )
                    }
                )
            }

            val playerIds = playerDao.insertPlayers(
                dataSet.players.map {
                    PlayerEntity(
                        name = it.name,
                        iconKey = it.iconKey,
                        color = it.color
                    )
                }
            )

            val gameIds = gameDao.insertGames(
                dataSet.games.map { game ->
                    GameEntity(
                        gameTypeId = gameTypeIds[game.gameTypeIndex],
                        date = game.date
                    )
                }
            )

            val results = buildList {
                dataSet.games.forEachIndexed { gameIndex, game ->
                    val pointTypeIds = pointTypeIdsByGameType[game.gameTypeIndex]
                    game.scores.forEach { playerScore ->
                        playerScore.pointScores.forEachIndexed { pointIndex, score ->
                            add(
                                PlayerPointResultEntity(
                                    gameId = gameIds[gameIndex],
                                    playerId = playerIds[playerScore.playerIndex],
                                    pointTypeId = pointTypeIds[pointIndex],
                                    score = score
                                )
                            )
                        }
                    }
                }
            }
            playerResultDao.insertPlayerPointResults(results)

            Log.d(
                TAG,
                "Seeded ${dataSet.players.size} players, ${dataSet.gameTypes.size} game types, " +
                    "${dataSet.games.size} games and ${results.size} results"
            )
        }
    }

    private companion object {
        const val TAG = "DebugDatabaseSeeder"
    }
}
