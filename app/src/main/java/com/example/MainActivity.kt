package com.example

import android.net.Uri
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.data.model.AppLanguage
import com.example.data.model.StreamType
import com.example.ui.components.HiTvIcons
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.i18n.hiTvStringsFor
import com.example.ui.screens.AdminConfigScreen
import com.example.ui.screens.ChannelListScreen
import com.example.ui.screens.ChannelManagerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SportsScreen
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiRedMuted
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTvTheme
import com.example.ui.theme.HiWhite
import com.example.ui.viewmodel.HiTvViewModel

object HiTvRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SPORTS = "sports"
    const val MOVIES = "movies"
    const val CHANNELS = "channels"
    const val SETTINGS = "settings"
    const val FAVORITES = "favorites"
    const val CHANNEL_MANAGER = "channel_manager"
    const val ADMIN_CONFIG = "admin_config"
    const val PLAYER_CHANNEL = "player/ch/{channelId}"
    const val PLAYER_MOVIE = "player/mv/{movieId}"

    fun channelPlayerRoute(id: String): String = "player/ch/${Uri.encode(id)}"
    fun moviePlayerRoute(id: String): String = "player/mv/${Uri.encode(id)}"
}

private data class HiTvNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HiTvApp).container
        setContent {
            val vm: HiTvViewModel = viewModel(factory = HiTvViewModel.Factory(container))
            HiTvRoot(vm)
        }
    }
}

@Composable
private fun HiTvRoot(viewModel: HiTvViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val strings = hiTvStringsFor(prefs.language)
    val direction = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalHiTvStrings provides strings,
    ) {
        HiTvTheme(isArabic = prefs.language.isRtl) {
            HiTvAppScaffold(viewModel)
        }
    }
}

@Composable
private fun HiTvAppScaffold(viewModel: HiTvViewModel) {
    val strings = LocalHiTvStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: HiTvRoutes.SPLASH

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isUnmeteredFast by viewModel.isUnmeteredFast.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val sourceStatuses by viewModel.sourceStatuses.collectAsStateWithLifecycle()
    val moroccoChannels by viewModel.moroccoChannels.collectAsStateWithLifecycle()
    val popularChannels by viewModel.popularChannels.collectAsStateWithLifecycle()
    val sportsChannels by viewModel.sportsChannels.collectAsStateWithLifecycle()
    val documentaryChannels by viewModel.documentaryChannels.collectAsStateWithLifecycle()
    val newsChannels by viewModel.newsChannels.collectAsStateWithLifecycle()
    val playableChannels by viewModel.playableChannels.collectAsStateWithLifecycle()
    val recentlyWatched by viewModel.recentlyWatched.collectAsStateWithLifecycle()
    val movies by viewModel.movies.collectAsStateWithLifecycle()
    val countries by viewModel.countries.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCounts.collectAsStateWithLifecycle()
    val totalEnabledCount by viewModel.totalEnabledCount.collectAsStateWithLifecycle()
    val brokenCount by viewModel.brokenCount.collectAsStateWithLifecycle()
    val favoriteCount by viewModel.favoriteCount.collectAsStateWithLifecycle()
    val orderedChannelIds by viewModel.orderedChannelIds.collectAsStateWithLifecycle()
    val isValidatingStreams by viewModel.isValidatingStreams.collectAsStateWithLifecycle()
    val validationSummary by viewModel.validationSummary.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val favQuery by viewModel.favoritesFilterQuery.collectAsStateWithLifecycle()

    val pagedChannels = viewModel.pagedChannels.collectAsLazyPagingItems()
    val pagedManagerChannels = viewModel.pagedManagerChannels.collectAsLazyPagingItems()
    val pagedFavorites = viewModel.pagedFavorites.collectAsLazyPagingItems()
    val isAnySourceSyncing = remember(sourceStatuses) { sourceStatuses.values.any { it.isSyncing } }

    val navItems = remember(strings) {
        listOf(
            HiTvNavItem(HiTvRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            HiTvNavItem(HiTvRoutes.SPORTS, strings.navSports, HiTvIcons.Sports, HiTvIcons.Sports),
            HiTvNavItem(HiTvRoutes.MOVIES, strings.navMovies, HiTvIcons.Movies, HiTvIcons.Movies),
            HiTvNavItem(HiTvRoutes.CHANNELS, strings.navChannels, HiTvIcons.Tv, HiTvIcons.Tv),
            HiTvNavItem(HiTvRoutes.SETTINGS, strings.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings),
        )
    }

    val topRoutes = remember(navItems) { navItems.map { it.route }.toSet() }
    val showChrome = currentRoute in topRoutes
    val isPlayerRoute = currentRoute.startsWith("player/")

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(HiTvRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openChannel: (String) -> Unit = { id ->
        navController.navigate(HiTvRoutes.channelPlayerRoute(id))
    }

    val openMovie: (String) -> Unit = { id ->
        navController.navigate(HiTvRoutes.moviePlayerRoute(id))
    }

    val openFilteredList: (String?, String?) -> Unit = { country, category ->
        viewModel.setChannelFilter(country = country, category = category)
        navigateTab(HiTvRoutes.CHANNELS)
    }

    val isArabic = prefs.language == AppLanguage.ARABIC

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (isPlayerRoute) WindowInsets(0) else WindowInsets.safeDrawing,
            containerColor = HiBlack,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(containerColor = HiSurface, tonalElevation = 0.dp) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = HiRed,
                                    selectedTextColor = HiWhite,
                                    indicatorColor = HiRedMuted,
                                    unselectedIconColor = HiTextMuted,
                                    unselectedTextColor = HiTextMuted,
                                ),
                                modifier = Modifier.testTag("nav_${item.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = HiSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0)),
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = HiRed,
                                    selectedTextColor = HiWhite,
                                    indicatorColor = HiRedMuted,
                                    unselectedIconColor = HiTextMuted,
                                    unselectedTextColor = HiTextMuted,
                                ),
                                modifier = Modifier.testTag("rail_${item.route}"),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = HiTvRoutes.SPLASH,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(HiTvRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    navController.navigate(HiTvRoutes.HOME) {
                                        popUpTo(HiTvRoutes.SPLASH) { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable(HiTvRoutes.HOME) {
                            HomeScreen(
                                languageCode = prefs.language.code,
                                moroccoChannels = moroccoChannels,
                                popularChannels = popularChannels,
                                sportsChannels = sportsChannels,
                                documentaryChannels = documentaryChannels,
                                newsChannels = newsChannels,
                                playableChannels = playableChannels,
                                recentlyWatched = recentlyWatched,
                                movies = movies,
                                countries = countries,
                                categoryCounts = categoryCounts,
                                syncState = syncState,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onRefresh = viewModel::refreshCatalog,
                                onOpenSearch = { openFilteredList(null, null) },
                                onDismissSync = viewModel::clearSyncBanner,
                                onOpenMorocco = { openFilteredList("Morocco", null) },
                                onOpenSports = { navigateTab(HiTvRoutes.SPORTS) },
                                onOpenMovies = { navigateTab(HiTvRoutes.MOVIES) },
                                onOpenCountry = { country -> openFilteredList(country, null) },
                                onOpenCategory = { category -> openFilteredList(null, category) },
                                onOpenChannel = openChannel,
                                onOpenMovie = openMovie,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(HiTvRoutes.SPORTS) {
                            SportsScreen(
                                sportsChannels = sportsChannels,
                                onOpenChannel = openChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(HiTvRoutes.MOVIES) {
                            MoviesScreen(
                                movies = movies,
                                isArabic = isArabic,
                                onOpenMovie = openMovie,
                            )
                        }

                        composable(HiTvRoutes.CHANNELS) {
                            val activeFilterLabel = remember(filter.country, filter.category, strings) {
                                when {
                                    filter.country != null -> strings.countryLabel(filter.country!!)
                                    filter.category != null -> strings.categoryLabel(filter.category!!)
                                    else -> null
                                }
                            }
                            ChannelListScreen(
                                title = activeFilterLabel ?: strings.allChannelsTitle,
                                pagingItems = pagedChannels,
                                query = filter.query,
                                favoritesOnlyMode = false,
                                favoritesToggleActive = filter.favoritesOnly,
                                hideBroken = filter.hideBroken,
                                isSyncingBackground = isAnySourceSyncing,
                                activeFilterLabel = activeFilterLabel,
                                onQueryChange = viewModel::updateSearchQuery,
                                onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                onToggleHideBroken = viewModel::toggleHideBroken,
                                onClearActiveFilter = viewModel::clearCountryAndCategoryFilter,
                                onOpenChannel = openChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(HiTvRoutes.FAVORITES) {
                            ChannelListScreen(
                                title = strings.favoritesTitle,
                                pagingItems = pagedFavorites,
                                query = favQuery,
                                favoritesOnlyMode = true,
                                favoritesToggleActive = true,
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onQueryChange = viewModel::updateFavoritesSearchQuery,
                                onOpenChannel = openChannel,
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(HiTvRoutes.SETTINGS) {
                            val proxyActive = prefs.snrtIntegrationEnabled &&
                                (prefs.snrtBackendProxyUrl.ifBlank { viewModel.snrtBuildDefaultBaseUrl })
                                    .startsWith("https://", ignoreCase = true)
                            SettingsScreen(
                                prefs = prefs,
                                totalEnabledCount = totalEnabledCount,
                                favoriteCount = favoriteCount,
                                isSnrtApiConfigured = proxyActive,
                                syncState = syncState,
                                onSelectLanguage = viewModel::setLanguage,
                                onOpenFavorites = { navController.navigate(HiTvRoutes.FAVORITES) },
                                onOpenChannelManager = {
                                    viewModel.setChannelFilter(country = null, category = null)
                                    navController.navigate(HiTvRoutes.CHANNEL_MANAGER)
                                },
                                onOpenAdminConfig = { navController.navigate(HiTvRoutes.ADMIN_CONFIG) },
                                onSaveAndRefreshUrl = viewModel::saveAndRefreshRemoteUrl,
                                onRefreshNow = viewModel::refreshCatalog,
                                onResetToSample = viewModel::resetToSample,
                            )
                        }

                        composable(HiTvRoutes.ADMIN_CONFIG) {
                            val proxyActive = prefs.snrtIntegrationEnabled &&
                                (prefs.snrtBackendProxyUrl.ifBlank { viewModel.snrtBuildDefaultBaseUrl })
                                    .startsWith("https://", ignoreCase = true)
                            AdminConfigScreen(
                                isArabic = isArabic,
                                prefs = prefs,
                                buildDefaultBaseUrl = viewModel.snrtBuildDefaultBaseUrl,
                                isSnrtProxyActive = proxyActive,
                                onBack = { navController.popBackStack() },
                                onSaveConfig = viewModel::saveSnrtBackendConfig,
                                onTestConnection = viewModel::testSnrtBackendProxy,
                            )
                        }

                        composable(HiTvRoutes.CHANNEL_MANAGER) {
                            ChannelManagerScreen(
                                isArabic = isArabic,
                                pagingItems = pagedManagerChannels,
                                sourceStatuses = sourceStatuses,
                                brokenCount = brokenCount,
                                isValidating = isValidatingStreams,
                                validationSummary = validationSummary,
                                onBack = { navController.popBackStack() },
                                onSyncIptvSource = { src -> viewModel.syncIptvOrgSource(src, force = true) },
                                onSyncAllPriority = viewModel::syncAllPriorityCountries,
                                onSaveChannel = viewModel::saveCustomChannel,
                                onDeleteChannel = viewModel::deleteChannel,
                                onImportM3uUrl = viewModel::importM3uFromUrl,
                                onImportM3uFile = viewModel::importM3uFromUri,
                                onValidateStreams = { viewModel.validateAllConfiguredStreams() },
                                onRetestBroken = viewModel::retestBrokenStreams,
                                onDeleteBroken = viewModel::deleteBrokenChannels,
                            )
                        }

                        composable(
                            route = HiTvRoutes.PLAYER_CHANNEL,
                            arguments = listOf(navArgument("channelId") { type = NavType.StringType }),
                        ) { entry ->
                            val channelId = remember(entry) {
                                Uri.decode(entry.arguments?.getString("channelId").orEmpty())
                            }
                            val channelFlow = remember(channelId) { viewModel.observeChannel(channelId) }
                            val channel by channelFlow.collectAsStateWithLifecycle(initialValue = null)

                            val currentIdx = remember(orderedChannelIds, channelId) {
                                orderedChannelIds.indexOf(channelId)
                            }
                            val prevId = if (currentIdx > 0) orderedChannelIds[currentIdx - 1] else null
                            val nextId = if (currentIdx >= 0 && currentIdx + 1 < orderedChannelIds.size) {
                                orderedChannelIds[currentIdx + 1]
                            } else {
                                null
                            }

                            LaunchedEffect(channel?.id) {
                                channel?.let { ch ->
                                    viewModel.recordChannelWatched(ch)
                                    viewModel.clearSyncBanner()
                                }
                            }

                            PlayerScreen(
                                title = channel?.name ?: strings.appName,
                                subtitle = channel?.let {
                                    "${strings.countryLabel(it.country)} • ${strings.categoryLabel(it.category)}"
                                }.orEmpty(),
                                logoUrl = channel?.logo.orEmpty(),
                                streamType = channel?.parsedStreamType ?: StreamType.HLS,
                                initialUrl = channel?.url.orEmpty(),
                                isFavorite = channel?.isFavorite ?: false,
                                showFavoriteButton = channel != null,
                                isSnrt = channel?.isSnrt ?: false,
                                isPaidAuthRequired = channel?.isPaidAuthRequired ?: false,
                                isOnline = isOnline,
                                isUnmeteredFast = isUnmeteredFast,
                                channelIdForSnrt = channel?.id,
                                hasPrevChannel = prevId != null,
                                hasNextChannel = nextId != null,
                                onPrevChannel = {
                                    prevId?.let { id ->
                                        navController.navigate(HiTvRoutes.channelPlayerRoute(id)) {
                                            popUpTo(HiTvRoutes.PLAYER_CHANNEL) { inclusive = true }
                                        }
                                    }
                                },
                                onNextChannel = {
                                    nextId?.let { id ->
                                        navController.navigate(HiTvRoutes.channelPlayerRoute(id)) {
                                            popUpTo(HiTvRoutes.PLAYER_CHANNEL) { inclusive = true }
                                        }
                                    }
                                },
                                onResolveSnrt = { id -> viewModel.resolveAuthorizedSnrt(id) },
                                onReportPlaybackStatus = { status ->
                                    channel?.id?.let { id -> viewModel.markChannelStatus(id, status) }
                                },
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { channel?.id?.let(viewModel::toggleFavorite) },
                            )
                        }

                        composable(
                            route = HiTvRoutes.PLAYER_MOVIE,
                            arguments = listOf(navArgument("movieId") { type = NavType.StringType }),
                        ) { entry ->
                            val movieId = remember(entry) {
                                Uri.decode(entry.arguments?.getString("movieId").orEmpty())
                            }
                            val movieFlow = remember(movieId) { viewModel.observeMovie(movieId) }
                            val movie by movieFlow.collectAsStateWithLifecycle(initialValue = null)

                            LaunchedEffect(movie?.id) {
                                movie?.let { viewModel.recordMovieWatched(it) }
                            }

                            PlayerScreen(
                                title = movie?.let { if (isArabic) it.titleAr else it.title } ?: strings.appName,
                                subtitle = movie?.let {
                                    "${strings.moviesGenreLabel(it.genre)} • ${it.year} • ${strings.minutesShort(it.durationMin)}"
                                }.orEmpty(),
                                logoUrl = movie?.posterUrl.orEmpty(),
                                streamType = StreamType.fromWire(movie?.streamType),
                                initialUrl = movie?.streamUrl.orEmpty(),
                                isFavorite = false,
                                showFavoriteButton = false,
                                isSnrt = false,
                                isPaidAuthRequired = false,
                                isOnline = isOnline,
                                isUnmeteredFast = isUnmeteredFast,
                                channelIdForSnrt = null,
                                hasPrevChannel = false,
                                hasNextChannel = false,
                                onPrevChannel = {},
                                onNextChannel = {},
                                onResolveSnrt = { com.example.data.network.SnrtResolutionResult.NotConfigured },
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = {},
                            )
                        }
                    }
                }
            }
        }
    }
}
