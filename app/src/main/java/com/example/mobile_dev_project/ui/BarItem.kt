package com.example.mobile_dev_project.ui

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector

data class BarItem(
    @StringRes val titleResId: Int,
    val image: ImageVector,
    val route: String,
    val testTag: String
)