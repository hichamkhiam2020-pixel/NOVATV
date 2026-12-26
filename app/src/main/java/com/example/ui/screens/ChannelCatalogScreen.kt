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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogState
import com.example.data.model.ChannelCategory
import com.example.data.model.TvChannel
import com.example.ui.components.ChannelCard
import com.example.ui.components.NovaEmptyState
import com.example.ui.components.NovaLoadingState
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

@Composable
fun ChannelCatalogScreen(
    title: String,
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    checkingIds: Set<String>,
    allowedCategories: Set<ChannelCategory>? = null,
    countryFilterCode: String = "",
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onRetryCatalog: () -> Unit,
    onCheckBatch: (List<TvChannel>) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }
    val strings = LocalNovaStrings.current
    var activeChip by rememberSaveable { mutableStateOf(ChannelCategory.ALL.key) }
    var scopeFilter by rememberSaveable { mutableStateOf("all") } // all | morocco | international
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }
    val chipCategory = ChannelCategory.fromKey(activeChip)

    val filtered = remember(catalogState, httpsOnly, allowedCategories, chipCategory, countryFilterCode, scopeFilter) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        raw.filter { ch ->
            val okHttps = !httpsOnly || ch.isHttps || ch.streamUrl.isBlank()
            val okAllowed = allowedCategories == null || ch.category in allowedCategories
            val okChip = chipCategory == ChannelCategory.ALL || ch.category == chipCategory
            val okCountry = countryFilterCode.isBlank() || ch.countryCode.equals(countryFilterCode, ignoreCase = true)
            val okScope = when {
                countryFilterCode.isNotBlank() -> true
                scopeFilter == "morocco" -> ch.isMorocco
                scopeFilter == "international" -> !ch.isMorocco
                else -> true
            }
            okHttps && okAllowed && okChip && okCountry && okScope
        }.sortedBy { it.availability.sortPriority }
    }
    val pageItems = remember(filtered, visibleLimit) { filtered.take(visibleLimit) }
    val remaining = (filtered.size - pageItems.size).coerceAtLeast(0)

    val isCheckingAny = checkingIds.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBackground),
    ) {
        if (showBackButton) {
            Surface(color = NovaBackground, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("catalog_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NovaTextPrimary,
                        modifier = Modifier.weight(1f),
                    )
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (!showBackButton) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NovaTextPrimary,
                                )
                            }
                            Text(
                                text = strings.channelsCount(filtered.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaLightBlue,
                            )
                        }
                        if (filtered.any { it.hasPlayableUrl }) {
                            OutlinedButton(
                                onClick = { onCheckBatch(filtered.filter { it.hasPlayableUrl }.take(12)) },
                                enabled = !isCheckingAny,
                                border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("verify_streams_button"),
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isCheckingAny) strings.verifying else strings.verifyStreams, maxLines = 1)
                            }
                        }
                    }
                }

                // Region separation chips: All / Morocco / International
                if (countryFilterCode.isBlank()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val scopes = listOf(
                                "all" to strings.moroccoScopeAll,
                                "morocco" to strings.moroccoScopeMorocco,
                                "international" to strings.moroccoScopeInternational,
                            )
                            items(scopes, key = { it.first }) { (key, label) ->
                                val selected = scopeFilter == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { scopeFilter = key },
                                    label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NovaDarkBlue,
                                        selectedLabelColor = NovaLightBlue,
                                        containerColor = NovaSurface,
                                        labelColor = NovaTextSecondary,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = NovaOutline,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Category filter chips when viewing All Channels
                if (allowedCategories == null) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ChannelCategory.entries, key = { it.key }) { cat ->
                                val selected = chipCategory == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { activeChip = cat.key },
                                    label = { Text(strings.categoryName(cat), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NovaMainBlue,
                                        selectedLabelColor = NovaTextPrimary,
                                        containerColor = NovaSurface,
                                        labelColor = NovaTextSecondary,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = NovaOutline,
                                    ),
                                )
                            }
                        }
                    }
                }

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

                if (pageItems.isNotEmpty()) {
                    items(pageItems, key = { "cat_${it.id}" }) { ch ->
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
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("catalog_load_more"),
                            ) {
                                Text(strings.loadMoreLabel(remaining), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (catalogState is CatalogState.Success) {
                    item {
                        NovaEmptyState(strings.noChannelsMatch, strings.noChannelsMatchSub)
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
