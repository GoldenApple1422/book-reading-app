package com.example.mobile_dev_project.data.util

import org.jsoup.Jsoup
import org.junit.Assert.*
import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.Test

class BookParserTest {
    private fun parse(html: String) = Jsoup.parse(html)

    @Test
    fun loadHtml_returnsLoadedHtml_whenValidHtmlFileExists() {
        val tempDir = createTempDirectory().toFile()
        val htmlFile = File(tempDir, "book.html")
        htmlFile.writeText("<html><head><title>Test</title></head><body>Hello</body></html>")

        val result = BookParser.loadHtml(tempDir.absolutePath)

        assertNotNull(result)
        assertTrue(result!!.htmlFilePath.endsWith("book.html"))
        assertEquals("Test", result.doc.title())
    }
}