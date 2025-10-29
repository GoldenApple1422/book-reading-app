package com.example.mobile_dev_project.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.ui.data.Book
import java.time.LocalDateTime

/**
 * View model to handle states
 * @param baseBooks A [List] of [String] that holds our current sample of books
 */
class BookViewModel (baseBooks: List<Book>): ViewModel() {
    /**
     * State Values
     */
    var displayedBook by mutableStateOf<Book?>(null)
    var books = mutableStateListOf<Book>()
    var searchText by mutableStateOf<String>("")
    var downloadText by mutableStateOf("")
    var currentChapterIndex by mutableIntStateOf(0)

    /**
     * Find the book using title
     * Update displayed books last accessed
     * @param bookTitle A [String] of the book title you want to display
     **/
    fun setDisplayedBook(bookTitle: String){
        currentChapterIndex = 0
        searchText = ""
        downloadText = ""
        val book = books.firstOrNull{it.title == bookTitle}
        if (book != null) {
            book.lastAccessedAt = LocalDateTime.now()
            displayedBook = book
        }else {
            displayedBook = null
        }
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
        return displayedBook?.sampleChapters?.get(currentChapterIndex)
    }

    /**
     * Sets the current chapter using an index
     * Validates the index to be in chapter size range
     * @param newChapterIndex [Int] of the new chapter to display
     */
    fun setCurrentChapter(newChapterIndex: Int){
        val chapters = displayedBook?.sampleChapters ?: return
        if(newChapterIndex >= 0 && newChapterIndex < chapters.size){
            currentChapterIndex = newChapterIndex
        }
    }
    /**
     * Goes to the next chapter using an index value
     * Updates the currentChapterIndex by 1
     **/
    fun nextChapter(){
        val chapters = displayedBook?.sampleChapters ?: return
        if((currentChapterIndex + 1) < chapters.size){
            currentChapterIndex ++
        }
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
     * TODO: Adds a book using url
     **/
    fun downloadBook(url: String){

    }

    /**
     * Setups the books on initialization
     */
    init{
        for(book in baseBooks){
            books.add(book)
        }
    }
}