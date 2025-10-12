package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.data.BookViewModel

@Composable
fun HomeScreen(bookViewModel: BookViewModel, navController: NavController) {
    Text("Home Screen")
    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ){
        for(book in bookViewModel.books){
            Image(painter = painterResource(book.bookImageRes), contentDescription = null)
            Text(book.title)
            Text(""+book.lastAccessedAt)
        }
        bookViewModel.setDisplayedBook(stringResource(R.string.book1))
        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
        bookViewModel.setDisplayedBook(stringResource(R.string.book3))
        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        bookViewModel.previousChapter()
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        bookViewModel.nextChapter()
        bookViewModel.nextChapter()
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")


    }
}