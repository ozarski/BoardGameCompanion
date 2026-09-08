package com.zi.carcassonecompanion.feature.addgame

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
        val players: List<Pair<PlayerModel, Boolean>> = emptyList(),
        val playersWithPoints: List<PlayerScoreEntry> = emptyList(),
        val selectedPointType: PointTypeModel? = null,
        val isLoading: Boolean = false
    )

    sealed class Intent {
        data class AddPlayer(val player: PlayerModel) : Intent()
        data class AddPoints(val points: PlayerScoreEntry) : Intent()
        data class SelectPointType(val pointType: PointTypeModel): Intent()
        object NextPhase: Intent()
        object PreviousPhase: Intent()
        object FinishGame : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}