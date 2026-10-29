package com.zi.carcassonecompanion.core

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Utils {

    fun formatDate(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }

    fun formatDateTime(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy mm:HH", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }
}