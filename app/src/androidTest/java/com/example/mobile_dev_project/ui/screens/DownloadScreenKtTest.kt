package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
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
}