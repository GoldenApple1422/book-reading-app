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
    fun setDisplayedBookTest() = runTest {
        whenever(bookRepository.findBookById(1)).doReturn(flowOf(testBook))
        whenever(bookRepository.findChapters(1)).doReturn(flowOf(testChapters))
        viewModel.setDisplayedBook(1)
        assertEquals("Book1", viewModel.getDisplayedBookTitle())
        assertEquals(2, viewModel.getNumChapters())
        assertEquals("path/to/chapter1.html", viewModel.getCurrentChapter())
        verify(bookRepository).findBookById(1)
        verify(bookRepository).findChapters(1)
    }


}
