package com.example.mobile_dev_project.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import com.example.mobile_dev_project.R

object NavBarItems {
    val BarItems = listOf(
        BarItem(R.string.nav_home, Icons.Default.Home, NavRoutes.Home.route, "homeItem"),
        BarItem(R.string.nav_download, Icons.Default.ShoppingCart, NavRoutes.Download.route, "downloadItem")
    )
}