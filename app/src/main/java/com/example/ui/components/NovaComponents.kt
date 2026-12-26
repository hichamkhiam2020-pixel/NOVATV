package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.M3uParser
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaBlueGradient
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceElevated
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning

@Composable
fun NovaTopBar(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val strings = LocalNovaStrings.current
    Surface(color = NovaBackground, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_novatv_logo) else null
                AsyncImage(
                    model = R.drawable.ic_novatv_logo,
                    contentDescription = strings.appName,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp)),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            brush = Brush.horizontalGradient(listOf(NovaLightBlue, NovaTextPrimary)),
                        ),
                    )
                    Text(
                        text = strings.developerCredit,
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaTextMuted,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSearch, modifier = Modifier.testTag("top_search_button")) {
                    Icon(Icons.Filled.Search, contentDescription = strings.navSearch, tint = NovaLightBlue)
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("top_refresh_button")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NovaLightBlue)
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = strings.retry, tint = NovaTextSecondary)
                    }
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("top_settings_button")) {
                    Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle, tint = NovaTextSecondary)
                }
                IconButton(onClick = onOpenAbout, modifier = Modifier.testTag("top_about_button")) {
                    Icon(Icons.Filled.Info, contentDescription = strings.aboutTitle, tint = NovaTextSecondary)
                }
            }
        }
    }
}

@Composable
fun ChannelLogoBadge(
    name: String,
    logoUrl: String?,
    sizeDp: Int = 52,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val initials = name.trim()
        .split(" ", "-", "_")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "TV" }

    val fallback: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NovaBlueGradient),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (sizeDp * 0.28f).sp,
                ),
                color = NovaTextPrimary,
                maxLines = 1,
            )
        }
    }

    Surface(
        modifier = modifier.size(sizeDp.dp),
        shape = RoundedCornerShape(14.dp),
        color = NovaSurfaceElevated,
        border = BorderStroke(1.dp, NovaOutline),
    ) {
        if (!logoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(logoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Fit,
                loading = { fallback() },
                error = { fallback() },
                modifier = Modifier
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
        } else {
            fallback()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChannelCard(
    channel: TvChannel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
    val isPortalOnly = !channel.hasPlayableUrl

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onPlay)
            .testTag("channel_card_${channel.id.take(18)}"),
        shape = RoundedCornerShape(18.dp),
        color = NovaSurface,
        border = BorderStroke(
            width = 1.dp,
            color = when (channel.availability) {
                StreamAvailability.VERIFIED_LIVE -> StatusOnline.copy(alpha = 0.55f)
                StreamAvailability.SUBSCRIPTION_REQUIRED -> FavoriteGold.copy(alpha = 0.35f)
                else -> NovaOutline.copy(alpha = 0.8f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChannelLogoBadge(name = channel.name, logoUrl = channel.logoUrl, sizeDp = 54)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NovaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!channel.nameArabic.isNullOrBlank() && !channel.nameArabic.equals(channel.name, ignoreCase = true)) {
                    Text(
                        text = channel.nameArabic,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NovaLightBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${M3uParser.countryCodeToFlag(channel.countryCode)} ${channel.countryName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text("•", color = NovaTextMuted)
                    Text(
                        text = channel.language,
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaLightBlue,
                        maxLines = 1,
                    )
                    if (!channel.streamQuality.isNullOrBlank()) {
                        Text(
                            text = channel.streamQuality.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = NovaTextPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NovaMainBlue.copy(alpha = 0.45f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.categoryName(channel.category),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = NovaTextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(NovaDarkBlue)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    AvailabilityBadge(availability = channel.availability)
                }
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("fav_channel_button")) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = channel.name,
                    tint = if (isFavorite) FavoriteGold else NovaTextMuted,
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED ->
                                Brush.linearGradient(listOf(FavoriteGold, Color(0xFFD97706)))
                            isPortalOnly ->
                                Brush.linearGradient(listOf(NovaSurfaceElevated, NovaDarkBlue))
                            else ->
                                Brush.linearGradient(listOf(NovaLightBlue, NovaMainBlue))
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when {
                        channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED -> Icons.Filled.Lock
                        isPortalOnly -> Icons.Filled.OpenInNew
                        else -> Icons.Filled.PlayArrow
                    },
                    contentDescription = if (isPortalOnly) strings.openOfficialWeb else strings.playerLiveBadge,
                    tint = if (isPortalOnly && channel.availability != StreamAvailability.SUBSCRIPTION_REQUIRED) NovaLightBlue else NovaBackground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun AvailabilityBadge(availability: StreamAvailability) {
    val strings = LocalNovaStrings.current
    val (label, color) = when (availability) {
        StreamAvailability.VERIFIED_LIVE -> strings.statusVerifiedLive to StatusOnline
        StreamAvailability.PLAYABLE_UNVERIFIED -> strings.statusPlayableUnverified to NovaLightBlue
        StreamAvailability.OFFLINE -> strings.statusOffline to StatusOffline
        StreamAvailability.BROKEN_STREAM -> strings.statusBrokenStream to StatusWarning
        StreamAvailability.SUBSCRIPTION_REQUIRED -> strings.statusSubscriptionRequired to FavoriteGold
        StreamAvailability.REGION_RESTRICTED -> strings.statusRegionRestricted to Color(0xFFFB923C)
        StreamAvailability.NOT_AUTHORIZED -> strings.statusNotAuthorized to Color(0xFFA78BFA)
        StreamAvailability.HTTP_BLOCKED -> strings.statusHttpBlocked to StatusWarning
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun NovaLoadingState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            color = NovaLightBlue,
            trackColor = NovaDarkBlue,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NovaTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = NovaTextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun NovaEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_novatv_empty) else null
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = R.drawable.img_novatv_empty,
            contentDescription = title,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(190.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(18.dp)),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NovaTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = NovaTextSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
