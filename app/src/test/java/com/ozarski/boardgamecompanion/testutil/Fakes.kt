package com.ozarski.boardgamecompanion.testutil

import com.ozarski.boardgamecompanion.data.dao.GameDao
import com.ozarski.boardgamecompanion.data.dao.GameTypeDao
import com.ozarski.boardgamecompanion.data.dao.PlayerDao
import com.ozarski.boardgamecompanion.data.dao.PlayerResultDao
import com.ozarski.boardgamecompanion.data.dao.PointTypeDao
import com.ozarski.boardgamecompanion.data.entity.GameEntity
import com.ozarski.boardgamecompanion.data.entity.GamePlayerScore
import com.ozarski.boardgamecompanion.data.entity.GameTypeEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerEntity
import com.ozarski.boardgamecompanion.data.entity.PlayerPointResultEntity
import com.ozarski.boardgamecompanion.data.entity.PointTypeEntity
import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.domain.repository.GameRepository
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.TemporaryGameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakePlayerRepository : PlayerRepository {
    val players = MutableStateFlow<List<PlayerModel>>(emptyList())
    var observeError: Throwable? = null
    var addError: Throwable? = null
    var editError: Throwable? = null
    var deleteError: Throwable? = null
    val addedPlayers = mutableListOf<PlayerModel>()
    val editedPlayers = mutableListOf<PlayerModel>()
    val deletedPlayerIds = mutableListOf<Long>()
    var nextId = 1L

    override fun observePlayers(): Flow<List<PlayerModel>> {
        val error = observeError
        return if (error != null) flow { throw error } else players
    }

    override suspend fun addPlayer(player: PlayerModel): Long {
        addError?.let { throw it }
        addedPlayers += player
        return nextId++
    }

    override suspend fun editPlayer(player: PlayerModel) {
        editError?.let { throw it }
        editedPlayers += player
    }

    override suspend fun deletePlayer(playerId: Long) {
        deleteError?.let { throw it }
        deletedPlayerIds += playerId
    }
}

class FakeGameTypeRepository : GameTypeRepository {
    val gameTypes = MutableStateFlow<List<GameTypeModel>>(emptyList())
    var observeError: Throwable? = null
    var getAllError: Throwable? = null
    var addError: Throwable? = null
    var editError: Throwable? = null
    var deleteError: Throwable? = null
    val addedGameTypes = mutableListOf<GameTypeModel>()
    val editedGameTypes = mutableListOf<GameTypeModel>()
    val deletedGameTypeIds = mutableListOf<Long>()
    var nextId = 100L

    override fun observeGameTypes(): Flow<List<GameTypeModel>> {
        val error = observeError
        return if (error != null) flow { throw error } else gameTypes
    }

    override suspend fun getAllGameTypes(): List<GameTypeModel> {
        getAllError?.let { throw it }
        return gameTypes.value
    }

    override fun getGameTypeById(gameTypeId: Long): Flow<GameTypeModel?> =
        gameTypes.map { types -> types.firstOrNull { it.id == gameTypeId } }

    override suspend fun addGameType(gameType: GameTypeModel): Long {
        addError?.let { throw it }
        addedGameTypes += gameType
        return nextId++
    }

    override suspend fun editGameType(gameType: GameTypeModel) {
        editError?.let { throw it }
        editedGameTypes += gameType
    }

    override suspend fun deleteGameType(gameTypeId: Long) {
        deleteError?.let { throw it }
        deletedGameTypeIds += gameTypeId
    }
}

class FakePointTypeRepository : PointTypeRepository {
    val pointTypes = MutableStateFlow<List<PointTypeModel>>(emptyList())
    var observeError: Throwable? = null
    var addError: Throwable? = null
    var editError: Throwable? = null
    var deleteError: Throwable? = null
    val requestedGameTypeIds = mutableListOf<Long>()
    val addedPointTypes = mutableListOf<PointTypeModel>()
    val editedPointTypes = mutableListOf<PointTypeModel>()
    val deletedPointTypeIds = mutableListOf<Long>()

    override fun observePointTypes(gameTypeId: Long): Flow<List<PointTypeModel>> {
        requestedGameTypeIds += gameTypeId
        val error = observeError
        return if (error != null) flow { throw error } else pointTypes
    }

    override suspend fun addPointType(pointType: PointTypeModel): Long {
        addError?.let { throw it }
        addedPointTypes += pointType
        return addedPointTypes.size.toLong()
    }

    override suspend fun editPointType(pointType: PointTypeModel) {
        editError?.let { throw it }
        editedPointTypes += pointType
    }

    override suspend fun deletePointType(pointTypeId: Long) {
        deleteError?.let { throw it }
        deletedPointTypeIds += pointTypeId
    }
}

class FakeGameRepository : GameRepository {
    data class AddedGame(
        val date: Long,
        val gameTypeId: Long,
        val points: List<PlayerScoreEntry>,
    )

    val games = MutableStateFlow<List<GameModel>>(emptyList())
    var observeError: Throwable? = null
    var addError: Throwable? = null
    var deleteError: Throwable? = null
    val addedGames = mutableListOf<AddedGame>()
    val deletedGames = mutableListOf<GameModel>()
    var nextId = 500L

    override fun observeGames(): Flow<List<GameModel>> {
        val error = observeError
        return if (error != null) flow { throw error } else games
    }

    override suspend fun addGame(
        date: Long,
        gameTypeId: Long,
        points: List<PlayerScoreEntry>,
    ): Long {
        addError?.let { throw it }
        addedGames += AddedGame(date = date, gameTypeId = gameTypeId, points = points)
        return nextId++
    }

    override suspend fun deleteGame(game: GameModel) {
        deleteError?.let { throw it }
        deletedGames += game
    }
}

class FakeTemporaryGameRepository : TemporaryGameRepository {
    val results = mutableListOf<PlayerScoreEntry>()
    var gameTypeId: Long? = null
    var addError: Throwable? = null
    var deleteError: Throwable? = null

    override suspend fun getAll(): List<PlayerScoreEntry> = results.toList()

    override suspend fun addPlayerResult(playerResult: PlayerScoreEntry, gameTypeId: Long) {
        addError?.let { throw it }
        results += playerResult
        this.gameTypeId = gameTypeId
    }

    override suspend fun addPlayerResults(results: List<PlayerScoreEntry>, gameTypeId: Long) {
        addError?.let { throw it }
        this.results += results
        this.gameTypeId = gameTypeId
    }

    override suspend fun deleteAll() {
        deleteError?.let { throw it }
        results.clear()
        gameTypeId = null
    }

    override suspend fun hasResults(): Boolean = results.isNotEmpty()

    override suspend fun getGameTypeId(): Long? = if (results.isEmpty()) null else gameTypeId
}

class FakeGameDao : GameDao {
    val allGames = MutableStateFlow<List<GamePlayerScore>>(emptyList())
    val insertedGames = mutableListOf<GameEntity>()
    val deletedGames = mutableListOf<GameEntity>()
    var nextId = 900L

    override fun getAllGames(): Flow<List<GamePlayerScore>> = allGames

    override suspend fun getGameById(gameId: Long): GameEntity =
        insertedGames.first { it.id == gameId }

    override suspend fun insertGame(game: GameEntity): Long {
        insertedGames += game
        return nextId++
    }

    override suspend fun insertGames(games: List<GameEntity>): List<Long> =
        games.map { insertGame(it) }

    override suspend fun countGames(): Int = insertedGames.size

    override suspend fun deleteGame(game: GameEntity) {
        deletedGames += game
    }
}

class FakePlayerResultDao : PlayerResultDao {
    val insertedResults = mutableListOf<PlayerPointResultEntity>()
    val deletedResults = mutableListOf<PlayerPointResultEntity>()

    override suspend fun insertPlayerPointResult(playerResult: PlayerPointResultEntity): Long {
        insertedResults += playerResult
        return insertedResults.size.toLong()
    }

    override suspend fun insertPlayerPointResults(playerResults: List<PlayerPointResultEntity>) {
        insertedResults += playerResults
    }

    override suspend fun deletePlayerPointResult(playerResult: PlayerPointResultEntity) {
        deletedResults += playerResult
    }
}

class FakePlayerDao : PlayerDao {
    val allPlayers = MutableStateFlow<List<PlayerEntity>>(emptyList())
    val insertedPlayers = mutableListOf<PlayerEntity>()
    val updatedPlayers = mutableListOf<PlayerEntity>()
    val deletedPlayerIds = mutableListOf<Long>()
    var nextId = 100L

    override fun getAllPlayers(): Flow<List<PlayerEntity>> = allPlayers

    override suspend fun insertPlayer(player: PlayerEntity): Long {
        insertedPlayers += player
        return nextId++
    }

    override suspend fun insertPlayers(players: List<PlayerEntity>): List<Long> =
        players.map { insertPlayer(it) }

    override suspend fun countPlayers(): Int = insertedPlayers.size

    override suspend fun updatePlayer(player: PlayerEntity) {
        updatedPlayers += player
    }

    override suspend fun deletePlayer(playerId: Long) {
        deletedPlayerIds += playerId
    }
}

class FakeGameTypeDao : GameTypeDao {
    val allGameTypes = MutableStateFlow<List<GameTypeEntity>>(emptyList())
    val insertedGameTypes = mutableListOf<GameTypeEntity>()
    val updatedGameTypes = mutableListOf<GameTypeEntity>()
    val deletedGameTypeIds = mutableListOf<Long>()
    val deletedPointTypesForGameTypeIds = mutableListOf<Long>()
    var nextId = 100L

    override fun getAllFlow(): Flow<List<GameTypeEntity>> = allGameTypes

    override suspend fun getAll(): List<GameTypeEntity> = allGameTypes.value

    override fun getGameTypeById(gameTypeId: Long): Flow<GameTypeEntity?> =
        allGameTypes.map { types -> types.firstOrNull { it.id == gameTypeId } }

    override suspend fun insertGameType(gameType: GameTypeEntity): Long {
        insertedGameTypes += gameType
        return nextId++
    }

    override suspend fun insertGameTypes(gameTypes: List<GameTypeEntity>): List<Long> =
        gameTypes.map { insertGameType(it) }

    override suspend fun deleteGameType(gameTypeId: Long) {
        deletedGameTypeIds += gameTypeId
    }

    override suspend fun deletePointTypesForGameType(gameTypeId: Long) {
        deletedPointTypesForGameTypeIds += gameTypeId
    }

    override suspend fun updateGameType(gameType: GameTypeEntity) {
        updatedGameTypes += gameType
    }
}

class FakePointTypeDao : PointTypeDao {
    val allPointTypes = MutableStateFlow<List<PointTypeEntity>>(emptyList())
    val requestedGameTypeIds = mutableListOf<Long>()
    val insertedPointTypes = mutableListOf<PointTypeEntity>()
    val updatedPointTypes = mutableListOf<PointTypeEntity>()
    val deletedPointTypeIds = mutableListOf<Long>()
    var nextId = 100L

    override fun observePointTypesForGameType(gameTypeId: Long): Flow<List<PointTypeEntity>> {
        requestedGameTypeIds += gameTypeId
        return allPointTypes
    }

    override suspend fun insertPointType(pointType: PointTypeEntity): Long {
        insertedPointTypes += pointType
        return nextId++
    }

    override suspend fun insertPointTypes(pointTypes: List<PointTypeEntity>): List<Long> =
        pointTypes.map { insertPointType(it) }

    override suspend fun deletePointType(pointTypeId: Long) {
        deletedPointTypeIds += pointTypeId
    }

    override suspend fun updatePointType(pointType: PointTypeEntity) {
        updatedPointTypes += pointType
    }
}
