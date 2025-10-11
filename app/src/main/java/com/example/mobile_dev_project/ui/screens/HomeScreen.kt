package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.mobile_dev_project.ui.data.BookViewModel

@Composable
fun HomeScreen(bookViewModel: BookViewModel, navController: NavController) {
    Text("Home Screen")
}