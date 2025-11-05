package com.example.mobile_dev_project.ui.data

import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.BookViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import java.time.LocalDateTime
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever


class BookViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private lateinit var viewModel: BookViewModel
    private lateinit var bookRepository: BookRepository
    private lateinit var fileRepository: FileRepository
    private val staticTime = LocalDateTime.parse("2025-11-04T17:00:00")

    private val testBook = Book("Book1", "Author", "http://test.com", "/test/path", "/test/cover", staticTime, staticTime, "en", true
    )

    private val testChapters = listOf(
        Chapter(1, 1, "Chapter 1", "path/to/chapter1.html", "Chapter 1 content", 100, 0),
        Chapter(1, 2, "Chapter 2", "path/to/chapter2.html", "Chapter 2 content", 100, 0)
    )

    @Before
    fun setUp() {
//        https://decode.agency/article/using-mockito-in-kotlin
        bookRepository = mock()
        fileRepository = mock()
        whenever(bookRepository.allBooks).doReturn(flowOf(emptyList()))
        viewModel = BookViewModel(bookRepository,fileRepository)
    }



    @Test
    fun setDisplayedBookAndChapterValuesTest() = runTest {
        whenever(bookRepository.findBookById(1)).doReturn(flowOf(testBook))
        whenever(bookRepository.findChapters(1)).doReturn(flowOf(testChapters))
        viewModel.setDisplayedBook(1)
        assertEquals("Book1", viewModel.getDisplayedBookTitle())
        assertEquals(2, viewModel.getNumChapters())
        assertEquals("path/to/chapter2.html", viewModel.getChapterByIndex(1))
        verify(bookRepository).findBookById(1)
        verify(bookRepository).findChapters(1)
    }

    @Test
    fun setReadPosTest() = runTest{
        whenever(bookRepository.findBookById(1)).doReturn(flowOf(testBook))
        whenever(bookRepository.findChapters(1)).doReturn(flowOf(testChapters))
        viewModel.setDisplayedBook(1)
        viewModel.setReadPos(100)
        assertEquals(100, viewModel.getScrollPosition())
    }
    @Test
    fun persistReadPosTest() = runTest{
        whenever(bookRepository.findChapters(any())).thenReturn(flowOf(testChapters))
        whenever(bookRepository.findBookById(any())).thenReturn(flowOf(testBook))
        whenever(bookRepository.updateChapter(any())).thenReturn(Unit)
        viewModel.setDisplayedBook(1)
        viewModel.setReadPos(150)
        viewModel.persistReadPos()
        verify(bookRepository).updateChapter(any())
    }

    @Test
    fun setCurrentChapterTest() = runTest{
        whenever(bookRepository.findBookById(1)).doReturn(flowOf(testBook))
        whenever(bookRepository.findChapters(1)).doReturn(flowOf(testChapters))
        viewModel.setDisplayedBook(1)
        viewModel.setCurrentChapter(0)
        assertEquals("path/to/chapter1.html", viewModel.getCurrentChapter())
        assertEquals("Chapter 1", viewModel.getCurrentChapterTitle())
    }
    @Test
    fun moveBetweenChaptersTest() = runTest{
        whenever(bookRepository.findBookById(1)).doReturn(flowOf(testBook))
        whenever(bookRepository.findChapters(1)).doReturn(flowOf(testChapters))
        viewModel.setDisplayedBook(1)
        viewModel.setCurrentChapter(0)
        viewModel.nextChapter()
        assertEquals("path/to/chapter2.html", viewModel.getCurrentChapter())
        assertEquals("Chapter 2", viewModel.getCurrentChapterTitle())

        viewModel.previousChapter()
        assertEquals("path/to/chapter1.html", viewModel.getCurrentChapter())
        assertEquals("Chapter 1", viewModel.getCurrentChapterTitle())
    }

}
