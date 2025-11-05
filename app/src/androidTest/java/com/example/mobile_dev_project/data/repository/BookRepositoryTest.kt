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

    @Test
    fun saveParsedBook_insertsAllEntities_andCanBeQueried() = runBlocking {
        val bookTime = staticTime.toString()
        val parsedBook = ParsedBook(
            title = "Test Book",
            author = "Test Author",
            sourceUrl = "https://source.com/book.html",
            filePath = "/file/path",
            coverImagePath = "/cover/path",
            dateAdded = bookTime,
            lastAccessed = null,
            language = "en",
            metadataList = listOf(
                ParsedMetadata("genre", "fiction"),
                ParsedMetadata("isbn", "9876543210")
            )
        )

        val chapters = listOf(
            ParsedChapter(
                chapterNumber = 1,
                title = "Chapter 1",
                contentPreview = "Preview 1",
                wordCount = 100,
                html = "<html>Ch1</html>",
                htmlPath = "/ch1.html"
            ),
            ParsedChapter(
                chapterNumber = 2,
                title = "Chapter 2",
                contentPreview = "Preview 2",
                wordCount = 200,
                html = "<html>Ch2</html>",
                htmlPath = "/ch2.html"
            )
        )

        val bookId = repo.saveParsedBook(parsedBook, chapters)
        assert(bookId > 0)

        val loadedBook = repo.findBookById(bookId).first()
        assertNotNull(loadedBook)
        assertEquals(parsedBook.title, loadedBook?.title)
        assertEquals(parsedBook.author, loadedBook?.author)

        val loadedChapters = repo.findChapters(bookId).first()
        assertEquals(2, loadedChapters.size)
        assertEquals("Chapter 1", loadedChapters[0].title)
        assertEquals("Chapter 2", loadedChapters[1].title)

        val metadata = repo.findMetadata(bookId)
        assertEquals(2, metadata.size)
        assertEquals("genre", metadata[0].key)
        assertEquals("fiction", metadata[0].value)
        assertEquals("isbn", metadata[1].key)
    }
}
