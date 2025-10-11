package com.example.mobile_dev_project.ui.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import java.time.LocalDateTime

class BookViewModel (baseBooks: List<Book>): ViewModel() {
    var displayedBook by mutableStateOf<Book?>(null)
    var books = mutableStateListOf<Book>()
    var searchText by mutableStateOf<String>("")
    var currentChapterIndex by mutableIntStateOf(0)

/**
 * Find the book using title
 * Update displayed books last accessed
 **/
    fun setDisplayedBook(bookTitle: String){
        val book = books.firstOrNull{it.title == bookTitle}
        if (book != null) {
            book.lastAccessedAt = LocalDateTime.now()
            displayedBook = book
        }else {
            displayedBook = null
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