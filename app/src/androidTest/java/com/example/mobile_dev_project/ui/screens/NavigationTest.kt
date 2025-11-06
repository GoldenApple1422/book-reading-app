package com.example.mobile_dev_project.ui.screens
import android.content.Context
import androidx.activity.viewModels
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MainActivity
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.ui.BookViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import okhttp3.OkHttpClient
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class NavigationTest {
    // Taken from https://gitlab.com/crdavis/navigationtestingexamplecode/-/blob/master/app/src/androidTest/java/com/example/navigationtestingexamplecode/MainNavigationTest.kt?ref_type=heads
    // Hilt rule for dependency injection
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // Compose rule for UI testing
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private lateinit var context: Context
    private lateinit var vm: BookViewModel
    private lateinit var fr: FileRepository

    @Before
    fun setup() {
        // Inject Hilt dependencies
        hiltRule.inject()
        // https://developer.android.com/develop/ui/compose/testing
        vm = composeTestRule.activity.viewModels<BookViewModel>().value
        context = composeTestRule.activity
        val mockClient = mock<OkHttpClient>()
        fr = FileRepository(composeTestRule.activity, mockClient)
    }

    @Test
    fun testNavigation_DownloadButtonClickNavigatesToDownloadScreen() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("downloadItem", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("DownloadRoot", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadTitle", useUnmergedTree = true).assertExists().assertTextEquals("Download a New Book")
    }

    @Test
    fun testNavigation_HomeButtonClickNavigatesToHomeScreen() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("downloadItem", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("homeItem", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("homeScreenColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("homeTitleText", useUnmergedTree = true).assertExists().assertTextEquals("Home")
    }

    @Test
    fun testNavigation_BackButtonWorks() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("downloadItem", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("backButton", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("homeScreenColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("homeTitleText", useUnmergedTree = true).assertExists().assertTextEquals("Home")
    }

    @Test
    fun testNavigation_HomeToTableOfContents() {
        composeTestRule.waitForIdle()
        // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule#waitUntil(kotlin.Long,kotlin.Function0)
        vm.downloadBookFromUrl("https://www.gutenberg.org/cache/epub/1342/pg1342-h.zip")
        // Wait for the download to finish for at most 60 seconds
        composeTestRule.waitUntil(timeoutMillis = 60_000) {
            // Check if the book has been downloaded
            vm.allBooks.value.isNotEmpty()
        }
        // https://slack-chats.kotlinlang.org/t/505837/hello-i-m-trying-to-write-an-integration-test-for-an-android
        // .onFirst() found using android studio auto complete
        composeTestRule.onAllNodesWithTag("bookListCard", useUnmergedTree = true).onFirst().assertExists().performClick()
        composeTestRule.onNodeWithTag("ToCRoot", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCSubtitle", useUnmergedTree = true).assertExists().assertTextEquals("Table of Contents")
        fr.cleanupWorkDirs()
    }

    @Test
    fun testNavigation_TableOfContentsToReadingScreen() {
        composeTestRule.waitForIdle()
        // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule#waitUntil(kotlin.Long,kotlin.Function0)
        vm.downloadBookFromUrl("https://www.gutenberg.org/cache/epub/1342/pg1342-h.zip")
        // Wait for the download to finish for at most 60 seconds
        composeTestRule.waitUntil(timeoutMillis = 60_000) {
            // Check if the book has been downloaded
            vm.allBooks.value.isNotEmpty()
        }
        // https://slack-chats.kotlinlang.org/t/505837/hello-i-m-trying-to-write-an-integration-test-for-an-android
        // .onFirst() found using android studio auto complete
        composeTestRule.onAllNodesWithTag("bookListCard", useUnmergedTree = true).onFirst().assertExists().performClick()
        composeTestRule.onNodeWithTag("ToCRoot", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCListItem_0", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertTextEquals("Pride and Prejudice")
        fr.cleanupWorkDirs()
    }

    @Test
    fun testNavigation_ReadingScreenToSearchScreen() {
        composeTestRule.waitForIdle()
        // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule#waitUntil(kotlin.Long,kotlin.Function0)
        vm.downloadBookFromUrl("https://www.gutenberg.org/cache/epub/1342/pg1342-h.zip")
        // Wait for the download to finish for at most 60 seconds
        composeTestRule.waitUntil(timeoutMillis = 60_000) {
            // Check if the book has been downloaded
            vm.allBooks.value.isNotEmpty()
        }
        // https://slack-chats.kotlinlang.org/t/505837/hello-i-m-trying-to-write-an-integration-test-for-an-android
        // .onFirst() found using android studio auto complete
        composeTestRule.onAllNodesWithTag("bookListCard", useUnmergedTree = true).onFirst().assertExists().performClick()
        composeTestRule.onNodeWithTag("ToCRoot", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ToCListItem_0", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchButton", useUnmergedTree = true).assertExists().performClick()
        composeTestRule.onNodeWithTag("searchBarColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("searchSubtitleText", useUnmergedTree = true).assertExists().assertTextEquals("Find Words, Phrases, or Topics")
        fr.cleanupWorkDirs()
    }

}