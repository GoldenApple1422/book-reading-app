package com.example.mobile_dev_project.data.repository

import android.util.Log
import com.example.mobile_dev_project.data.model.Chapter
import org.jsoup.Jsoup
import java.io.File
import kotlin.math.max
import kotlin.math.min

private const val TAG = "SearchRepo"

class SearchRepository {

    /**
     * Searches in the chapters of the displayed book to retrieves substrings containing the search query
     * @param chapters A list of [Chapter] to search in
     * @param query The query to search for
     * @return A map of chapters to the results of the search query
     */
    fun searchBook(chapters: List<Chapter>, query: String): Map<Chapter, List<String>> {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/mutable-map-of.html
        val substringsMap = mutableMapOf<Chapter, List<String>>()
        for(chapter in chapters) {
            // https://developer.android.com/reference/java/io/File
            val file = File(chapter.htmlPath)
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io/read-text.html
            val htmlContent = file.readText()
            val textContent = Jsoup.parse(htmlContent).text()
            val chapterIndices = getSearchResults(query, textContent)
            if(chapterIndices.isEmpty()) continue
            substringsMap[chapter] = chapterIndices
        }
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/to-map.html
        val results = substringsMap.toMap()
        Log.d(TAG, "Search results: $results")
        return results
    }

    /**
     * Retrieves the indices of the search query in the HTML content and gets the substrings
     * @param query The query to search for
     * @param textContent The HTML Text content to search in
     * @return A list of Strings, where each String is the substring featuring the search query
     */
    private fun getSearchResults(query: String, textContent: String): List<String> {
        val substrings = mutableListOf<String>()
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/trim.html
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/index-of.html
        var index = textContent.indexOf(query, ignoreCase = false)
        val range = 30
        while (index != -1) {
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.math/max.html
            val start = max(0, index-range)
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.math/min.html
            val end = min(index + query.length + range, textContent.length)
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/substring.html
            val substring = textContent.substring(start, end)
            substrings.add(substring)
            index = textContent.indexOf(query, index + 1, ignoreCase = false)
        }
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/to-list.html
        return substrings.toList()
    }
}