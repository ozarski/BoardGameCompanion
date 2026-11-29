package com.ozarski.boardgamecompanion.core.startup

/**
 * A piece of work that should run once when the application starts.
 *
 * Tasks are contributed through Hilt multibindings. The release build contributes
 * none, so debug-only work (such as seeding mock data) never ships to production.
 */
interface StartupTask {
    suspend fun run()
}
