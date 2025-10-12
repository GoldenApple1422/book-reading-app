package com.example.mobile_dev_project.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import kotlinx.coroutines.launch

@Composable
@Preview(showBackground = true, widthDp = 400)
fun DownloadScreenPreview() {
    MobileDevProjectTheme {
        DownloadScreen()
    }
}

@Composable
fun DownloadScreen() {
    var url by rememberSaveable { mutableStateOf("") }
    var isDownloading by rememberSaveable { mutableStateOf(false) }
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.spacing_large))
            .padding(top = dimensionResource(R.dimen.spacing_xlarge)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen Title
        Text(
            text = stringResource(R.string.download_a_new_book_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_large)),
        )

        // URL Input Field
        TextField(
            value = url,
            onValueChange = { url = it },
            label = { Text(stringResource(R.string.book_url)) },
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        // Help Text
        Text(
            text = stringResource(R.string.download_screen_help_text),
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Download Button
        // Coroutines source: https://developer.android.com/kotlin/coroutines
        Button(
            onClick = {
                /* TODO: Implement actual downloading functionality */

                // Simulate download
                isDownloading = true
                statusMessage = null

                // Simulated async delay
                // We will replace with actual ViewModel
                kotlinx.coroutines.GlobalScope.launch {
                    kotlinx.coroutines.delay(1500)
                    isDownloading = false
                    statusMessage =
                        "Book downloaded successfully!"/* TODO: Change to string resource when download implemented */
                }
            },
            enabled = url.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.spacing_small)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = dimensionResource(R.dimen.loading_indicator_stroke),
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.loading_indicator_size))
                            .padding(dimensionResource(R.dimen.spacing_xsmall)),
                    )
                    Text(stringResource(R.string.downloading))
                } else {
                    Text(stringResource(R.string.download_book))
                }
            }
        }

        // Status Message
        // Scope function source: https://kotlinlang.org/docs/scope-functions.html#let
        statusMessage?.let {
            Text(
                text = it, style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.primary
                ), textAlign = TextAlign.Center
            )
        }

        // Hint Text
        Text(
            text = stringResource(R.string.supported_formats),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            textAlign = TextAlign.Center
        )
    }
}