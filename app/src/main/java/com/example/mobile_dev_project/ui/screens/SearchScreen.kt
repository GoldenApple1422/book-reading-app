package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookData
import com.example.mobile_dev_project.data.FileRepository
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import java.time.LocalDateTime

/**
 * The Search Screen for the Readroid App.
 *
 * @param bookViewModel The [BookViewModel] that enables state handling for searching.
 * @param onSearch Callback for handling the search functionality.
 */
@Composable
fun SearchScreen(
    bookViewModel: BookViewModel,
    onSearch: (String) -> Unit
) {
    Header(bookViewModel)
    SearchBar(bookViewModel, onSearch)
}

/**
 * The header/title for the [SearchScreen]
 *
 * @param bookViewModel The [BookViewModel] used for getting the book title.
 */
@Composable
fun Header(bookViewModel: BookViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("headerRow"),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(
                R.string.search_title,
                bookViewModel.getDisplayedBookTitle() ?: ""
            ),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("headerText")
        )
    }
}

/**
 * The search bar text field for searching within the book.
 *
 * @param bookViewModel The [BookViewModel] used for state necessary for searching.
 * @param onSearch Callback for handling the search functionality.
 */
@Composable
fun SearchBar(
    bookViewModel: BookViewModel,
    onSearch: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("searchBarColumn"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.search_subtitle),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag("searchSubtitleText")
        )
        // Taken from assignment 2
        OutlinedTextField(
            modifier = Modifier.testTag("searchTextField"),
            value = bookViewModel.searchText,
            onValueChange = { bookViewModel.searchText = it },
            label = { Text(text = stringResource(R.string.search_label)) },
            // https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-outlined-text-field.html
            trailingIcon = {
                if (bookViewModel.searchText != "") {
                    // https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-icon-button.html
                    IconButton(
                        onClick = { bookViewModel.searchText = "" },
                        modifier = Modifier.testTag("searchClearIconButton")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.clear),
                            modifier = Modifier.testTag("searchClearIcon")
                        )
                    }
                }
            }
        )
        Button(
            onClick = { onSearch(bookViewModel.searchText) },
            modifier = Modifier.testTag("searchButton")
        ) {
            Text(
                modifier = Modifier.testTag("searchButtonText"),
                text = stringResource(R.string.search_button),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/**
 * Preview function for displaying the [SearchScreen]
 */
//@SuppressLint("ViewModelConstructorInComposable")
//@Preview(showBackground = true, widthDp = 400)
//@Composable
//fun SearchScreenPreview() {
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
//        SearchScreen(
//            bookViewModel = mockViewModel,
//            onSearch = { /* Callback stub for preview */ }
//        )
//    }
//}

