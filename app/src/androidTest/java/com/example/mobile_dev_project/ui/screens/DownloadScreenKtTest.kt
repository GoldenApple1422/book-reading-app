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

class DownloadScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUP() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                DownloadScreen(modifier = Modifier)
            }
        }
    }

    @Test
    fun allElementsAreDisplayed() {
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
        composeTestRule
            .onNodeWithTag("DownloadRoot")
            .onChildren()
            .assertCountEquals(2)
    }

    @Test
    fun downloadTopSectionHasThreeChildren() {
        composeTestRule
            .onNodeWithTag("DownloadTopSection")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun downloadBottomSectionHasThreeChildrenAfterPress() {
        // Initially 2 children
        composeTestRule
            .onNodeWithTag("DownloadBottomSection")
            .onChildren()
            .assertCountEquals(2)

        // Press Download
        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        // Now 3 children (Button + StatusMessage + Hint)
        composeTestRule
            .onNodeWithTag("DownloadBottomSection")
            .onChildren()
            .assertCountEquals(3)

        composeTestRule.onNodeWithTag("DownloadStatusMessage").assertExists().assertIsDisplayed()
    }

    @Test
    fun canEnterUrlInTextField() {
        val url = "https://example.com/book.html"

        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)

        composeTestRule.onNodeWithTag("DownloadTextField").assertIsDisplayed()
            .assertTextContains("https://example.com/book.html")
    }

    @Test
    fun downloadButtonShowsProgress() {
        val url = "https://example.com/book.html"

        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)

        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        composeTestRule.onNodeWithTag("DownloadProgress").assertExists().assertIsDisplayed()
    }

    @Test
    fun textFieldDisabledWhileDownloading() {
        val url = "https://example.com/book.html"

        composeTestRule.onNodeWithTag("DownloadTextField").performTextInput(url)

        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        composeTestRule.onNodeWithTag("DownloadTextField").assertIsNotEnabled()
    }

    @Test
    fun downloadButtonTextChangesWhenDownloading() {
        composeTestRule.onNodeWithTag("DownloadButton").assertTextContains("Download Book")

        composeTestRule.onNodeWithTag("DownloadButton").performClick()

        composeTestRule.onNodeWithTag("DownloadButton").assertTextContains("Downloading…")
    }

    @Test
    fun progressNotVisibleInitially() {
        composeTestRule.onNodeWithTag("DownloadProgress").assertDoesNotExist()
    }

    @Test
    fun statusMessageHiddenInitially() {
        composeTestRule.onNodeWithTag("DownloadStatusMessage").assertDoesNotExist()
    }
}