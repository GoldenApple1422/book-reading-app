package com.example.mobile_dev_project.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.sharp.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.viewModelInitialization
import androidx.compose.material3.Icon

@Composable
fun HomeScreen(bookViewModel: BookViewModel, navController: NavController) {

    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = stringResource(R.string.home),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary)
        Text(
            text = stringResource(R.string.app_information),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_small)),
            thickness = dimensionResource(R.dimen.loading_indicator_stroke),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        BookShelfTitle(bookViewModel = bookViewModel)
//        for(book in bookViewModel.books){
////            Image(painter = painterResource(book.bookImageRes), contentDescription = null)
//            Text(book.title +", Last Accessed at "+book.formatTime())
//        }
//        var book1Resource = stringResource(R.string.book1)
//        Button(onClick = {bookViewModel.setDisplayedBook(book1Resource)}){
//            Text("Click me to set displayed book to book1")
//        }
//        var book3Resource = stringResource(R.string.book3)
//        Button(onClick = {bookViewModel.setDisplayedBook(book3Resource)} ){
//            Text("Click me to set displayed book to book3")
//        }
//        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
//        Text(bookViewModel.displayedBook?.title ?: "no displayed book")
//        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
//        bookViewModel.previousChapter()
//        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
//        bookViewModel.nextChapter()
//        bookViewModel.nextChapter()
//        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")
//        bookViewModel.setCurrentChapter(1)
//        Text(bookViewModel.getCurrentChapter() ?: "no current chapter")

    }
}
@Composable
fun BookShelfTitle(bookViewModel: BookViewModel){
    Row  (
        modifier = Modifier
            .padding(dimensionResource(R.dimen.spacing_large))
            .fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween){
        Text(
            text = stringResource(R.string.bookshelf),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Button(
            onClick = {}
        ){
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                contentDescription = "List Layout"
            )
        }
    }
}
@Composable
fun ListLayout(bookViewModel: BookViewModel, navController: NavController){

}
@Composable
fun GridLayout(bookViewModel: BookViewModel, navController: NavController){

}
@Composable
fun BookCard(onCardClick: () -> Unit, book: Book){

}
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun HomeScreenPreview(){
    MobileDevProjectTheme {
        HomeScreen(bookViewModel = viewModelInitialization(), navController = rememberNavController())
    }
}

