package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.example.data.model.ChannelItem
import com.example.ui.components.ChannelListCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HiTvIcons
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiFavoriteGold
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiRedMuted
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWhite

@Composable
fun ChannelListScreen(
    title: String,
    pagingItems: LazyPagingItems<ChannelItem>,
    query: String,
    favoritesOnlyMode: Boolean,
    favoritesToggleActive: Boolean,
    hideBroken: Boolean = true,
    isSyncingBackground: Boolean = false,
    activeFilterLabel: String? = null,
    showBackButton: Boolean = false,
    onBack: (() -> Unit)? = null,
    onQueryChange: (String) -> Unit,
    onToggleFavoritesFilter: (() -> Unit)? = null,
    onToggleHideBroken: (() -> Unit)? = null,
    onClearActiveFilter: (() -> Unit)? = null,
    onOpenChannel: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HiBlack),
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showBackButton && onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("channel_list_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                        tint = HiWhite,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(width = 4.dp, height = 24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(HiRed),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = HiWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        if (isSyncingBackground) {
            LinearProgressIndicator(
                color = HiRed,
                trackColor = HiSurface,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            )
        }

        // Instant Search Field
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = strings.searchPlaceholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HiTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = HiRed,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("clear_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.clearSearch,
                            tint = HiTextSecondary,
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HiSurface,
                unfocusedContainerColor = HiSurface,
                focusedBorderColor = HiRed,
                unfocusedBorderColor = HiOutline,
                focusedTextColor = HiWhite,
                unfocusedTextColor = HiWhite,
                cursorColor = HiRed,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("channel_search_input"),
        )

        // Filter Chips Row
        if (!favoritesOnlyMode && (activeFilterLabel != null || onToggleFavoritesFilter != null)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (activeFilterLabel != null && onClearActiveFilter != null) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onClearActiveFilter)
                            .testTag("active_filter_chip"),
                        shape = RoundedCornerShape(10.dp),
                        color = HiRedMuted,
                        border = BorderStroke(1.dp, HiRed),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = activeFilterLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = HiWhite,
                                maxLines = 1,
                            )
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.clearSearch,
                                tint = HiWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                if (onToggleFavoritesFilter != null) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleFavoritesFilter)
                            .testTag("toggle_favorites_filter"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (favoritesToggleActive) HiRed else HiSurface,
                        border = BorderStroke(1.dp, if (favoritesToggleActive) HiRed else HiOutline),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (favoritesToggleActive) Icons.Filled.Star else HiTvIcons.StarOutline,
                                contentDescription = null,
                                tint = if (favoritesToggleActive) HiWhite else HiFavoriteGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = strings.filterFavorites,
                                style = MaterialTheme.typography.labelLarge,
                                color = HiWhite,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (onToggleHideBroken != null) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleHideBroken)
                            .testTag("toggle_hide_broken"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (hideBroken) HiRedMuted else HiSurface,
                        border = BorderStroke(1.dp, if (hideBroken) HiRed else HiOutline),
                    ) {
                        Text(
                            text = if (hideBroken) strings.filterWorkingOnly else strings.filterAll,
                            style = MaterialTheme.typography.labelLarge,
                            color = HiWhite,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.padding(bottom = 10.dp))
        }

        // Paged List with stable keys
        when (val refreshState = pagingItems.loadState.refresh) {
            is LoadState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HiRed)
                }
            }
            is LoadState.Error -> {
                EmptyStatePanel(
                    icon = HiTvIcons.Tv,
                    title = strings.loadErrorTitle,
                    body = refreshState.error.localizedMessage ?: strings.playerErrorGeneric,
                    actionLabel = strings.retry,
                    onAction = { pagingItems.retry() },
                )
            }
            is LoadState.NotLoading -> {
                if (pagingItems.itemCount == 0) {
                    EmptyStatePanel(
                        icon = if (favoritesOnlyMode || favoritesToggleActive) HiTvIcons.StarOutline else HiTvIcons.Tv,
                        title = if (favoritesOnlyMode) strings.emptyFavoritesTitle else strings.emptyChannelsTitle,
                        body = if (favoritesOnlyMode) strings.emptyFavoritesBody else strings.emptyChannelsBody,
                        actionLabel = if (!favoritesOnlyMode && (query.isNotEmpty() || activeFilterLabel != null)) {
                            strings.clearSearch
                        } else {
                            null
                        },
                        onAction = {
                            onQueryChange("")
                            onClearActiveFilter?.invoke()
                        },
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            count = pagingItems.itemCount,
                            key = pagingItems.itemKey { it.id },
                            contentType = { "channel_row" },
                        ) { index ->
                            val channel = pagingItems[index] ?: return@items
                            ChannelListCard(
                                channel = channel,
                                onClick = { onOpenChannel(channel.id) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                            )
                        }

                        if (pagingItems.loadState.append is LoadState.Loading) {
                            item(key = "append_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        color = HiRed,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
