package com.example.mobile_dev_project.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.mobile_dev_project.data.model.Book
import org.junit.Before
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.model.Metadata
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.first

@RunWith(AndroidJUnit4::class)
class BookRoomDatabaseTest {
//    https://developer.android.com/training/data-storage/room/testing-db

    private lateinit var bookDao: BookDao
    private lateinit var chapterDao: ChapterDao
    private lateinit var metadataDao: MetadataDao
    private lateinit var db: BookRoomDatabase
    private lateinit var staticTime: LocalDateTime
    @Before
    fun createDb(){
        staticTime = LocalDateTime.parse("2025-11-04T17:00:00")

        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BookRoomDatabase::class.java).build()
        bookDao = db.bookDao()
        chapterDao = db.chapterDao()
        metadataDao = db.metadataDao()
    }
    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    private fun getBook(n: Int): Book{
        return Book("Book$n", "author", "sourceUrl", "filePath", "coverImagePath", staticTime, staticTime,"language", false)
    }
    private fun getMeta(n: Int): Metadata{
        return Metadata(n, "key1", "value1")
    }
    private fun getChapter(n: Int): Chapter{
        return Chapter(n, 5, "chapterTitle", "htmlPath", "preview", 10, null)
    }

    @Test
    @Throws(Exception::class)
    fun addBookAndFindBookByTitle() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val loadedBook = bookDao.findBookByTitle("Book1").first()
        assertEquals(book.author, loadedBook[0].author)
        assertEquals(book.title, loadedBook[0].title)
    }
    @Test
    @Throws(Exception::class)
    fun addBookAndFindBookById() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val loadedBook = bookDao.findBookById(1).first()
        assertEquals(book.author, loadedBook?.author)
        assertEquals(book.title, loadedBook?.title)
    }
    @Test
    @Throws(Exception::class)
    fun addBookAndFindBookByUrl() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val loadedBook = bookDao.findBookByUrl("sourceUrl").first()
        assertEquals(book.author, loadedBook?.author)
        assertEquals(book.title, loadedBook?.title)
    }
    @Test
    @Throws(Exception::class)
    fun addBookAndGetIdByUrl() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val id = bookDao.getBookIdBySource("sourceUrl")
        assertEquals(1, id)
    }
    @Test
    @Throws(Exception::class)
    fun addBookAndDeleteBookByTitle() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val booksBeforeDelete = bookDao.findBookByTitle("Book1").first()
        assertEquals(1, booksBeforeDelete.size)
        bookDao.deleteBook("Book1")
        val booksAfterDelete = bookDao.findBookByTitle("Book1").first()
        assertEquals(0, booksAfterDelete.size)
    }
    @Test
    @Throws(Exception::class)
    fun addBooksAndGetAllBooks() = runBlocking {
        val book1 = getBook(1)
        val book2 = getBook(2)
        val book3 = getBook(3)
        bookDao.insertBook(book1)
        bookDao.insertBook(book2)
        bookDao.insertBook(book3)

        val books = bookDao.getAllBook().first()
        assertEquals(3, books.size)
        assertEquals(book1.title, books[0].title)
        assertEquals(book2.title, books[1].title)
        assertEquals(book3.title, books[2].title)

    }
    @Test
    @Throws(Exception::class)
    fun addBookAndUpdateBook() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val loadedBook = bookDao.findBookByTitle("Book1").first()[0]
        val updatedBook = Book(
           loadedBook.title,
            "Updated Author",
            loadedBook.sourceUrl,
            loadedBook.filePath,
            loadedBook.coverImagePath,
            loadedBook.dateAdded,
            loadedBook.lastAccessed,
            loadedBook.language,
            false
        )
        updatedBook.bookId = loadedBook.bookId
        bookDao.updateBook(updatedBook)
        val loadedBookAfterUpdate = bookDao.findBookByTitle("Book1").first()[0]
        assertEquals("Updated Author", loadedBookAfterUpdate.author)
    }

    @Test
    @Throws(Exception::class)
    fun addMetadataAndFind() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val m = getMeta(1)
        metadataDao.insertMetadata(m)
        metadataDao.insertAllMetadata(listOf(m,m))
        val data = metadataDao.findMetadata(1)
        assertEquals(3, data.size)
    }
    @Test
    @Throws(Exception::class)
    fun addChapterAndFind() = runBlocking {
        val book = getBook(1)
        bookDao.insertBook(book)
        val c = getChapter(1)
        chapterDao.insertChapter(c)
        chapterDao.insertChapters(listOf(c,c))
        val size = chapterDao.getChaptersSize(1)
        val chapters = chapterDao.findChapters(1).first()
        assertEquals(3, size)
        assertEquals("chapterTitle", chapters[0].title)
        assertEquals(3, chapters.size)

    }

}