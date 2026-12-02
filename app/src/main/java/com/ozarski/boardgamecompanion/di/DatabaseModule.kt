package com.ozarski.boardgamecompanion.di

import android.content.Context
import androidx.room.Room
import com.ozarski.boardgamecompanion.data.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context) = Room.databaseBuilder(
        context = ctx,
        klass = AppDatabase::class.java,
        name = AppDatabase.DATABASE_NAME
    ).build()

    @Provides
    fun providePlayerDao(db: AppDatabase) = db.playerDao()

    @Provides
    fun provideGameDao(db: AppDatabase) = db.gameDao()

    @Provides
    fun providePlayerResultDao(db: AppDatabase) = db.playerResultDao()

    @Provides
    fun providePointTypeDao(db: AppDatabase) = db.pointTypeDao()

    @Provides
    fun provideGameTypeDao(db: AppDatabase) = db.gameTypeDao()

    @Provides
    fun provideTemporaryGameDao(db: AppDatabase) = db.temporaryGameDao()
}