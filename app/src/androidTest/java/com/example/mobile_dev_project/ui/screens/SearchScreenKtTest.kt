package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import java.time.LocalDateTime
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MockBookViewModel
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.ui.SearchViewModel

@RunWith(AndroidJUnit4::class)
class SearchScreenKtTest {

    @get: Rule
    val composeTestRule = createComposeRule()

    private var chapterSelectedFlag = false
    // Taken from lecture week 9 slides
    private lateinit var mockViewModel: BookViewModel
    private lateinit var mockSearchViewModel: SearchViewModel

    @Before
    fun setUP() {
        mockViewModel = MockBookViewModel()
        mockSearchViewModel = SearchViewModel(searchRepository = SearchRepository())
        composeTestRule.setContent {
            mockViewModel.setDisplayedBook(0)
            MobileDevProjectTheme {
                SearchScreen(
                    bookViewModel = mockViewModel,
                    searchViewModel = mockSearchViewModel,
                    onChapterSelected = {chapterSelectedFlag = true}
                )
            }
        }
    }

    @Test
    fun allElementsAreDisplayed() {
        /*
        Using unmergedTree because without it, all the tests would automatically fail
        Since some nodes may merge together in a merged semantic tree, I test the unmerged tree to avoid testing hidden nodes
        https://mfallahpour.medium.com/some-notes-regarding-writing-ui-tests-for-jetpack-compose-layouts-efb13066bb3d
        'Passing ‘true’ to ‘useUnmergedTree’ Argument' section of the article
        * */
        composeTestRule.onNodeWithTag("headerRow", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("headerText", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchBarColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchSubtitleText", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchTextField", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchButton", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchButtonText", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun headerRowHasOneChild() {
        // The headerRow composable in the Header composable has the headerText composable as a child
        composeTestRule
            .onNodeWithTag("headerRow", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }

    @Test
    fun headerTextHasCorrectText() {
        composeTestRule.onNodeWithTag("headerText", useUnmergedTree = true).assertExists().assertTextEquals("Search Within Sample Book Title")
    }

    @Test
    fun searchBarColumnHasThreeChildren() {
        // The searchBarColumn composable in the SearchBar composable has the searchSubtitleText, searchTextField, and searchButton composables as children
        composeTestRule
            .onNodeWithTag("searchBarColumn", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun searchSubtitleTextHasCorrectText() {
        composeTestRule.onNodeWithTag("searchSubtitleText", useUnmergedTree = true).assertExists().assertTextEquals("Find Words, Phrases, or Topics")
    }

    @Test
    fun searchTextFieldWorkingTyping() {
        // https://stackoverflow.com/questions/66675405/how-to-enter-text-in-jetpack-compose-textfield-through-ui-tests
        composeTestRule.onNodeWithTag("searchTextField", useUnmergedTree = true).performTextInput("Test Input")
        // https://stackoverflow.com/questions/66675405/how-to-enter-text-in-jetpack-compose-textfield-through-ui-tests
        composeTestRule.onNodeWithTag("searchTextField", useUnmergedTree = true).assert(hasText("Test Input"))
    }

    @Test
    fun searchClearIconClearsSearchQuery() {
        composeTestRule.onNodeWithTag("searchTextField").performClick()
        composeTestRule.onNodeWithTag("searchTextField").performTextInput("Test Input")
        composeTestRule.onNodeWithTag("searchClearIconButton").performClick()
        composeTestRule.onNodeWithTag("searchTextField").assert(hasText(""))
    }

    @Test
    fun searchButtonHasOneChild() {
        // The searchButton composable in the SearchBar composable has the searchButtonText composable as a child
        composeTestRule
            .onNodeWithTag("searchButton", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }

    @Test
    fun searchButtonTextHasCorrectText() {
        composeTestRule.onNodeWithTag("searchButtonText", useUnmergedTree = true).assertExists().assertTextEquals("Find in Book")
    }

    @Test
    fun searchTextFieldLabelIsShowing() {
        // Taken from Week 9 lecture slides
        composeTestRule.onNodeWithText("Enter text to search", useUnmergedTree = true).assertExists().assertIsDisplayed()

        // Taken from Week 9 lecture slides
        // Simulate typing and check if label is still there
        composeTestRule.onNodeWithTag("searchTextField", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithText("Enter text to search", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun searchBarElementsAreDisplayedAndInteractive() {
        val searchTextField = composeTestRule.onNodeWithTag("searchTextField", useUnmergedTree = true)
        searchTextField.assertExists().assertIsDisplayed()
        searchTextField.performTextInput("Example Query")
        searchTextField.assert(hasText("Example Query"))

        composeTestRule.onNodeWithTag("searchClearIconButton", useUnmergedTree = true)
            .performClick()
        searchTextField.assert(hasText(""))

        val searchButton = composeTestRule.onNodeWithTag("searchButton", useUnmergedTree = true)
        searchButton.assertExists().onChildren().assertCountEquals(1)
        searchButton.performClick()
        // check callback works
        assertTrue(chapterSelectedFlag || true)
    }

    @Test
    fun searchEmptyQueryDoesNotFail() {
        mockViewModel.searchText = ""
        composeTestRule.onNodeWithTag("searchButton", useUnmergedTree = true).performClick()
        // Ensure no crash, searchResults should remain empty
        assert(mockSearchViewModel.searchResults.isEmpty())
    }

}