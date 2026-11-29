package com.ozarski.boardgamecompanion.ui.shell.tabs

import com.ozarski.boardgamecompanion.mvicore.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TabsViewModel @Inject constructor() :
    MviViewModel<TabsContract.State, TabsContract.Intent, TabsContract.Effect>() {
    init {
        println("initializing")
    }

    override fun initialState(): TabsContract.State {
        return TabsContract.State()
    }

    override fun processIntent(intent: TabsContract.Intent) {
        when (intent) {
            is TabsContract.Intent.SelectTab -> {
                updateState {
                    copy(selectedTab = intent.tab)
                }
            }

            is TabsContract.Intent.AddGame -> {
                emitEffect(TabsContract.Effect.NavigateToAddGameScreen)
            }
        }
    }
}