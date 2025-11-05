//package com.example.mobile_dev_project.ui.screens
//
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.test.assertCountEquals
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextEquals
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onChildren
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.performClick
//import androidx.compose.ui.test.performTouchInput
//import androidx.compose.ui.test.swipeLeft
//import com.example.mobile_dev_project.R
//import com.example.mobile_dev_project.data.model.Book
//import com.example.mobile_dev_project.ui.BookViewModel
//import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import org.junit.Assert.assertTrue
//import java.time.LocalDateTime
//import org.junit.runner.RunWith
//import androidx.test.ext.junit.runners.AndroidJUnit4
//
//@RunWith(AndroidJUnit4::class)
//class ReadingScreenKtTest {
//
//    @get: Rule
//    val composeTestRule = createComposeRule()
//
//    private var testImmersive = false
//    // Taken from lecture week 9 slides
//    private lateinit var mockViewModel: BookViewModel
//
//    @Before
//    fun setUP() {
//        composeTestRule.setContent {
//
//            val sampleBook = Book(
//                title = "Sample Book Title",
//                bookImageRes = R.drawable.tempbookimage,
//                sampleChapters = listOf(
//                    "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
//                ),
//                lastAccessedAt = LocalDateTime.now()
//            )
//
//            mockViewModel = BookViewModel(listOf(sampleBook))
//            mockViewModel.setDisplayedBook("Sample Book Title")
//            MobileDevProjectTheme {
//                ReadingScreen(
//                    bookViewModel = mockViewModel,
//                    onToggleImmersive = { testImmersive = true },
//                    modifier = Modifier
//                )
//            }
//        }
//    }
//
//    @Test
//    fun allElementsAreDisplayed() {
//        /*
//        Using unmergedTree because without it, all the tests would automatically fail
//        Since some nodes may merge together in a merged semantic tree, I test the unmerged tree to avoid testing hidden nodes
//        https://mfallahpour.medium.com/some-notes-regarding-writing-ui-tests-for-jetpack-compose-layouts-efb13066bb3d
//        'Passing ‘true’ to ‘useUnmergedTree’ Argument' section of the article
//        * */
//        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("infoRow", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("bookChapter", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("bookTextPager", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("bookTextSection", useUnmergedTree = true).assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("bookText", useUnmergedTree = true).assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun mainColumnHasTwoChildren() {
//        // The main column has the BookInfoBar and BookTextSection composables as children
//        composeTestRule
//            .onNodeWithTag("mainColumn", useUnmergedTree = true)
//            .onChildren()
//            .assertCountEquals(2)
//    }
//    @Test
//    fun infoRowHasTwoChildren() {
//        // The info row in the BookInfoBar composable has the book title and chapter text composables as children
//        composeTestRule
//            .onNodeWithTag("infoRow", useUnmergedTree = true)
//            .onChildren()
//            .assertCountEquals(2)
//    }
//
//    @Test
//    fun bookTextPagerHasOneChild() {
//        // The bookTextPager in the BookTextSection composable has the bookTextSection column composable as a child
//        composeTestRule
//            .onNodeWithTag("bookTextPager", useUnmergedTree = true)
//            .onChildren()
//            .assertCountEquals(1)
//    }
//    @Test
//    fun bookTextSectionHasOneChild() {
//        // The bookTextSection column composable in the BookTextSection composable has the text composable as a child
//        composeTestRule
//            .onNodeWithTag("bookTextSection", useUnmergedTree = true)
//            .onChildren()
//            .assertCountEquals(1)
//    }
//
//    @Test
//    fun bookTitleHasCorrectText() {
//        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertTextEquals("Sample Book Title")
//    }
//
//    @Test
//    fun bookChapterHasCorrectText() {
//        composeTestRule.onNodeWithTag("bookChapter", useUnmergedTree = true).assertExists().assertTextEquals("Chapter 1")
//    }
//
//    @Test
//    fun bookTextHasCorrectText() {
//        val placeholderText = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum."
//        composeTestRule.onNodeWithTag("bookText", useUnmergedTree = true).assertExists().assertTextEquals(placeholderText)
//    }
//
//    @Test
//    fun mainColumnClickFiresToggleImmersive() {
//        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).performClick()
//        // https://kotlinlang.org/api/core/kotlin-test/kotlin.test/assert-true.html
//        assertTrue(testImmersive)
//        testImmersive = false
//    }
//
//    @Test
//    fun swipingChangesChapter() {
//        // https://stackoverflow.com/questions/70307655/android-compose-unit-testing-toggle-a-switch
//        // Last answer showed perform gesture, but android studio recommended performTouchInput since performGesture is deprecated
//        // https://composables.com/docs/androidx.compose.ui/ui-test/functions/performTouchInput
//        // Expecting the chapter to be set to 1
//        val expectedChapter = "Chapter 2"
//        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().performTouchInput { swipeLeft() }
//        assertTrue(mockViewModel.getCurrentChapter() == expectedChapter)
//    }
//
//}