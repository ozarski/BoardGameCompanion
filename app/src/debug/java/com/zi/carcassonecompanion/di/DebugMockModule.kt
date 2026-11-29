package com.zi.carcassonecompanion.di

import com.zi.carcassonecompanion.core.startup.StartupTask
import com.zi.carcassonecompanion.mock.DebugDatabaseSeeder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * Debug-only Hilt module. Contributes the mock database seeder as a startup task.
 * Release builds never see this module, so no mock data ships in production.
 */
@Module
@InstallIn(SingletonComponent::class)
object DebugMockModule {

    @Provides
    @IntoSet
    fun provideDebugDatabaseSeeder(seeder: DebugDatabaseSeeder): StartupTask = seeder
}
