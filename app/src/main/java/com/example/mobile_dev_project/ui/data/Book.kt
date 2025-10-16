package com.example.mobile_dev_project.ui.data

import androidx.annotation.DrawableRes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

/**
 * Data class to represents a [Book]
 * @param title The books title as [String]
 * @param bookImageRes The [Int] id of the book cover drawable
 * @param sampleChapters The book chapters as a [List] of [String]
 * @param lastAccessedAt The last time the book as [LocalDateTime]
 */
data class Book(
    val title: String,
    @DrawableRes val bookImageRes: Int,
    val sampleChapters: List<String>,
    var lastAccessedAt: LocalDateTime?
){
    /**
     * Formats the lastAccessedAt property
     * @return Formated Time [String] to print in the view
     */
    fun formatTime() : String?{
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        return lastAccessedAt?.format(formatter)
    }
}