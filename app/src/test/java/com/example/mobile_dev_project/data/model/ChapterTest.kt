package com.example.mobile_dev_project.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChapterTest {

    @Test
    fun constructor_assignsValuesCorrectly() {
        val chapter = Chapter(
            bookId = 1,
            chapterNumber = 3,
            title = "Chapter III",
            htmlPath = "/books/pride_and_prejudice/chapter3.html",
            contentPreview = "This is some preview text from the chapter",
            wordCount = 1200,
            lastReadPos = 300
        )

        assertEquals(1, chapter.bookId)
        assertEquals(3, chapter.chapterNumber)
        assertEquals("Chapter III", chapter.title)
        assertEquals("/books/pride_and_prejudice/chapter3.html", chapter.htmlPath)
        assertEquals("This is some preview text from the chapter", chapter.contentPreview)
        assertEquals(1200, chapter.wordCount)
        assertEquals(300, chapter.lastReadPos)
        assertEquals(0, chapter.chapterId)
    }

    @Test
    fun defaultConstructor_setsDefaultValues() {
        val chapter = Chapter()

        assertEquals(0, chapter.chapterId)
        assertEquals(0, chapter.bookId)
        assertEquals(0, chapter.chapterNumber)
        assertEquals("", chapter.title)
        assertEquals("", chapter.htmlPath)
        assertEquals("", chapter.contentPreview)
        assertEquals(0, chapter.wordCount)
        assertNull(chapter.lastReadPos)
    }
}
