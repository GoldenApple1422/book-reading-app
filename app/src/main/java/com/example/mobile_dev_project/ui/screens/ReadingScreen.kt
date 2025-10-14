package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import java.time.LocalDateTime

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, widthDp = 400)
@Composable
fun ReadingScreenPreview() {
    // Mock data for preview
    val sampleBook = Book(
        title = "Sample Book Title",
        bookImageRes = R.drawable.tempbookimage,
        sampleChapters = listOf(
            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
        ),
        lastAccessedAt = LocalDateTime.now()
    )

    val mockViewModel = BookViewModel(listOf(sampleBook))
    mockViewModel.setDisplayedBook("Sample Book Title")

    MobileDevProjectTheme {
            ReadingScreen(
                bookViewModel = mockViewModel,
                onSearchButtonClick = { /* Callback stub for preview */ },
                onToggleImmersive = { /* Callback stub for preview */ }
        )
    }
}

@Composable
fun ReadingScreen (
    bookViewModel: BookViewModel,
    onSearchButtonClick: () -> Unit,
    onToggleImmersive: () -> Unit
) {
    Column (
        modifier = Modifier
            .clickable { onToggleImmersive() }
            .fillMaxSize()
    ) {
        BookInfoBar (
            bookViewModel = bookViewModel,
            onSearchButtonClick = onSearchButtonClick
        )
        BookTextSection(bookViewModel = bookViewModel)
    }
}

@Composable
private fun BookInfoBar (
    bookViewModel: BookViewModel,
    onSearchButtonClick: () -> Unit,
) {
    Row (
        modifier = Modifier
            .fillMaxWidth()
            // https://stackoverflow.com/questions/68592618/how-to-add-border-on-bottom-only-in-jetpack-compose
            .background(MaterialTheme.colorScheme.outline)
            .padding(bottom = 1.dp)
            .background(MaterialTheme.colorScheme.background),
        // Taken from week 3 lecture
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text (
            text = bookViewModel.getDisplayedBookTitle() ?: stringResource(R.string.no_book_found),
            style = MaterialTheme.typography.titleMedium
        )
        Text (
            text = bookViewModel.getCurrentChapter() ?: stringResource(R.string.no_chapter_found),
            style = MaterialTheme.typography.titleMedium
        )
        Button ( onClick = onSearchButtonClick ) {
            Text(
                text = stringResource(R.string.search),
                style = MaterialTheme.typography.titleSmall
            )
            Icon (
                // https://developer.android.com/reference/kotlin/androidx/compose/material/icons/Icons.Filled
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.search_icon),
            )
        }
    }
}

@Composable
private fun BookTextSection (
    bookViewModel: BookViewModel
) {
    Column (
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            // TODO: FIND A BETTER WAY TO DO THIS
            // https://developer.android.com/develop/ui/compose/touch-input/pointer-input/scroll
            .scrollable(
                orientation = Orientation.Horizontal,
                state = rememberScrollableState { delta ->
                    // Added the threshold so the scrolling is less sensitive
                    val threshold = 25f
                    // If the user scrolls to the right, go back a chapter
                    if(delta - threshold > 0f) {
                        bookViewModel.previousChapter()
                    } else if (delta + threshold < 0f) {
                        bookViewModel.nextChapter()
                    }
                    delta
                }
            )
    ) {
        Text (
            textAlign = TextAlign.Justify,
            text = stringResource(R.string.chapter_text_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(dimensionResource(R.dimen.spacing_medium))
        )
    }
}