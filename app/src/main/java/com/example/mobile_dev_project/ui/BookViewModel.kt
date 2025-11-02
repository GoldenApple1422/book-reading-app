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
import java.io.File
import java.util.Date
import java.util.Locale
import java.util.logging.SimpleFormatter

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
        // TODO: Refactor this monolithic method into helpers
        try {
            statusMessageId.value = R.string.downloading_files
            Log.d(TAG, "Starting download for: $url")

            // Create work directory
            val work = fileRepository.createWorkDir()
            val originalDir = File(work, "original").apply { mkdirs() }
            val imagesDir = File(work, "images").apply { mkdirs() }

            // Download ZIP into work/original and unzip there
            val zipFile = File(originalDir, "payload.zip")
            Log.d(TAG, "Saving to: ${zipFile.absolutePath}")

            val success = fileRepository.downloadFile(url, zipFile)
            Log.d(TAG, "Download ${if (success) "succeeded" else "failed"}")
            if (!success) {
                work.deleteRecursively()
                return false
            }

            // Unzip file
            statusMessageId.value = R.string.unzipping
            UnzipUtils.unzip(zipFile, originalDir.absolutePath)
            Log.d(TAG, "Unzipped into: ${originalDir.absolutePath}")

            // Parse HTML
            val loaded = BookParser.loadHtml(originalDir.absolutePath)
            if (loaded == null) {
                Log.e(TAG, "No HTML found to parse")
                work.deleteRecursively()
                return false
            }

            // Extract metadata + chapters
            val parsed = BookParser.extractBookAndMetadata(loaded.doc, loaded.htmlFilePath)
            val cleaned = BookParser.cleanHtml(loaded.doc)
            val format = BookParser.detectChapterFormat(cleaned)
            val chapters = BookParser.extractChapters(cleaned, format)

            Log.d(TAG, "Extracted ${chapters.size} chapters for '${parsed.title}'")

            // Copy the images over
            val sourceImagesDir = File(originalDir, "images")
            if (sourceImagesDir.exists()) {
                sourceImagesDir.walkTopDown()
                    .filter { it.isFile }
                    .forEach { src -> fileRepository.copyInto(src, imagesDir) }
            } else {
                Log.w(TAG, "No images directory found at: ${sourceImagesDir.absolutePath}")
            }

            // Write chapters to work directory root
            chapters.forEachIndexed { i, ch ->
                val fileName = "chapter${i + 1}.html"
                fileRepository.writeTextToFile(
                    File(work, fileName),
                    ch.html
                )
            }

            // Delete the original directory
            if (originalDir.exists()) {
                val deleted = originalDir.deleteRecursively()
                Log.d(TAG, "Deleted originalDir: $deleted")
            }

            // Create the final directory name and finalize
            val name = fileRepository.createSafeFileName(parsed.title)
            val id = fileRepository.createShortId()
            val finalName = "${name}-${id}"
            val finalDir = fileRepository.finalizeWorkDir(work, finalName)
            Log.d(TAG, "Finalized book at: ${finalDir.absolutePath}")

            // Add htmlPath to the ParsedChapters
            // TODO: Maybe this should be based on the chapter number?
            // Need to fix the 4 non-chapters issue first
            val chaptersWithPath = chapters.mapIndexed { i, chapter ->
                val fileName = "chapter${i + 1}.html"
                chapter.copy(htmlPath = File(finalDir, fileName).absolutePath)
            }

            // Update the book filePath attribute
            val parsedWithPath = parsed.copy(filePath = finalDir.absolutePath)

            // Save to Room Database
            val newId = repository.saveParsedBook(parsedWithPath, chaptersWithPath)
            Log.d(TAG, "Saved book #$newId to DB")

            statusMessageId.value = R.string.download_success
            return true
        } catch (e: Exception) {
            Log.e(TAG, "downloadBook failed", e)
            try {
                fileRepository.cleanupWorkDirs()
            } catch (_: Exception) {
                // Eat exception to prevent it from bubbling up
            }
            statusMessageId.value = R.string.download_failed
            return false
        } finally {
            fileRepository.cleanupWorkDirs()
        }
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