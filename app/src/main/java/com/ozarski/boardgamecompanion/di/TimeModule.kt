package com.ozarski.boardgamecompanion.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
object TimeModule {

    @Provides
    @Named("now")
    fun provideNow(): () -> Long = { System.currentTimeMillis() }
}
