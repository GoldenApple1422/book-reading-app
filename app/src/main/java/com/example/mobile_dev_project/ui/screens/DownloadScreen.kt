package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookData
import com.example.mobile_dev_project.data.FileRepository
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import androidx.annotation.StringRes
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


/**
 * The Download Screen for the Readroid App.
 * @param bookViewModel The [BookViewModel] used for downloading the book.
 * @param modifier The modifier used for instrumentation testing.
 */
@Composable
fun DownloadScreen(bookViewModel: BookViewModel, modifier: Modifier = Modifier) {
    var url by rememberSaveable { mutableStateOf("") }
    // https://stackoverflow.com/questions/77705334/observing-a-variables-state-within-a-viewmodel
    val isDownloading by bookViewModel.isDownloading.collectAsState()
    val vmStatusId by bookViewModel.statusMessageId.collectAsState()
    // Extra status message id so it can be set to null when the screen is initially rendered
    var statusMessageId by rememberSaveable { mutableStateOf<Int?>(null) }

    // https://developer.android.com/develop/ui/compose/side-effects
    // and Lecture Week 10
    LaunchedEffect(vmStatusId) {
        statusMessageId = vmStatusId
    }

    // Taken from Lecture Week 10
    LaunchedEffect(key1 = Unit) {
        // Reset status message
        statusMessageId = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.spacing_large))
            .padding(top = dimensionResource(R.dimen.spacing_xlarge))
            .verticalScroll(rememberScrollState())
            .testTag("DownloadRoot"),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("DownloadTopSection")
        ) {
            DownloadTitle()
            DownloadUrlInput(url, isDownloading) { url = it }
            DownloadHelpText()
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.spacing_large))
                .testTag("DownloadBottomSection")
        ) {
            DownloadActionButton(
                url = url,
                isDownloading = isDownloading,
                onDownload = {
                    bookViewModel.downloadBookFromUrl(url)
                }
            )
            DownloadStatusMessage(statusMessageId)
            DownloadHintText()
        }
    }
}

/**
 * The Title section for the Download Screen.
 * Includes a Text composable with the page title.
 */
@Composable
private fun DownloadTitle() {
    Text(
        text = stringResource(R.string.download_a_new_book_title),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier
            .padding(dimensionResource(R.dimen.spacing_large))
            .testTag("DownloadTitle"),
    )
}

/**
 * The TextField input for the Download Screen.
 *
 * @param url The [String] URL state value.
 * @param isDownloading [Boolean] that indicates if currently in progress.
 * @param onUrlChange Callback that updates URL when user inputs text.
 */
@Composable
private fun DownloadUrlInput(url: String, isDownloading: Boolean, onUrlChange: (String) -> Unit) {
    TextField(
        value = url,
        onValueChange = onUrlChange,
        label = { Text(stringResource(R.string.book_url)) },
        enabled = !isDownloading,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("DownloadTextField")
    )
}

/**
 * Help text that provides the user information on what to do.
 */
@Composable
private fun DownloadHelpText() {
    Text(
        text = stringResource(R.string.download_screen_help_text),
        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("DownloadHelpText")
    )
}

/**
 * The download button for the Download Screen.
 *
 * @param url The stateful [String] URL to download from.
 * @param isDownloading [Boolean] state value used for deciding when to display progress indicator.
 * @param onDownload Callback that processes the download of the HTML book.
 */
@Composable
private fun DownloadActionButton(url: String, isDownloading: Boolean, onDownload: () -> Unit) {
    Button(
        onClick = onDownload,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("DownloadButton"),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.spacing_small))
                .testTag("DownloadButtonRow"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isDownloading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = dimensionResource(R.dimen.loading_indicator_stroke),
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.loading_indicator_size))
                        .padding(dimensionResource(R.dimen.spacing_xsmall))
                        .testTag("DownloadProgress"),
                )
                Text(stringResource(R.string.downloading))
            } else {
                Text(stringResource(R.string.download_book))
            }
        }
    }
}

/**
 * Status message that gives the user feedback about the status of their download.
 *
 * @param statusMessageId The string resource ID of the status message to display, can be null.
 */
@Composable
private fun DownloadStatusMessage(@StringRes statusMessageId: Int?) {
    // Scope function source: https://kotlinlang.org/docs/scope-functions.html#let
    statusMessageId?.let {
        Text(
            text = stringResource(it), style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.primary
            ), textAlign = TextAlign.Center,
            modifier = Modifier.testTag("DownloadStatusMessage")
        )
    }
}

/**
 * Hint text that tells the user the formats of books they can download.
 */
@Composable
private fun DownloadHintText() {
    Text(
        text = stringResource(R.string.supported_formats),
        style = MaterialTheme.typography.labelMedium.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("DownloadHintText")
    )
}

/**
 * Preview function for displaying the [DownloadScreen]
 */
@SuppressLint("ViewModelConstructorInComposable")
@Composable
@Preview(showBackground = true, widthDp = 400)
fun DownloadScreenPreview() {
    val sampleBook = Book(
        title = "Sample Book Title",
        bookImageRes = R.drawable.tempbookimage,
        sampleChapters = listOf(
            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
        ),
        lastAccessedAt = LocalDateTime.now()
    )
    val bookData = listOf(BookData("Sample Book Title", "url"))
    val mockViewModel = BookViewModel(listOf(sampleBook), bookData, null)
    MobileDevProjectTheme {
        DownloadScreen(mockViewModel)
    }
}

