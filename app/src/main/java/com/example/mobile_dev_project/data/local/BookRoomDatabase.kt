package com.example.mobile_dev_project.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.model.Metadata
import com.example.mobile_dev_project.data.util.Converters

@Database(entities = [(Book::class), (Chapter::class), (Metadata::class)], version = 4)
@TypeConverters(Converters::class)
abstract class BookRoomDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun metadataDao(): MetadataDao

    companion object {
        private var INSTANCE: BookRoomDatabase? = null

        fun getInstance(context: Context): BookRoomDatabase {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        BookRoomDatabase::class.java,
                        "book_database"
                    ).build()

                    INSTANCE = instance
                }
                return instance
            }
        }
    }

}