package com.example.mobile_dev_project.ui.screens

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
import java.time.LocalDateTime
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MainActivity
import com.example.mobile_dev_project.MockBookViewModel
import com.example.mobile_dev_project.data.repository.FileRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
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

    private lateinit var vm: BookViewModel
    private lateinit var fr: FileRepository

    @Before
    fun setUP() {
        // Inject Hilt dependencies
        hiltRule.inject()
        // https://developer.android.com/develop/ui/compose/testing
        vm = composeTestRule.activity.viewModels<BookViewModel>().value
        fr = FileRepository(composeTestRule.activity)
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
        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("infoRow", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookChapter", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTextPager", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookTextSection", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("bookText", useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun mainColumnHasTwoChildren() {
        // The main column has the BookInfoBar and BookTextSection composables as children
        composeTestRule
            .onNodeWithTag("mainColumn", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(2)
    }
    @Test
    fun infoRowHasTwoChildren() {
        // The info row in the BookInfoBar composable has the book title and chapter text composables as children
        composeTestRule
            .onNodeWithTag("infoRow", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(2)
    }

    @Test
    fun bookTextPagerHasOneChild() {
        // The bookTextPager in the BookTextSection composable has the bookTextSection column composable as a child
        composeTestRule
            .onNodeWithTag("bookTextPager", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }
    @Test
    fun bookTextSectionHasOneChild() {
        // The bookTextSection column composable in the BookTextSection composable has the text composable as a child
        composeTestRule
            .onNodeWithTag("bookTextSection", useUnmergedTree = true)
            .onChildren()
            .assertCountEquals(1)
    }

    @Test
    fun bookTitleHasCorrectText() {
        composeTestRule.onNodeWithTag("bookTitle", useUnmergedTree = true).assertExists().assertTextEquals("Sample Book Title")
    }

    @Test
    fun bookChapterHasCorrectText() {
        composeTestRule.onNodeWithTag("bookChapter", useUnmergedTree = true).assertExists().assertTextEquals("Chapter 1")
    }

    @Test
    fun bookTextHasCorrectText() {
        val placeholderText = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum."
        composeTestRule.onNodeWithTag("bookText", useUnmergedTree = true).assertExists().assertTextEquals(placeholderText)
    }

//    @Test
//    fun mainColumnClickFiresToggleImmersive() {
//        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).performClick()
//        // https://kotlinlang.org/api/core/kotlin-test/kotlin.test/assert-true.html
//        assertTrue(testImmersive)
//        testImmersive = false
//    }

//    @Test
//    fun swipingChangesChapter() {
//        // https://stackoverflow.com/questions/70307655/android-compose-unit-testing-toggle-a-switch
//        // Last answer showed perform gesture, but android studio recommended performTouchInput since performGesture is deprecated
//        // https://composables.com/docs/androidx.compose.ui/ui-test/functions/performTouchInput
//        // Expecting the chapter to be set to 1
//        val expectedChapter = "Chapter 2"
//        composeTestRule.onNodeWithTag("mainColumn", useUnmergedTree = true).assertExists().performTouchInput { swipeLeft() }
//        assertTrue(vm.getCurrentChapter() == expectedChapter)
//    }

}