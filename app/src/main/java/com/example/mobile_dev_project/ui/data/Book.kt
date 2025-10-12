package com.example.mobile_dev_project.ui.data

import androidx.annotation.DrawableRes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

data class Book(
    val title: String,
    @DrawableRes val bookImageRes: Int,
    val sampleChapters: List<String>,
    var lastAccessedAt: LocalDateTime?
){
    fun formatTime() : String{
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        return lastAccessedAt?.format(formatter) ?: "Not accessed Yet"
    }
}