package com.example.mobile_dev_project.data.util

import android.content.Context
import android.util.Log
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.File

object BookParser {
    private const val TAG = "BookParser";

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
}