package com.example.mobile_dev_project.ui.data

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

/**
 * Used to convert object references, like Dates, to simpler types Room can store
 * Converting LocalDateTime to String
 * https://developer.android.com/training/data-storage/room/referencing-data#kotlin
 */
class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @TypeConverter
    fun fromString (value: String?): LocalDateTime?{
        return value?.let { LocalDateTime.parse(it, formatter) }
    }

    @TypeConverter
    fun toString (date: LocalDateTime?): String? {
        return date?.format(formatter)
    }

}