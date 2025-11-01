package com.example.mobile_dev_project.ui.data

import androidx.room.TypeConverter
import java.util.Date

/**
 * Used to convert object references, like Dates, to simpler types Room can store
 * Converting Date to Long
 * https://developer.android.com/training/data-storage/room/referencing-data#kotlin
 */
class Converters {
    @TypeConverter
    fun fromTimestamp (value: Long?): Date?{
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long?{
        return date?.time?.toLong()
    }
}