package com.example.mobile_dev_project.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class BookTest {
    @Test
    fun constructor_assignsValuesCorrectly() {
        val now = LocalDateTime.now()
        val book = Book(
            title = "Pride and Prejudice",
            author = "Jane Austen",
            sourceUrl = "https://www.gutenberg.org/ebooks/1342",
            filePath = "/books/pride_and_prejudice",
            coverImagePath = "/books/pride_and_prejudice/cover.jpg",
            dateAdded = now,
            lastAccessed = now,
            language = "en",
            isDownloaded = true
        )

        assertEquals("Pride and Prejudice", book.title)
        assertEquals("Jane Austen", book.author)
        assertEquals("https://www.gutenberg.org/ebooks/1342", book.sourceUrl)
        assertEquals("/books/pride_and_prejudice", book.filePath)
        assertEquals("/books/pride_and_prejudice/cover.jpg", book.coverImagePath)
        assertEquals(now, book.dateAdded)
        assertEquals(now, book.lastAccessed)
        assertEquals("en", book.language)
        assertEquals(true, book.isDownloaded)
        assertEquals(0, book.bookId)
    }

    @Test
    fun defaultConstructor_setsDefaultValues() {
        val book = Book()

        assertEquals(0, book.bookId)
        assertEquals("", book.title)
        assertEquals("", book.author)
        assertEquals("", book.sourceUrl)
        assertEquals("", book.filePath)
        assertEquals("", book.coverImagePath)
        assertNull(book.dateAdded)
        assertNull(book.lastAccessed)
        assertEquals("", book.language)
        assertEquals(false, book.isDownloaded)
    }
}