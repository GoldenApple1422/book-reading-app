package com.example.mobile_dev_project.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.local.BookRoomDatabase
import com.example.mobile_dev_project.data.util.ParsedBook
import com.example.mobile_dev_project.data.util.ParsedChapter
import com.example.mobile_dev_project.data.util.ParsedMetadata
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class BookRepositoryTest {

    private lateinit var db: BookRoomDatabase
    private lateinit var repo: BookRepository
    private lateinit var staticTime: LocalDateTime

    @Before
    fun setupDbAndRepo() {
        staticTime = LocalDateTime.parse("2025-11-04T17:00:00")
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BookRoomDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repo = BookRepository(
            db,
            db.bookDao(),
            db.chapterDao(),
            db.metadataDao()
        )
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }
}
