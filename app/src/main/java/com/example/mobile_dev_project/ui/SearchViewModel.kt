package com.example.mobile_dev_project.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {
    // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/mutable-map-of.html
    var searchResults by mutableStateOf(mutableMapOf<Chapter, List<String>>())

    /**
     * Searches for the query in the chapters
     * @param chapters The chapters to search in
     * @param query The query to search for
     */
    fun search(chapters: List<Chapter>, query: String) {
        searchResults = searchRepository.searchBook(chapters, query)
    }

}