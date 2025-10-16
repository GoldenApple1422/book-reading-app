package com.example.mobile_dev_project.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart

object NavBarItems {
    val BarItems = listOf(
        BarItem("Home", Icons.Default.Home, NavRoutes.Home.route, "homeItem"),
        BarItem("Download", Icons.Default.ShoppingCart, NavRoutes.Download.route, "downloadItem")
    )
}