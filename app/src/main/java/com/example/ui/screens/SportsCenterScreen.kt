package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogState
import com.example.data.model.ChannelCategory
import com.example.data.model.SportsSubCategory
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
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.theme.StatusOnline

@Composable
fun SportsCenterScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    checkingIds: Set<String>,
    onBack: () -> Unit,
    onRetryCatalog: () -> Unit,
    onOpenBein: () -> Unit,
    onCheckBatch: (List<TvChannel>) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedSubKey by rememberSaveable { mutableStateOf(SportsSubCategory.ALL.key) }
    var arabicOnly by rememberSaveable { mutableStateOf(false) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }

    val selectedSub = SportsSubCategory.fromKey(selectedSubKey)

    val allSports = remember(catalogState, httpsOnly) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        raw.filter { ch ->
            (ch.category == ChannelCategory.SPORTS || ch.isBeinMena) &&
                (!httpsOnly || ch.isHttps || ch.streamUrl.isBlank())
        }
    }

    val liveCount = remember(allSports) {
        allSports.count { it.availability == StreamAvailability.VERIFIED_LIVE && !it.isVodOrDelayed }
    }

    val filtered = remember(allSports, query, selectedSub, arabicOnly, favoritesOnly, favoriteIds) {
        val q = query.trim().lowercase()
        allSports.filter { ch ->
            val okQ = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                (ch.nameArabic?.lowercase()?.contains(q) == true) ||
                ch.countryName.lowercase().contains(q)
            val okSub = selectedSub == SportsSubCategory.ALL || ch.sportsSubCategory == selectedSub.key
            val okAra = !arabicOnly || ch.isArabic
            val okFav = !favoritesOnly || ch.id in favoriteIds
            okQ && okSub && okAra && okFav
        }.sortedWith(
            compareBy<TvChannel> { it.availability.sortPriority }
                .thenByDescending { it.isMorocco }
                .thenByDescending { it.isArabic }
                .thenByDescending { it.hasPlayableUrl }
                .thenBy { it.name.lowercase() }
        )
    }

    val pageItems = remember(filtered, visibleLimit) { filtered.take(visibleLimit) }
    val remaining = (filtered.size - pageItems.size).coerceAtLeast(0)
    val isCheckingAny = checkingIds.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBackground),
    ) {
        Surface(color = NovaBackground, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("sports_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.sportsCenterTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = NovaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${strings.channelsCount(allSports.size)} • ${strings.moroccoLiveBadgeCount(liveCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (liveCount > 0) StatusOnline else NovaLightBlue,
                    )
                }
                if (filtered.any { it.hasPlayableUrl }) {
                    OutlinedButton(
                        onClick = { onCheckBatch(filtered.filter { it.hasPlayableUrl }.take(12)) },
                        enabled = !isCheckingAny,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 6.dp).testTag("sports_verify_button"),
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isCheckingAny) strings.verifying else strings.verifyStreams, maxLines = 1)
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // beIN SPORTS MENA quick banner
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, FavoriteGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenBein)
                            .testTag("sports_open_bein_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF4C1D95).copy(alpha = 0.9f), NovaDarkBlue, NovaMainBlue.copy(alpha = 0.65f))
                                    )
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = FavoriteGold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.beinTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NovaTextPrimary,
                                )
                                Text(
                                    text = strings.beinSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaTextSecondary,
                                    maxLines = 2,
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = strings.seeAll, tint = FavoriteGold)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            visibleLimit = 60
                        },
                        singleLine = true,
                        placeholder = { Text(strings.searchHint, color = NovaTextMuted) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NovaLightBlue) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = strings.clearFilters, tint = NovaTextSecondary)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NovaLightBlue,
                            unfocusedBorderColor = NovaOutline,
                            focusedContainerColor = NovaSurface,
                            unfocusedContainerColor = NovaSurface,
                            focusedTextColor = NovaTextPrimary,
                            unfocusedTextColor = NovaTextPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("sports_search_input"),
                    )
                }

                // Sport sub-categories + Arabic Sports toggle
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = arabicOnly,
                                onClick = {
                                    arabicOnly = !arabicOnly
                                    visibleLimit = 60
                                },
                                label = { Text(strings.arabicSportsOnly, fontWeight = if (arabicOnly) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF0E7490),
                                    selectedLabelColor = NovaTextPrimary,
                                    containerColor = NovaSurface,
                                    labelColor = NovaTextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = arabicOnly, borderColor = NovaOutline),
                            )
                        }
                        item {
                            FilterChip(
                                selected = favoritesOnly,
                                onClick = {
                                    favoritesOnly = !favoritesOnly
                                    visibleLimit = 60
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = if (favoritesOnly) FavoriteGold else NovaTextMuted, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(strings.moroccoFavoritesOnly) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NovaDarkBlue,
                                    selectedLabelColor = FavoriteGold,
                                    containerColor = NovaSurface,
                                    labelColor = NovaTextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = favoritesOnly, borderColor = NovaOutline),
                            )
                        }
                        items(SportsSubCategory.entries, key = { "ssub_${it.key}" }) { sub ->
                            val selected = selectedSub == sub
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedSubKey = sub.key
                                    visibleLimit = 60
                                },
                                label = { Text(strings.sportsSubName(sub), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NovaMainBlue,
                                    selectedLabelColor = NovaTextPrimary,
                                    containerColor = NovaSurface,
                                    labelColor = NovaTextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = NovaOutline),
                            )
                        }
                    }
                }

                when (catalogState) {
                    CatalogState.Loading -> item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
                    is CatalogState.Error -> if (filtered.isEmpty()) {
                        item { NovaEmptyState(strings.errorLoadCatalog, catalogState.message, strings.retry, onRetryCatalog) }
                    }
                    is CatalogState.Success -> Unit
                }

                if (pageItems.isNotEmpty()) {
                    items(pageItems, key = { "sp_${it.id}" }) { ch ->
                        ChannelCard(
                            channel = ch,
                            isFavorite = ch.id in favoriteIds,
                            onPlay = { onPlayChannel(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) },
                        )
                    }
                    if (remaining > 0) {
                        item {
                            OutlinedButton(
                                onClick = { visibleLimit += 60 },
                                border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sports_load_more"),
                            ) {
                                Text(strings.loadMoreLabel(remaining), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (catalogState is CatalogState.Success) {
                    item { NovaEmptyState(strings.noChannelsMatch, strings.noChannelsMatchSub) }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
