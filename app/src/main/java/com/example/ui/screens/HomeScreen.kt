package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ChannelItem
import com.example.data.model.CountrySummary
import com.example.data.model.HiTvCategory
import com.example.data.model.MovieItem
import com.example.data.model.RecentlyWatchedItem
import com.example.data.model.SyncState
import com.example.ui.components.CategoryGridCard
import com.example.ui.components.CinematicChannelCard
import com.example.ui.components.CountryCard
import com.example.ui.components.HiTvLanguagePill
import com.example.ui.components.HiTvWordmark
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.RecentHistoryCard
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiHeroOverlayBrush
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiRedMuted
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWhite

@Composable
fun HomeScreen(
    languageCode: String,
    moroccoChannels: List<ChannelItem>,
    popularChannels: List<ChannelItem>,
    sportsChannels: List<ChannelItem>,
    documentaryChannels: List<ChannelItem>,
    newsChannels: List<ChannelItem>,
    playableChannels: List<ChannelItem>,
    recentlyWatched: List<RecentlyWatchedItem>,
    movies: List<MovieItem>,
    countries: List<CountrySummary>,
    categoryCounts: Map<String, Int>,
    syncState: SyncState,
    onToggleLanguage: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onDismissSync: () -> Unit,
    onOpenMorocco: () -> Unit,
    onOpenSports: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenCountry: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenChannel: (String) -> Unit,
    onOpenMovie: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val isArabic = languageCode == "ar"
    val categories = remember { HiTvCategory.ordered }
    val heroPlayable = remember(playableChannels) { playableChannels.firstOrNull() }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(HiBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Featured Netflix-style Cinematic Banner
        item(key = "home_hero", contentType = "hero") {
            FeaturedHeroBanner(
                languageCode = languageCode,
                isRefreshing = syncState is SyncState.Refreshing,
                heroPlayable = heroPlayable,
                onToggleLanguage = onToggleLanguage,
                onRefresh = onRefresh,
                onOpenSearch = onOpenSearch,
                onWatchNow = {
                    if (heroPlayable != null) onOpenChannel(heroPlayable.id) else onOpenMovies()
                },
            )
        }

        // Sync Banner
        item(key = "sync_banner", contentType = "banner") {
            AnimatedVisibility(visible = syncState !is SyncState.Idle) {
                SyncStatusBanner(
                    syncState = syncState,
                    onDismiss = onDismissSync,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        // 1. MOROCCO LIVE TV — TOP PRIORITY (All 10 SNRT + 2M + Moroccan broadcasters)
        item(key = "morocco_header") {
            SectionHeader(
                title = strings.moroccoSectionTitle,
                subtitle = strings.moroccoSectionSubtitle,
                actionLabel = strings.viewAll,
                onAction = onOpenMorocco,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item(key = "morocco_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(moroccoChannels, key = { it.id }, contentType = { "channel_card" }) { ch ->
                    CinematicChannelCard(
                        channel = ch,
                        onClick = { onOpenChannel(ch.id) },
                        onToggleFavorite = { onToggleFavorite(ch.id) },
                    )
                }
            }
        }

        // 2. RECENTLY WATCHED
        if (recentlyWatched.isNotEmpty()) {
            item(key = "recent_header") {
                SectionHeader(
                    title = strings.recentlyWatchedTitle,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "recent_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(recentlyWatched, key = { "rec_${it.id}" }, contentType = { "recent_card" }) { item ->
                        RecentHistoryCard(
                            item = item,
                            onClick = {
                                if (item.isMovie) onOpenMovie(item.id) else onOpenChannel(item.id)
                            },
                        )
                    }
                }
            }
        }

        // 3. POPULAR CHANNELS
        if (popularChannels.isNotEmpty()) {
            item(key = "popular_header") {
                SectionHeader(
                    title = strings.popularChannelsTitle,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "popular_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(popularChannels, key = { "pop_${it.id}" }, contentType = { "channel_card" }) { ch ->
                        CinematicChannelCard(
                            channel = ch,
                            onClick = { onOpenChannel(ch.id) },
                            onToggleFavorite = { onToggleFavorite(ch.id) },
                        )
                    }
                }
            }
        }

        // 4. SPORTS CHANNELS
        if (sportsChannels.isNotEmpty()) {
            item(key = "sports_header") {
                SectionHeader(
                    title = strings.sportsSectionTitle,
                    actionLabel = strings.viewAll,
                    onAction = onOpenSports,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "sports_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(sportsChannels, key = { "sp_${it.id}" }, contentType = { "channel_card" }) { ch ->
                        CinematicChannelCard(
                            channel = ch,
                            onClick = { onOpenChannel(ch.id) },
                            onToggleFavorite = { onToggleFavorite(ch.id) },
                        )
                    }
                }
            }
        }

        // 5. INTERNATIONAL & MOROCCAN MOVIES
        if (movies.isNotEmpty()) {
            item(key = "movies_header") {
                SectionHeader(
                    title = strings.moviesSectionTitle,
                    actionLabel = strings.viewAll,
                    onAction = onOpenMovies,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "movies_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(movies, key = { "mov_${it.id}" }, contentType = { "movie_poster" }) { movie ->
                        MoviePosterCard(
                            movie = movie,
                            isArabic = isArabic,
                            onClick = { onOpenMovie(movie.id) },
                        )
                    }
                }
            }
        }

        // 6. DOCUMENTARY PROGRAMS
        if (documentaryChannels.isNotEmpty()) {
            item(key = "doc_header") {
                SectionHeader(
                    title = strings.documentarySectionTitle,
                    actionLabel = strings.viewAll,
                    onAction = { onOpenCategory(HiTvCategory.DOCUMENTARY.key) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "doc_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(documentaryChannels, key = { "doc_${it.id}" }, contentType = { "channel_card" }) { ch ->
                        CinematicChannelCard(
                            channel = ch,
                            onClick = { onOpenChannel(ch.id) },
                            onToggleFavorite = { onToggleFavorite(ch.id) },
                        )
                    }
                }
            }
        }

        // 7. NEWS CHANNELS
        if (newsChannels.isNotEmpty()) {
            item(key = "news_header") {
                SectionHeader(
                    title = strings.newsSectionTitle,
                    actionLabel = strings.viewAll,
                    onAction = { onOpenCategory(HiTvCategory.NEWS.key) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "news_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(newsChannels, key = { "news_${it.id}" }, contentType = { "channel_card" }) { ch ->
                        CinematicChannelCard(
                            channel = ch,
                            onClick = { onOpenChannel(ch.id) },
                            onToggleFavorite = { onToggleFavorite(ch.id) },
                        )
                    }
                }
            }
        }

        // 8. COUNTRIES (18+)
        if (countries.isNotEmpty()) {
            item(key = "countries_header") {
                SectionHeader(
                    title = strings.countriesSectionTitle,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "countries_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(countries, key = { it.country }, contentType = { "country_card" }) { item ->
                        val isMa = item.country.trim().lowercase() in setOf("morocco", "maroc", "ma", "المغرب")
                        CountryCard(
                            country = item.country,
                            count = item.channelCount,
                            isMorocco = isMa,
                            onClick = { onOpenCountry(item.country) },
                        )
                    }
                }
            }
        }

        // 9. CATEGORIES (8 requested)
        item(key = "categories_header") {
            SectionHeader(
                title = strings.categoriesSectionTitle,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        items(
            items = categories.chunked(2),
            key = { pair -> "cat_${pair.joinToString("_") { it.key }}" },
            contentType = { "category_row" },
        ) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { cat ->
                    CategoryGridCard(
                        categoryKey = cat.key,
                        count = categoryCounts[cat.key] ?: 0,
                        onClick = { onOpenCategory(cat.key) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    languageCode: String,
    isRefreshing: Boolean,
    heroPlayable: ChannelItem?,
    onToggleLanguage: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onWatchNow: () -> Unit,
) {
    val strings = LocalHiTvStrings.current
    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hitv_featured_banner_1798320919875)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10.5f),
    ) {
        AsyncImage(
            model = R.drawable.img_hitv_featured_banner_1798320919875,
            contentDescription = strings.featuredTitle,
            placeholder = previewBanner,
            error = previewBanner,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(modifier = Modifier.fillMaxSize().background(HiHeroOverlayBrush))

        // Top Bar: Logo + Search + Refresh + Language Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HiTvWordmark(compact = true)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = strings.searchPlaceholder,
                        tint = HiWhite,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier.testTag("home_refresh_button"),
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.refreshNow,
                            tint = HiWhite,
                        )
                    }
                }
                HiTvLanguagePill(currentCode = languageCode, onClick = onToggleLanguage)
            }
        }

        // Bottom Cinematic Callout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(HiRed)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = strings.featuredBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = HiWhite,
                )
            }
            Text(
                text = strings.featuredTitle,
                style = MaterialTheme.typography.displaySmall,
                color = HiWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = strings.featuredSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = HiTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HiRed)
                    .clickable(onClick = onWatchNow)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .testTag("hero_watch_cta"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = HiWhite,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (heroPlayable != null) strings.testStreamCta else strings.watchNow,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HiWhite,
                )
            }
        }
    }
}

@Composable
private fun SyncStatusBanner(
    syncState: SyncState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val (message, isError) = when (syncState) {
        SyncState.Idle -> return
        SyncState.Refreshing -> strings.syncRefreshing to false
        is SyncState.Success -> {
            val txt = if (syncState.fromRemote) strings.syncSuccessRemote(syncState.count) else strings.syncSuccessSample(syncState.count)
            txt to false
        }
        is SyncState.Error -> "${strings.syncErrorPrefix}${syncState.message}" to true
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = syncState !is SyncState.Refreshing, onClick = onDismiss),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) HiRedMuted else HiSurface,
        border = BorderStroke(1.dp, if (isError) HiRed else HiOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (syncState is SyncState.Refreshing) {
                CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Spacer(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isError) HiRed else HiWhite),
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = HiWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
