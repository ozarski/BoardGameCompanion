package com.ozarski.boardgamecompanion.ui.shell.tabs

object TabsContract {

    enum class Tabs {
        Games,
        Players,
        Types
    }

    data class State(
        val selectedTab: Tabs = Tabs.Games
    )

    sealed class Intent {
        data class SelectTab(val tab: Tabs) : Intent()
        data object AddGame : Intent()
    }

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
        data class ShowSuccess(val message: String) : Effect()
        data object NavigateToAddGameScreen : Effect()
    }
}