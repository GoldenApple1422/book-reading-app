package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.sharp.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardElevation
import androidx.compose.material3.CardElevation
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
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.ui.NavRoutes
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.viewModelInitialization
import java.time.LocalDateTime

@Composable
fun HomeScreen(bookViewModel: BookViewModel, navController: NavController, onToggleImmersive: () -> Unit) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleImmersive() },
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(
                text = stringResource(R.string.home),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary)
            Text(
                text = stringResource(R.string.app_information),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
//        https://developer.android.com/develop/ui/compose/components/divider
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_small)),
                thickness = dimensionResource(R.dimen.loading_indicator_stroke),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            BookShelfTitle()
            ListLayout(books = bookViewModel.books,bookViewModel = bookViewModel, navController = navController)
        }



}
@Composable
fun BookShelfTitle(){
    Row  (
        modifier = Modifier
            .padding(dimensionResource(R.dimen.spacing_large))
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically){
        Text(
            text = stringResource(R.string.bookshelf),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Forward Arrow",
            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
            )

    }
}
@Composable
fun ListLayout(books: List<Book>,bookViewModel: BookViewModel, navController: NavController){
    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ){
        for(book in books){
            BookCard(onCardClick = {
                bookViewModel.setDisplayedBook(book.title)
                navController.navigate(NavRoutes.TableOfContents.route)
            }, book = book)
        }
    }

}
@Composable
fun BookCard(onCardClick: () -> Unit, book: Book){
    //From https://developer.android.com/develop/ui/compose/components/card
    Card(
        modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.spacing_small)).clickable { onCardClick() },
        elevation = cardElevation(dimensionResource(R.dimen.elevation_medium)),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ){
        Row(
            modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.spacing_small)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardImage(book = book)
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_medium)))
            CardInformation(book = book)
        }
    }
}

@Composable
fun CardImage(book: Book){
    Image(
        painter = painterResource(book.bookImageRes), contentDescription = "Cover",
        modifier = Modifier
            .size(dimensionResource(R.dimen.image_size_medium))
            .clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun CardInformation(book: Book){
        Column(modifier = Modifier
            .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ){
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.number_of_chapters) +" "+ book.sampleChapters.size,
                style = MaterialTheme.typography.titleMedium)
            val accessedString = book.formatTime() ?: stringResource(R.string.not_accessed)
            Text(text = stringResource(R.string.last_read) + " "+ accessedString, style = MaterialTheme.typography.titleSmall)
        }
}


@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun HomeScreenPreview(){
    val sampleBook = Book(
        title = "Sample Book Title",
        bookImageRes = R.drawable.tempbookimage,
        sampleChapters = listOf(
            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
        ),
        lastAccessedAt = LocalDateTime.now()
    )
    val mockViewModel = BookViewModel(listOf(sampleBook))
    MobileDevProjectTheme {
        HomeScreen(bookViewModel = mockViewModel, navController = rememberNavController(), onToggleImmersive = {})
    }
}