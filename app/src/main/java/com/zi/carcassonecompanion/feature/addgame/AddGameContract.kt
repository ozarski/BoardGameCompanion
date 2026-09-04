package com.zi.carcassonecompanion.feature.addgame

import com.zi.carcassonecompanion.domain.models.AddGameModel
import com.zi.carcassonecompanion.domain.models.PlayerModel


object AddGameContract {

    enum class Phase {
        ADDING_PLAYERS,
        ADDING_POINTS,
        FINAL_RESULTS
    }

    data class State(
        val phase: Phase = Phase.ADDING_PLAYERS,
        val game: AddGameModel = AddGameModel(),
        val isLoading: Boolean = false
    )

    sealed class Intent {
        data class AddPlayer(val player: PlayerModel) : Intent()
        data class AddPoints(val player: PlayerModel, val points: Int) : Intent()
        object NextPhase: Intent()
        object PreviousPhase: Intent()
        object FinishGame : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}