package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class TableOfContentsScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUP() {
        val sampleBook = Book(
            title = "Sample Book Title",
            bookImageRes = R.drawable.tempbookimage,
            sampleChapters = listOf(
                "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
            ),
            lastAccessedAt = LocalDateTime.now()
        )
        val mockViewModel = BookViewModel(listOf(sampleBook))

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
    fun tableOfContentsScreen() {

    }
}