package com.example.mobile_dev_project.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadataTest {

    @Test
    fun constructor_assignsValuesCorrectly() {
        val metadata = Metadata(
            bookId = 1,
            key = "Author",
            value = "Jane Austen"
        )

        assertEquals(1, metadata.bookId)
        assertEquals("Author", metadata.key)
        assertEquals("Jane Austen", metadata.value)
        assertEquals(0, metadata.metadataId)
    }

    @Test
    fun defaultConstructor_setsDefaultValues() {
        val metadata = Metadata()

        assertEquals(0, metadata.metadataId)
        assertEquals(0, metadata.bookId)
        assertEquals("", metadata.key)
        assertEquals("", metadata.value)
    }
}
