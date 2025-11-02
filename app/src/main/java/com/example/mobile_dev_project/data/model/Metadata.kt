package com.example.mobile_dev_project.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "metadatas",
    foreignKeys = [ForeignKey(
        entity = Book::class,
        parentColumns = ["bookId"],
        childColumns = ["bookId"],
        onDelete = ForeignKey.CASCADE
    )]
)
class Metadata {
    @PrimaryKey(autoGenerate = true)
    var metadataId: Int = 0

    @ColumnInfo(index = true)
    var bookId: Int = 0

    var key: String = ""
    var value: String = ""

    constructor()
    constructor(bookId: Int, key: String, value: String) {
        this.bookId = bookId
        this.key = key
        this.value = value
    }


}