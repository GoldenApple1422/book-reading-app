package com.example.mobile_dev_project.ui.data

import com.example.mobile_dev_project.R
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test

 class BookViewModelTest {

  private lateinit var viewModel: BookViewModel

  private fun setUpViewModel(): BookViewModel{
   val sampleBook = Book(
    title = "Sample Book Title",
    bookImageRes = R.drawable.tempbookimage,
    sampleChapters = listOf(
     "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
    ),
    lastAccessedAt = null
   )
   val mockViewModel = BookViewModel(listOf(sampleBook))
   return mockViewModel
  }
@Before
fun setUp(){
 viewModel = setUpViewModel()
}

@Test
 fun getDisplayedBook() {
  assertEquals(null, viewModel.displayedBook)
 }

@Test
 fun setDisplayedBook() {}

@Test
 fun getBooks() {}

@Test
 fun setBooks() {}

@Test
 fun getSearchText() {}

@Test
 fun setSearchText() {}

@Test
 fun getDownloadText() {}

@Test
 fun setDownloadText() {}

@Test
 fun getCurrentChapterIndex() {}

@Test
 fun setCurrentChapterIndex() {}

@Test
 fun testSetDisplayedBook() {}

@Test
 fun getDisplayedBookTitle() {}

@Test
 fun getCurrentChapter() {}

@Test
 fun setCurrentChapter() {}

@Test
 fun nextChapter() {}

@Test
 fun previousChapter() {}

@Test
 fun downloadBook() {}
}