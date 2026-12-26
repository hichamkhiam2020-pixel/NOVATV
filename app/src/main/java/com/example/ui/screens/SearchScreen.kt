package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

@Composable
fun SearchScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    favoriteIds: Set<String>,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCatKey by rememberSaveable { mutableStateOf(ChannelCategory.ALL.key) }
    var selectedLang by rememberSaveable { mutableStateOf("") }
    var selectedCountry by rememberSaveable { mutableStateOf("") }
    var visibleLimit by rememberSaveable { mutableIntStateOf(60) }

    val selectedCat = ChannelCategory.fromKey(selectedCatKey)

    val allChannels = remember(catalogState, httpsOnly) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        if (httpsOnly) raw.filter { it.isHttps } else raw
    }

    val topLanguages = remember(allChannels) {
        allChannels.groupingBy { it.language }.eachCount()
            .entries.sortedByDescending { it.value }.take(12).map { it.key }
    }

    val topCountries = remember(allChannels) {
        allChannels.filter { it.countryCode.isNotBlank() }
            .groupingBy { it.countryCode to it.countryName }.eachCount()
            .entries.sortedByDescending { it.value }.take(14).map { it.key }
    }

    val results = remember(allChannels, query, selectedCat, selectedLang, selectedCountry) {
        val q = query.trim().lowercase()
        allChannels.filter { ch ->
            val okQ = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                (ch.nameArabic?.lowercase()?.contains(q) == true) ||
                ch.countryName.lowercase().contains(q) ||
                ch.language.lowercase().contains(q)
            val okCat = selectedCat == ChannelCategory.ALL || ch.category == selectedCat
            val okLang = selectedLang.isEmpty() || ch.language.equals(selectedLang, ignoreCase = true)
            val okCountry = selectedCountry.isEmpty() || ch.countryCode.equals(selectedCountry, ignoreCase = true)
            okQ && okCat && okLang && okCountry
        }
    }
    val pageItems = remember(results, visibleLimit) { results.take(visibleLimit) }
    val remaining = (results.size - pageItems.size).coerceAtLeast(0)

    val hasFilters = query.isNotEmpty() || selectedCat != ChannelCategory.ALL || selectedLang.isNotEmpty() || selectedCountry.isNotEmpty()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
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
                    Text(
                        text = strings.searchTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = NovaTextPrimary,
                    )
                    if (hasFilters) {
                        TextButton(
                            onClick = {
                                query = ""
                                selectedCatKey = ChannelCategory.ALL.key
                                selectedLang = ""
                                selectedCountry = ""
                            }
                        ) {
                            Text(strings.clearFilters, color = NovaLightBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchHint, color = NovaTextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NovaLightBlue) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = NovaTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaLightBlue,
                        unfocusedBorderColor = NovaOutline,
                        focusedContainerColor = NovaSurface,
                        unfocusedContainerColor = NovaSurface,
                        focusedTextColor = NovaTextPrimary,
                        unfocusedTextColor = NovaTextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
                )
            }

            // Category filter row
            item {
                Text(strings.filterCategory, style = MaterialTheme.typography.labelLarge, color = NovaTextSecondary)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChannelCategory.entries, key = { "sc_${it.key}" }) { cat ->
                        SearchChip(
                            label = strings.categoryName(cat),
                            selected = selectedCat == cat,
                            onClick = { selectedCatKey = cat.key },
                        )
                    }
                }
            }

            // Language filter row
            if (topLanguages.isNotEmpty()) {
                item {
                    Text(strings.filterLanguage, style = MaterialTheme.typography.labelLarge, color = NovaTextSecondary)
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            SearchChip(strings.allLabel, selectedLang.isEmpty()) { selectedLang = "" }
                        }
                        items(topLanguages, key = { "sl_$it" }) { lang ->
                            SearchChip(lang, selectedLang == lang) { selectedLang = lang }
                        }
                    }
                }
            }

            // Country filter row
            if (topCountries.isNotEmpty()) {
                item {
                    Text(strings.filterCountry, style = MaterialTheme.typography.labelLarge, color = NovaTextSecondary)
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            SearchChip(strings.allLabel, selectedCountry.isEmpty()) { selectedCountry = "" }
                        }
                        items(topCountries, key = { "sco_${it.first}" }) { (code, name) ->
                            SearchChip(name, selectedCountry == code) { selectedCountry = code }
                        }
                    }
                }
            }

            item {
                Text(
                    text = strings.channelsCount(results.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = NovaLightBlue,
                )
            }

            if (results.isEmpty()) {
                item { NovaEmptyState(strings.noChannelsMatch, strings.noChannelsMatchSub) }
            } else {
                items(pageItems, key = { "sr_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteIds,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
                if (remaining > 0) {
                    item {
                        TextButton(
                            onClick = { visibleLimit += 60 },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("search_load_more"),
                        ) {
                            Text(strings.loadMoreLabel(remaining), color = NovaLightBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SearchChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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
