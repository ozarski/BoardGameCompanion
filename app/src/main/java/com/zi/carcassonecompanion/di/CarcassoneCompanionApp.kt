package com.zi.carcassonecompanion.di

import android.app.Application
import android.util.Log
import com.zi.carcassonecompanion.core.startup.StartupTask
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class CarcassoneCompanionApp : Application() {

    @Inject
    lateinit var startupTasks: Set<@JvmSuppressWildcards StartupTask>

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        if (startupTasks.isEmpty()) return

        applicationScope.launch {
            startupTasks.forEach { task ->
                runCatching { task.run() }
                    .onFailure { error ->
                        Log.e(TAG, "Startup task ${task::class.java.simpleName} failed", error)
                    }
            }
        }
    }

    private companion object {
        const val TAG = "CarcassoneCompanionApp"
    }
}
