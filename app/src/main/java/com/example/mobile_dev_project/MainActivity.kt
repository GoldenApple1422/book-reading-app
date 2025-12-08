@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobile_dev_project

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Compact
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Companion.Medium
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.ui.BookViewModel
import com.example.mobile_dev_project.ui.NavBarItems
import com.example.mobile_dev_project.ui.NavRoutes
import com.example.mobile_dev_project.ui.SearchViewModel
import com.example.mobile_dev_project.ui.TtsViewModel
import com.example.mobile_dev_project.ui.screens.DownloadScreen
import com.example.mobile_dev_project.ui.screens.HomeScreen
import com.example.mobile_dev_project.ui.screens.ReadingScreen
import com.example.mobile_dev_project.ui.screens.SearchScreen
import com.example.mobile_dev_project.ui.screens.TableOfContentsScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.utils.AdaptiveNavigationType
import dagger.hilt.android.AndroidEntryPoint
import java.io.File


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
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
@Preview(showBackground = true, widthDp = 400)
@Composable
fun AdaptiveAppPreview() {
    MobileDevProjectTheme {
        AdaptiveNavigationApp(windowSizeClass = Compact, modifier = Modifier)
    }
}

// Adaptive Navigation source:
// Carlton Davis: https://gitlab.com/crdavis/adaptivenavigationegcode
@Composable
@ExperimentalMaterial3Api
fun AdaptiveNavigationApp(windowSizeClass: WindowWidthSizeClass, modifier: Modifier) {
    val navController = rememberNavController()
    val bookViewModel: BookViewModel = hiltViewModel()
    val ttsViewModel: TtsViewModel = hiltViewModel()
    val searchViewModel: SearchViewModel = hiltViewModel()
    val (isImmersive, toggleImmersive) = rememberImmersiveController()
    val adaptiveNavigationType = when (windowSizeClass) {
        Compact -> AdaptiveNavigationType.BOTTOM_NAVIGATION
        Medium -> AdaptiveNavigationType.NAVIGATION_RAIL
        else -> AdaptiveNavigationType.PERMANENT_NAVIGATION_DRAWER
    }
    bookViewModel.downloadInitialBooks(stringArrayResource(R.array.book_urls))
    AdaptiveScaffold(
        navController = navController,
        bookViewModel = bookViewModel,
        ttsViewModel = ttsViewModel,
        searchViewModel = searchViewModel,
        adaptiveNavigationType = adaptiveNavigationType,
        isImmersive = isImmersive,
        toggleImmersive = toggleImmersive,
        modifier = modifier
    )
}

@Composable
fun AdaptiveScaffold(
    navController: NavHostController,
    bookViewModel: BookViewModel,
    ttsViewModel: TtsViewModel,
    searchViewModel: SearchViewModel,
    adaptiveNavigationType: AdaptiveNavigationType,
    isImmersive: Boolean,
    toggleImmersive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(topBar = {
        if (!isImmersive) TopBar(
            navController, bookViewModel = bookViewModel, ttsViewModel = ttsViewModel
        )
    }, bottomBar = {
        if (!isImmersive && adaptiveNavigationType == AdaptiveNavigationType.BOTTOM_NAVIGATION) {
            BottomNavigationBar(navController = navController, ttsViewModel = ttsViewModel)
        }
    }) { paddingValues ->
        AdaptiveNavigationLayout(
            navController = navController,
            bookViewModel = bookViewModel,
            searchViewModel = searchViewModel,
            ttsViewModel = ttsViewModel,
            adaptiveNavigationType = adaptiveNavigationType,
            isImmersive = isImmersive,
            toggleImmersive = toggleImmersive,
            modifier = modifier.padding(paddingValues)
        )
    }
}

@Composable
fun AdaptiveNavigationLayout(
    navController: NavHostController,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    ttsViewModel: TtsViewModel,
    adaptiveNavigationType: AdaptiveNavigationType,
    isImmersive: Boolean,
    toggleImmersive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        when (adaptiveNavigationType) {
            AdaptiveNavigationType.PERMANENT_NAVIGATION_DRAWER -> {
                if (!isImmersive) {
                    PermanentNavigationDrawerComponent(
                        navController = navController, ttsViewModel = ttsViewModel
                    ) {
                        AppNavHostContainer(
                            navController,
                            bookViewModel,
                            searchViewModel,
                            ttsViewModel,
                            toggleImmersive
                        )
                    }
                } else {
                    AppNavHostContainer(
                        navController,
                        bookViewModel,
                        searchViewModel,
                        ttsViewModel,
                        toggleImmersive
                    )
                }
            }

            AdaptiveNavigationType.NAVIGATION_RAIL -> {
                Row {
                    if (!isImmersive) NavigationRailComponent(navController, ttsViewModel)
                    AppNavHostContainer(
                        navController,
                        bookViewModel,
                        searchViewModel,
                        ttsViewModel,
                        toggleImmersive
                    )
                }
            }

            AdaptiveNavigationType.BOTTOM_NAVIGATION -> {
                AppNavHostContainer(
                    navController,
                    bookViewModel,
                    searchViewModel,
                    ttsViewModel,
                    toggleImmersive
                )
            }
        }
    }
}

@Composable
private fun AppNavHostContainer(
    navController: NavHostController,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    ttsViewModel: TtsViewModel,
    toggleImmersive: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        // Source: Navigation Compose official docs
        NavHost(
            navController = navController, startDestination = NavRoutes.Home.route
        ) {
            composable(NavRoutes.Home.route) {
                HomeScreen(
                    modifier = Modifier,
                    bookViewModel,
                    navController,
                    onToggleImmersive = toggleImmersive
                )
            }
            composable(NavRoutes.Download.route) { DownloadScreen(bookViewModel) }
            composable(NavRoutes.Search.route) {
                SearchScreen(
                    bookViewModel = bookViewModel,
                    searchViewModel = searchViewModel,
                    onChapterSelected = { chapter: Chapter ->
                        bookViewModel.setCurrentChapter(chapter)
                        navController.popBackStack()
                        navController.navigate(NavRoutes.Reading.route)
                    })
            }
            composable(NavRoutes.Reading.route) {
                ReadingScreen(
                    bookViewModel = bookViewModel,
                    searchViewModel = searchViewModel,
                    ttsViewModel = ttsViewModel,
                    onToggleImmersive = toggleImmersive
                )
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

@Composable
fun TopBar(
    navController: NavHostController, bookViewModel: BookViewModel, ttsViewModel: TtsViewModel
) {
    // Source Stackoverflow:
    // https://stackoverflow.com/questions/66493551/jetpack-compose-navigation-get-route-of-current-destination-as-string
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    TopAppBar(
        title = {
            if (currentRoute == NavRoutes.Home.route) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }, navigationIcon = {
            if (currentRoute != NavRoutes.Home.route) {
                IconButton(
                    onClick = {
                        navController.popBackStack()
                        if (ttsViewModel.ttsColor.value == Color(0xFF84D6C3) ||
                            ttsViewModel.ttsColor.value == Color(0xFFFFB182)
                        ) {
                            ttsViewModel.stop()
                        }
                    }, modifier = Modifier.testTag("backButton")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_back)
                    )
                }
            }
        }, actions = {
            if (currentRoute == NavRoutes.Reading.route || currentRoute == NavRoutes.TableOfContents.route) {
                if (currentRoute == NavRoutes.Reading.route) {
                    TTSDropDown(bookViewModel = bookViewModel, ttsViewModel = ttsViewModel)
                }

                Button(
                    onClick = { navController.navigate(NavRoutes.Search.route) },
                    modifier = Modifier.testTag("searchButton")
                ) {
                    Text(
                        text = stringResource(R.string.search),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Icon(
                        // https://developer.android.com/reference/kotlin/androidx/compose/material/icons/Icons.Filled
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_icon),
                    )
                }
            }
        }, colors = TopAppBarDefaults.topAppBarColors()
    )
}

@Composable
private fun TTSDropDown(bookViewModel: BookViewModel, ttsViewModel: TtsViewModel) {
//https://developer.android.com/develop/ui/compose/components/menu
    Button(
        onClick = { ttsViewModel.ttsMenuExpanded.value = !ttsViewModel.ttsMenuExpanded.value },
        modifier = Modifier
            .padding(dimensionResource(R.dimen.spacing_small))
            .testTag("tts_expand_btn")
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.tts_icon),
            modifier = Modifier.testTag("tts_expand_icon")
        )
    }
    DropdownMenu(
        expanded = ttsViewModel.ttsMenuExpanded.value,
        onDismissRequest = { ttsViewModel.ttsMenuExpanded.value = false },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tts_dropdown_menu")
    ) {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.spacing_large))
                .testTag("tts_column"), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TTSControls(bookViewModel = bookViewModel, ttsViewModel = ttsViewModel)
            val ttsText = when(ttsViewModel.ttsColor.value) {
                Color(0xFFFFB182)-> stringResource(R.string.tts_paused)
                Color(0xFF84D6C3) -> stringResource(R.string.tts_playing)
                else -> stringResource(R.string.tts_stop)
            }
            Column(modifier = Modifier.padding(
                top = dimensionResource(R.dimen.spacing_small), bottom = dimensionResource(R.dimen.spacing_small) )
                , horizontalAlignment = Alignment.CenterHorizontally){

                Text(
                    text = ttsText
                )
                HorizontalDivider(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small),
                    color = ttsViewModel.ttsColor.value,
                    thickness = dimensionResource(R.dimen.spacing_medium)
                )
            }


            TTSSliders(ttsViewModel = ttsViewModel)
        }

    }
}

@Composable
private fun TTSControls(bookViewModel: BookViewModel, ttsViewModel: TtsViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(onClick = {
            val chapterHtml = File(bookViewModel.getCurrentChapter()).readText()
            ttsViewModel.play(bookViewModel.currentChapterIndex, chapterHtml)
        }, modifier = Modifier.testTag("tts_play_btn")) {
            Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.play))
        }
        Button(onClick = {
            ttsViewModel.pause()
        }, modifier = Modifier.testTag("tts_pause_btn")) {
            Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.pause))
        }

        Button(onClick = {
            ttsViewModel.stop()
        }, modifier = Modifier.testTag("tts_stop_btn")) {
            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.stop))
        }
    }
}

@Composable
private fun TTSSliders(ttsViewModel: TtsViewModel) {
    Text(
        text = stringResource(R.string.rate_slider), modifier = Modifier.testTag("tts_rate_text")

    )
    Slider(
        value = ttsViewModel.rateSlider.floatValue,
        onValueChange = { ttsViewModel.updateRate(it) },
        valueRange = 0.5f..1.5f,
        modifier = Modifier.testTag("tts_rate_slider")
    )
    Text(
        text = ((ttsViewModel.rateSlider.floatValue - 0.5) * 100).toInt().toString(),
        modifier = Modifier.testTag("tts_rate_value")
    )
    Text(
        text = stringResource(R.string.pitch_slider), modifier = Modifier.testTag("tts_pitch_text")
    )
    Slider(
        value = ttsViewModel.pitchSlider.floatValue,
        onValueChange = { ttsViewModel.updatePitch(it) },
        valueRange = 0.5f..1.5f,
        modifier = Modifier.testTag("tts_pitch_slider")
    )
    Text(
        text = ((ttsViewModel.pitchSlider.floatValue - 0.5) * 100).toInt().toString(),
        modifier = Modifier.testTag("tts_pitch_value")
    )
}

@Composable
fun BottomNavigationBar(navController: NavHostController, ttsViewModel: TtsViewModel) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        NavBarItems.BarItems.forEach { navItem ->
            NavigationBarItem(
                selected = currentRoute == navItem.route,
                onClick = {
                    if (currentRoute != navItem.route) {
                        if (ttsViewModel.ttsColor.value == Color(0xFF84D6C3) ||
                            ttsViewModel.ttsColor.value == Color(0xFFFFB182)
                        ) {
                            ttsViewModel.stop()
                        }
                        navController.navigate(navItem.route)
                    }
                },
                icon = { Icon(imageVector = navItem.image, contentDescription = stringResource(navItem.titleResId)) },
                label = { Text(text = stringResource(navItem.titleResId)) },
                modifier = Modifier.testTag(navItem.testTag)
            )
        }
    }
}

@Composable
fun NavigationRailComponent(navController: NavHostController, ttsViewModel: TtsViewModel) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationRail {
        NavBarItems.BarItems.forEach { navItem ->
            NavigationRailItem(
                selected = currentRoute == navItem.route,
                onClick = {
                    if (currentRoute != navItem.route) {
                        if (ttsViewModel.ttsColor.value == Color(0xFF84D6C3) ||
                            ttsViewModel.ttsColor.value == Color(0xFFFFB182)
                        ) {
                            ttsViewModel.stop()
                        }
                        navController.navigate(navItem.route)
                    }
                },
                icon = { Icon(navItem.image, contentDescription = stringResource(navItem.titleResId)) },
                label = { Text(text = stringResource(navItem.titleResId)) },
                modifier = Modifier.testTag(navItem.testTag)
            )
        }
    }
}

@Composable
fun PermanentNavigationDrawerComponent(
    navController: NavHostController,
    ttsViewModel: TtsViewModel,
    content: @Composable () -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet(
                modifier = Modifier.width(dimensionResource(R.dimen.sidebar_size))
            ) {
                Column {
                    Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                    NavBarItems.BarItems.forEach { navItem ->
                        NavigationDrawerItem(
                            selected = currentRoute == navItem.route,
                            onClick = {
                                if (currentRoute != navItem.route) {
                                    if (ttsViewModel.ttsColor.value == Color(0xFF84D6C3) ||
                                        ttsViewModel.ttsColor.value == Color(0xFFFFB182)
                                    ) {
                                        ttsViewModel.stop()
                                    }
                                    navController.navigate(navItem.route)
                                }
                            },
                            icon = { Icon(navItem.image, contentDescription = stringResource(navItem.titleResId)) },
                            label = { Text(text = stringResource(navItem.titleResId)) },
                            modifier = Modifier.testTag(navItem.testTag)
                        )
                    }
                }
            }
        }, content = content
    )
}


@Composable
fun rememberImmersiveController(): Pair<Boolean, () -> Unit> {
    val view = LocalView.current
    val activity = view.context as? Activity
    val window = activity?.window
    val controller = window?.let { WindowCompat.getInsetsController(it, view) }

    var isImmersive by rememberSaveable { mutableStateOf(false) }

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
    navController: NavHostController,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    ttsViewModel: TtsViewModel,
    toggleImmersive: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController, startDestination = NavRoutes.Home.route
        ) {
            composable(NavRoutes.Home.route) {
                HomeScreen(
                    modifier = Modifier,
                    bookViewModel,
                    navController,
                    onToggleImmersive = toggleImmersive
                )
            }
            composable(NavRoutes.Download.route) { DownloadScreen(bookViewModel) }
            composable(NavRoutes.Search.route) {
                SearchScreen(
                    bookViewModel = bookViewModel,
                    searchViewModel = searchViewModel,
                    onChapterSelected = { chapter: Chapter ->
                        bookViewModel.setCurrentChapter(chapter)
                        navController.popBackStack()
                        navController.navigate(NavRoutes.Reading.route)
                    })
            }
            composable(NavRoutes.Reading.route) {
                ReadingScreen(
                    bookViewModel = bookViewModel,
                    searchViewModel = searchViewModel,
                    ttsViewModel = ttsViewModel,
                    onToggleImmersive = toggleImmersive
                )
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