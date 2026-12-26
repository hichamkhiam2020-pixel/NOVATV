package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TvChannel
import com.example.ui.components.ChannelCard
import com.example.ui.components.NovaEmptyState
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaTextPrimary

@Composable
fun FavoritesScreen(
    favorites: List<TvChannel>,
    onPlayChannel: (TvChannel) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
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
                        text = strings.favoritesTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = NovaTextPrimary,
                    )
                    Text(
                        text = strings.channelsCount(favorites.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaLightBlue,
                    )
                }
            }
            if (favorites.isEmpty()) {
                item { NovaEmptyState(strings.noFavoritesTitle, strings.noFavoritesSub) }
            } else {
                items(favorites, key = { "fav_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        isFavorite = true,
                        onPlay = { onPlayChannel(ch) },
                        onToggleFavorite = { onRemoveFavorite(ch.id) },
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
