package com.example.mobile_dev_project.ui.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BookViewModel (baseBooks: List<Book>): ViewModel() {
    var displayedBook by mutableStateOf<Book?>(null)
    var books = mutableStateListOf<Book>()
    var searchText by mutableStateOf<String>("")
    var downloadText by mutableStateOf("")
    var currentChapterIndex by mutableIntStateOf(0)

    /**
     * Find the book using title
     * Update displayed books last accessed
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

    fun getDisplayedBookTitle(): String? {
        return displayedBook?.title
    }


    fun getCurrentChapter(): String?{
        return displayedBook?.sampleChapters?.get(currentChapterIndex)
    }
    fun setCurrentChapter(newChapterIndex: Int){
        val chapters = displayedBook?.sampleChapters ?: return
        if(newChapterIndex >= 0 && newChapterIndex < chapters.size){
            currentChapterIndex = newChapterIndex
        }
    }
    /**
     * Goes to the next chapter using an index value
     **/
    fun nextChapter(){
        val chapters = displayedBook?.sampleChapters ?: return
        if((currentChapterIndex + 1) < chapters.size){
            currentChapterIndex ++
        }
    }
    /**
     * Goes to previous chapter using an index value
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
    init{
        for(book in baseBooks){
            books.add(book)
        }
    }
}