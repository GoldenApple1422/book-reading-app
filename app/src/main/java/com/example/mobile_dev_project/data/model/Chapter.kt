package com.example.mobile_dev_project.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "chapters",
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.CASCADE
    )]
)
class Chapter {
    @PrimaryKey(autoGenerate = true)
    var chapterId: Int = 0

    var chapterNumber = 0

    @ColumnInfo(index = true)
    var bookId: Int = 0
    var title: String = ""
    var htmlPath: String = ""
    var contentPreview: String = ""
    var wordCount: Int = 0
    var lastReadPos: Int? = null


    constructor()
    constructor(
        bookId: Int,
        chapterNumber: Int,
        title: String,
        htmlPath: String,
        contentPreview: String,
        wordCount: Int,
        lastReadPos: Int?
    ) {
        this.bookId = bookId
        this.chapterNumber = chapterNumber
        this.title = title
        this.htmlPath = htmlPath
        this.contentPreview = contentPreview
        this.wordCount = wordCount
        this.lastReadPos = lastReadPos
    }
}