package com.example.mobile_dev_project.ui.data

import com.example.mobile_dev_project.R
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test

 class BookViewModelTest {

  private lateinit var viewModel: BookViewModel
  private lateinit var sampleBooks: List<Book>

@Before
fun setUp(){
 sampleBooks = listOf(
  Book(
   title="Book 1",
   bookImageRes = 1,
   sampleChapters = listOf("Chapter 1", "Chapter 2", "Chapter 3"),
   lastAccessedAt = null
  ),
  Book(
   title="Book 2",
   bookImageRes = 1,
   sampleChapters = listOf("Chapter 1", "Chapter 2", "Chapter 3"),
   lastAccessedAt = null
  )
 )
 viewModel = BookViewModel(sampleBooks)
}

@Test
 fun getDisplayedBook() {
  assertEquals(null, viewModel.displayedBook)
 }

@Test
 fun setDisplayedBook() {
  viewModel.setDisplayedBook()
 }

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