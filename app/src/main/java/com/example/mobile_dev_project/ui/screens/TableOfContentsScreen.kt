package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.ui.BookViewModel

/**
 * The Table of Content Screen for the currently selected book.
 *
 * @param modifier Modifier used for instrumentation testing.
 * @param bookViewModel The [BookViewModel] used for state values related to the current book.
 * @param onChapterSelected Callback for handling navigation when a user selects a chapter.
 * @param onToggleImmersive Callback used for toggling immersive mode.
 */
@Composable
fun TableOfContentsScreen(
    modifier: Modifier = Modifier,
    bookViewModel: BookViewModel = viewModel(),
    onChapterSelected: (Int) -> Unit,
    onToggleImmersive: () -> Unit,
) {
    val book by bookViewModel.displayedBook.collectAsState()

    if (book == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ToCRootNoBook"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_book_selected),
                modifier = Modifier.testTag("NoBookSelectedMessage")
            )
        }
        return
    }

    Box(
        Modifier
            .fillMaxSize()
            .testTag("ToCRoot")
    ) {
        Box(
            Modifier
                .matchParentSize()
                .clickable { onToggleImmersive() }
                .testTag("ImmersiveToggleArea"))

        Column(
            Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.spacing_medium))
                .testTag("ToCColumn")
        ) {
            ToCHeader(book!!.title, book!!.description, book!!.author, book!!.language)
            Spacer(
                Modifier
                    .height(dimensionResource(R.dimen.spacing_medium))
                    .testTag("ToCSpacer")
            )
//            ToCList(chapters = book.sampleChapters, onChapterSelected = onChapterSelected)
            val chapters by bookViewModel.allChapters.collectAsState()
            ToCList(
                chapters = chapters, onChapterSelected = onChapterSelected
            )
        }
    }
}

/**
 * The header for the [TableOfContentsScreen] with title and label.
 *
 * @param bookTitle The title of the book currently displayed.
 */
@Composable
private fun ToCHeader(bookTitle: String, bookDescription: String, bookAuthor: String, bookLanguage: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = dimensionResource(R.dimen.spacing_small))
            .testTag("ToCHeader")
    ) {
        Text(
            text = bookTitle,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(
                    top = dimensionResource(R.dimen.spacing_small),
                    start = dimensionResource(R.dimen.spacing_xsmall)
                )
                .testTag("ToCBookTitle")
        )
        ToCDescription(bookDescription, bookAuthor, bookLanguage)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
            modifier = Modifier
                .padding(
                    top = dimensionResource(R.dimen.spacing_small),
                    start = dimensionResource(R.dimen.spacing_xsmall)
                )
                .testTag("ToCLabelRow")
        ) {
            Text(
                text = stringResource(R.string.table_of_contents_label),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f),
                modifier = Modifier.testTag("ToCSubtitle")
            )
            Icon(
                imageVector = Icons.AutoMirrored.Default.ArrowForward,
                contentDescription = stringResource(R.string.navigate_forward),
                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f)
            )
        }
    }
}
@Composable
private fun ToCDescription(description: String, author: String, language: String){
    Column(
        modifier = Modifier
            .padding(
                top = dimensionResource(R.dimen.spacing_small),
                start = dimensionResource(R.dimen.spacing_xsmall)
            )
            .testTag("ToCDescriptionRow")
    ) {
        Text(
            text = author,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("ToCAuthorText")
        )
        Text(
            text = description,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("ToCDescriptionText")
        )
        Text(
            text = language,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("ToCLanguageText")
        )


    }

}

/**
 * The list of chapters for the [TableOfContentsScreen] of the currently selected book.
 *
 * @param chapters The list of chapters to display.
 * @param onChapterSelected Callback used to navigate to the chapter selected by the user.
 */
@Composable
private fun ToCList(chapters: List<Chapter>, onChapterSelected: (Int) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
        modifier = Modifier.testTag("ToCList")
    ) {
        itemsIndexed(chapters) { index, chapter ->
            ToCListItem(
                title = chapter.title, index = index, placeholder = chapter.contentPreview, onClick = { onChapterSelected(index) })
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            if (index < chapters.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                    thickness = dimensionResource(R.dimen.thickness_xsmall),
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_small))
                )
            }
        }
    }
}

/**
 * Chapter list item in the list of the [ToCList] of chapters.
 *
 * @param title The title of the chapter.
 * @param index The index of the chapter.
 * @param onClick Callback used for navigation to the selected chapter on click.
 */
@Composable
private fun ToCListItem(title: String, index: Int, placeholder: String, onClick: () -> Unit) {
    Surface(
        tonalElevation = dimensionResource(R.dimen.elevation_high),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("ToCListItem_$index")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = dimensionResource(R.dimen.spacing_medium),
                    horizontal = dimensionResource(R.dimen.spacing_large)
                )
                .testTag("ToCListItemContent_$index")
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("ToCListItemTitle_$index"),
            )/* TODO: Replace with snippet from actual chapter later */
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("ToCListItemSnippet_$index")
            )
        }
    }
}

/**
 * Preview function for displaying the [TableOfContentsScreen]
 */
//@SuppressLint("ViewModelConstructorInComposable")
//@Preview(showBackground = true, widthDp = 400)
//@Composable
//fun TableOfContentsPreview() {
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
//        TableOfContentsScreen(
//            bookViewModel = mockViewModel,
//            onChapterSelected = { /* Callback stub for preview */ },
//            onToggleImmersive = { /* Callback stub for preview */ })
//    }
//}

