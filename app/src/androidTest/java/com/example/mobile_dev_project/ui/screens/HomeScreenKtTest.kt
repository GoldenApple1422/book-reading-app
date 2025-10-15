package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class HomeScreenKtTest {

  @get: Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp(){
   val sampleBook = Book(
    title = "Sample Book Title",
    bookImageRes = R.drawable.tempbookimage,
    sampleChapters = listOf(
     "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
    ),
    lastAccessedAt = LocalDateTime.now()
   )
   val mockViewModel = BookViewModel(listOf(sampleBook))
   composeTestRule.setContent{
     MobileDevProjectTheme {
       HomeScreen(modifier = Modifier, bookViewModel = mockViewModel, navController = rememberNavController(), onToggleImmersive = {})
     }
   }
  }

  @Test
   fun homeScreenDisplayTest() {
       composeTestRule.onNodeWithTag("homeScreenColumn", useUnmergedTree = true)
           .assertExists()
           .assertIsDisplayed()
           .onChildren()
           .assertCountEquals(5)

      composeTestRule.onNode(
          hasTestTag("homeTitleText") and
                  hasParent(hasTestTag("homeScreenColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()

      composeTestRule.onNode(
          hasTestTag("appInformationText") and
                  hasParent(hasTestTag("homeScreenColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()

      composeTestRule.onNode(
          hasTestTag("homeDivider") and
                  hasParent(hasTestTag("homeScreenColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()
      composeTestRule.onNode(
          hasTestTag("bookShelfTitleRow") and
                  hasParent(hasTestTag("homeScreenColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()

      composeTestRule.onNode(
          hasTestTag("bookListColumn") and
                  hasParent(hasTestTag("homeScreenColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()
   }

   @Test
   fun homeScreenTextValueTest(){
       composeTestRule.onNodeWithTag("homeTitleText", useUnmergedTree = true)
           .assertExists().assertIsDisplayed()
           .assertTextContains("Home")

       composeTestRule.onNodeWithTag("appInformationText",
           useUnmergedTree = true)
           .assertExists().assertIsDisplayed()
           .assertTextContains("Welcome to the Readroid App. Download books and enjoy reading!")
   }

  @Test
   fun bookShelfTitleDisplayTest() {
       composeTestRule.onNodeWithTag("bookShelfTitleRow", useUnmergedTree = true)
           .assertExists().assertIsDisplayed().onChildren().assertCountEquals(2)
      composeTestRule.onNode(
          hasTestTag("bookShelfTitleText") and
                  hasParent(hasTestTag("bookShelfTitleRow")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed().assertTextContains("Your Books")

      composeTestRule.onNode(
          hasTestTag("bookShelfArrowIcon") and
                  hasParent(hasTestTag("bookShelfTitleRow")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()
   }

  @Test
   fun listLayoutDisplayTest() {
      composeTestRule.onNodeWithTag("bookListColumn", useUnmergedTree = true)
          .assertExists().assertIsDisplayed().onChildren().assertCountEquals(2)
      composeTestRule.onNode(
          hasTestTag("bookListCard") and
                  hasParent(hasTestTag("bookListColumn")),
          useUnmergedTree = true
      ).assertExists().assertIsDisplayed()
      composeTestRule.onNode(
          hasTestTag("bookListSpacer") and
                  hasParent(hasTestTag("bookListColumn")),
          useUnmergedTree = true
      ).assertExists()
   }

  @Test
   fun bookCard() {}

  @Test
   fun cardImage() {}

  @Test
   fun cardInformation() {}
}