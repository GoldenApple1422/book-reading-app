package com.example.mobile_dev_project.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltViewModel
open class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
    var isClearing by mutableStateOf(false)
    var selectedSnippetIdx: Int? = null
    // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/mutable-map-of.html
    var searchResults by mutableStateOf(mutableMapOf<Chapter, List<String>>())

    /**
     * Searches for the query in the chapters
     * @param chapters The chapters to search in
     * @param query The query to search for
     */
    fun search(chapters: List<Chapter>, query: String) {
        isLoading = true
        searchResults.clear()

        viewModelScope.launch(Dispatchers.IO) {
            searchResults = searchRepository.searchBook(chapters, query)
            isLoading = false
        }
    }

    /**
     * Clears the search results and selected snippet index
     */
    fun clear() {
        isClearing = true

        viewModelScope.launch(Dispatchers.IO) {
            searchResults.clear()
            selectedSnippetIdx = null
            isClearing = false
        }
    }

}