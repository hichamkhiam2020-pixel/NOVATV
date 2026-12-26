package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ChannelItem
import com.example.data.model.HiTvCategory
import com.example.data.model.MovieItem
import com.example.data.model.RecentlyWatchedItem
import com.example.data.model.StreamStatus
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiFavoriteGold
import com.example.ui.theme.HiLiveGreen
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiPosterOverlayBrush
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiRedDeep
import com.example.ui.theme.HiRedMuted
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiSurfaceElevated
import com.example.ui.theme.HiSurfaceHighlight
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWarningAmber
import com.example.ui.theme.HiWhite
import com.example.ui.theme.OutfitFontFamily

@Composable
fun HiTvWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val textSize = if (compact) 20.sp else 30.sp
    val badgePaddingH = if (compact) 6.dp else 10.dp
    val badgePaddingV = if (compact) 1.dp else 2.dp
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "HI",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = textSize,
            letterSpacing = 1.2.sp,
            color = HiWhite,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(if (compact) 5.dp else 8.dp))
                .background(HiRed)
                .padding(horizontal = badgePaddingH, vertical = badgePaddingV),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "TV",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = textSize,
                letterSpacing = 1.sp,
                color = HiWhite,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(if (subtitle != null) 34.dp else 20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(HiRed),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = HiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = HiTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 12.dp)
                    .testTag("section_action_${title.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = HiRed,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ChannelLogoBox(
    channelName: String,
    logoUrl: String,
    size: Dp,
    accentSnrt: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val initials = remember(channelName) { channelMonogram(channelName) }
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (accentSnrt) HiRedMuted else HiSurfaceHighlight)
            .border(1.dp, if (accentSnrt) HiRed.copy(alpha = 0.65f) else HiOutline, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (logoUrl.isBlank()) {
            MonogramPlaceholder(initials = initials, accentSnrt = accentSnrt)
        } else {
            val context = LocalContext.current
            val request = remember(logoUrl, size) {
                ImageRequest.Builder(context)
                    .data(logoUrl)
                    .size(160)
                    .crossfade(false)
                    .build()
            }
            SubcomposeAsyncImage(
                model = request,
                contentDescription = channelName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp),
                loading = { MonogramPlaceholder(initials = initials, accentSnrt = accentSnrt) },
                error = { MonogramPlaceholder(initials = initials, accentSnrt = accentSnrt) },
            )
        }
    }
}

@Composable
private fun MonogramPlaceholder(initials: String, accentSnrt: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (accentSnrt) {
                    Brush.linearGradient(listOf(HiRedDeep, HiSurfaceElevated))
                } else {
                    Brush.linearGradient(listOf(HiSurfaceElevated, HiSurfaceHighlight))
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = HiWhite,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

private fun channelMonogram(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "TV"
        words.size == 1 -> words[0].take(2).uppercase()
        else -> (words[0].take(1) + words[1].take(1)).uppercase()
    }
}

/**
 * Honest stream availability badge — NEVER displays LIVE unless streamStatus == VERIFIED_LIVE.
 */
@Composable
fun HonestStatusBadge(
    channel: ChannelItem,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val (label, bg, fg) = when {
        channel.isPaidAuthRequired -> Triple(strings.sportsAuthBadge, HiWarningAmber.copy(alpha = 0.16f), HiWarningAmber)
        channel.parsedStatus == StreamStatus.VERIFIED_LIVE -> Triple(strings.statusVerifiedLive, HiLiveGreen.copy(alpha = 0.18f), HiLiveGreen)
        channel.parsedStatus == StreamStatus.UNAVAILABLE -> Triple(strings.statusUnavailable, HiRedMuted, HiRed)
        channel.isSnrt && !channel.hasStreamUrl -> Triple("SNRT", HiRedMuted, HiRed)
        channel.hasStreamUrl -> Triple(channel.streamType.uppercase(), HiSurfaceHighlight, HiWhite)
        else -> Triple(strings.statusNotConfigured, HiSurfaceHighlight, HiTextMuted)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun StreamBadge(
    streamType: com.example.data.model.StreamType,
    hasUrl: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val (label, bg, fg) = when {
        !hasUrl -> Triple(strings.statusNotConfigured, HiSurfaceHighlight, HiTextMuted)
        streamType == com.example.data.model.StreamType.YOUTUBE -> Triple(strings.playerTypeYoutube, HiRedMuted, HiRed)
        streamType == com.example.data.model.StreamType.WEB -> Triple(strings.playerTypeWeb, HiSurfaceHighlight, HiTextSecondary)
        else -> Triple(strings.playerTypeHls, HiSurfaceHighlight, HiWhite)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun CinematicChannelCard(
    channel: ChannelItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 152.dp,
) {
    val strings = LocalHiTvStrings.current
    Surface(
        modifier = modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("channel_card_${channel.id}"),
        shape = RoundedCornerShape(14.dp),
        color = HiSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (channel.isSnrt) HiRed.copy(alpha = 0.45f) else HiOutline,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ChannelLogoBox(
                    channelName = channel.name,
                    logoUrl = channel.logo,
                    size = 54.dp,
                    accentSnrt = channel.isSnrt,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd).testTag("fav_card_${channel.id}"),
                ) {
                    Icon(
                        imageVector = if (channel.isFavorite) Icons.Filled.Star else HiTvIcons.StarOutline,
                        contentDescription = if (channel.isFavorite) strings.removeFromFavorites else strings.addToFavorites,
                        tint = if (channel.isFavorite) HiFavoriteGold else HiTextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleSmall,
                color = HiWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                HonestStatusBadge(
                    channel = channel,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (channel.hasStreamUrl) HiRed else HiSurfaceHighlight),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (channel.isPaidAuthRequired) HiTvIcons.Lock else Icons.Filled.PlayArrow,
                        contentDescription = channel.name,
                        tint = if (channel.hasStreamUrl) HiWhite else HiTextMuted,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun MoviePosterCard(
    movie: MovieItem,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 138.dp,
) {
    val strings = LocalHiTvStrings.current
    val previewPoster = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hitv_poster_cinema_1798320920687)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .width(cardWidth)
            .height(206.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("movie_card_${movie.id}"),
        shape = RoundedCornerShape(14.dp),
        color = HiSurface,
        border = BorderStroke(
            1.dp,
            if (movie.isTestPreview) HiRed.copy(alpha = 0.7f) else HiOutline,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = if (movie.posterUrl.isNotBlank()) movie.posterUrl else R.drawable.img_hitv_poster_cinema_1798320920687,
                contentDescription = if (isArabic) movie.titleAr else movie.title,
                placeholder = previewPoster,
                error = previewPoster,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HiPosterOverlayBrush),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (movie.isTestPreview) HiRed else HiBlack.copy(alpha = 0.76f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = if (movie.isTestPreview) strings.moviesPlayTestNote else movie.rating,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HiWhite,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isArabic) movie.titleAr else movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = HiWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${strings.moviesGenreLabel(movie.genre)} • ${movie.year}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HiTextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun RecentHistoryCard(
    item: RecentlyWatchedItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(142.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("recent_card_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        color = HiSurface,
        border = BorderStroke(1.dp, HiOutline),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(HiRedMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = item.name,
                    tint = HiRed,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = HiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = HiTextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ChannelListCard(
    channel: ChannelItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("channel_row_${channel.id}"),
        shape = RoundedCornerShape(14.dp),
        color = HiSurface,
        border = BorderStroke(1.dp, if (channel.isSnrt) HiRed.copy(alpha = 0.4f) else HiOutline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChannelLogoBox(
                channelName = channel.name,
                logoUrl = channel.logo,
                size = 52.dp,
                accentSnrt = channel.isSnrt,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = HiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${strings.countryLabel(channel.country)} • ${strings.categoryLabel(channel.category)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = HiTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    HonestStatusBadge(channel = channel)
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_list_${channel.id}"),
            ) {
                Icon(
                    imageVector = if (channel.isFavorite) Icons.Filled.Star else HiTvIcons.StarOutline,
                    contentDescription = if (channel.isFavorite) strings.removeFromFavorites else strings.addToFavorites,
                    tint = if (channel.isFavorite) HiFavoriteGold else HiTextMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

fun categoryIcon(categoryKey: String): ImageVector = when (HiTvCategory.normalize(categoryKey)) {
    HiTvCategory.SPORTS.key -> HiTvIcons.Sports
    HiTvCategory.NEWS.key -> HiTvIcons.News
    HiTvCategory.MOVIES.key -> HiTvIcons.Movies
    HiTvCategory.DOCUMENTARY.key -> HiTvIcons.Documentary
    HiTvCategory.KIDS.key -> HiTvIcons.Kids
    HiTvCategory.MUSIC.key -> HiTvIcons.Music
    HiTvCategory.CULTURE.key -> HiTvIcons.Culture
    else -> HiTvIcons.Tv
}

@Composable
fun CategoryGridCard(
    categoryKey: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${categoryKey.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = HiSurface,
        border = BorderStroke(1.dp, HiOutline),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HiRedMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = categoryIcon(categoryKey),
                    contentDescription = strings.categoryLabel(categoryKey),
                    tint = HiRed,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = strings.categoryLabel(categoryKey),
                    style = MaterialTheme.typography.titleSmall,
                    color = HiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.channelsCount(count),
                    style = MaterialTheme.typography.labelSmall,
                    color = HiTextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun CountryCard(
    country: String,
    count: Int,
    isMorocco: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("country_card_${country.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isMorocco) HiRedMuted.copy(alpha = 0.72f) else HiSurface,
        border = BorderStroke(1.dp, if (isMorocco) HiRed.copy(alpha = 0.7f) else HiOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isMorocco) HiRed else HiSurfaceHighlight),
                contentAlignment = Alignment.Center,
            ) {
                if (isMorocco) {
                    Text(
                        text = "MA",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = HiWhite,
                    )
                } else {
                    Icon(
                        imageVector = HiTvIcons.Globe,
                        contentDescription = country,
                        tint = HiWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = strings.countryLabel(country),
                    style = MaterialTheme.typography.titleSmall,
                    color = HiWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.channelsCount(count),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMorocco) HiWhite.copy(alpha = 0.85f) else HiTextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(HiSurfaceElevated)
                .border(1.dp, HiOutline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HiRed,
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = HiWhite,
            textAlign = TextAlign.Center,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = HiTextSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(HiRed)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("empty_state_action"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = HiWhite,
                )
            }
        }
    }
}

@Composable
fun HiTvLanguagePill(
    currentCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (currentCode == "ar") "FR" else "AR"
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(HiBlack.copy(alpha = 0.65f))
            .border(1.dp, HiOutline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("language_toggle_pill"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = HiWhite,
        )
    }
}
