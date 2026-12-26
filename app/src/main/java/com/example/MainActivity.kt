package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ChannelCategory
import com.example.ui.components.NovaTopBar
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.i18n.novaStringsFor
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ArabicTvScreen
import com.example.ui.screens.BeinSportsScreen
import com.example.ui.screens.ChannelCatalogScreen
import com.example.ui.screens.CountriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoroccoTvScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SportsCenterScreen
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTvTheme
import com.example.ui.viewmodel.NovaTvViewModel

object NovaRoutes {
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_HOME = "home"
    const val ROUTE_MOROCCO = "morocco"
    const val ROUTE_ARABIC = "arabic"
    const val ROUTE_BEIN = "bein"
    const val ROUTE_ALL = "all"
    const val ROUTE_SPORTS = "sports"
    const val ROUTE_NEWS = "news"
    const val ROUTE_MOVIES_ENT = "movies_ent"
    const val ROUTE_KIDS = "kids"
    const val ROUTE_COUNTRIES = "countries"
    const val ROUTE_COUNTRY_CHANNELS = "country_channels"
    const val ROUTE_FAVORITES = "favorites"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_PLAYER = "player"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_ABOUT = "about"
}

private data class NovaNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as NovaTvApp).container
        setContent {
            val vm: NovaTvViewModel = viewModel(factory = NovaTvViewModel.Factory(container))
            NovaTvRoot(vm)
        }
    }
}

@Composable
private fun NovaTvRoot(viewModel: NovaTvViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val strings = novaStringsFor(prefs.language)
    val direction = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalNovaStrings provides strings,
    ) {
        NovaTvTheme(isArabic = prefs.language.isRtl) {
            NovaTvAppScaffold(viewModel)
        }
    }
}

@Composable
private fun NovaTvAppScaffold(viewModel: NovaTvViewModel) {
    val strings = LocalNovaStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NovaRoutes.ROUTE_SPLASH

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val catalogStats by viewModel.catalogStats.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val cachedCount by viewModel.cachedCount.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val checkingIds by viewModel.checkingIds.collectAsStateWithLifecycle()
    val lastMonitorCheckMillis by viewModel.lastMonitorCheckMillis.collectAsStateWithLifecycle()

    var countryCodeArg by rememberSaveable { mutableStateOf("") }
    var countryTitleArg by rememberSaveable { mutableStateOf("") }

    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }

    val topDestinations = listOf(
        NovaNavDest(NovaRoutes.ROUTE_HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NovaNavDest(NovaRoutes.ROUTE_ALL, strings.navChannels, Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
        NovaNavDest(NovaRoutes.ROUTE_COUNTRIES, strings.navCountries, Icons.Filled.Public, Icons.Outlined.Public),
        NovaNavDest(NovaRoutes.ROUTE_FAVORITES, strings.navFavorites, Icons.Filled.Star, Icons.Outlined.StarBorder),
        NovaNavDest(NovaRoutes.ROUTE_SEARCH, strings.navSearch, Icons.Filled.Search, Icons.Outlined.Search),
    )

    val topLevelRoutes = topDestinations.map { it.route }.toSet()
    val showChrome = currentRoute in topLevelRoutes

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(NovaRoutes.ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val playChannel: (com.example.data.model.TvChannel) -> Unit = { ch ->
        viewModel.openChannel(ch)
        navController.navigate(NovaRoutes.ROUTE_PLAYER)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = NovaBackground,
            topBar = {
                if (showChrome) {
                    NovaTopBar(
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.loadCatalog(forceRefresh = true) },
                        onSearch = { navigateTab(NovaRoutes.ROUTE_SEARCH) },
                        onOpenSettings = { navController.navigate(NovaRoutes.ROUTE_SETTINGS) },
                        onOpenAbout = { navController.navigate(NovaRoutes.ROUTE_ABOUT) },
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(containerColor = NovaSurface, tonalElevation = 4.dp) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NovaLightBlue,
                                    selectedTextColor = NovaLightBlue,
                                    indicatorColor = NovaDarkBlue,
                                    unselectedIconColor = NovaTextMuted,
                                    unselectedTextColor = NovaTextMuted,
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = NovaSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0)),
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NovaLightBlue,
                                    selectedTextColor = NovaLightBlue,
                                    indicatorColor = NovaDarkBlue,
                                ),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = NovaRoutes.ROUTE_SPLASH,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(NovaRoutes.ROUTE_SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    navController.navigate(NovaRoutes.ROUTE_HOME) {
                                        popUpTo(NovaRoutes.ROUTE_SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(NovaRoutes.ROUTE_HOME) {
                            HomeScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onOpenRoute = { key ->
                                    when (key) {
                                        "morocco" -> navController.navigate(NovaRoutes.ROUTE_MOROCCO)
                                        "arabic" -> navController.navigate(NovaRoutes.ROUTE_ARABIC)
                                        "bein" -> navController.navigate(NovaRoutes.ROUTE_BEIN)
                                        "all" -> navigateTab(NovaRoutes.ROUTE_ALL)
                                        "sports" -> navController.navigate(NovaRoutes.ROUTE_SPORTS)
                                        "news" -> navController.navigate(NovaRoutes.ROUTE_NEWS)
                                        "movies_ent" -> navController.navigate(NovaRoutes.ROUTE_MOVIES_ENT)
                                        "kids" -> navController.navigate(NovaRoutes.ROUTE_KIDS)
                                        "countries" -> navigateTab(NovaRoutes.ROUTE_COUNTRIES)
                                    }
                                },
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_ARABIC) {
                            ArabicTvScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = { list -> viewModel.checkBatchAvailability(list, maxCount = 12) },
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_MOROCCO) {
                            MoroccoTvScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                lastMonitorCheckMillis = lastMonitorCheckMillis,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = { list -> viewModel.checkBatchAvailability(list, maxCount = 24) },
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_BEIN) {
                            BeinSportsScreen(
                                catalogState = catalogState,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                onBack = { navController.popBackStack() },
                                onCheckBatch = { list -> viewModel.checkBatchAvailability(list, maxCount = 12) },
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_ALL) {
                            ChannelCatalogScreen(
                                title = strings.allChannelsTitle,
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = viewModel::checkBatchAvailability,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_SPORTS) {
                            SportsCenterScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onOpenBein = { navController.navigate(NovaRoutes.ROUTE_BEIN) },
                                onCheckBatch = { list -> viewModel.checkBatchAvailability(list, maxCount = 12) },
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_NEWS) {
                            ChannelCatalogScreen(
                                title = strings.newsTitle,
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                allowedCategories = setOf(ChannelCategory.NEWS),
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = viewModel::checkBatchAvailability,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_MOVIES_ENT) {
                            ChannelCatalogScreen(
                                title = strings.moviesEntTitle,
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                allowedCategories = setOf(ChannelCategory.MOVIES, ChannelCategory.ENTERTAINMENT),
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = viewModel::checkBatchAvailability,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_KIDS) {
                            ChannelCatalogScreen(
                                title = strings.kidsTitle,
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                allowedCategories = setOf(ChannelCategory.KIDS),
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = viewModel::checkBatchAvailability,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_COUNTRIES) {
                            CountriesScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCountrySelected = { code, title ->
                                    countryCodeArg = code
                                    countryTitleArg = title
                                    navController.navigate(NovaRoutes.ROUTE_COUNTRY_CHANNELS)
                                },
                            )
                        }

                        composable(NovaRoutes.ROUTE_COUNTRY_CHANNELS) {
                            ChannelCatalogScreen(
                                title = countryTitleArg.ifBlank { strings.countriesTitle },
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                checkingIds = checkingIds,
                                countryFilterCode = countryCodeArg,
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onRetryCatalog = { viewModel.loadCatalog(true) },
                                onCheckBatch = viewModel::checkBatchAvailability,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_FAVORITES) {
                            FavoritesScreen(
                                favorites = favorites,
                                onPlayChannel = playChannel,
                                onRemoveFavorite = viewModel::removeFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_SEARCH) {
                            SearchScreen(
                                catalogState = catalogState,
                                httpsOnly = prefs.showHttpsOnly,
                                favoriteIds = favoriteIds,
                                onPlayChannel = playChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(NovaRoutes.ROUTE_PLAYER) {
                            val ch = activeChannel
                            if (ch != null) {
                                PlayerScreen(
                                    channel = ch,
                                    isFavorite = ch.id in favoriteIds,
                                    isChecking = ch.id in checkingIds,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { viewModel.toggleFavorite(ch) },
                                    onCheckAvailability = { viewModel.checkAvailability(ch) },
                                )
                            }
                        }

                        composable(NovaRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                prefs = prefs,
                                cachedCount = cachedCount,
                                catalogStats = catalogStats,
                                onBack = { navController.popBackStack() },
                                onLanguageSelected = viewModel::setAppLanguage,
                                onToggleHttpsOnly = viewModel::setShowHttpsOnly,
                                onRefreshCatalog = { viewModel.loadCatalog(true) },
                                onClearCache = viewModel::clearCache,
                            )
                        }

                        composable(NovaRoutes.ROUTE_ABOUT) {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
