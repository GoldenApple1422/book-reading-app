//package com.example.mobile_dev_project.ui.screens
//
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.test.assertCountEquals
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextContains
//import androidx.compose.ui.test.hasParent
//import androidx.compose.ui.test.hasTestTag
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onChildren
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.navigation.compose.rememberNavController
//import androidx.test.ext.junit.runners.AndroidJUnit4
//import com.example.mobile_dev_project.R
//import com.example.mobile_dev_project.data.model.Book
//import com.example.mobile_dev_project.ui.BookViewModel
//import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import org.junit.runner.RunWith
//
//@RunWith(AndroidJUnit4::class)
//class HomeScreenKtTest {
//
//    @get: Rule
//    val composeTestRule = createComposeRule()
//    private val mockViewModel = setUpViewModel()
//
//    private fun setUpViewModel(): BookViewModel {
//        val sampleBook = Book(
//            title = "Sample Book Title",
//            bookImageRes = R.drawable.tempbookimage,
//            sampleChapters = listOf(
//                "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
//            ),
//            lastAccessedAt = null
//        )
//        val mockViewModel = BookViewModel(listOf(sampleBook))
//        return mockViewModel
//    }
//
//    @Before
//    fun setUp() {
//        composeTestRule.setContent {
//            MobileDevProjectTheme {
//                HomeScreen(
//                    modifier = Modifier,
//                    bookViewModel = mockViewModel,
//                    navController = rememberNavController(),
//                    onToggleImmersive = {})
//            }
//        }
//    }
//
//    @Test
//    fun homeScreenDisplayTest() {
//        //Testing if all elements of the main column are present, with the correct parent
//        composeTestRule.onNodeWithTag("homeScreenColumn", useUnmergedTree = true)
//            .assertExists()
//            .assertIsDisplayed()
//            .onChildren()
//            .assertCountEquals(6)
//
//        composeTestRule.onNode(
//            hasTestTag("applicationLogo") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//
//        composeTestRule.onNode(
//            hasTestTag("homeTitleText") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//
//        composeTestRule.onNode(
//            hasTestTag("appInformationText") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//
//        composeTestRule.onNode(
//            hasTestTag("homeDivider") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//        composeTestRule.onNode(
//            hasTestTag("bookShelfTitleRow") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//
//        composeTestRule.onNode(
//            hasTestTag("bookListColumn") and
//                    hasParent(hasTestTag("homeScreenColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun homeScreenTextValueTest() {
//        //Testing the text values for the main column
//        composeTestRule.onNodeWithTag("homeTitleText", useUnmergedTree = true)
//            .assertExists().assertIsDisplayed()
//            .assertTextContains("Home")
//
//        composeTestRule.onNodeWithTag(
//            "appInformationText",
//            useUnmergedTree = true
//        )
//            .assertExists().assertIsDisplayed()
//            .assertTextContains("Welcome to the Readroid App. Download books and enjoy reading!")
//    }
//
//    @Test
//    fun bookShelfTitleDisplayTest() {
//        //Testing the bookshelf title and icon
//        composeTestRule.onNodeWithTag("bookShelfTitleRow", useUnmergedTree = true)
//            .assertExists().assertIsDisplayed().onChildren().assertCountEquals(2)
//        composeTestRule.onNode(
//            hasTestTag("bookShelfTitleText") and
//                    hasParent(hasTestTag("bookShelfTitleRow")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().assertTextContains("Your Books")
//
//        composeTestRule.onNode(
//            hasTestTag("bookShelfArrowIcon") and
//                    hasParent(hasTestTag("bookShelfTitleRow")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun listLayoutDisplayTest() {
//        //Testing the list layout and its children
//        composeTestRule.onNodeWithTag("bookListColumn", useUnmergedTree = true)
//            .assertExists().assertIsDisplayed().onChildren().assertCountEquals(2)
//        composeTestRule.onNode(
//            hasTestTag("bookListCard") and
//                    hasParent(hasTestTag("bookListColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//        composeTestRule.onNode(
//            hasTestTag("bookListSpacer") and
//                    hasParent(hasTestTag("bookListColumn")),
//            useUnmergedTree = true
//        ).assertExists()
//    }
//
//    @Test
//    fun bookCardDisplayTest() {
//        //Testing the single book card
//        composeTestRule.onNodeWithTag("bookListCard", useUnmergedTree = true)
//            .assertExists().assertIsDisplayed().onChildren().assertCountEquals(1)
//
//        composeTestRule.onNode(
//            hasTestTag("bookCardRow") and
//                    hasParent(hasTestTag("bookListCard")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().onChildren().assertCountEquals(3)
//
//        composeTestRule.onNodeWithTag("bookCardSpacer", useUnmergedTree = true)
//            .assertExists()
//    }
//
//    @Test
//    fun cardImage() {
//        composeTestRule.onNode(
//            hasTestTag("bookCardImage") and
//                    hasParent(hasTestTag("bookCardRow")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun cardInformation() {
//        //Testing for the book title, chapter info, last access info
//        composeTestRule.onNode(
//            hasTestTag("bookCardInformationColumn") and
//                    hasParent(hasTestTag("bookCardRow")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().onChildren().assertCountEquals(3)
//
//        composeTestRule.onNode(
//            hasTestTag("bookCardTitleText") and
//                    hasParent(hasTestTag("bookCardInformationColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().assertTextContains("Sample Book Title")
//
//        composeTestRule.onNode(
//            hasTestTag("bookCardChapterNumberText") and
//                    hasParent(hasTestTag("bookCardInformationColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().assertTextContains("Number of Chapters: 5")
//
//        composeTestRule.onNode(
//            hasTestTag("bookCardLastAccessedTest") and
//                    hasParent(hasTestTag("bookCardInformationColumn")),
//            useUnmergedTree = true
//        ).assertExists().assertIsDisplayed().assertTextContains("Last read at: Not Read Yet")
//
//    }
//}