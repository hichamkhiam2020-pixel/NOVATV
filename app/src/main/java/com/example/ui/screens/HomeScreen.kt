package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CatalogState
import com.example.data.model.ChannelCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.ui.components.ChannelCard
import com.example.ui.components.NovaEmptyState
import com.example.ui.components.NovaLoadingState
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.theme.StatusOnline

private data class QuickCategoryTile(
    val label: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val routeKey: String,
)

@Composable
fun HomeScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    onRetryCatalog: () -> Unit,
    onOpenRoute: (String) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_novatv_hero) else null

    val allChannels = remember(catalogState, httpsOnly) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        if (httpsOnly) raw.filter { it.isHttps || it.streamUrl.isBlank() } else raw
    }

    val moroccoChannels = remember(allChannels) {
        allChannels.filter { it.isMorocco }
    }
    val moroccoLiveCount = remember(moroccoChannels) {
        moroccoChannels.count { it.availability == StreamAvailability.VERIFIED_LIVE && !it.isVodOrDelayed }
    }
    val arabicChannels = remember(allChannels) {
        allChannels.filter { it.isArabic }
    }
    val beinChannels = remember(allChannels) {
        allChannels.filter { it.isBeinMena }
    }
    val featured = remember(allChannels) {
        allChannels
            .filter { it.hasPlayableUrl && !it.logoUrl.isNullOrBlank() && !it.isMorocco }
            .take(8)
            .ifEmpty { allChannels.filter { it.hasPlayableUrl }.take(8) }
    }
    val sportsPreview = remember(allChannels) {
        allChannels.filter { it.category == ChannelCategory.SPORTS && it.hasPlayableUrl }.take(4)
    }
    val newsPreview = remember(allChannels) {
        allChannels.filter { it.category == ChannelCategory.NEWS && it.hasPlayableUrl }.take(4)
    }

    val tiles = listOf(
        QuickCategoryTile(strings.moroccoScopeMorocco, Icons.Filled.LiveTv, Color(0xFF0E7490), NovaMainBlue, "morocco"),
        QuickCategoryTile("Arabic TV", Icons.Filled.Public, Color(0xFF0284C7), NovaDarkBlue, "arabic"),
        QuickCategoryTile(strings.sportsTitle, Icons.Filled.SportsSoccer, Color(0xFF0EA5E9), Color(0xFF1D4ED8), "sports"),
        QuickCategoryTile("beIN MENA", Icons.Filled.SportsSoccer, Color(0xFF6D28D9), NovaDarkBlue, "bein"),
        QuickCategoryTile(strings.allChannelsTitle, Icons.Filled.LiveTv, NovaLightBlue, NovaMainBlue, "all"),
        QuickCategoryTile(strings.newsTitle, Icons.Filled.Newspaper, Color(0xFF38BDF8), Color(0xFF312E81), "news"),
        QuickCategoryTile(strings.moviesEntTitle, Icons.Filled.Movie, Color(0xFF60A5FA), Color(0xFF3730A3), "movies_ent"),
        QuickCategoryTile(strings.kidsTitle, Icons.Filled.ChildCare, Color(0xFF22D3EE), Color(0xFF2563EB), "kids"),
        QuickCategoryTile(strings.countriesTitle, Icons.Filled.Public, Color(0xFF818CF8), Color(0xFF1E3A8A), "countries"),
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = NovaDarkBlue,
                    border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_novatv_hero,
                            contentDescription = strings.heroTitle,
                            placeholder = previewHero,
                            error = previewHero,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            NovaBackground.copy(alpha = 0.88f),
                                            NovaBackground.copy(alpha = 0.55f),
                                            Color.Transparent,
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                                Text(
                                    text = strings.heroTitle,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NovaTextPrimary,
                                    maxLines = 2,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = strings.heroSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onOpenRoute("all") },
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("hero_explore_button"),
                                ) {
                                    Text(strings.exploreAll, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                if (allChannels.isNotEmpty()) {
                                    Text(
                                        text = strings.channelsCount(allChannels.size),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NovaLightBlue,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Prominent Dedicated Morocco Live TV Spotlight Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenRoute("morocco") }
                        .testTag("home_morocco_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0E7490).copy(alpha = 0.85f), NovaMainBlue, NovaDarkBlue)
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🇲🇦", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.moroccoTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NovaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.moroccoSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = strings.channelsCount(moroccoChannels.size),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NovaLightBlue,
                                )
                                if (moroccoLiveCount > 0) {
                                    Text(
                                        text = "• ${strings.moroccoLiveBadgeCount(moroccoLiveCount)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = StatusOnline,
                                    )
                                }
                            }
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = strings.seeAll, tint = NovaLightBlue)
                    }
                }
            }

            // Prominent Dedicated Arabic TV Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenRoute("arabic") }
                        .testTag("home_arabic_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0369A1), NovaMainBlue.copy(alpha = 0.8f), NovaDarkBlue)
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NovaLightBlue.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Public, contentDescription = null, tint = NovaLightBlue, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = strings.arabicTvTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NovaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.arabicTvSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.channelsCount(arabicChannels.size),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NovaLightBlue,
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = strings.seeAll, tint = NovaLightBlue)
                    }
                }
            }

            // Prominent Dedicated beIN SPORTS MENA Arabic Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, FavoriteGold.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenRoute("bein") }
                        .testTag("home_bein_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF4C1D95).copy(alpha = 0.90f), NovaDarkBlue, NovaMainBlue.copy(alpha = 0.65f))
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(FavoriteGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = FavoriteGold, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = strings.beinTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NovaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.beinSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.channelsCount(beinChannels.size),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FavoriteGold,
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = strings.seeAll, tint = FavoriteGold)
                    }
                }
            }

            // Offline warning banner if cached fallback
            if (catalogState is CatalogState.Success && catalogState.warning != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NovaSurface,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = catalogState.warning,
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaLightBlue,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // Quick Categories
            item {
                Text(
                    text = strings.quickCategories,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NovaTextPrimary,
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tiles, key = { it.routeKey }) { tile ->
                        Surface(
                            modifier = Modifier
                                .width(130.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenRoute(tile.routeKey) }
                                .testTag("quick_cat_${tile.routeKey}"),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(Brush.linearGradient(listOf(tile.startColor.copy(alpha = 0.28f), tile.endColor.copy(alpha = 0.55f))))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(tile.icon, contentDescription = null, tint = NovaLightBlue, modifier = Modifier.size(20.dp))
                                }
                                Text(
                                    text = tile.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = NovaTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            when (catalogState) {
                CatalogState.Loading -> {
                    item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
                }
                is CatalogState.Error -> {
                    if (allChannels.isEmpty()) {
                        item {
                            NovaEmptyState(
                                title = strings.errorLoadCatalog,
                                subtitle = catalogState.message,
                                actionLabel = strings.retry,
                                onAction = onRetryCatalog,
                            )
                        }
                    }
                }
                is CatalogState.Success -> Unit
            }

            if (moroccoChannels.isNotEmpty()) {
                item {
                    SectionHeaderRow("🇲🇦 ${strings.moroccoTitle}", strings.seeAll) { onOpenRoute("morocco") }
                }
                items(
                    moroccoChannels.sortedBy { it.availability.sortPriority }.take(4),
                    key = { "ma_home_${it.id}" },
                ) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteIds,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }

            if (featured.isNotEmpty()) {
                item {
                    SectionHeaderRow(strings.featuredChannels, strings.seeAll) { onOpenRoute("all") }
                }
                items(featured.take(5), key = { "feat_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteIds,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }

            if (sportsPreview.isNotEmpty()) {
                item {
                    SectionHeaderRow(strings.sportsTitle, strings.seeAll) { onOpenRoute("sports") }
                }
                items(sportsPreview, key = { "sp_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteIds,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }

            if (newsPreview.isNotEmpty()) {
                item {
                    SectionHeaderRow(strings.newsTitle, strings.seeAll) { onOpenRoute("news") }
                }
                items(newsPreview, key = { "nw_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteIds,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    action: String,
    onSeeAll: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NovaTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onSeeAll) {
            Text(action, color = NovaLightBlue, fontWeight = FontWeight.SemiBold)
        }
    }
}
