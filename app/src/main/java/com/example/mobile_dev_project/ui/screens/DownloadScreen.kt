package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobile_dev_project.R

@Composable
@Preview(showBackground = true, widthDp = 1000)
fun DownloadScreenPreview () {
    DownloadScreen()
}

@Composable
fun DownloadScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_small))
    ) {
        Text(
            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_large)),
            text = "Download a New Book",
            style = MaterialTheme.typography.headlineMedium
        )

        TextField(
            value = "",
            onValueChange = {},
            label = { Text("Enter Book URL") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { /* TODO: implement download */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Press to Download Book")
        }
    }
}