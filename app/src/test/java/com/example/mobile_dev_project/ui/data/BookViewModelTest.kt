package com.example.mobile_dev_project.ui.data

import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.BookViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import org.mockito.kotlin.mock

class BookViewModelTest {

    private lateinit var viewModel: BookViewModel
    private lateinit var bookRepository: BookRepository
    private lateinit var fileRepository: FileRepository
    private val staticTime = LocalDateTime.parse("2025-11-04T17:00:00")

    private val testBook = Book(
        "Book1",
        "Author",
        "http://test.com",
        "/test/path",
        "/test/cover",
        staticTime,
        staticTime,
        "en",
        true
    )

    private val testChapters = listOf(
        Chapter(
            bookId = 1,
            chapterNumber = 1,
            title = "Chapter 1",
            htmlPath = "path/to/chapter1.html",
            contentPreview = "Chapter 1 content",
            wordCount = 100,
            lastReadPos = 0
        ),
        Chapter(
            bookId = 1,
            chapterNumber = 2,
            title = "Chapter 2",
            htmlPath = "path/to/chapter2.html",
            contentPreview = "Chapter 2 content",
            wordCount = 150,
            lastReadPos = 0
        )
    )

    @Before
    fun setUp() {
        bookRepository = mock()
        fileRepository = mock()
        viewModel = BookViewModel(bookRepository,fileRepository)
    }

    @Test
    fun getDisplayedBookAsNull() {
        //Testing if the displayed book is null by default
        assertEquals(null, viewModel.displayedBook)
        assertEquals(null, viewModel.displayedBook?.lastAccessedAt)
    }

    @Test
    fun setDisplayedBookTest() {
        //Testing by setting the book using title
        viewModel.setDisplayedBook("Book 1")
        assertEquals(sampleBooks[0], viewModel.displayedBook)
        assertNotNull(viewModel.displayedBook?.lastAccessedAt)
    }

    @Test
    fun setInvalidBookTitleTest() {
        //Testing if an invalid title doesn't update the displayed book
        viewModel.setDisplayedBook("inVal1d2")
        assertEquals(null, viewModel.displayedBook)
    }

    @Test
    fun getCurrentChapterIndex() {
        //Testing the default chapter which is 1
        viewModel.setDisplayedBook("Book 2")
        assertEquals("Chapter 1", viewModel.getCurrentChapter())
    }

    @Test
    fun setCurrentChapterIndex() {
        //Testing setting a chapter
        viewModel.setDisplayedBook("Book 2")
        //Sets the chapter at the 2nd index (3rd) chapter
        viewModel.setCurrentChapter(2)
        assertEquals("Chapter 3", viewModel.getCurrentChapter())
    }

    @Test
    fun setInvalidChapterTest() {
        //Testing a invalid chapter
        viewModel.setDisplayedBook("Book 1")
        viewModel.setCurrentChapter(-1)
        //Default remains chapter 1
        assertEquals("Chapter 1", viewModel.getCurrentChapter())
    }


    @Test
    fun nextChapterTest() {
        //Testing going to the next chapter
        viewModel.setDisplayedBook("Book 1")
        viewModel.nextChapter()
        assertEquals("Chapter 2", viewModel.getCurrentChapter())
    }

    @Test
    fun nextChapterMaxTest() {
        //Testing goind to the max chapter by repeating next chapter, not going past 3
        viewModel.setDisplayedBook("Book 1")
        viewModel.nextChapter()
        viewModel.nextChapter()
        viewModel.nextChapter()
        viewModel.nextChapter()
        viewModel.nextChapter()
        assertEquals("Chapter 3", viewModel.getCurrentChapter())
    }


    @Test
    fun previousChapterMinTest() {
        //Testing min chapter using previousChapter, not going past 1
        viewModel.setDisplayedBook("Book 1")
        viewModel.previousChapter()
        viewModel.previousChapter()
        viewModel.previousChapter()
        viewModel.previousChapter()
        assertEquals("Chapter 1", viewModel.getCurrentChapter())
    }

    @Test
    fun previousChapterTest() {
        //Testing going to previous chapter
        viewModel.setDisplayedBook("Book 1")
        viewModel.setCurrentChapter(2)
        viewModel.previousChapter()
        assertEquals("Chapter 2", viewModel.getCurrentChapter())

    }

}
