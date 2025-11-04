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

    @Test
    fun loadHtml_returnsNull_whenDirectoryDoesNotExist() {
        val fakeDir = File("nonexistent_directory_path_12345")
        assertFalse(fakeDir.exists())

        val result = BookParser.loadHtml(fakeDir.absolutePath)
        assertNull(result)
    }

    @Test
    fun loadHtml_returnsNull_whenPathIsNotDirectory() {
        val tempFile = File.createTempFile("fake_dir", ".tmp")
        assertTrue(tempFile.isFile)

        val result = BookParser.loadHtml(tempFile.absolutePath)

        assertNull(result)

        tempFile.delete()
    }

    @Test
    fun loadHtml_returnsNull_whenDirectoryHasNoHtmlFiles() {
        val tempDir = createTempDirectory().toFile()
        File(tempDir, "file1.txt").writeText("not html")
        File(tempDir, "file2.pdf").writeText("still not html")
        File(tempDir, "file3.docx").writeText("no html here either")

        val result = BookParser.loadHtml(tempDir.absolutePath)
        assertNull(result)
    }

    @Test
    fun loadHtml_returnsNull_whenExceptionThrown() {
        val tempDir = createTempDirectory().toFile()
        val badFile = File(tempDir, "book.html")
        badFile.writeText("dummy")
        badFile.setReadable(false)

        val result = try {
            BookParser.loadHtml(tempDir.absolutePath)
        } finally {
            badFile.setReadable(true)
        }

        assertNull(result)
    }

    @Test
    fun extractBookAndMetadata_parsesDcMetadataCorrectly() {
        val html = """
            <html><head>
                <meta name="dc.title" content="Test Book">
                <meta name="dc.creator" content="Talon Dunbar">
                <meta name="dcterms.source" content="https://example.com">
                <meta name="og:image" content="cover.jpg">
                <meta name="dc.language" content="en">
                <meta name="dc.rights" content="Public Domain">
            </head></html>
        """

        val doc = parse(html)
        val parsed = BookParser.extractBookAndMetadata(doc, "/path/to/file.html")

        assertEquals("Test Book", parsed.title)
        assertEquals("Talon Dunbar", parsed.author)
        assertEquals("https://example.com", parsed.sourceUrl)
        assertEquals("cover.jpg", parsed.coverImagePath)
        assertEquals("en", parsed.language)
        assertEquals(1, parsed.metadataList.size)
        assertEquals("Rights", parsed.metadataList.first().key)
        assertEquals("Public Domain", parsed.metadataList.first().value)
    }

    @Test
    fun cleanHtml_removesPageNumbersAndEmptyParagraphs() {
        val html = """
            <html><body>
                <span class="pagenum">12</span>
                <p></p>
                <p>Keep me</p>
            </body></html>
        """

        val doc = parse(html)
        val cleaned = BookParser.cleanHtml(doc)

        assertNull(cleaned.selectFirst(".pagenum"))
        assertEquals(1, cleaned.select("p").size)
    }

    @Test
    fun detectChapterFormat_identifiesChapterDivCorrectly() {
        val html = """
            <html><body>
                <div class="chapter">
                <h2><a id="letter1"></a>Letter 1</h2>
                </div>
                <div class="chapter">
                <h2><a id="chapter1"></a>Chapter 1</h2>
                </div>
            </body></html>
        """

        val doc = parse(html)
        val format = BookParser.detectChapterFormat(doc)

        assertEquals(BookParser.ChapterFormat.CHAPTER_DIV, format)
    }

    @Test
    fun detectChapterFormat_identifiesHeaderDivCorrectly() {
        val html = """
            <html><body>
                <div class="header"><h2>Chapter I<br>THE AEROPLANE</h2></div>
                <p>Text</p>
                <div class="header"><h2>Chapter II<br>AEROPLANE DEVELOPMENT</h2></div>
            </body></html>
        """

        val doc = parse(html)
        val format = BookParser.detectChapterFormat(doc)

        assertEquals(BookParser.ChapterFormat.HEADER_DIV, format)
    }

    @Test
    fun detectChapterFormat_identifiesHrDivH3Correctly() {
        val html = """
            <html><body>
                <hr class="chap">
                <h3>Chapter I</h3>
                <p>Text</p>
                <hr class="chap">
                <h3>Chapter II</h3>
            </body></html>
        """

        val doc = parse(html)
        val format = BookParser.detectChapterFormat(doc)

        assertEquals(BookParser.ChapterFormat.HR_DIV_H3, format)
    }

    @Test
    fun detectChapterFormat_identifiesHeaderLinkCorrectly() {
        val html = """
            <html><body>
                <h2><a id="ch1"></a>Chapter I</h2>
                <p>Text</p>
                <h2><a id="ch2"></a>Chapter II</h2>
            </body></html>
        """

        val doc = parse(html)
        val format = BookParser.detectChapterFormat(doc)

        assertEquals(BookParser.ChapterFormat.HEADER_LINK, format)
    }

    @Test
    fun detectChapterFormat_returnsNull_whenNoStructureDetected() {
        val html = "<html><body><p>No chapters here</p></body></html>"
        val doc = parse(html)
        val format = BookParser.detectChapterFormat(doc)

        assertNull(format)
    }
}