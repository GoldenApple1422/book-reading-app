package com.example.mobile_dev_project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.model.Metadata
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.BookViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File
import java.time.LocalDateTime

class MockBookViewModel : BookViewModel(
    mockBookRepository(),
    mockFileRepository(),
) {
    var testSearchText by mutableStateOf("")
    var testDisplayedBookTitle: String? = "Sample Book Title"

    private val _testDisplayedBook = MutableStateFlow<Book?>(null)
    override var displayedBook: StateFlow<Book?> = _testDisplayedBook
    private val _testChapters = MutableStateFlow<List<Chapter>>(emptyList())
    override val allChapters: StateFlow<List<Chapter>> = _testChapters
    override var searchText: String
        get() = testSearchText
        set(value) {
            testSearchText = value
        }

    override fun getDisplayedBookTitle(): String? = testDisplayedBookTitle
    override fun setDisplayedBook(bookId: Int) {
        testDisplayedBookTitle = "Sample Book Title"
        val sampleBook = Book(
            title = "Mock Book",
            author = "Test Author",
            sourceUrl = "http://example.com/mockbook",
            filePath = "/mock/books/mock-book",
            coverImagePath = "/mock/books/mock-book/cover.jpg",
            dateAdded = LocalDateTime.now(),
            lastAccessed = LocalDateTime.now(),
            language = "EN",
            isDownloaded = true
        ).apply { this.bookId = 1 }
        _testDisplayedBook.value = sampleBook
        _testChapters.value = listOf(
            Chapter(1, 1, "Chapter 1", "/mock/books/mock-book/chapter1.html", "Preview 1", 1000, 0),
            Chapter(
                1,
                2,
                "Chapter 2",
                "/mock/books/mock-book/chapter2.html",
                "Preview 2",
                1200,
                null
            ),
            Chapter(
                1,
                3,
                "Chapter 3",
                "/mock/books/mock-book/chapter3.html",
                "Preview 3",
                900,
                null
            )
        )
    }

    override fun getCurrentChapter(): String = "Test Chapter"
    override fun getNumChapters(): Int = 5
    override fun getChapterSize(bookId: Int): StateFlow<Int> {
        return MutableStateFlow(3)
    }

    // Sample Metadata
    val sampleMetadata = listOf(
        Metadata(1, "Subject", "this is a subject"),
        Metadata(1, "Rights", "this is a right")
    )

    override fun getMetadata(bookId: Int): StateFlow<List<Metadata>> {
        return MutableStateFlow(sampleMetadata)
    }

    private val _mockIsDownloading = MutableStateFlow(false)
    override val isDownloading: MutableStateFlow<Boolean> = _mockIsDownloading

    private val _mockStatusMessageId = MutableStateFlow<Int?>(null)
    override val statusMessageId: MutableStateFlow<Int?> = _mockStatusMessageId

    override fun downloadBookFromUrl(url: String) {
        _mockIsDownloading.value = true
        _mockStatusMessageId.value = R.string.downloading
    }

    fun resetDownloadState() {
        _mockIsDownloading.value = false
        _mockStatusMessageId.value = null
    }
}

fun mockFileRepository(): FileRepository {
    val fileRepo = mock<FileRepository>()

    whenever(fileRepo.getBooksRoot()).thenReturn(File("/mock/books"))
    whenever(fileRepo.createWorkDir()).thenReturn(File("/mock/books/work-123"))
    whenever(fileRepo.finalizeWorkDir(any(), any())).thenReturn(File("/mock/books/final-book"))
    whenever(fileRepo.copyInto(any(), any())).thenAnswer { invocation ->
        val destDir = invocation.getArgument<File>(1)
        File(destDir, "dummy.html")
    }
    whenever(fileRepo.cleanupWorkDirs()).thenReturn(0)

    return fileRepo
}

fun mockBookRepository(): BookRepository {
    val repo = mock<BookRepository>()

    // Sample Book
    val sampleBook = Book(
        title = "Mock Book",
        author = "Test Author",
        sourceUrl = "http://example.com/mockbook",
        filePath = "/mock/books/mock-book",
        coverImagePath = "/mock/books/mock-book/cover.jpg",
        dateAdded = LocalDateTime.now(),
        lastAccessed = LocalDateTime.now(),
        language = "EN",
        isDownloaded = true
    ).apply { bookId = 1 }

    // Sample Chapters
    val sampleChapters = listOf(
        Chapter(1, 1, "Chapter 1", "/mock/books/mock-book/chapter1.html", "Preview 1", 1000, 0),
        Chapter(1, 2, "Chapter 2", "/mock/books/mock-book/chapter2.html", "Preview 2", 1200, null),
        Chapter(1, 3, "Chapter 3", "/mock/books/mock-book/chapter3.html", "Preview 3", 900, null)
    )


    // Stub repository flows and suspending functions
    whenever(repo.allBooks).thenReturn(flowOf(listOf(sampleBook)))
    whenever(repo.findBookById(sampleBook.bookId)).thenReturn(flowOf(sampleBook))
    whenever(repo.findChapters(sampleBook.bookId)).thenReturn(flowOf(sampleChapters))
    return repo
}