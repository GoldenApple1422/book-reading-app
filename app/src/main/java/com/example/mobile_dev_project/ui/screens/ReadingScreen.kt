package com.example.mobile_dev_project.ui.screens

import android.util.Log
import android.view.MotionEvent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.mobile_dev_project.ui.SearchViewModel
import com.example.mobile_dev_project.ui.TtsViewModel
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
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    ttsViewModel: TtsViewModel,
    onToggleImmersive: () -> Unit,
    modifier: Modifier = Modifier
) {

    // https://developer.android.com/topic/libraries/architecture/compose#run-code
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        bookViewModel.persistReadPos()
    }

    // https://developer.android.com/topic/libraries/architecture/compose#run-code
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        bookViewModel.persistReadPos()
    }

    Column(modifier = Modifier
        .clickable { onToggleImmersive() }
        .fillMaxSize()
        .testTag("mainColumn")) {
        BookInfoBar(bookViewModel = bookViewModel, onToggleImmersive = onToggleImmersive)
        BookTextSection(bookViewModel = bookViewModel, searchViewModel = searchViewModel, ttsViewModel = ttsViewModel)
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
    searchViewModel: SearchViewModel,
    ttsViewModel: TtsViewModel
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
            ttsViewModel.stop()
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
            TextView(page, searchViewModel, bookViewModel)
        }
    }

}

/**
 * The display of the html file of the current chapter.
 *
 * @param chapter The current chapter.
 * @param bookViewModel The [BookViewModel] used to get the current reading state.
 */
@Composable
fun TextView(chapter: Int, searchViewModel: SearchViewModel, bookViewModel: BookViewModel) {
    val isDark = isSystemInDarkTheme()
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Observe all chapters to get the saved position for this specific chapter
    val allChapters by bookViewModel.allChapters.collectAsState()
    val savedPosition = allChapters.getOrNull(chapter)?.lastReadPos ?: 0
    var showScrollButton by remember(chapter, savedPosition) {
        mutableStateOf(savedPosition > 0)
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                            Log.d(TAG, "onPageFinished: savedY = $savedY | chapter = $chapter")
                        }
                    }
                    // Get the chapter by index to avoid inconsistencies between the current chapter and the displayed chapter
                    val chapterPath = bookViewModel.getChapterByIndex(chapter)
                    // https://developer.android.com/reference/java/io/File
                    // Done so that the WebView can load the HTML file
                    val file = File(chapterPath)
                    // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io/read-text.html
                    val htmlContent = file.readText()
                    val baseUrl = "file://${file.parent}/"
                    val styledHtml = getStyledHTML(isDark, searchViewModel, bookViewModel.searchText, htmlContent)
                    // https://developer.android.com/develop/ui/views/layout/webapps/load-local-content#loadDataWithBaseUrl
                    loadDataWithBaseURL(
                        baseUrl, styledHtml, "text/html", "utf-8", null
                    )
                }
                webViewRef = webView
                webView
            })

        // Show button to scroll to saved position
        if (showScrollButton && savedPosition > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(dimensionResource(R.dimen.spacing_medium))
                    .testTag("scrollToPositionBanner"),
                shadowElevation = dimensionResource(R.dimen.spacing_small),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            webViewRef?.postDelayed({
                                webViewRef?.scrollTo(0, savedPosition)
                                showScrollButton = false
                            }, 100)
                        }, modifier = Modifier.testTag("scrollToPositionButton")
                    ) {
                        Text(text = stringResource(R.string.continue_reading))
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                    IconButton(
                        onClick = { showScrollButton = false },
                        modifier = Modifier.testTag("dismissScrollButton")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.dismiss)
                        )
                    }
                }
            }
        }
    }
}

private fun getStyledHTML(
    isDark: Boolean,
    searchViewModel: SearchViewModel,
    searchText: String,
    htmlContent: String
): String {
    val styledHTML = """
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
        <script>
            // https://developer.mozilla.org/en-US/docs/Web/API/Window/load_event
            window.onload = () => {
                highlightText("$searchText");
                setTimeout(scrollToSnippet, 1000);
            };
            function highlightText(text) {
                // https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/RegExp
                const regex = new RegExp(text, "gi");
                const elements = document.querySelectorAll("p");
                elements.forEach(element => {
                    const text = element.textContent;
                    const highlightedText = text.replace(regex, match => {
                        return '<span style="background-color: yellow">' + match + '</span>';
                    });
                    element.innerHTML = highlightedText;
                });
            }
            function scrollToSnippet() {
                const snippet = "${searchViewModel.selectedSnippet}".trim();
                if (!snippet) return;
            
                const match = findTextAcrossNodes(snippet.toLowerCase());
                if (!match) return;
            
                const { startNode, startOffset, endNode, endOffset } = match;
                
                // https://developer.mozilla.org/en-US/docs/Web/API/Document/createRange
                const range = document.createRange();
                range.setStart(startNode, startOffset);
                range.setEnd(endNode, endOffset);
            
                // https://developer.mozilla.org/en-US/docs/Web/API/Document/getSelection
                const sel = window.getSelection();
                sel.removeAllRanges();
                sel.addRange(range);
            
                centerRangeOnScreen(range);
            }
            
            function getAllTextNodes(root = document.body) {
                // https://developer.mozilla.org/en-US/docs/Web/API/Document/createTreeWalker
                const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
                const nodes = [];
                let n;
                // Go through all text nodes in the document
                while ((n = walker.nextNode())) nodes.push(n);
                return nodes;
            }
            
            function findTextAcrossNodes(snippetLower) {
                const nodes = getAllTextNodes();
                const len = snippetLower.length;
            
                let buffer = "";
                let startNode = null, startOffset = 0;
                let endNode = null, endOffset = 0;
            
                // Loop through every text node in the document
                for (let n of nodes) {
                    const text = n.textContent;
                    const lower = text.toLowerCase();
                    
                    // Loop through each character in the current text node
                    for (let i = 0; i < text.length; i++) {
                        // Add current char to buffer and keep only last chars of length len
                        buffer = (buffer + lower[i]).slice(-len);
                        
                        // Check if buffer matches the snippet
                        if (buffer === snippetLower) {
                            endNode = n;
                            endOffset = i + 1;
                            // Determine the start node and offset of the match
                            let remaining = len - 1;
                            let tempNode = n;
                            let tempOffset = i;
                            // Walk backwards through nodes to locate start of match
                            for (let j = nodes.indexOf(n); j >= 0; j--) {
                                const node = nodes[j];
                                const nodeLen = node.textContent.length;
                                
                                // If remaining characters fit in current node
                                if (tempOffset - remaining >= 0) {
                                    startNode = node;
                                    startOffset = tempOffset - remaining;
                                    // Return start and end info for the match
                                    return { startNode, startOffset, endNode, endOffset };
                                }
                                // Reduce remaining chars by current node length + offset
                                remaining -= (tempOffset + 1);
                                tempNode = nodes[j - 1];
                                tempOffset = tempNode ? tempNode.textContent.length - 1 : 0;
                            }
                        }
                    }
                }
                // If not found, return null
                return null;
            }
            
            function centerRangeOnScreen(range) {
                // https://developer.mozilla.org/en-US/docs/Web/API/Element/getBoundingClientRect
                const rect = range.getBoundingClientRect();
                // https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollTo
                window.scrollTo({
                    top: window.scrollY + rect.top - window.innerHeight / 2,
                    behavior: "smooth"
                });
            }
        </script>
        $htmlContent
    """.trimIndent()
    return styledHTML
}


