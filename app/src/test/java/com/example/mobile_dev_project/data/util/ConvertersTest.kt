package com.example.mobile_dev_project.data.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ConvertersTest {
    private lateinit var converters: Converters
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @Before
    fun setUp() {
        converters = Converters()
    }

    @Test
    fun testToString_convertsLocalDateTimeToString() {
        val dateTime = LocalDateTime.of(2025, 5, 3, 14, 30, 45)
        val result = converters.toString(dateTime)

        assertNotNull(result)
        assertEquals("2025-05-03T14:30:45", result)
    }

    @Test
    fun testFromString_convertsStringToLocalDateTime() {
        val dateString = "2025-05-03T14:30:45"
        val result = converters.fromString(dateString)

        assertNotNull(result)
        assertEquals(LocalDateTime.of(2025, 5, 3, 14, 30, 45), result)
    }

    @Test
    fun testToString_nullInput_returnsNull() {
        val result = converters.toString(null)
        assertNull(result)
    }

    @Test
    fun testFromString_nullInput_returnsNull() {
        val result = converters.fromString(null)
        assertNull(result)
    }
}