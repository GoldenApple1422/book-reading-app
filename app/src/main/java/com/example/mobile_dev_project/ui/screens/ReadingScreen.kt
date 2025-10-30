package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookData
import com.example.mobile_dev_project.data.FileRepository
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import java.time.LocalDateTime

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
    onToggleImmersive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .clickable { onToggleImmersive() }
            .fillMaxSize()
            .testTag("mainColumn")
    ) {
        BookInfoBar(bookViewModel = bookViewModel)
        BookTextSection(bookViewModel = bookViewModel)
    }
}

/**
 * Information about the user's current position in the book
 *
 * @param bookViewModel The [BookViewModel] used to get the reading state.
 */
@Composable
fun BookInfoBar(bookViewModel: BookViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // https://stackoverflow.com/questions/68592618/how-to-add-border-on-bottom-only-in-jetpack-compose
            .background(MaterialTheme.colorScheme.outline)
            .padding(bottom = 1.dp)
            .background(MaterialTheme.colorScheme.background)
            .testTag("infoRow"),
        // Taken from week 3 lecture
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.testTag("bookTitle"),
            text = bookViewModel.getDisplayedBookTitle() ?: stringResource(R.string.no_book_found),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            modifier = Modifier.testTag("bookChapter"),
            text = bookViewModel.getCurrentChapter() ?: stringResource(R.string.no_chapter_found),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/**
 * The text of the current chapter with vertical and horizontal scrolling.
 *
 * @param bookViewModel The [BookViewModel] used to get the current reading state.
 */
@Composable
fun BookTextSection(
    bookViewModel: BookViewModel
) {
    // https://developer.android.com/develop/ui/compose/layouts/pager#horizontalpager
    val pagerState = rememberPagerState(pageCount = {
//        bookViewModel.displayedBook?.sampleChapters?.size ?: 0
        0
    })

    // https://developer.android.com/develop/ui/compose/layouts/pager#get-notified
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            bookViewModel.setCurrentChapter(page)
        }
    }

    // https://developer.android.com/develop/ui/compose/layouts/pager#horizontalpager
    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bookTextPager")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_medium))
                .testTag("bookTextSection")
        ) {
            Text(
                modifier = Modifier.testTag("bookText"),
                textAlign = TextAlign.Justify,
                text = stringResource(R.string.chapter_text_placeholder),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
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
