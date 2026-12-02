package com.ozarski.boardgamecompanion.core

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class UtilsTest {

    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `formatDate formats a UTC timestamp`() {
        val millis = Instant.parse("2024-03-15T13:45:30Z").toEpochMilli()

        assertEquals("15.03.2024", Utils.formatDate(millis))
    }

    @Test
    fun `formatDateTime uses the day month year hours minutes pattern`() {
        val millis = Instant.parse("2024-03-15T13:45:30Z").toEpochMilli()

        assertEquals("15.03.2024 13:45", Utils.formatDateTime(millis))
    }
}
