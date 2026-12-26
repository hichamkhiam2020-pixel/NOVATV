package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogState
import com.example.data.network.M3uParser
import com.example.ui.components.NovaEmptyState
import com.example.ui.components.NovaLoadingState
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

private data class CountryEntry(
    val code: String,
    val name: String,
    val flag: String,
    val count: Int,
)

@Composable
fun CountriesScreen(
    catalogState: CatalogState,
    httpsOnly: Boolean,
    onRetryCatalog: () -> Unit,
    onCountrySelected: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
    var query by rememberSaveable { mutableStateOf("") }

    val countries = remember(catalogState, httpsOnly, query) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        val filtered = if (httpsOnly) raw.filter { it.isHttps } else raw
        val q = query.trim().lowercase()
        filtered.groupBy { it.countryCode.ifBlank { "INT" } }
            .map { (code, list) ->
                CountryEntry(
                    code = if (code == "INT") "" else code,
                    name = list.first().countryName,
                    flag = M3uParser.countryCodeToFlag(if (code == "INT") "" else code),
                    count = list.size,
                )
            }
            .filter { q.isEmpty() || it.name.lowercase().contains(q) || it.code.lowercase().contains(q) }
            .sortedByDescending { it.count }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column {
                    Text(
                        text = strings.countriesTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = NovaTextPrimary,
                    )
                    Text(
                        text = strings.countriesCount(countries.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaLightBlue,
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.filterCountry, color = NovaTextMuted) },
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
                    modifier = Modifier.fillMaxWidth().testTag("country_search_input"),
                )
            }

            if (catalogState is CatalogState.Loading) {
                item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
            } else if (countries.isEmpty() && catalogState is CatalogState.Error) {
                item { NovaEmptyState(strings.errorLoadCatalog, catalogState.message, strings.retry, onRetryCatalog) }
            } else {
                items(countries, key = { it.code.ifBlank { "INT" } }) { entry ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onCountrySelected(entry.code, "${entry.flag} ${entry.name}") }
                            .testTag("country_row_${entry.code}"),
                        shape = RoundedCornerShape(16.dp),
                        color = NovaSurface,
                        border = BorderStroke(1.dp, NovaOutline.copy(alpha = 0.75f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = entry.flag, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                                Text(strings.channelsCount(entry.count), style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = NovaLightBlue)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
