package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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

class HomeScreenKtTest {
  val composeTestRule = createComposeRule()

  @Before
  fun setUpTest(){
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
       HomeScreen(bookViewModel = mockViewModel, navController = rememberNavController(), onToggleImmersive = {})
     }
   }
  }

  @Test
   fun homeScreen() {}

  @Test
   fun bookShelfTitle() {}

  @Test
   fun listLayout() {}

  @Test
   fun bookCard() {}

  @Test
   fun cardImage() {}

  @Test
   fun cardInformation() {}
}