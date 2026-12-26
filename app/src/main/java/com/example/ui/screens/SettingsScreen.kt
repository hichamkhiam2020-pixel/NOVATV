package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.local.HiTvPrefs
import com.example.data.model.AppLanguage
import com.example.data.model.SyncState
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiFavoriteGold
import com.example.ui.theme.HiLiveGreen
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiRedMuted
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWarningAmber
import com.example.ui.theme.HiWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    prefs: HiTvPrefs,
    totalEnabledCount: Int,
    favoriteCount: Int,
    isSnrtApiConfigured: Boolean,
    syncState: SyncState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenChannelManager: () -> Unit,
    onOpenAdminConfig: () -> Unit,
    onSaveAndRefreshUrl: (String) -> Unit,
    onRefreshNow: () -> Unit,
    onResetToSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    var urlInput by rememberSaveable(prefs.remoteJsonUrl) { mutableStateOf(prefs.remoteJsonUrl) }
    var localError by remember { mutableStateOf<String?>(null) }

    val formattedSyncDate = remember(prefs.lastSyncMillis, prefs.language) {
        if (prefs.lastSyncMillis <= 0L) strings.neverSynced
        else {
            val locale = if (prefs.language == AppLanguage.ARABIC) Locale.forLanguageTag("ar") else Locale.FRENCH
            SimpleDateFormat("yyyy-MM-dd HH:mm", locale).format(Date(prefs.lastSyncMillis))
        }
    }

    val isRefreshing = syncState is SyncState.Refreshing

    LazyColumn(
        modifier = modifier.fillMaxSize().background(HiBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "settings_title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(HiRed),
                )
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall, color = HiWhite)
            }
        }

        // Quick Favorites Shortcut
        item(key = "favorites_shortcut") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenFavorites)
                    .testTag("settings_open_favorites"),
                shape = RoundedCornerShape(14.dp),
                color = HiSurface,
                border = BorderStroke(1.dp, HiOutline),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = HiFavoriteGold)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.openFavorites, style = MaterialTheme.typography.titleSmall, color = HiWhite)
                        Text(strings.totalFavoritesLabel(favoriteCount), style = MaterialTheme.typography.bodySmall, color = HiTextSecondary)
                    }
                }
            }
        }

        // Channel Manager & M3U Importer Shortcut
        item(key = "manager_shortcut") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenChannelManager)
                    .testTag("settings_open_manager"),
                shape = RoundedCornerShape(14.dp),
                color = HiSurface,
                border = BorderStroke(1.dp, HiRed.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = HiRed)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (prefs.language == AppLanguage.ARABIC) "قنوات IPTV-org وإدارة القوائم" else "Playlists IPTV-org & gestion",
                            style = MaterialTheme.typography.titleSmall,
                            color = HiWhite,
                        )
                        Text(
                            text = if (prefs.language == AppLanguage.ARABIC) "المغرب، فرنسا، ألمانيا، إسبانيا، العالمية وفحص الروابط" else "MA, FR, DE, ES, Mondial, import M3U et vérification",
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                    }
                }
            }
        }

        // Language selector
        item(key = "language_card") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.languageSection)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LanguageOptionCard(
                        label = strings.languageArabic,
                        selected = prefs.language == AppLanguage.ARABIC,
                        onClick = { onSelectLanguage(AppLanguage.ARABIC) },
                        modifier = Modifier.weight(1f).testTag("settings_lang_ar"),
                    )
                    LanguageOptionCard(
                        label = strings.languageFrench,
                        selected = prefs.language == AppLanguage.FRENCH,
                        onClick = { onSelectLanguage(AppLanguage.FRENCH) },
                        modifier = Modifier.weight(1f).testTag("settings_lang_fr"),
                    )
                }
            }
        }

        // Authorized SNRT Retrofit API Status
        item(key = "snrt_api_card") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.snrtApiSection)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HiSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSnrtApiConfigured) HiLiveGreen.copy(alpha = 0.6f) else HiOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAdminConfig)
                        .testTag("settings_open_admin_config"),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isSnrtApiConfigured) strings.snrtApiConfigured else strings.snrtApiNotConfigured,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSnrtApiConfigured) HiLiveGreen else HiWhite,
                        )
                        Text(
                            text = strings.snrtApiHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                    }
                }
            }
        }

        // Remote JSON catalog manager
        item(key = "catalog_card") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.catalogSection)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(strings.totalCachedLabel(totalEnabledCount), style = MaterialTheme.typography.titleSmall, color = HiWhite)
                        Text(strings.lastUpdatedLabel(formattedSyncDate), style = MaterialTheme.typography.bodySmall, color = HiTextMuted)

                        Spacer(modifier = Modifier.height(2.dp))

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = {
                                urlInput = it
                                localError = null
                            },
                            label = { Text(strings.remoteUrlLabel) },
                            placeholder = { Text(strings.remoteUrlPlaceholder, color = HiTextMuted) },
                            supportingText = {
                                Text(localError ?: strings.remoteUrlHelper, color = if (localError != null) HiRed else HiTextMuted)
                            },
                            isError = localError != null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HiRed,
                                unfocusedBorderColor = HiOutline,
                                focusedLabelColor = HiRed,
                                unfocusedLabelColor = HiTextSecondary,
                                focusedTextColor = HiWhite,
                                unfocusedTextColor = HiWhite,
                                cursorColor = HiRed,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("settings_remote_url_input"),
                        )

                        Button(
                            onClick = {
                                val trimmed = urlInput.trim()
                                if (trimmed.isNotEmpty() && !trimmed.startsWith("https://", ignoreCase = true)) {
                                    localError = strings.urlInvalidHttps
                                } else {
                                    localError = null
                                    onSaveAndRefreshUrl(trimmed)
                                }
                            },
                            enabled = !isRefreshing,
                            colors = ButtonDefaults.buttonColors(containerColor = HiRed, contentColor = HiWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_refresh_button"),
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(color = HiWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(strings.saveAndRefresh, fontWeight = FontWeight.Bold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onRefreshNow,
                                enabled = !isRefreshing,
                                border = BorderStroke(1.dp, HiOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("settings_refresh_now_button"),
                            ) {
                                Text(strings.refreshNow, color = HiWhite, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    urlInput = ""
                                    localError = null
                                    onResetToSample()
                                },
                                enabled = !isRefreshing,
                                border = BorderStroke(1.dp, HiOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("settings_reset_sample_button"),
                            ) {
                                Text(strings.resetSample, color = HiTextSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // About & Developer Credit
        item(key = "about_card") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.aboutSection)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Text(
                        text = strings.aboutDeveloperLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HiTextSecondary,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) HiRedMuted else HiSurface,
        border = BorderStroke(1.dp, if (selected) HiRed else HiOutline),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = HiRed, modifier = Modifier.size(18.dp))
            }
            Text(label, style = MaterialTheme.typography.titleSmall, color = HiWhite, maxLines = 1)
        }
    }
}
