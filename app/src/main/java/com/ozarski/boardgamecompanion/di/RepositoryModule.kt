package com.ozarski.boardgamecompanion.di

import com.ozarski.boardgamecompanion.data.repository.GameRepositoryImpl
import com.ozarski.boardgamecompanion.data.repository.GameTypeRepositoryImpl
import com.ozarski.boardgamecompanion.data.repository.PlayerRepositoryImpl
import com.ozarski.boardgamecompanion.data.repository.PointTypeRepositoryImpl
import com.ozarski.boardgamecompanion.data.repository.TemporaryGameRepositoryImpl
import com.ozarski.boardgamecompanion.domain.repository.GameRepository
import com.ozarski.boardgamecompanion.domain.repository.GameTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.PlayerRepository
import com.ozarski.boardgamecompanion.domain.repository.PointTypeRepository
import com.ozarski.boardgamecompanion.domain.repository.TemporaryGameRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository

    @Binds
    @Singleton
    abstract fun bindPlayerRepository(impl: PlayerRepositoryImpl): PlayerRepository

    @Binds
    @Singleton
    abstract fun bindPointTypeRepository(impl: PointTypeRepositoryImpl): PointTypeRepository

    @Binds
    @Singleton
    abstract fun bindGameTypeRepository(impl: GameTypeRepositoryImpl): GameTypeRepository

    @Binds
    @Singleton
    abstract fun bindTemporaryGameRepository(impl: TemporaryGameRepositoryImpl): TemporaryGameRepository
}