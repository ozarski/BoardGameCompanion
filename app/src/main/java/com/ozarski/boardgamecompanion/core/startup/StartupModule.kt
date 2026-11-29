package com.ozarski.boardgamecompanion.core.startup

import dagger.Module
import dagger.multibindings.Multibinds
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class StartupModule {

    @Multibinds
    abstract fun startupTasks(): Set<StartupTask>
}
