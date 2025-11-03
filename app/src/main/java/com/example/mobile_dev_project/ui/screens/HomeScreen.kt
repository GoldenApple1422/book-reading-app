package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardElevation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Metadata
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.NavRoutes
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * The Home Screen for the Readroid App.
 *
 * @param bookViewModel The [BookViewModel] for application state.
 * @param navController The [NavController] for navigating to the selected [Book].
 * @param onToggleImmersive A callback that enables toggling immersive mode.
 */
@Composable
fun HomeScreen(
    modifier: Modifier,
    bookViewModel: BookViewModel,
    navController: NavController,
    onToggleImmersive: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleImmersive() }
            .padding(horizontal = dimensionResource(R.dimen.spacing_small))
            .testTag("homeScreenColumn"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Logo()
        Text(
            text = stringResource(R.string.app_information),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("appInformationText")
        )
//        https://developer.android.com/develop/ui/compose/components/divider
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_small))
                .testTag("homeDivider"),
            thickness = dimensionResource(R.dimen.loading_indicator_stroke),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        BookShelfTitle()
        ListLayout(
            books = bookViewModel.allBooks,
            bookViewModel = bookViewModel,
            navController = navController
        )
    }
}

@Composable
private fun Logo() {
    Image(
        painter = painterResource(R.drawable.croppedlogo),
        contentDescription = stringResource(R.string.logo),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(dimensionResource(R.dimen.logo_size))
            .clip(MaterialTheme.shapes.extraLarge)
            .border(
                dimensionResource(R.dimen.logo_border),
                MaterialTheme.colorScheme.primary,
                MaterialTheme.shapes.extraLarge
            )
            .testTag("applicationLogo")
    )
    Text(
        text = stringResource(R.string.home),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(vertical = dimensionResource(R.dimen.spacing_small))
            .testTag("homeTitleText")
    )
}

/**
 * The title for the [Book] shelf of the [HomeScreen].
 */
@Composable
fun BookShelfTitle() {
    Row(
        modifier = Modifier
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_large),
                vertical = dimensionResource(R.dimen.spacing_small)
            )
            .fillMaxWidth()
            .testTag("bookShelfTitleRow"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.bookshelf),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
            modifier = Modifier.testTag("bookShelfTitleText"),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Forward Arrow",
            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
            modifier = Modifier.testTag("bookShelfArrowIcon")
        )

    }
}

/**
 * The list of books on the [Book] shelf.
 *
 * @param books The list of books to display on the books shelf.
 * @param bookViewModel The [BookViewModel] for state functionality.
 * @param navController The [NavController] for navigation to the selected [Book].
 */
@Composable
fun ListLayout(
    books: StateFlow<List<Book>>,
    bookViewModel: BookViewModel,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("bookListColumn"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val bookList by books.collectAsState()
        if(bookList.isNotEmpty()){
            BookList(bookList, bookViewModel, navController)
        }else{
            Text(
                text = stringResource(R.string.no_books),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.spacing_small))
                    .testTag("noBookText")
            )
        }

    }

}

@Composable
private fun BookList(
    bookList: List<Book>,
    bookViewModel: BookViewModel,
    navController: NavController
) {
    for (book in bookList) {
        val chapterSize by bookViewModel.getChapterSize(book.bookId).collectAsState()
        val metadata by bookViewModel.getMetadata(book.bookId).collectAsState()
        BookCard(
            onCardClick = {
                bookViewModel.setDisplayedBook(book.bookId)
                navController.navigate(NavRoutes.TableOfContents.route)
            },
            book = book,
            chapterSize = chapterSize ?: 0,
            metadata = metadata
        )
        Spacer(
            Modifier
                .height(dimensionResource(R.dimen.spacing_small))
                .testTag("bookListSpacer")
        )
    }
}

/**
 * The individual [Book] item in the book shelf.
 *
 * @param onCardClick The Callback used for navigation on item click.
 * @param book The [Book] to display.
 */
@Composable
fun BookCard(onCardClick: () -> Unit, book: Book, chapterSize: Int, metadata: List<Metadata>?) {
    //From https://developer.android.com/develop/ui/compose/components/card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.card_size))
            .padding(dimensionResource(R.dimen.spacing_small))
            .clickable { onCardClick() }
            .testTag("bookListCard"),
        elevation = cardElevation(dimensionResource(R.dimen.elevation_high)),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_small))
                .testTag("bookCardRow"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardImage(book = book)
            Spacer(
                modifier = Modifier
                    .width(dimensionResource(R.dimen.spacing_medium))
                    .testTag("bookCardSpacer")
            )
            CardInformation(book = book, chapterSize = chapterSize, metadata = metadata)
        }
    }
}

/**
 * The books cover image.
 *
 * @param book The [Book] we are displaying the cover of.
 */
@Composable
fun CardImage(book: Book) {
    AsyncImage(
        model = book.coverImagePath,
        contentDescription = stringResource(R.string.cover),
        modifier = Modifier
            .width(dimensionResource(R.dimen.image_size_medium))
            .clip(MaterialTheme.shapes.small)
            .testTag("bookCardImage"),
        contentScale = ContentScale.Crop
    )
}

/**
 * The information about the book (title, num chapters, last accessed)
 *
 * @param book The [Book] we are displaying the information of.
 */
@Composable
fun CardInformation(book: Book, chapterSize: Int, metadata: List<Metadata>?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bookCardInformationColumn"),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        val (subject, rights) = getMetaData(metadata)
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.testTag("bookCardTitleText")
        )
        Text(
            text = stringResource(R.string.number_of_chapters) + " " + chapterSize,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("bookCardChapterNumberText")
        )
        CardMetadata(subject, rights)

        val accessedString = getAccessString(book)

        Text(
            text = accessedString,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("bookCardLastAccessedTest")
        )
    }
}

@Composable
private fun getMetaData(metadata: List<Metadata>?): Pair<String, String> {
    var subject = ""
    var rights = ""
    if (metadata != null) {
        for (data in metadata) {
            if (data.key == "Subject") {
                subject = data.value
            }
            if (data.key == "Rights") {
                rights = data.value
            }
        }
    }
    return Pair(subject, rights)
}

@Composable
private fun getAccessString(book: Book): String {
    var accessedString = stringResource(R.string.added_at) + " " + formatTime(book.dateAdded!!)
    if (book.lastAccessed != null) {
        accessedString =
            stringResource(R.string.last_read) + " " + formatTime(book.lastAccessed!!)
    }
    return accessedString
}

@Composable
private fun CardMetadata(subject: String, rights: String) {
    Text(
        text = stringResource(R.string.subject) + " " + subject,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.testTag("bookCardChapterNumberText")
    )
    Text(
        text = stringResource(R.string.rights) + " " + rights,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.testTag("bookCardChapterNumberText")
    )
}

fun formatTime(time: LocalDateTime): String {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    return time.format(formatter)
}

/**
 * Previews the [HomeScreen] in light and dark mode.
 *
 * @source https://developer.android.com/develop/ui/compose/tooling/previews#ui-mode
 */
//@SuppressLint("ViewModelConstructorInComposable")
//@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
//@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
//@Composable
//fun HomeScreenPreview() {
//    val sampleBook = Book(
//        title = "Sample Book Title",
//        bookImageRes = R.drawable.tempbookimage,
//        sampleChapters = listOf(
//            "Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5"
//        ),
//        lastAccessedAt = LocalDateTime.now()
//    )
//    val bookData = listOf(BookData("Sample Book Title", "url"))
//    val mockViewModel = BookViewModel(listOf(sampleBook), bookData, null)
//    MobileDevProjectTheme {
//        HomeScreen(
//            modifier = Modifier,
//            bookViewModel = mockViewModel,
//            navController = rememberNavController(),
//            onToggleImmersive = {})
//    }
//}
