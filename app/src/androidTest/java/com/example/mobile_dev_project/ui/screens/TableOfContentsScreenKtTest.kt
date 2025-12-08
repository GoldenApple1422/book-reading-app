package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MockBookViewModel

@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    private lateinit var mockViewModel: BookViewModel


    @Before
    fun setUp() {
        mockViewModel = MockBookViewModel()
        composeTestRule.setContent {
            MobileDevProjectTheme {
                TableOfContentsScreen(
                    modifier = Modifier,
                    bookViewModel = mockViewModel,
                    onChapterSelected = {},
                    onToggleImmersive = {},
                )
            }
        }
    }

    @Test
    fun allElementsAreDisplayed() {
        // Main sections and components are present and visible when book selected.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCRoot").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCHeader").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCBookTitle").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCLabelRow").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCList").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCAuthorText").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCLanguageText").assertExists().assertIsDisplayed()

    }

    @Test
    fun tocListHasThreeChildren() {
        // Layout structure: the ToC list contains  all of the book's chanpters.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCList")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun chapterItemClickable() {
        // Check chapters can are clickable.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCListItem_0")
            .assertExists()
            .assertIsDisplayed()
            .performClick()
    }

    @Test
    fun noBookSelectedMessageDisplayedWhenNull() {
        // Ensure ToCRoot is not displayed if no book is selected and warning shows.
        composeTestRule.onNodeWithTag("NoBookSelectedMessage").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCRoot").assertDoesNotExist()
    }

    @Test
    fun immersiveToggleAreaCoversScreen() {
        // Ensure immersive wrapper displays and is clickable.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ImmersiveToggleArea")
            .assertExists()
            .assertIsDisplayed()
            .performClick()
    }

    @Test
    fun tocHeaderDisplaysBookTitle() {
        // Check book title is displayed.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCBookTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextContains("Mock Book")
    }
    @Test
    fun tocHeaderDisplaysBookDescription() {
        // Check book title is displayed.
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCAuthorText")
            .assertExists()
            .assertIsDisplayed()
            .assertTextContains("Test Author")
        composeTestRule.onNodeWithTag("ToCLanguageText")
            .assertExists()
            .assertIsDisplayed()
            .assertTextContains("EN")
    }

    @Test
    fun rootHasTwoChildren() {
        // Layout structure: immersive toggle area + main column
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCRoot")
            .onChildren()
            .assertCountEquals(2)
    }

    @Test
    fun columnHasThreeChildren() {
        // Layout structure: header + spacer + list
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCColumn")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun headerHasThreeChildren() {
        // Layout structure: book title + screen label row
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCHeader")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun labelRowHasTwoChildren() {
        // Layout structure: label + icon
        mockViewModel.setDisplayedBook(1)
        composeTestRule.onNodeWithTag("ToCLabelRow")
            .onChildren()
            .assertCountEquals(2)
    }
}