//package com.example.mobile_dev_project.ui.screens
//
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.test.assertCountEquals
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextContains
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onChildren
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.performClick
//import com.example.mobile_dev_project.R
//import com.example.mobile_dev_project.data.model.Book
//import com.example.mobile_dev_project.ui.BookViewModel
//import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import java.time.LocalDateTime
//import org.junit.runner.RunWith
//import androidx.test.ext.junit.runners.AndroidJUnit4
//
//@RunWith(AndroidJUnit4::class)
//class TableOfContentsScreenKtTest {
//    @get: Rule
//    val composeTestRule = createComposeRule()
//
//    private lateinit var mockViewModel: BookViewModel
//    private val sampleBook = Book(
//        title = "Sample Book Title",
//        bookImageRes = R.drawable.tempbookimage,
//        sampleChapters = listOf(
//            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
//        ),
//        lastAccessedAt = LocalDateTime.now()
//    )
//
//    @Before
//    fun setUp() {
//        mockViewModel = BookViewModel(listOf(sampleBook))
//        composeTestRule.setContent {
//            MobileDevProjectTheme {
//                TableOfContentsScreen(
//                    modifier = Modifier,
//                    bookViewModel = mockViewModel,
//                    onChapterSelected = {},
//                    onToggleImmersive = {},
//                )
//            }
//        }
//    }
//
//    @Test
//    fun allElementsAreDisplayed() {
//        // Main sections and components are present and visible when book selected.
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCRoot").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("ToCHeader").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("ToCBookTitle").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("ToCLabelRow").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("ToCList").assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun tocListHasFiveChildren() {
//        // Layout structure: the ToC list contains  all of the book's chanpters.
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCList")
//            .onChildren()
//            .assertCountEquals(5)
//    }
//
//    @Test
//    fun chapterItemClickable() {
//        // Check chapters can are clickable.
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCListItem_0")
//            .assertExists()
//            .assertIsDisplayed()
//            .performClick()
//    }
//
//    @Test
//    fun noBookSelectedMessageDisplayedWhenNull() {
//        // Ensure ToCRoot is not displayed if no book is selected and warning shows.
//        composeTestRule.onNodeWithTag("NoBookSelectedMessage").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("ToCRoot").assertDoesNotExist()
//    }
//
//    @Test
//    fun immersiveToggleAreaCoversScreen() {
//        // Ensure immersive wrapper displays and is clickable.
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ImmersiveToggleArea")
//            .assertExists()
//            .assertIsDisplayed()
//            .performClick()
//    }
//
//    @Test
//    fun tocHeaderDisplaysBookTitle() {
//        // Check book title is displayed.
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCBookTitle")
//            .assertExists()
//            .assertIsDisplayed()
//            .assertTextContains(sampleBook.title)
//    }
//
//    @Test
//    fun rootHasTwoChildren() {
//        // Layout structure: immersive toggle area + main column
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCRoot")
//            .onChildren()
//            .assertCountEquals(2)
//    }
//
//    @Test
//    fun columnHasThreeChildren() {
//        // Layout structure: header + spacer + list
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCColumn")
//            .onChildren()
//            .assertCountEquals(3)
//    }
//
//    @Test
//    fun headerHasTwoChildren() {
//        // Layout structure: book title + screen label row
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCHeader")
//            .onChildren()
//            .assertCountEquals(2)
//    }
//
//    @Test
//    fun labelRowHasTwoChildren() {
//        // Layout structure: label + icon
//        mockViewModel.setDisplayedBook(sampleBook.title)
//        composeTestRule.onNodeWithTag("ToCLabelRow")
//            .onChildren()
//            .assertCountEquals(2)
//    }
//}