package com.example.mobile_dev_project.data.util

import org.junit.Before
import java.time.format.DateTimeFormatter

class ConvertersTest {
    private lateinit var converters: Converters
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @Before
    fun setUp() {
        converters = Converters()
    }
}