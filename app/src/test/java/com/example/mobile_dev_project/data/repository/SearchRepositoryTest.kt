package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.model.Chapter
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class SearchRepositoryTest {

    private lateinit var repo: SearchRepository
    private lateinit var chapters: List<Chapter>

    @Before
    fun setup() {
        repo = SearchRepository()

        // Create a temporary directory and HTML file for tests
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

        // Create a mock chapter pointing to that file
        val chapter = Chapter()
        chapter.htmlPath = htmlFile.absolutePath

        chapters = listOf(chapter)
    }

    @Test
    fun noResults_ReturnsEmptyMap() {
        val result = repo.searchBook(chapters, "NOTHINGMATCHESHERE")
        assertTrue(result.isEmpty())
    }

    @Test
    fun onlyOneResult() {
        val result = repo.searchBook(chapters, "I ate an apple today.")
        assertEquals(1, result.size)
        val snippet = result.values.first().first()
        assertTrue(snippet.contains("I ate an apple today."))
    }

    @Test
    fun findsMultipleOccurrences() {
        val result = repo.searchBook(chapters, "test")
        assertEquals(1, result.size)
        assertEquals(3, result.values.first().size)
    }

    @Test
    fun substringDoesNotGoBelowIndexZero() {
        val result = repo.searchBook(chapters, "hello")
        assertEquals(1, result.size)
        val snippet = result.values.first().first()
        assertTrue(snippet.contains("hello"))
    }

    @Test
    fun substringDoesNotGoPastEndOfText() {
        val result = repo.searchBook(chapters, "world")
        assertEquals(1, result.size)
        val snippet = result.values.first().first()
        assertTrue(snippet.contains("world"))
    }

    @Test
    fun searchIsCaseInsensitive() {
        val result = repo.searchBook(chapters, "APPLE")
        assertEquals(1, result.size)
    }

    @Test
    fun handlesEmptyText() {
        val result = repo.searchBook(chapters, "")
        assertTrue(result.isEmpty())
    }

    @Test
    fun handlesQueryLongerThanText() {
        val result = repo.searchBook(chapters, "longerquery")
        assertTrue(result.isEmpty())
    }
}
