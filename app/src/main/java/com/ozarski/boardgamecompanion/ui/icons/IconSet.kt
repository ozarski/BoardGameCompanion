package com.ozarski.boardgamecompanion.ui.icons

import androidx.annotation.DrawableRes

/**
 * Common API for the curated and full game-icon catalogs.
 *
 * Unknown keys fall back to [defaultKey], which keeps old database rows usable
 * if an icon is removed from a catalog later.
 */
abstract class IconSet(
    val defaultKey: String,
) {
    abstract val icons: List<GameIcon>

    private val byKey: Map<String, GameIcon> by lazy {
        icons.associateBy { it.key }
    }

    val entries: List<GameIcon> get() = icons
    val metadata: List<GameIcon> get() = icons

    fun icon(key: String?): GameIcon =
        byKey[key] ?: byKey.getValue(defaultKey)

    fun meta(key: String?): GameIcon = icon(key)

    @DrawableRes
    fun drawableRes(key: String?): Int = icon(key).drawableRes
}
