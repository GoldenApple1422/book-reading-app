package com.example.mobile_dev_project.ui.screens

import org.junit.Assert.*
import androidx.compose.ui.Modifier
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

}