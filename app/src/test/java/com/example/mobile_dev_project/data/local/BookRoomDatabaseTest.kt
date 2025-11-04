package com.example.mobile_dev_project.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.mobile_dev_project.data.model.Book
import org.junit.Before
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class BookRoomDatabaseTest {
//    https://developer.android.com/training/data-storage/room/testing-db

    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var metadataDao: MetadataDao
    private lateinit var db: BookRoomDatabase

    @Before
    fun createDb(){
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TestDatabase::class.java).build()
        bookDao = db.bookDao()
        chapterDao = db.chapterDao()
        metadataDao = db.metadataDao()
    }
    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

}