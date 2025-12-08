package com.example.mobile_dev_project.ui

sealed class NavRoutes(
    val route: String
) {
    object Home : NavRoutes("home")
    object Download : NavRoutes("download")
    object Reading : NavRoutes("reading")
    object Search : NavRoutes("search")
    object TableOfContents : NavRoutes("table-of-contents")
}
