package com.ozarski.boardgamecompanion.ui.icons

import androidx.annotation.DrawableRes

/**
 * One selectable game icon.
 *
 * [key] is the stable value stored in the database, e.g. `game-icons/meeple`.
 * [drawableRes] points at the imported vector drawable.
 */
data class GameIcon(
    val key: String,
    val label: String,
    @DrawableRes val drawableRes: Int,
    val tags: List<String> = emptyList(),
    val category: String? = null,
    val author: String? = null,
)
