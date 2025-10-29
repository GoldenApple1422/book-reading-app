package com.example.mobile_dev_project.data

import androidx.annotation.DrawableRes

/**
 * Data class to hold the needed values to parse a book
 * @param title The books title as [String]
 * @param url The books url as [String]
 * @param bookImageRes? The [Int] id of the book cover drawable
 */
data class BookData(
    val title: String,
    val url: String,
    @DrawableRes val bookImageRes: Int?,
)