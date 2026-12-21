package com.ozarski.boardgamecompanion.feature.addgame

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import java.util.Collections.emptyMap


object AddGameContract {

    enum class Phase {
        CONTINUE_GAME,
        ADDING_PLAYERS,
        ADDING_POINTS,
        FINAL_RESULTS
    }

    data class State(
        val phase: Phase = Phase.ADDING_PLAYERS,
        val players: List<PlayerModel> = emptyList(),
        val pickedPlayers: List<PlayerModel> = emptyList(),
        val playersWithPoints: List<PlayerScoreEntry> = emptyList(),
        val playerColors: Map<Long, Color> = emptyMap(),
        val availablePointTypes: List<PointTypeModel> = emptyList(),
        val availableGameTypes: List<GameTypeModel> = emptyList(),
        val selectedPointType: PointTypeModel? = null,
        val selectedGameType: GameTypeModel? = null,
        val pointTypeDropdownVisible: Boolean = false,
        val isLoading: Boolean = false,
        val isSaving: Boolean = false
    )

    sealed class Intent {
        data class TogglePlayer(val player: PlayerModel) : Intent()
        data class AddPoints(val points: PlayerScoreEntry) : Intent()
        data class SelectPointType(val pointType: PointTypeModel) : Intent()
        data class SelectGameType(val gameType: GameTypeModel) : Intent()
        data class ChangePlayerColor(val id: Long, val color: Color) : Intent()
        data class AddPointType(val name: String, val color: Color, val iconKey: String) : Intent()
        data object NextPhase : Intent()
        data object PreviousPhase : Intent()
        data object Done : Intent()
        data object ClearTemporaryGame : Intent()
        data class TogglePointTypeDropdown(val value: Boolean) : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
        data class ShowSuccess(val message: String) : Effect()
        data object NavigateToMain : Effect()
    }
}