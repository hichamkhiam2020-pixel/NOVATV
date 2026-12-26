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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogState
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.OfficialChannelDirectory
import com.example.ui.components.ChannelCard
import com.example.ui.components.NovaLoadingState
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.utils.OfficialLinks

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BeinSportsScreen(
    catalogState: CatalogState,
    favoriteIds: Set<String>,
    checkingIds: Set<String>,
    onBack: () -> Unit,
    onCheckBatch: (List<TvChannel>) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current
    val context = LocalContext.current

    val allBein = remember(catalogState) {
        val raw = when (catalogState) {
            is CatalogState.Success -> catalogState.channels
            is CatalogState.Error -> catalogState.cachedChannels
            CatalogState.Loading -> emptyList()
        }
        raw.filter { it.isBeinMena }
    }

    val freeToAir = remember(allBein) {
        allBein.filter { it.availability != StreamAvailability.SUBSCRIPTION_REQUIRED }
    }
    val subscriptionOnly = remember(allBein) {
        allBein.filter { it.availability == StreamAvailability.SUBSCRIPTION_REQUIRED }
    }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("bein_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.beinTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = NovaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.channelsCount(allBein.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaLightBlue,
                    )
                }
                if (freeToAir.any { it.hasPlayableUrl }) {
                    OutlinedButton(
                        onClick = { onCheckBatch(freeToAir.filter { it.hasPlayableUrl }) },
                        enabled = !isCheckingAny,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 6.dp),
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero banner for official beIN SPORTS MENA
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, FavoriteGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF4C1D95).copy(alpha = 0.85f), NovaDarkBlue, NovaMainBlue.copy(alpha = 0.55f))
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = FavoriteGold, modifier = Modifier.size(28.dp))
                                Text(
                                    text = strings.beinSubtitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NovaTextPrimary,
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        OfficialLinks.openOfficialAppOrStore(
                                            context,
                                            OfficialChannelDirectory.BEIN_APP_PACKAGE,
                                            OfficialChannelDirectory.BEIN_HOME_AR_URL,
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("bein_open_app_button"),
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.openOfficialApp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { OfficialLinks.openOfficialWebsite(context, OfficialChannelDirectory.BEIN_SPORTS_AR_URL) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("bein_open_web_button"),
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("beinsports.com/ar", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                if (catalogState is CatalogState.Loading) {
                    item { NovaLoadingState(strings.loadingCatalog, strings.loadingCatalogSub) }
                }

                if (freeToAir.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.beinFreeSection,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NovaTextPrimary,
                        )
                    }
                    items(freeToAir, key = { "bein_fta_${it.id}" }) { ch ->
                        ChannelCard(
                            channel = ch,
                            isFavorite = ch.id in favoriteIds,
                            onPlay = { onPlayChannel(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) },
                        )
                    }
                }

                if (subscriptionOnly.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = FavoriteGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = strings.beinPremiumSection,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NovaTextPrimary,
                            )
                        }
                    }
                    items(subscriptionOnly, key = { "bein_sub_${it.id}" }) { ch ->
                        ChannelCard(
                            channel = ch,
                            isFavorite = ch.id in favoriteIds,
                            onPlay = { onPlayChannel(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) },
                        )
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NovaDarkBlue.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, NovaOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.beinDisclaimer,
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
