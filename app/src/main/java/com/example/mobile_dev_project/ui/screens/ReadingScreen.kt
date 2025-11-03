package com.example.mobile_dev_project.ui.screens

import android.util.Log
import android.view.MotionEvent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.BookViewModel
import java.io.File

private const val TAG = "ReadingScreen"

/**
 * The Reading Screen that enables the user to read their book.
 *
 * @param bookViewModel The [BookViewModel] the manages the state values.
 * @param onToggleImmersive The callback that enables toggling immersive mode.
 * @param modifier Used for instrumentation testing.
 */
@Composable
fun ReadingScreen(
    bookViewModel: BookViewModel, onToggleImmersive: () -> Unit, modifier: Modifier = Modifier
) {

    // https://developer.android.com/topic/libraries/architecture/compose#run-code
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        bookViewModel.persistReadPos()
    }

    // https://developer.android.com/topic/libraries/architecture/compose#run-code
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        bookViewModel.persistReadPos()
    }

    Column(
        modifier = Modifier
            .clickable { onToggleImmersive() }
            .fillMaxSize()
            .testTag("mainColumn")) {
        BookInfoBar(bookViewModel = bookViewModel, onToggleImmersive = onToggleImmersive)
        BookTextSection(bookViewModel = bookViewModel)
    }
}

/**
 * Information about the user's current position in the book
 *
 * @param bookViewModel The [BookViewModel] used to get the reading state.
 */
@Composable
fun BookInfoBar(bookViewModel: BookViewModel, onToggleImmersive: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = dimensionResource(R.dimen.spacing_medium))
            .clickable { onToggleImmersive() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                // https://stackoverflow.com/questions/68592618/how-to-add-border-on-bottom-only-in-jetpack-compose
                .background(MaterialTheme.colorScheme.background)
                .testTag("infoRow"),
            // Taken from week 3 lecture
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier
                    .testTag("bookChapter")
                    .padding(dimensionResource(R.dimen.spacing_xsmall)),
                text = bookViewModel.getCurrentChapterTitle(),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                modifier = Modifier
                    .testTag("bookTitle")
                    .padding(dimensionResource(R.dimen.spacing_xsmall)),
                text = bookViewModel.getDisplayedBookTitle()
                    ?: stringResource(R.string.no_book_found),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                modifier = Modifier
                    .testTag("tapIndicator")
                    .padding(dimensionResource(R.dimen.spacing_xsmall)),
                text = stringResource(R.string.tap_indication),
                style = MaterialTheme.typography.labelMedium
            )
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_small))
                    .testTag("homeDivider"),
                thickness = dimensionResource(R.dimen.loading_indicator_stroke),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/**
 * The text of the current chapter with vertical and horizontal scrolling.
 *
 * @param bookViewModel The [BookViewModel] used to get the current reading state.
 */
@Composable
fun BookTextSection(
    bookViewModel: BookViewModel,
) {

    // https://developer.android.com/develop/ui/compose/layouts/pager#horizontalpager
    // https://composables.com/docs/androidx.compose.foundation/foundation/composable-functions/rememberPagerState
    val pagerState = rememberPagerState(
        // -1 because chapter num is 1-indexed
        initialPage = bookViewModel.getCurrentChapterNum() - 1,
        pageCount = { bookViewModel.getNumChapters() })

    // https://developer.android.com/develop/ui/compose/layouts/pager#get-notified
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            bookViewModel.persistReadPos()
            bookViewModel.setCurrentChapter(page)
        }
    }

    // https://developer.android.com/develop/ui/compose/layouts/pager#horizontalpager
    HorizontalPager(
        state = pagerState, modifier = Modifier
            .fillMaxSize()
            .testTag("bookTextPager")
    ) { page ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.spacing_medium))
                .testTag("bookTextSection")
        ) {
            TextView(page, bookViewModel)
        }
    }

}

/**
 * The display of the html file of the current chapter.
 *
 * @param page The current page.
 * @param bookViewModel The [BookViewModel] used to get the current reading state.
 */
@Composable
fun TextView(page: Int, bookViewModel: BookViewModel) {
    val isDark = isSystemInDarkTheme()
    // TODO: CHANGE IF DOWNLOAD LOCATION IS MOVED

    // https://medium.com/@kevinnzou/using-webview-in-jetpack-compose-bbf5991cfd14
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .testTag("webView"), factory = { context ->
            val webView = WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                // https://developer.android.com/develop/ui/views/layout/webapps/webview#EnablingJavaScript
                settings.javaScriptEnabled = true
                // https://stackoverflow.com/questions/63559255/err-access-denied-in-webview-in-android-only-with-sdk-30
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                // https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose
                // https://developer.android.com/reference/android/view/View.OnTouchListener
                // https://developer.android.com/reference/android/view/MotionEvent
                setOnTouchListener { v, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        // If not specified, android studio gives warning
                        v.performClick()
                    }
                    false
                }
                // https://developer.android.com/reference/android/view/ViewTreeObserver.OnScrollChangedListener
                // https://developer.android.com/reference/android/view/View.OnScrollChangeListener
                setOnScrollChangeListener { _, _, scrollY, _, _ ->
                    bookViewModel.setReadPos(scrollY)
                }
                // https://developer.android.com/reference/android/webkit/WebViewClient
                webViewClient = object : WebViewClient() {
                    // https://developer.android.com/reference/android/webkit/WebViewClient#onPageFinished(android.webkit.WebView,%20java.lang.String)
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        val savedY = bookViewModel.getScrollPosition() ?: 0
                        Log.d(TAG, "onPageFinished: savedY = $savedY | page = $page")
                        if (savedY > 0) {
                            // https://stackoverflow.com/questions/49541871/whats-the-postdelayed-uses-in-kotlin
                            view?.postDelayed({ view.scrollTo(0, savedY) }, 1000)
                        }
                    }
                }
                // Get the chapter by index to avoid inconsistencies between the current chapter and the displayed chapter
                val chapterPath = bookViewModel.getChapterByIndex(page)
                // https://developer.android.com/reference/java/io/File
                // Done so that the WebView can load the HTML file
                val file = File(chapterPath)
                val htmlContent = file.readText()
                val baseUrl = "file://${file.parent}/"
                val styledHtml = """
                                <style>
                                    body {
                                        color: ${if (isDark) "white" else "black"};
                                    }
                                    img {
                                        max-width: 100%;
                                        height: auto;
                                        margin: 0 auto;
                                    }
                                    table {
                                        max-width: 100%;
                                        word-wrap: break-word;
                                    }
                                    p {
                                        line-height: 1.5em;
                                    }
                                </style>
                                $htmlContent
                            """.trimIndent()
                // https://developer.android.com/develop/ui/views/layout/webapps/load-local-content#loadDataWithBaseUrl
                loadDataWithBaseURL(
                    baseUrl, styledHtml, "text/html", "utf-8", null
                )
            }
            webView
        })
}

/**
 * Preview function for displaying the [ReadingScreen]
 */
//@SuppressLint("ViewModelConstructorInComposable")
//@Preview(showBackground = true, widthDp = 400)
//@Composable
//fun ReadingScreenPreview() {
//    // Mock data for preview
//    val sampleBook = Book(
//        title = "Sample Book Title",
//        bookImageRes = R.drawable.tempbookimage,
//        sampleChapters = listOf(
//            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
//        ),
//        lastAccessedAt = LocalDateTime.now()
//    )
//    val bookData = listOf(BookData("Sample Book Title", "url"))
//    val mockViewModel = BookViewModel(listOf(sampleBook), bookData, null)
//    mockViewModel.setDisplayedBook("Sample Book Title")
//
//    MobileDevProjectTheme {
//        ReadingScreen(
//            bookViewModel = mockViewModel,
//            onToggleImmersive = { /* Callback stub for preview */ },
//            modifier = Modifier
//        )
//    }
//}
//
