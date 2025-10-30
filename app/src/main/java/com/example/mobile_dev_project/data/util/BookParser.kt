package com.example.mobile_dev_project.data.util

import android.util.Log
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.File
import java.time.LocalDate

data class ParsedMetadata(
    val key: String,
    val value: String
)

data class ParsedBook(
    val title: String,
    val author: String,
    val sourceUrl: String,
    val filePath: String,
    val coverImagePath: String,
    val dateAdded: String,
    val lastAccessed: String?,
    val language: String,
    val description: String,
    val metadataList: List<ParsedMetadata>
)

object BookParser {
    private const val TAG = "BookParser"

    /**
     * Loads the first HTML file found in the given directory path.
     *
     * @param folderPath The path returned from FileRepository.getDownloadFolderPath(bookName)
     * @return Jsoup Document or null if not found
     */
    fun loadHtml(folderPath: String): Document? {
        try {
            val baseDir = File(folderPath)

            if (!baseDir.exists() || !baseDir.isDirectory) {
                Log.e(TAG, "Directory not found: $folderPath")
                return null
            }

            val htmlFile = baseDir.listFiles()?.firstOrNull {
                it.extension.equals("html", ignoreCase = true)
            }

            if (htmlFile == null) {
                Log.e(TAG, "No HTML file found in $folderPath")
                return null
            }

            val doc = Jsoup.parse(htmlFile, "UTF-8")
            Log.d(TAG, "Loaded HTML: ${htmlFile.name}")
            Log.d(TAG, "Title: ${doc.title()}")
            Log.d(TAG, "Total <div>: ${doc.select("div").size}")
            Log.d(TAG, "Total <h2>: ${doc.select("h2").size}")
            Log.d(TAG, "Total <p>: ${doc.select("p").size}")
            return doc
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load HTML", e)
            return null
        }
    }

    /**
     * Extracts structured metadata from an HTML book file for use in the Room database.
     *
     * @param doc A parsed Jsoup [Document] representing the downloaded HTML book.
     * @param filePath The absolute file path to the source HTML file.
     * @return A [ParsedBook] containing normalized data for the Book and Metadata tables.
     */
    fun extractBookAndMetadata(doc: Document, filePath: String): ParsedBook {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-mutable-map/
        val metaTags = mutableMapOf<String, String>()

        // Get the meta tags and the key/value pairs out of them
        doc.select("meta[name], meta[property]").forEach { element ->
            val key = element.attr("name").ifEmpty { element.attr("property") }
            val value = element.attr("content")
            if (key.isNotBlank() && value.isNotBlank()) {
                metaTags[key] = value
            }
        }

        // Extract the main book table fields from the metaTags map
        val title = metaTags["dc.title"] ?: "Unknown Title"
        val author = metaTags["dc.creator"] ?: "Unknown Author"
        val sourceUrl = metaTags["dcterms.source"] ?: "Unknown Source"
        val coverImage = metaTags["og:image"] ?: ""
        val language = metaTags["dc.language"] ?: "Unknown Language"
        // TODO: Figure out a better way to create the description
        val description = doc.selectFirst("p")?.text()?.take(500) ?: ""

        // Additional metadata keys for Metadata table
        val extraKeys = listOf(
            "dcterms.modified",
            "dc.rights",
            "dc.subject",
            "dcterms.created",
            "generator"
        )

        // Filter out the metadata keys/values worth keeping
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/map-not-null.html
        // TODO: Map the keys to normalized values to make them cleaner/human-readable
        val metadataList = extraKeys.mapNotNull { key ->
            metaTags[key]?.let { ParsedMetadata(key, it) }
        }

        val dateAdded = LocalDate.now().toString()

        Log.d(TAG, "Metadata Parsing Test:")
        Log.d(TAG, "Title: $title")
        Log.d(TAG, "Author: $author")
        Log.d(TAG, "Source URL: $sourceUrl")
        Log.d(TAG, "Cover: $coverImage")
        Log.d(TAG, "Language: $language")
        Log.d(TAG, "Description: ${description.take(100)}...")
        Log.d(TAG, "Metadata (${metadataList.size})")
        metadataList.forEach { Log.d(TAG, "${it.key}: ${it.value}") }

        return ParsedBook(
            title = title,
            author = author,
            sourceUrl = sourceUrl,
            filePath = filePath,
            coverImagePath = coverImage,
            dateAdded = dateAdded,
            lastAccessed = null,
            language = language,
            description = description,
            metadataList = metadataList
        )
    }
}