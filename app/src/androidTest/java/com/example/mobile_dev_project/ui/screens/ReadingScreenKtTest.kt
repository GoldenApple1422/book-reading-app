package com.example.mobile_dev_project.ui.screens

import android.content.Context
import androidx.activity.viewModels
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.mockito.kotlin.mock
import java.time.LocalDateTime
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MainActivity
import com.example.mobile_dev_project.MockBookViewModel
import com.example.mobile_dev_project.data.repository.FileRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import okhttp3.OkHttpClient
import org.junit.After

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ReadingScreenKtTest {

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
    fun setUP() {
        // Inject Hilt dependencies
        hiltRule.inject()
        // https://developer.android.com/develop/ui/compose/testing
        vm = composeTestRule.activity.viewModels<BookViewModel>().value
        context = composeTestRule.activity
        val mockClient = mock<OkHttpClient>()
        fr = FileRepository(composeTestRule.activity, mockClient)
        if(vm.allBooks.value.isEmpty()) {
            // https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule#waitUntil(kotlin.Long,kotlin.Function0)
            vm.downloadBookFromUrl("https://www.gutenberg.org/cache/epub/1342/pg1342-h.zip")
        }
        // Wait for the download to finish for at most 60 seconds
        composeTestRule.waitUntil(timeoutMillis = 90_000) {
            // Check if the book has been downloaded
            vm.allBooks.value.isNotEmpty()
        }
        // https://slack-chats.kotlinlang.org/t/505837/hello-i-m-trying-to-write-an-integration-test-for-an-android
        // .onFirst() found using android studio auto complete
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag("bookListCard", useUnmergedTree = true).onFirst().assertExists().performClick()
        composeTestRule.onNodeWithTag("ToCListItem_0", useUnmergedTree = true).assertExists().performClick()
    }

    @After
    fun cleanUp() {
        fr.cleanupWorkDirs()
    }

    @Test
    fun allElementsAreDisplayed() {
        /*
        Using unmergedTree because without it, all the tests would automatically fail
        Since some nodes may merge together in a merged semantic tree, I test the unmerged tree to avoid testing hidden nodes
        https://mfallahpour.medium.com/some-notes-regarding-writing-ui-tests-for-jetpack-compose-layouts-efb13066bb3d
        'Passing ‘true’ to ‘useUnmergedTree’ Argument' section of the article
        * */
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("infoRow", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookChapter", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tapIndicator", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("homeDivider", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTextPager", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTextSection", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("webView", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun mainColumnHasTwoChildren() {
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("mainColumn", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(2)
    }
    @Test
    fun infoRowHasFourChildren() {
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("infoRow", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(4)
    }

    @Test
    fun bookTextPagerHasOneChild() {
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("bookTextPager", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }
    @Test
    fun bookTextSectionHasOneChild() {
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("bookTextSection", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }

    @Test
    fun webViewExists() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("webView", useUnmergedTree = true).assertExists()
    }

    @Test
    fun swipingChangesChapter() {
        // https://stackoverflow.com/questions/70307655/android-compose-unit-testing-toggle-a-switch
        // Last answer showed perform gesture, but android studio recommended performTouchInput since performGesture is deprecated
        // https://composables.com/docs/androidx.compose.ui/ui-test/functions/performTouchInput
        composeTestRule.waitForIdle()
        val oldChapter = vm.getCurrentChapterTitle()
        composeTestRule.onNodeWithTag("bookTextPager", useUnmergedTree = true).assertExists().performTouchInput { swipeLeft() }
        assertTrue(vm.getCurrentChapterTitle() != oldChapter)
    }
    @Test
    fun ttsExpandTest(){
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tts_expand_btn", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_expand_icon", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_expand_btn", useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithTag("tts_dropdown_menu", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_column", useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("tts_rate_text", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_rate_slider", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_rate_value", useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("tts_pitch_text", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_pitch_slider", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("tts_pitch_value", useUnmergedTree = true).assertExists()


    }

}