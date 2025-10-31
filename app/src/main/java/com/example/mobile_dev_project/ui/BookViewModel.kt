package com.example.mobile_dev_project.ui

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.ui.data.Book
import java.time.LocalDateTime
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.ui.data.Chapter
import com.example.mobile_dev_project.ui.data.Metadata
import com.example.mobile_dev_project.ui.data.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlinx.coroutines.launch
import com.example.mobile_dev_project.data.FileRepository
import com.example.mobile_dev_project.data.UnzipUtils
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.util.BookParser

private const val TAG = "BookViewModel"

/**
 * View model to handle states
 * @param baseBooks A [List] of [String] that holds our current sample of books
 * @param fileRepository A [FileRepository] that handles file operations
 */
@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository,
    private val fileRepository: FileRepository
): ViewModel() {

    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()
    private val _allChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val allChapters: StateFlow<List<Chapter>> = _allChapters.asStateFlow()
    private val _allMetaData = MutableStateFlow<List<Metadata>>(emptyList())
    val allMetadata: StateFlow<List<Metadata>> = _allMetaData.asStateFlow()


    /**
     * State Values
     */
    var displayedBook by mutableStateOf<Book?>(null)
    var books = mutableStateListOf<Book>()
    var searchText by mutableStateOf<String>("")
    var downloadText by mutableStateOf("")
    var currentChapterIndex by mutableIntStateOf(0)
    // https://stackoverflow.com/questions/77705334/observing-a-variables-state-within-a-viewmodel
    val isDownloading = MutableStateFlow(false)
    val statusMessageId = MutableStateFlow<Int?>(null)
    val downloadSuccessful = MutableStateFlow(false)

    /**
     * Find the book using title
     * Update displayed books last accessed
     * @param bookTitle A [String] of the book title you want to display
     **/
    fun setDisplayedBook(bookTitle: String){
        currentChapterIndex = 0
        searchText = ""
        downloadText = ""
        viewModelScope.launch{
            repository.findBook(bookTitle).collect{
                books -> displayedBook = books[0]
            }
        }
//        if (displayedBook != null) {
//            displayedBook!!.lastAccessed = LocalDateTime.now()
//        }else {
            displayedBook = null
//        }
    }

    /**
     * Returns the current books title
     * @return [String] of the displayed book
     */
    fun getDisplayedBookTitle(): String? {
        return displayedBook?.title
    }

    /**
     * Returns the current books chapter content
     * Uses currentChapterIndex [Int]
     * @return [String] of the current chapter
     */
    fun getCurrentChapter(): String?{
//        return displayedBook?.sampleChapters?.get(currentChapterIndex)
        return null
    }

    /**
     * Sets the current chapter using an index
     * Validates the index to be in chapter size range
     * @param newChapterIndex [Int] of the new chapter to display
     */
    fun setCurrentChapter(newChapterIndex: Int){
//        val chapters = displayedBook?.sampleChapters ?: return
//        if(newChapterIndex >= 0 && newChapterIndex < chapters.size){
//            currentChapterIndex = newChapterIndex
//        }
    }
    /**
     * Goes to the next chapter using an index value
     * Updates the currentChapterIndex by 1
     **/
    fun nextChapter(){
//        val chapters = displayedBook?.sampleChapters ?: return
//        if((currentChapterIndex + 1) < chapters.size){
//            currentChapterIndex ++
//        }
    }
    /**
     * Goes to previous chapter using an index value
     * Updates the currentChapterIndex by -1
     **/
    fun previousChapter(){
        if((currentChapterIndex - 1) >= 0){
            currentChapterIndex --
        }
    }

    /**
     * Calls the downloadBook function in a coroutine and sets the isDownloading and statusMessage values
     * @param url [String] of the book to download
     */
    fun downloadBookFromUrl(url: String) {
        // https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope
        // https://kotlinlang.org/docs/coroutine-context-and-dispatchers.html#dispatchers-and-threads
        viewModelScope.launch(Dispatchers.IO) {
            isDownloading.value = true
            val success = downloadBook(url)
            isDownloading.value = false
            if(!success) {
                statusMessageId.value = R.string.download_failed
            }
            else {
                statusMessageId.value = R.string.download_success
            }
            downloadSuccessful.value = success
        }
    }

    /**
     * Download a book using a url
     * @param url [String] of the book to download
     **/
    suspend fun downloadBook(url: String): Boolean {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/find.html
//        val bookData = bookData.find { it.url == url } ?: return false
//        val bookName = bookData.title
        // TODO: SET BOOK NAME PROPERLY WITH RES VALUES
        try {

            val bookName = "testbook"

            Log.d(TAG, "Starting download for: $url")
            val file = fileRepository!!.createFile(bookName, "${bookName}.zip")
            statusMessageId.value = R.string.downloading_files
            Log.d(TAG, "Saving to: ${file.absolutePath}")

            val success = fileRepository.downloadFile(url, file)
            Log.d(TAG, "Download ${if (success) "succeeded" else "failed"}")
            if(!success) return false

            UnzipUtils.unzip(file, fileRepository.getDownloadFolderPath(bookName))
            statusMessageId.value = R.string.unzipping
            Log.d(TAG, "Unzipped: $bookName")

            val folderPath = fileRepository.getDownloadFolderPath(bookName)
            val doc = BookParser.loadHtml(fileRepository.getDownloadFolderPath(bookName))
            if (doc != null) {
                Log.d(TAG, "Parsed title: ${doc.title()}")
                val parsed = BookParser.extractBookAndMetadata(doc, "$folderPath/pg46232-images.html")
                Log.d(TAG, "Book parsed successfully: ${parsed.title}")
                val cleaned = BookParser.cleanHtml(doc)
                val format = BookParser.detectChapterFormat(cleaned)
                val chapters = BookParser.extractChapters(cleaned, format)

                Log.d("BookParser", "Extracted ${chapters.size} chapters")
                chapters.forEach { ch ->
                    Log.d(
                        "BookParser",
                        "#${ch.chapterNumber} ${ch.title} (${ch.wordCount} words)"
                    )
                    Log.d("BookParser", "   Preview: ${ch.contentPreview}")
                }
            }

            val contents = fileRepository.listDirectoryContents(bookName)
            Log.d(TAG, "Contents: $contents")

            return true
        } catch(e: Exception) {
            return false
        }
    }

    /**
     * Setups the books on initialization
     */
    init{
        viewModelScope.launch {
            repository.allBooks.collect { books ->
                _allBooks.value = books
            }
        }
    }
}