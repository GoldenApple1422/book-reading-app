package com.example.mobile_dev_project.ui.screens
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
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

    @Before
    fun setup() {
        // Inject Hilt dependencies
        hiltRule.inject()
    }

    @Test
    fun testNavigation_HomeToDownload() {
        composeTestRule.onNodeWithText("Home").assertExists().performClick()
    }

}