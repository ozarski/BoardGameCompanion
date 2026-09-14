package com.zi.carcassonecompanion.di

import com.zi.carcassonecompanion.data.repository.GameRepositoryImpl
import com.zi.carcassonecompanion.data.repository.GameTypeRepositoryImpl
import com.zi.carcassonecompanion.data.repository.PlayerRepositoryImpl
import com.zi.carcassonecompanion.data.repository.PointTypeRepositoryImpl
import com.zi.carcassonecompanion.domain.repository.GameRepository
import com.zi.carcassonecompanion.domain.repository.GameTypeRepository
import com.zi.carcassonecompanion.domain.repository.PlayerRepository
import com.zi.carcassonecompanion.domain.repository.PointTypeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class  RepositoryModule {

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
}