package com.example.mobile_dev_project.ui.data

import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.ui.SearchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private lateinit var viewModel: SearchViewModel
    private lateinit var repo: SearchRepository
    private lateinit var mockChapters: List<Chapter>

    @Before
    fun setup() {
        repo = SearchRepository()
        viewModel = SearchViewModel(repo)

        // Create temp directory & HTML file
        val dir = createTempDirectory().toFile()
        val htmlFile = File(dir, "mockHTML.html")

        htmlFile.writeText(
            """
            <html>
              <body>
                <p>There is nothing here.</p>
                <p>I ate an apple today.</p>
                <p>test one test two test three</p>
                <p>hello world</p>
                <p>apple Apple aPPle</p>
                <p></p>
                <p>short</p>
              </body>
            </html>
            """.trimIndent()
        )

        // Chapter pointing to that file
        val chapter = Chapter()
        chapter.htmlPath = htmlFile.absolutePath

        mockChapters = listOf(chapter)
    }

    @Test
    fun search_noResults_returnsEmpty() = runTest {
        viewModel.search(mockChapters, "nonexistent")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        assertFalse(viewModel.isLoading)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun search_singleResult_returnsCorrectSnippet() = runTest {
        viewModel.search(mockChapters, "I ate an apple today")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        assertFalse(viewModel.isLoading)
        assertEquals(1, viewModel.searchResults.size)

        val snippets = viewModel.searchResults[mockChapters.first()]
        assertNotNull(snippets)
        assertTrue(snippets!!.any { it.contains("I ate an apple today") })
    }

    @Test
    fun search_multipleOccurrences_returnsAllMatches() = runTest {
        viewModel.search(mockChapters, "test")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        val snippets = viewModel.searchResults[mockChapters.first()]
        assertNotNull(snippets)
        assertEquals(3, snippets!!.size)
    }

    @Test
    fun search_isCaseInsensitive() = runTest {
        viewModel.search(mockChapters, "APPLE")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        val snippets = viewModel.searchResults[mockChapters.first()]
        assertNotNull(snippets)
        assertEquals(4, snippets!!.size)
    }

    @Test
    fun search_handlesEmptyText() = runTest {
        viewModel.search(mockChapters, "")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        assertFalse(viewModel.isLoading)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun search_queryLongerThanText_returnsEmpty() = runTest {
        viewModel.search(mockChapters, "this query is way too long")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        assertFalse(viewModel.isLoading)
        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun clear_resetsResultsAndSelectedSnippetIdx() = runTest {
        viewModel.search(mockChapters, "apple")
        while(viewModel.isLoading) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }

        viewModel.selectedSnippetIdx = 2
        viewModel.clear()
        assertTrue(viewModel.isClearing)

        while(viewModel.isClearing) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }
        assertFalse(viewModel.isClearing)
        assertTrue(viewModel.searchResults.isEmpty())
        assertNull(viewModel.selectedSnippetIdx)
    }

    @Test
    fun clear_worksWhenAlreadyEmpty() = runTest {
        assertTrue(viewModel.searchResults.isEmpty())
        viewModel.clear()
        assertTrue(viewModel.isClearing)

        while(viewModel.isClearing) {
            // https://developer.android.com/kotlin/coroutines/test#standardtestdispatcher
            advanceUntilIdle()
        }
        assertFalse(viewModel.isClearing)
        assertTrue(viewModel.searchResults.isEmpty())
        assertNull(viewModel.selectedSnippetIdx)
    }
}
