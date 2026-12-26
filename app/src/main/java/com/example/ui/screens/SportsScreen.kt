package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ChannelItem
import com.example.ui.components.ChannelListCard
import com.example.ui.components.CinematicChannelCard
import com.example.ui.components.HiTvIcons
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiHeroOverlayBrush
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWarningAmber
import com.example.ui.theme.HiWhite

@Composable
fun SportsScreen(
    sportsChannels: List<ChannelItem>,
    onOpenChannel: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val moroccanSports = remember(sportsChannels) {
        sportsChannels.filter { it.isSnrt || it.country.equals("Morocco", ignoreCase = true) }
    }
    val authorizedPaid = remember(sportsChannels) {
        sportsChannels.filter { it.isPaidAuthRequired }
    }
    val internationalSports = remember(sportsChannels) {
        sportsChannels.filter { !it.isSnrt && !it.country.equals("Morocco", ignoreCase = true) && !it.isPaidAuthRequired }
    }

    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hitv_sports_banner_1798320920554)
    } else {
        null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(HiBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Sports Stadium Hero Banner
        item(key = "sports_hero") {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                AsyncImage(
                    model = R.drawable.img_hitv_sports_banner_1798320920554,
                    contentDescription = strings.sportsHeroTitle,
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(HiHeroOverlayBrush))
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.sportsHeroTitle,
                        style = MaterialTheme.typography.displaySmall,
                        color = HiWhite,
                    )
                    Text(
                        text = strings.sportsHeroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HiTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 1. Moroccan Sports (Arryadia & Arryadia TNT)
        if (moroccanSports.isNotEmpty()) {
            item(key = "sports_ma_header") {
                SectionHeader(
                    title = strings.sportsMoroccanSection,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "sports_ma_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(moroccanSports, key = { it.id }) { ch ->
                        CinematicChannelCard(
                            channel = ch,
                            onClick = { onOpenChannel(ch.id) },
                            onToggleFavorite = { onToggleFavorite(ch.id) },
                        )
                    }
                }
            }
        }

        // 2. Authorized Paid Sports (beIN SPORTS, Eurosport)
        if (authorizedPaid.isNotEmpty()) {
            item(key = "sports_paid_header") {
                SectionHeader(
                    title = strings.sportsAuthorizedSection,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "sports_paid_notice") {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiWarningAmber.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = HiTvIcons.Lock,
                            contentDescription = null,
                            tint = HiWarningAmber,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = strings.sportsAuthNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                    }
                }
            }
            items(authorizedPaid, key = { "paid_${it.id}" }) { ch ->
                ChannelListCard(
                    channel = ch,
                    onClick = { onOpenChannel(ch.id) },
                    onToggleFavorite = { onToggleFavorite(ch.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        // 3. International Sports
        if (internationalSports.isNotEmpty()) {
            item(key = "sports_intl_header") {
                SectionHeader(
                    title = strings.sportsInternationalSection,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(internationalSports, key = { "intl_${it.id}" }) { ch ->
                ChannelListCard(
                    channel = ch,
                    onClick = { onOpenChannel(ch.id) },
                    onToggleFavorite = { onToggleFavorite(ch.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}
