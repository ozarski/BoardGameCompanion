package com.zi.carcassonecompanion.feature.addgame

import com.zi.carcassonecompanion.domain.models.GameTypeModel
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.domain.models.PlayerScoreEntry
import com.zi.carcassonecompanion.domain.models.PointTypeModel


object AddGameContract {

    enum class Phase {
        ADDING_PLAYERS,
        ADDING_POINTS,
        FINAL_RESULTS
    }

    data class State(
        val phase: Phase = Phase.ADDING_PLAYERS,
        val players: List<PlayerModel> = emptyList(),
        val pickedPlayers: List<PlayerModel> = emptyList(),
        val playersWithPoints: List<PlayerScoreEntry> = emptyList(),
        val availablePointTypes: List<PointTypeModel> = emptyList(),
        val availableGameTypes: List<GameTypeModel> = emptyList(),
        val selectedPointType: PointTypeModel? = null,
        val selectedGameType: GameTypeModel? = null,
        val isLoading: Boolean = false
    )

    sealed class Intent {
        data class TogglePlayer(val player: PlayerModel) : Intent()
        data class AddPoints(val points: PlayerScoreEntry) : Intent()
        data class SelectPointType(val pointType: PointTypeModel) : Intent()
        data class SelectGameType(val gameType: GameTypeModel) : Intent()
        object NextPhase : Intent()
        object PreviousPhase : Intent()
        object FinishGame : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
        data class ShowSuccess(val message: String) : Effect()
    }
}