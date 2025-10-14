@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobile_dev_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Compact
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Expanded
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Medium
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.ui.NavBarItems
import com.example.mobile_dev_project.ui.NavRoutes
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookViewModel
import com.example.mobile_dev_project.ui.screens.DownloadScreen
import com.example.mobile_dev_project.ui.screens.HomeScreen
import com.example.mobile_dev_project.ui.screens.ReadingScreen
import com.example.mobile_dev_project.ui.screens.SearchScreen
import com.example.mobile_dev_project.ui.screens.TableOfContentsScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.utils.AdaptiveNavigationType

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileDevProjectTheme {
                val windowSize = calculateWindowSizeClass(this)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AdaptiveNavigationApp(
                        windowSizeClass = windowSize.widthSizeClass,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 1000)
@Composable
fun GreetingPreview() {
    MobileDevProjectTheme {
        AdaptiveNavigationApp(windowSizeClass = Expanded, modifier = Modifier)
    }
}


@Composable
@ExperimentalMaterial3Api
fun AdaptiveNavigationApp(windowSizeClass: WindowWidthSizeClass, modifier: Modifier) {
    val navController = rememberNavController()
    val bookViewModel: BookViewModel = viewModelInitialization()
    val adaptiveNavigationType = when (windowSizeClass) {
        Compact -> AdaptiveNavigationType.BOTTOM_NAVIGATION
        Medium -> AdaptiveNavigationType.NAVIGATION_RAIL
        else -> AdaptiveNavigationType.PERMANENT_NAVIGATION_DRAWER
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Readroid App",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        },
        bottomBar = {
            if (adaptiveNavigationType == AdaptiveNavigationType.BOTTOM_NAVIGATION) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->
        Row(modifier = modifier.padding(paddingValues)) {
            if (adaptiveNavigationType == AdaptiveNavigationType.PERMANENT_NAVIGATION_DRAWER) {
                PermanentNavigationDrawerComponent(bookViewModel = bookViewModel)
            }
            if (adaptiveNavigationType == AdaptiveNavigationType.NAVIGATION_RAIL) {
                NavigationRailComponent(navController = navController)
            }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.Home.route
                ) {
                    composable(NavRoutes.Home.route) {
                        HomeScreen(
                            bookViewModel = bookViewModel,
                            navController = navController
                        )
                    }
                    composable(NavRoutes.Download.route) { DownloadScreen() }
                    composable(NavRoutes.Reading.route) { ReadingScreen() }
                    composable(NavRoutes.Search.route) { SearchScreen() }
                    composable(NavRoutes.TableOfContents.route) {
                        TableOfContentsScreen(bookViewModel) { chapterIndex ->
                            bookViewModel.setCurrentChapter(chapterIndex)
                            navController.navigate(NavRoutes.Reading.route)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoutes = backStackEntry?.destination?.route
        NavBarItems.BarItems.forEach { navItem ->
            NavigationBarItem(
                selected = currentRoutes == navItem.route,
                onClick = {
                    navController.navigate(navItem.route)
                },
                icon = {
                    Icon(
                        imageVector = navItem.image,
                        contentDescription = navItem.title
                    )
                },
                label = {
                    Text(text = navItem.title)
                },
            )
        }
    }
}

@Composable
fun NavigationRailComponent(navController: NavController) {
    NavigationRail {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoutes = backStackEntry?.destination?.route
        NavBarItems.BarItems.forEach { navItem ->
            NavigationRailItem(
                selected = currentRoutes == navItem.route,
                onClick = { navController.navigate(navItem.route) },
                icon = {
                    Icon(navItem.image, contentDescription = navItem.title)
                },
                label = {
                    Text(text = navItem.title)
                }
            )
        }
    }
}

@Composable
fun PermanentNavigationDrawerComponent(bookViewModel: BookViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoutes = backStackEntry?.destination?.route
    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet {
                Column {
                    Spacer(Modifier.height(12.dp))
                    NavBarItems.BarItems.forEach { navItem ->
                        NavigationDrawerItem(
                            selected = currentRoutes == navItem.route,
                            onClick = {
                                navController.navigate(navItem.route)
                            },
                            icon = {
                                Icon(navItem.image, contentDescription = navItem.title)
                            },
                            label = { Text(text = navItem.title) }
                        )
                    }
                }
            }
        },
        content = {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.Home.route
                ) {
                    composable(NavRoutes.Home.route) {
                        HomeScreen(
                            bookViewModel = bookViewModel,
                            navController = navController
                        )
                    }
                    composable(NavRoutes.Download.route) { DownloadScreen() }
                    composable(NavRoutes.Reading.route) { ReadingScreen() }
                    composable(NavRoutes.Search.route) { SearchScreen() }
                    composable(NavRoutes.TableOfContents.route) {
                        TableOfContentsScreen(bookViewModel) { chapterIndex ->
                            bookViewModel.setCurrentChapter(chapterIndex)
                            navController.navigate(NavRoutes.Reading.route)
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun viewModelInitialization(): BookViewModel {
    val book1Title = stringResource(R.string.book1)
    val book2Title = stringResource(R.string.book2)
    val book3Title = stringResource(R.string.book3)
    val chapters = stringArrayResource(R.array.chapters).toList()
    val bookImage = R.drawable.tempbookimage
    val baseBooks = mutableListOf<Book>()
    baseBooks.add(Book(book1Title, bookImage, chapters, null))
    baseBooks.add(Book(book2Title, bookImage, chapters, null))
    baseBooks.add(Book(book3Title, bookImage, chapters, null))
    val factory = viewModelFactory {
        initializer { BookViewModel(baseBooks) }
    }
    return viewModel(factory = factory)
}


@Composable
fun rememberImmersiveController(): Pair<Boolean, () -> Unit> {
    val view = LocalView.current
    val activity = view.context as? Activity
    val window = activity?.window
    val controller = window?.let { WindowCompat.getInsetsController(it, view) }

    var isImmersive by remember { mutableStateOf(false) }

    val toggleImmersive = {
        if (isImmersive) {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        }
        isImmersive = !isImmersive
    }

    LaunchedEffect(Unit) {
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    return isImmersive to toggleImmersive
}

@Composable
private fun NavHostContainer(
    navController: NavHostController, bookViewModel: BookViewModel, toggleImmersive: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController, startDestination = NavRoutes.Home.route
        ) {
            composable(NavRoutes.Home.route) {
                HomeScreen(bookViewModel, navController)
            }
            composable(NavRoutes.Download.route) { DownloadScreen() }
            composable(NavRoutes.Search.route) { SearchScreen() }
            composable(NavRoutes.Reading.route) {
                ReadingScreen(onToggleImmersive = toggleImmersive)
            }
            composable(NavRoutes.TableOfContents.route) {
                TableOfContentsScreen(
                    bookViewModel = bookViewModel, onChapterSelected = { index ->
                        bookViewModel.setCurrentChapter(index)
                        navController.navigate(NavRoutes.Reading.route)
                    }, onToggleImmersive = toggleImmersive
                )
            }
        }
    }
}
