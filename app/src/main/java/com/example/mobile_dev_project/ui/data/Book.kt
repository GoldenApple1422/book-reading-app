package com.example.mobile_dev_project.ui.data

import androidx.annotation.DrawableRes
import java.time.LocalDateTime
import java.util.Date

data class Book(
    val title: String,
    @DrawableRes val bookImageRes: Int,
    val sampleChapters: List<String>,
    var lastAccessedAt: LocalDateTime?
)
