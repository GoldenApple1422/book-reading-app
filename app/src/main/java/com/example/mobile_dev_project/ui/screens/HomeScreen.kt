package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.NavRoutes
import com.example.mobile_dev_project.ui.data.BookViewModel

@Composable
fun HomeScreen(bookViewModel: BookViewModel, navController: NavController) {

    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ){
        Text("Home Screen")
        for(book in bookViewModel.books){
//            Image(painter = painterResource(book.bookImageRes), contentDescription = null)
            Text(book.title +", Last Accessed at "+book.formatTime())
        }
        var book1Resource = stringResource(R.string.book1)
        Button(onClick = {bookViewModel.setDisplayedBook(book1Resource)}){
            Text("Click me to set displayed book to book1")
        }
        var book3Resource = stringResource(R.string.book3)
        Button(onClick = {bookViewModel.setDisplayedBook(book3Resource)} ){
            Text("Click me to set displayed book to book3")
        }
        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        bookViewModel.previousChapter()
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        bookViewModel.nextChapter()
        bookViewModel.nextChapter()
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        bookViewModel.setCurrentChapter(1)
        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
        Button(onClick = { navController.navigate(NavRoutes.TableOfContents.route)}) { Text("Table of Contents") }
    }
}