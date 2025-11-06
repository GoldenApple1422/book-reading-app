package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MockBookViewModel
import com.example.mobile_dev_project.ui.BookViewModel

@RunWith(AndroidJUnit4::class)
class DownloadScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    private lateinit var mockViewModel: BookViewModel

    @Before
    fun setUP() {
        mockViewModel = MockBookViewModel()

        (mockViewModel as MockBookViewModel).resetDownloadState()

        composeTestRule.setContent {
            MobileDevProjectTheme {
                DownloadScreen(bookViewModel = mockViewModel, modifier = Modifier)
            }
        }
    }

    @Test
    fun allElementsAreDisplayed() {
        // Main sections and components are present and visible.
        composeTestRule.onNodeWithTag("DownloadRoot").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadTopSection").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadBottomSection").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadTitle").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadTextField").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadHelpText").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadButton").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadHintText").assertExists().assertIsDisplayed()
    }

    @Test
    fun downloadRootHasTwoChildren() {
        // Layout structure: the root column contains exactly two main sections (top + bottom).
        composeTestRule
            .onNodeWithTag("DownloadRoot")
            .onChildren()
            .assertCountEquals(2)
    }

    @Test
    fun downloadTopSectionHasThreeChildren() {
        // Layout structure: title + url input + help text.
        composeTestRule
            .onNodeWithTag("DownloadTopSection")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun downloadBottomSectionHasThreeChildrenAfterPress() {
        // Precondition: bottom section initially has only the button + hint (no status yet).
        composeTestRule
            .onNodeWithTag("DownloadBottomSection")
            .onChildren()
            .assertCountEquals(2)

        // Action: simulate user starting a download.
        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        // Expectation: a status message appears, increasing children to 3.
        composeTestRule
            .onNodeWithTag("DownloadBottomSection")
            .onChildren()
            .assertCountEquals(3)

        // The status message is visible to the user.
        composeTestRule.onNodeWithTag("DownloadStatusMessage").assertExists().assertIsDisplayed()
    }

    @Test
    fun canEnterUrlInTextField() {
        val url = "https://example.com/book.html"

        // User can type a URL into the input field.
        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)

        // The typed value is rendered back to the user.
        composeTestRule.onNodeWithTag("DownloadTextField").assertIsDisplayed()
            .assertTextContains("https://example.com/book.html")
    }

    @Test
    fun downloadButtonShowsProgress() {
        val url = "https://example.com/book.html"

        // Provide a URL before clicking download.
        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)

        // Start the download.
        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        // Visual feedback: progress indicator appears.
        composeTestRule.onNodeWithTag("DownloadProgress").assertExists().assertIsDisplayed()
    }

    @Test
    fun textFieldDisabledWhileDownloading() {
        val url = "https://example.com/book.html"

        // Provide a URL and start download.
        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)
        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        // Input should be disabled to prevent edits mid-download.
        composeTestRule.onNodeWithTag("DownloadTextField").assertIsNotEnabled()
    }

    @Test
    fun downloadButtonTextChangesWhenDownloading() {
        // Idle state label confirms initial state.
        composeTestRule.onNodeWithTag("DownloadButton").assertTextContains("Download Book")
        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput("https://www.gutenberg.org/cache/epub/1342/pg1342-h.zip")
        // Start download → label updates to in-progress.
        composeTestRule.onNodeWithTag("DownloadButton").performClick()
        composeTestRule.onNodeWithTag("DownloadButton").assertTextContains("Downloading…")
    }

    @Test
    fun progressNotVisibleInitially() {
        // Loading spinner should not be visible before any interaction.
        composeTestRule.onNodeWithTag("DownloadProgress").assertDoesNotExist()
    }

    @Test
    fun statusMessageHiddenInitially() {
        // Status text should not exist before starting a download.
        composeTestRule.onNodeWithTag("DownloadStatusMessage").assertDoesNotExist()
    }
}