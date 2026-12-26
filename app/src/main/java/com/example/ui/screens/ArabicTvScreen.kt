package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ArabicSubCategory
import com.example.data.model.CatalogState
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.M3uParser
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
fun ArabicTvScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    checkingIds: Set<String>,
    onBack: () -> Unit,
    onRetryCatalog: () -> Unit,
    onCheckBatch: (List<TvChannel>) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedSubKey by rememberSaveable { mutableStateOf(ArabicSubCategory.ALL.key) }
    var selectedCountry by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }

    val selectedSub = ArabicSubCategory.fromKey(selectedSubKey)

    val allArabic = remember(catalogState, httpsOnly) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        raw.filter { ch ->
            ch.isArabic && (!httpsOnly || ch.isHttps || ch.streamUrl.isBlank())
        }
    }

    val liveCount = remember(allArabic) {
        allArabic.count { it.availability == StreamAvailability.VERIFIED_LIVE && !it.isVodOrDelayed }
    }

    val arabicCountries = remember(allArabic) {
        val priorityOrder = listOf("MA", "DZ", "TN", "EG", "SA", "AE", "QA", "KW", "IQ", "JO", "LB", "OM", "BH", "LY", "SD", "YE", "SY", "PS")
        allArabic.filter { it.countryCode.isNotBlank() }
            .groupingBy { it.countryCode to it.countryName }.eachCount()
            .entries
            .sortedWith(
                compareBy<Map.Entry<Pair<String, String>, Int>> {
                    val idx = priorityOrder.indexOf(it.key.first)
                    if (idx >= 0) idx else 100
                }.thenByDescending { it.value }
            )
            .take(18)
            .map { it.key }
    }

    val filtered = remember(allArabic, query, selectedSub, selectedCountry, favoritesOnly, favoriteIds) {
        val q = query.trim().lowercase()
        allArabic.filter { ch ->
            val okQ = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                (ch.nameArabic?.lowercase()?.contains(q) == true) ||
                ch.countryName.lowercase().contains(q)
            val okSub = selectedSub == ArabicSubCategory.ALL || ch.arabicSubCategory == selectedSub.key
            val okCountry = selectedCountry.isBlank() || ch.countryCode.equals(selectedCountry, ignoreCase = true)
            val okFav = !favoritesOnly || ch.id in favoriteIds
            okQ && okSub && okCountry && okFav
        }.sortedWith(
            compareBy<TvChannel> { it.availability.sortPriority }
                .thenByDescending { it.isMorocco }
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("arabic_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.arabicTvTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = NovaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${strings.channelsCount(allArabic.size)} • ${strings.moroccoLiveBadgeCount(liveCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaLightBlue,
                    )
                }
                if (filtered.any { it.hasPlayableUrl }) {
                    OutlinedButton(
                        onClick = { onCheckBatch(filtered.filter { it.hasPlayableUrl }.take(12)) },
                        enabled = !isCheckingAny,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 6.dp).testTag("arabic_verify_button"),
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
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF0369A1), NovaMainBlue.copy(alpha = 0.7f), NovaDarkBlue)
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = strings.arabicTvSubtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = NovaTextPrimary,
                            )
                            Text(
                                text = "${strings.channelsCount(filtered.size)} • ${strings.statVerifiedLive}: $liveCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (liveCount > 0) StatusOnline else NovaLightBlue,
                            )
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
                        modifier = Modifier.fillMaxWidth().testTag("arabic_search_input"),
                    )
                }

                // Arabic Sub-Category chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        items(ArabicSubCategory.entries, key = { "asub_${it.key}" }) { sub ->
                            val selected = selectedSub == sub
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedSubKey = sub.key
                                    visibleLimit = 60
                                },
                                label = { Text(strings.arabicSubName(sub), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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

                // MENA Country quick chips
                if (arabicCountries.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCountry.isBlank(),
                                    onClick = {
                                        selectedCountry = ""
                                        visibleLimit = 60
                                    },
                                    label = { Text(strings.allLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NovaDarkBlue,
                                        selectedLabelColor = NovaLightBlue,
                                        containerColor = NovaSurface,
                                        labelColor = NovaTextSecondary,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedCountry.isBlank(), borderColor = NovaOutline),
                                )
                            }
                            items(arabicCountries, key = { "ac_${it.first}" }) { (code, name) ->
                                val selected = selectedCountry == code
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedCountry = if (selected) "" else code
                                        visibleLimit = 60
                                    },
                                    label = { Text("${M3uParser.countryCodeToFlag(code)} $name") },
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
                }

                when (catalogState) {
                    CatalogState.Loading -> item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
                    is CatalogState.Error -> if (filtered.isEmpty()) {
                        item { NovaEmptyState(strings.errorLoadCatalog, catalogState.message, strings.retry, onRetryCatalog) }
                    }
                    is CatalogState.Success -> Unit
                }

                if (pageItems.isNotEmpty()) {
                    items(pageItems, key = { "ara_${it.id}" }) { ch ->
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
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("arabic_load_more"),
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
