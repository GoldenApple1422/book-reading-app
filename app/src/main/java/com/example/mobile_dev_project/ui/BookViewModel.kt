package com.example.mobile_dev_project.ui

import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringArrayResource
import kotlin.math.max
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.model.Metadata
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.util.BookParser
import com.example.mobile_dev_project.data.util.ParsedBook
import com.example.mobile_dev_project.data.util.ParsedChapter
import com.example.mobile_dev_project.data.util.UnzipUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import java.io.File
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.math.min

private const val TAG = "BookViewModel"

/**
 * View model to handle states
 * @param baseBooks A [List] of [String] that holds our current sample of books
 * @param fileRepository A [FileRepository] that handles file operations
 */
@HiltViewModel
open class BookViewModel @Inject constructor(
    private val repository: BookRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
    val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

    private val _displayedBook = MutableStateFlow<Book?>(null)
    open var displayedBook: StateFlow<Book?> = _displayedBook.asStateFlow()


    private val _allChapters = MutableStateFlow<List<Chapter>>(emptyList())
    open val allChapters: StateFlow<List<Chapter>> = _allChapters.asStateFlow()


    private val _allMetaData = MutableStateFlow<Map<Int, List<Metadata>>>(emptyMap())
    val allMetadata: StateFlow<Map<Int, List<Metadata>>> = _allMetaData.asStateFlow()

    var books = mutableStateListOf<Book>()
    open var searchText by mutableStateOf<String>("")
    var downloadText by mutableStateOf("")
    var currentChapterIndex by mutableIntStateOf(0)

    // https://stackoverflow.com/questions/77705334/observing-a-variables-state-within-a-viewmodel
    open val isDownloading = MutableStateFlow(false)
    open val statusMessageId = MutableStateFlow<Int?>(null)
    val downloadSuccessful = MutableStateFlow(false)

    private val _chapterSizes = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val chapterSizes: StateFlow<Map<Int, Int>> = _chapterSizes.asStateFlow()

    var ttsMenuExpanded = mutableStateOf(false)
    var ttsPlaying = mutableStateOf(false)
    var ttsPaused = mutableStateOf(false)
    var rateSlider = mutableFloatStateOf(0f)
    var pitchSlider = mutableFloatStateOf(0f)

    /**
     * Sets the read position for a chapter
     * @param posY [Int] of the y position to set
     */
    fun setReadPos(posY: Int){
        val currentChapters = _allChapters.value.toMutableList()
        val chapter = currentChapters[currentChapterIndex]

        // Update scroll position directly
        chapter.lastReadPos = posY

        // Emit updated list to trigger UI recomposition
        _allChapters.value = currentChapters

        Log.d(TAG, "setReadPos: updated chapter ${currentChapterIndex+1} to pos $posY")
    }

    /**
     * Saves the read position for a chapter to the database
     */
    fun persistReadPos(){
        val chapter = _allChapters.value.getOrNull(currentChapterIndex) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updateChapter(chapter)
                Log.d(TAG, "Persisted chapter ${chapter.chapterNumber} scroll position = ${chapter.lastReadPos}")
            } catch (e: Exception) {
                Log.e(TAG, "Error saving chapter scroll position", e)
            }
        }
    }

    /**
     * Gets the scroll position for a chapter
     * @return [Int] of the scroll position
     */
    fun getScrollPosition(): Int? {
        return _allChapters.value[currentChapterIndex].lastReadPos
    }

    /**
     * Find the book using id
     * Update displayed books last accessed
     * @param bookId A [Int] of the book id you want to display
     **/
    open fun setDisplayedBook(bookId: Int) {
        currentChapterIndex = 0
        searchText = ""
        downloadText = ""
        viewModelScope.launch {
            val book = repository.findBookById(bookId).first()
            _displayedBook.value = book
            Log.d(TAG, "Loaded displayed book: ${book?.title}")
            book?.let {
                it.lastAccessed = LocalDateTime.now()
                repository.updateBook(it)
            }

            val chapters = repository.findChapters(bookId).first()
            _allChapters.value = chapters
            Log.d(TAG, "Loaded ${chapters.size} chapters for bookId $bookId")
        }
    }

    /**
     * Returns the current books title
     * @return [String] of the displayed book
     */
    open fun getDisplayedBookTitle(): String? {
        return _displayedBook.value?.title
    }

    /**
     * Returns the current books chapter content
     * Uses currentChapterIndex [Int]
     * @return [String] of the current chapter
     */
    open fun getCurrentChapter(): String {
        return _allChapters.value[currentChapterIndex].htmlPath
    }

    fun getCurrentChapterTitle(): String {
        return _allChapters.value[currentChapterIndex].title
    }

    /**
     * Returns the chapter at the given index
     * @param index [Int] of the chapter to return
     * @return [String] of the chapter
     */
    fun getChapterByIndex(index: Int): String {
        return _allChapters.value[index].htmlPath
    }

    /**
     * Returns the current chapter number
     * @return [Int] of the current chapter
     */
    fun getCurrentChapterNum(): Int {
        return currentChapterIndex + 1
    }

    /**
     * Sets the current chapter using an index
     * Validates the index to be in chapter size range
     * @param newChapterIndex [Int] of the new chapter to display
     */
    fun setCurrentChapter(newChapterIndex: Int) {
        if (newChapterIndex >= 0 && newChapterIndex < _allChapters.value.size) {
            currentChapterIndex = newChapterIndex
        }
    }

    /**
     * Returns the number of chapters in the displayed book
     * @return [Int] of the number of chapters
     */
    open fun getNumChapters(): Int {
        return _allChapters.value.size
    }

    /**
     * Goes to the next chapter using an index value
     * Updates the currentChapterIndex by 1
     **/
    fun nextChapter() {
        if ((currentChapterIndex + 1) < _allChapters.value.size) {
            currentChapterIndex++
        }
    }

    /**
     * Goes to previous chapter using an index value
     * Updates the currentChapterIndex by -1
     **/
    fun previousChapter() {
        if ((currentChapterIndex - 1) >= 0) {
            currentChapterIndex--
        }
    }

    /**
     * Calls the downloadBook function in a coroutine and sets the isDownloading and statusMessage values
     * @param url [String] of the book to download
     */
    open fun downloadBookFromUrl(url: String) {
        // https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope
        // https://kotlinlang.org/docs/coroutine-context-and-dispatchers.html#dispatchers-and-threads
        viewModelScope.launch(Dispatchers.IO) {
            isDownloading.value = true
            val success = downloadBook(url)
            isDownloading.value = false
            downloadSuccessful.value = success
        }
    }

    /**
     * Download a book using a url
     * @param url [String] of the book to download
     **/
    suspend fun downloadBook(url: String): Boolean {
        statusMessageId.value = R.string.downloading_files
        Log.d(TAG, "Starting download for: $url")

        try {
            // Prepare work directory and download/unzip
            val (work, originalDir, imagesDir) = prepareWorkDirs()
            if (!downloadAndUnzipBook(url, originalDir)) {
                handleDownloadFailure(work)
                return false
            }

            // Load HTML and parse
            statusMessageId.value = R.string.parsing
            val loaded = BookParser.loadHtml(originalDir.absolutePath)
                ?: return handleDownloadFailure(work)

            // Extract metadata + chapters
            val parsed = BookParser.extractBookAndMetadata(loaded.doc, loaded.htmlFilePath)

            // Check if book already exists
            if (checkBookTitleExists(parsed.title)) {
                Log.i(TAG, "Book with title '${parsed.title}' already exists. Skipping download.")
                work.deleteRecursively()
                statusMessageId.value = R.string.book_already_exists
                return false
            }

            val cleaned = BookParser.cleanHtml(loaded.doc)
            val format = BookParser.detectChapterFormat(cleaned)
            val chapters = BookParser.extractChapters(cleaned, format)

            // Copy the images over and write chapter fils
            Log.d(TAG, "Extracted ${chapters.size} chapters for '${parsed.title}'")
            copyImages(originalDir, imagesDir)
            writeChaptersToFiles(work, chapters)

            originalDir.deleteRecursively()

            // Create the final directory name and finalize
            val finalDir = finalizeBookDir(work, parsed.title)
            Log.d(TAG, "Finalized book at: ${finalDir.absolutePath}")

            // Save the chapter file paths to chapters
            val chaptersWithPath = chapters.mapIndexed { i, chapter ->
                val fileName = "chapter${i + 1}.html"
                chapter.copy(htmlPath = File(finalDir, fileName).absolutePath)
            }

            // Save the book file path to book
            val parsedWithPath = parsed.copy(filePath = finalDir.absolutePath)

            // Save to the database
            statusMessageId.value = R.string.populating
            val newId = saveBookToDatabase(parsedWithPath, chaptersWithPath)
            Log.d(TAG, "Saved book #$newId to DB")

            statusMessageId.value = R.string.download_success
            return true
        } catch (e: Exception) {
            Log.e(TAG, "downloadBook failed", e)
            statusMessageId.value = R.string.download_failed
            return false
        } finally {
            fileRepository.cleanupWorkDirs()
        }
    }

    /**
     * Checks if the book with the title exists in the database already.
     *
     * @param title The book title to check.
     * @return True if the book title exists; false otherwise.
     */
    private suspend fun checkBookTitleExists(title: String): Boolean {
        return repository.findBookByTitle(title)
            .firstOrNull()
            .orEmpty()
            .isNotEmpty()
    }

    /**
     * Prepares the working directories required for downloading and processing the book.
     *
     * @return A [Triple] containing the work directory, the original subdirectory, and the images subdirectory.
     */
    private fun prepareWorkDirs(): Triple<File, File, File> {
        val work = fileRepository.createWorkDir()
        val originalDir = File(work, "original").apply { mkdirs() }
        val imagesDir = File(work, "images").apply { mkdirs() }
        return Triple(work, originalDir, imagesDir)
    }

    /**
     * Downloads a ZIP file from the specified URL and unzips it into the given original directory.
     *
     * @param url The URL of the book ZIP file to download.
     * @param originalDir The directory where the ZIP file will be saved and unzipped.
     * @return True if the download and unzip succeeded; false otherwise.
     */
    private suspend fun downloadAndUnzipBook(url: String, originalDir: File): Boolean {
        val zipFile = File(originalDir, "payload.zip")
        val success = fileRepository.downloadFile(url, zipFile)
        if (!success) return false
        statusMessageId.value = R.string.unzipping
        UnzipUtils.unzip(zipFile, originalDir.absolutePath)
        return true
    }

    /**
     * Copies image files from the 'images' subdirectory within the original
     * directory to the destination images directory.
     *
     * @param originalDir The directory containing the unzipped original content.
     * @param imagesDir The target directory where image files should be copied.
     */
    private fun copyImages(originalDir: File, imagesDir: File) {
        val sourceImagesDir = File(originalDir, "images")
        if (sourceImagesDir.exists()) {
            sourceImagesDir.walkTopDown()
                .filter { it.isFile }
                .forEach { src -> fileRepository.copyInto(src, imagesDir) }
        } else {
            Log.w(TAG, "No images directory found at: ${sourceImagesDir.absolutePath}")
        }
    }

    /**
     * Writes each chapter's HTML content into separate files within the work directory.
     *
     * @param work The directory to write chapter files in.
     * @param chapters List of parsed chapters to be written.
     */
    private fun writeChaptersToFiles(work: File, chapters: List<ParsedChapter>) {
        chapters.forEachIndexed { i, ch ->
            val fileName = "chapter${i + 1}.html"
            fileRepository.writeTextToFile(File(work, fileName), ch.html)
        }
    }

    /**
     * Finalizes the book directory by creating a safe directory name based on the book title,
     * appending a short unique ID, and moving the working directory to the final location.
     *
     * @param work The current working directory containing book files.
     * @param title The title of the book, used for the directory name.
     * @return The finalized book directory as a [File] object.
     */
    private fun finalizeBookDir(work: File, title: String): File {
        val name = fileRepository.createSafeFileName(title)
        val id = fileRepository.createShortId()
        val finalName = "$name-$id"
        return fileRepository.finalizeWorkDir(work, finalName)
    }

    /**
     * Saves the parsed book metadata along with its chapters to the database.
     *
     * @param parsed The parsed book metadata.
     * @param chapters The list of parsed chapters.
     * @return The ID of the newly saved book record.
     */
    private suspend fun saveBookToDatabase(parsed: ParsedBook, chapters: List<ParsedChapter>): Int {
        return repository.saveParsedBook(parsed, chapters)
    }

    /**
     * Handles failures during the download or processing by deleting the working directory,
     * setting the status message to failed, and returning false to indicate failure.
     *
     * @param work The working directory to be cleaned up.
     * @return Always returns false to indicate failure.
     */
    private fun handleDownloadFailure(work: File): Boolean {
        work.deleteRecursively()
        statusMessageId.value = R.string.download_failed
        return false
    }


    val storedSizes = mutableMapOf<Int, Int>()
    val storedMeta = mutableMapOf<Int, List<Metadata>>()

    /**
     * Setups the books on initialization
     * Also setups the size of chapters per book
     */
    init {
        viewModelScope.launch {
            repository.allBooks.collect { books ->
                Log.d(TAG, "Eagerly loaded allBooks count: ${books.size}")
                _allBooks.value = books
            }
        }
    }
    open fun getChapterSize(bookId: Int): StateFlow<Int>{
        val stored = storedSizes[bookId]
        if(stored != null){
            return MutableStateFlow(stored)
        }else{
            val sizeFlow = MutableStateFlow(0)
            viewModelScope.launch {
                val size = repository.getChaptersSize(bookId)
                storedSizes[bookId] = size
                sizeFlow.value = size
                _chapterSizes.value = storedSizes.toMap()
            }
            return sizeFlow
        }
    }
    open fun getMetadata(bookId: Int): StateFlow<List<Metadata>> {
        val stored = storedMeta[bookId]
        if (stored != null) {
            return MutableStateFlow(stored)
        } else {
            val metadataFlow = MutableStateFlow<List<Metadata>>(emptyList())
            viewModelScope.launch {
                val meta = repository.findMetadata(bookId)
                storedMeta[bookId] = meta
                metadataFlow.value = meta
                _allMetaData.value = storedMeta.toMap()
            }
            return metadataFlow
        }
    }

    /**
     * Downloads the 3 initial books
     * If the books are in the db, do nothing
     * @param bookUrls The URLs of the books to download
     */
    open fun downloadInitialBooks(bookUrls: Array<String>) {
        // https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope
        viewModelScope.launch(Dispatchers.IO) {
            val existingBooks = repository.allBooks.first() // get DB state once
            if (existingBooks.isNotEmpty()) {
                Log.d(TAG, "Books already exist (${existingBooks.size}), skipping initial download.")
                // https://stackoverflow.com/questions/40160489/kotlin-whats-does-return-mean
                return@launch
            }

            Log.d(TAG, "Starting initial downloads (${bookUrls.size})")
            for (url in bookUrls) {
                downloadBookFromUrl(url)
            }

            Log.d(TAG, "Finished downloading initial books")
        }
    }

    /**
     * Searches in the chapters of the displayed book to retrieves substrings containing the search query
     * @return A map of chapters to the results of the search query
     */
    fun searchBook(): Map<Chapter, List<String>> {
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/mutable-map-of.html
        val substringsMap = mutableMapOf<Chapter, List<String>>()
        for(chapter in _allChapters.value) {
            // https://developer.android.com/reference/java/io/File
            val file = File(chapter.htmlPath)
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io/read-text.html
            val htmlContent = file.readText()
            val textContent = Jsoup.parse(htmlContent).text()
            val chapterIndices = getSearchResults(textContent)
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
     * @param textContent The HTML Text content to search in
     * @return A list of Strings, where each String is the substring featuring the search query
     */
    private fun getSearchResults(textContent: String): List<String> {
        val substrings = mutableListOf<String>()
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/trim.html
        val query = searchText.trim()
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
            index = textContent.indexOf(searchText, index + 1, ignoreCase = false)
        }
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/to-list.html
        return substrings.toList()
    }
}