package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AvailabilitySortOption
import com.example.data.model.CatalogState
import com.example.data.model.ChannelCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.OfficialChannelDirectory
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
import com.example.utils.OfficialLinks
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoroccoTvScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    checkingIds: Set<String>,
    lastMonitorCheckMillis: Long,
    onBack: () -> Unit,
    onRetryCatalog: () -> Unit,
    onCheckBatch: (List<TvChannel>) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current
    val context = LocalContext.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategoryKey by rememberSaveable { mutableStateOf(ChannelCategory.ALL.key) }
    var selectedLanguage by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var sortOptionName by rememberSaveable { mutableStateOf(AvailabilitySortOption.AVAILABILITY.name) }

    val selectedCategory = ChannelCategory.fromKey(selectedCategoryKey)
    val sortOption = runCatching { AvailabilitySortOption.valueOf(sortOptionName) }
        .getOrDefault(AvailabilitySortOption.AVAILABILITY)

    val allMorocco = remember(catalogState, httpsOnly) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        raw.filter { ch ->
            ch.isMorocco && (!httpsOnly || ch.isHttps || ch.streamUrl.isBlank())
        }
    }

    val liveCount = remember(allMorocco) {
        allMorocco.count { it.availability == StreamAvailability.VERIFIED_LIVE && !it.isVodOrDelayed }
    }

    val languages = remember(allMorocco) {
        allMorocco.map { it.language }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val moroccoCategories = listOf(
        ChannelCategory.ALL,
        ChannelCategory.SPORTS,
        ChannelCategory.NEWS,
        ChannelCategory.GENERAL,
        ChannelCategory.MOVIES,
        ChannelCategory.DOCUMENTARY,
        ChannelCategory.LOCAL,
    )

    val filtered = remember(allMorocco, query, selectedCategory, selectedLanguage, favoritesOnly, favoriteIds, sortOption) {
        val q = query.trim().lowercase()
        val list = allMorocco.filter { ch ->
            val okQ = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                (ch.nameArabic?.lowercase()?.contains(q) == true) ||
                ch.rawGroupTitle.lowercase().contains(q)
            val okCat = selectedCategory == ChannelCategory.ALL || ch.category == selectedCategory
            val okLang = selectedLanguage.isBlank() || ch.language.equals(selectedLanguage, ignoreCase = true)
            val okFav = !favoritesOnly || ch.id in favoriteIds
            okQ && okCat && okLang && okFav
        }
        when (sortOption) {
            AvailabilitySortOption.AVAILABILITY -> list.sortedWith(
                compareBy<TvChannel> { it.availability.sortPriority }
                    .thenByDescending { it.hasPlayableUrl }
                    .thenByDescending { it.isOfficialBroadcaster }
                    .thenBy { it.name.lowercase() }
            )
            AvailabilitySortOption.NAME -> list.sortedBy { it.name.lowercase() }
            AvailabilitySortOption.DEFAULT -> list.sortedWith(
                compareByDescending<TvChannel> { it.hasPlayableUrl }
                    .thenByDescending { it.isOfficialBroadcaster }
                    .thenBy { it.name.lowercase() }
            )
        }
    }

    val isCheckingAny = checkingIds.isNotEmpty()
    val formattedCheckTime = remember(lastMonitorCheckMillis) {
        if (lastMonitorCheckMillis <= 0L) null
        else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(lastMonitorCheckMillis))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBackground),
    ) {
        // Top App Bar
        Surface(color = NovaBackground, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("morocco_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🇲🇦 ${strings.moroccoTitle}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = NovaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.channelsCount(allMorocco.size) + " • " + strings.moroccoLiveBadgeCount(liveCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaLightBlue,
                    )
                }
                OutlinedButton(
                    onClick = { onCheckBatch(allMorocco.filter { it.hasPlayableUrl }) },
                    enabled = !isCheckingAny && allMorocco.any { it.hasPlayableUrl },
                    border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 6.dp).testTag("morocco_verify_button"),
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isCheckingAny) strings.verifying else strings.verifyStreams, maxLines = 1)
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Morocco Hero Banner with SNRT Live Quick Links
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF0E7490).copy(alpha = 0.65f), NovaMainBlue.copy(alpha = 0.55f), NovaDarkBlue)
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("🇲🇦", style = MaterialTheme.typography.headlineSmall)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.moroccoSubtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = NovaTextPrimary,
                                    )
                                    if (formattedCheckTime != null) {
                                        Text(
                                            text = "${strings.lastCheckedLabel}: $formattedCheckTime",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusOnline,
                                        )
                                    }
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { OfficialLinks.openOfficialWebsite(context, OfficialChannelDirectory.SNRT_LIVE_URL) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("morocco_open_snrt_web"),
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("snrtlive.ma", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        OfficialLinks.openOfficialAppOrStore(
                                            context,
                                            OfficialChannelDirectory.SNRT_APP_PACKAGE,
                                            OfficialChannelDirectory.SNRT_LIVE_URL,
                                        )
                                    },
                                    border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("morocco_open_snrt_app"),
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("SNRT Live App", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Search Bar
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text(strings.searchMoroccoHint, color = NovaTextMuted) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NovaLightBlue) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = strings.clearFilters, tint = NovaTextSecondary)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NovaLightBlue,
                            unfocusedBorderColor = NovaOutline,
                            focusedContainerColor = NovaSurface,
                            unfocusedContainerColor = NovaSurface,
                            focusedTextColor = NovaTextPrimary,
                            unfocusedTextColor = NovaTextPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("morocco_search_input"),
                    )
                }

                // Category chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(moroccoCategories, key = { it.key }) { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategoryKey = cat.key },
                                label = { Text(strings.categoryName(cat), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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

                // Language, Favorites & Sort row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = favoritesOnly,
                                onClick = { favoritesOnly = !favoritesOnly },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = if (favoritesOnly) FavoriteGold else NovaTextMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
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
                        item {
                            val availSelected = sortOption == AvailabilitySortOption.AVAILABILITY
                            FilterChip(
                                selected = availSelected,
                                onClick = {
                                    sortOptionName = if (availSelected) AvailabilitySortOption.NAME.name
                                    else AvailabilitySortOption.AVAILABILITY.name
                                },
                                label = { Text("${strings.sortAvailability}: ${if (availSelected) "✓" else strings.sortName}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NovaMainBlue.copy(alpha = 0.85f),
                                    selectedLabelColor = NovaTextPrimary,
                                    containerColor = NovaSurface,
                                    labelColor = NovaTextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = availSelected, borderColor = NovaOutline),
                            )
                        }
                        items(languages, key = { "lang_$it" }) { lang ->
                            val selected = selectedLanguage.equals(lang, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { selectedLanguage = if (selected) "" else lang },
                                label = { Text(lang) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NovaDarkBlue,
                                    selectedLabelColor = NovaLightBlue,
                                    containerColor = NovaSurface,
                                    labelColor = NovaTextSecondary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = NovaOutline),
                            )
                        }
                    }
                }

                // Loading / Error / Channels
                when (catalogState) {
                    CatalogState.Loading -> {
                        item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
                    }
                    is CatalogState.Error -> {
                        if (filtered.isEmpty()) {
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

                if (filtered.isNotEmpty()) {
                    items(filtered, key = { "ma_${it.id}" }) { ch ->
                        ChannelCard(
                            channel = ch,
                            isFavorite = ch.id in favoriteIds,
                            onPlay = { onPlayChannel(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) },
                        )
                    }
                } else if (catalogState is CatalogState.Success) {
                    item {
                        NovaEmptyState(strings.noChannelsMatch, strings.noChannelsMatchSub)
                    }
                }

                // Transparency & Disclaimer Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NovaDarkBlue.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, NovaOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.moroccoDisclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
