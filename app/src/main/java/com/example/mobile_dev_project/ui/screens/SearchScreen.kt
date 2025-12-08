package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.SearchViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.mobile_dev_project.data.model.Chapter


/**
 * The Search Screen for the Readroid App.
 *
 * @param bookViewModel The [BookViewModel] that enables state handling for searching.
 * @param searchViewModel The [SearchViewModel] that handles the actual searching
 * @param onChapterSelected The callback to be called when a chapter is selected
 */
@Composable
fun SearchScreen(
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    onChapterSelected: (Chapter) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Header(bookViewModel)
        SearchBar(bookViewModel, searchViewModel)
        SearchResultsSection(bookViewModel, searchViewModel, onChapterSelected)
    }
}

/**
 * The header/title for the [SearchScreen]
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
 * @param searchViewModel The [SearchViewModel] used to perform the search.
 */
@Composable
fun SearchBar(
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                        onClick =
                            {
                                bookViewModel.searchText = ""
                                searchViewModel.clear()
                            },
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
        SearchButton(searchViewModel, bookViewModel)
    }
}

/**
 * The search button for searching within the book.
 *
 * @param searchViewModel The [SearchViewModel] used to perform the search.
 * @param bookViewModel The [BookViewModel] used for state necessary for searching.
 */
@Composable
fun SearchButton(searchViewModel: SearchViewModel, bookViewModel: BookViewModel) {
    Button(
        onClick = {
            searchViewModel.search(bookViewModel.allChapters.value, bookViewModel.searchText)
        },
        modifier = Modifier.testTag("searchButton")
    ) {
        Text(
            modifier = Modifier.testTag("searchButtonText"),
            text = stringResource(R.string.search_button),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/**
 * Displays the search results
 * @param bookViewModel The [BookViewModel] used for state necessary for searching.
 * @param searchViewModel The [SearchViewModel] used to get the search results.
 * @param onChapterSelected The callback to be called when a chapter is selected
 */
@Composable
fun SearchResultsSection(
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    onChapterSelected: (Chapter) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // https://kotlinlang.org/docs/control-flow.html#when-expressions-and-statements
        val statusText: String? = when {
            searchViewModel.isLoading ->
                stringResource(R.string.search_status)

            searchViewModel.isClearing ->
                stringResource(R.string.search_clear)

            searchViewModel.searchResults.isEmpty() ->
                stringResource(R.string.no_results)

            else -> null
        }

        if (statusText != null) {
            StatusText(statusText)
        } else {
            SearchResults(
                bookViewModel = bookViewModel,
                searchViewModel = searchViewModel,
                onChapterSelected = onChapterSelected
            )
        }
    }
}

/**
 * Flexibly displays a status text
 * @param text The text to display
 */
@Composable
fun StatusText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier
            .padding(top = 24.dp, bottom = 8.dp)
            .fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary
    )
}

/**
 * Displays the search results
 * @param bookViewModel The [BookViewModel] used for state necessary for searching.
 * @param searchViewModel The [SearchViewModel] used to get the search results.
 * @param onChapterSelected The callback to be called when a chapter is selected
 */
@Composable
fun SearchResults(
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    onChapterSelected: (Chapter) -> Unit
) {
    searchViewModel.searchResults.forEach { (chapter, snippets) ->
        Text(
            text = chapter.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(top = 24.dp, bottom = 8.dp)
                .clickable {
                    onChapterSelected(chapter)
                }
        )
        for(i in snippets.indices) {
            HighlightedSnippet(bookViewModel, searchViewModel, snippets[i], i, chapter, onChapterSelected)
        }
    }
}

/**
 * Displays a highlighted snippet of text
 * @param bookViewModel The [BookViewModel] used for state necessary for searching.
 * @param searchViewModel The [SearchViewModel] used to get the search results.
 * @param snippet The snippet of text to display
 * @param idx The index of the snippet
 * @param chapter The chapter the snippet is from
 * @param onChapterSelected The callback to be called when a chapter is selected
 */
@Composable
fun HighlightedSnippet(
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    snippet: String,
    idx: Int,
    chapter: Chapter,
    onChapterSelected: (Chapter) -> Unit
) {
    val highlightedText = highlightQuery(snippet, bookViewModel.searchText)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                onChapterSelected(chapter)
                searchViewModel.selectedSnippetIdx = idx
            }
    ) {
        Text(
            text = highlightedText,
            style = MaterialTheme.typography.bodyMedium
        )
        HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
    }
}

/**
 * Highlights the search query in the text
 * @param text The text to highlight the search query in
 * @param query The search query to highlight
 */
private fun highlightQuery(text: String, query: String): AnnotatedString {
    // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-regex/
    // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-regex-option/
    val regex = Regex(Regex.escape(query), RegexOption.IGNORE_CASE)

    // https://developer.android.com/reference/kotlin/androidx/compose/ui/text/AnnotatedString.Builder
    return buildAnnotatedString {
        append(text)

        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-regex/find-all.html
        regex.findAll(text).forEach { match ->
            // https://stackoverflow.com/questions/66932188/how-to-highlight-specific-word-of-the-text-in-jetpack-compose
            addStyle(
                style = SpanStyle(background = Color.Yellow),
                start = match.range.first,
                end = match.range.last + 1
            )
        }
    }
}

