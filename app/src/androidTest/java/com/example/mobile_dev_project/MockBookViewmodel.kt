package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.BookViewModel
import org.mockito.kotlin.mock

class MockBookViewModel : BookViewModel(
    mock(),
    mock()
) {
    var testSearchText: String = ""
    var testDisplayedBookTitle: String? = "Sample Book Title"

    override var searchText: String
        get() = testSearchText
        set(value) { testSearchText = value }

    override fun getDisplayedBookTitle(): String? = testDisplayedBookTitle

    override fun getCurrentChapter(): String = "Test Chapter"
    override fun getNumChapters(): Int = 5
}