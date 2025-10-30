package com.example.mobile_dev_project.ui.data

import androidx.annotation.DrawableRes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class to represents a [Book]
 * @param title The books title as [String]
 * @param bookImageRes The [Int] id of the book cover drawable
 * @param sampleChapters The book chapters as a [List] of [String]
 * @param lastAccessedAt The last time the book as [LocalDateTime]
 */
@Entity(tableName = "books")
class Book{
    @PrimaryKey(autoGenerate = true)
    var bookId: Int = 0
    var title: String = ""
    var author: String = ""
    var sourceUrl: String = ""
    var filePath: String = ""
    var coverImagePath: String = ""
    // TODO: FIX THIS TO NOT BE NULL AND NOT CRASH THE APP
//    var dateAdded: LocalDateTime? = null
//    var lastAccessed: LocalDateTime? = null
    var language: String = ""
    var isDownloaded: Boolean = false
    var description: String = ""


    constructor()
    constructor(
        title: String,
        author: String,
        sourceUrl: String,
        filePath: String,
        coverImagePath: String,
//        dateAdded: LocalDateTime?,
//        lastAccessed: LocalDateTime?,
        language: String,
        isDownloaded: Boolean,
        description: String
    ) {
        this.title = title
        this.author = author
        this.sourceUrl = sourceUrl
        this.filePath = filePath
        this.coverImagePath = coverImagePath
//        this.dateAdded = dateAdded
//        this.lastAccessed = lastAccessed
        this.language = language
        this.isDownloaded = isDownloaded
        this.description = description
    }
    /**
     * Formats the lastAccessedAt property
     * @return Formated Time [String] to print in the view
     */
//    fun formatTime() : String?{
//        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
//        return lastAccessed?.format(formatter)
//    }
}

