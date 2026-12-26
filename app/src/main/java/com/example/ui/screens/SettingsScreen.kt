package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.NovaPreferences
import com.example.data.model.CatalogStats
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceElevated
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

@Composable
fun SettingsScreen(
    prefs: NovaPreferences,
    cachedCount: Int,
    catalogStats: CatalogStats = CatalogStats(),
    onBack: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleHttpsOnly: (Boolean) -> Unit,
    onRefreshCatalog: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current
    var clearedNote by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBackground),
    ) {
        Surface(color = NovaBackground, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Text(strings.settingsTitle, style = MaterialTheme.typography.titleLarge, color = NovaTextPrimary)
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    NovaSectionCard(strings.languageSection, Icons.Filled.Language) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = prefs.language == lang
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onLanguageSelected(lang) }
                                        .testTag("lang_option_${lang.code}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NovaDarkBlue else NovaSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) NovaLightBlue else NovaOutline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(lang.nativeLabel, style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                                            if (lang.isRtl) {
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    "RTL",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = NovaLightBlue,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50.dp))
                                                        .background(NovaMainBlue.copy(alpha = 0.25f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (selected) NovaLightBlue else NovaTextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    NovaSectionCard(strings.securitySection, Icons.Filled.Lock) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.httpsOnlyTitle, style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                                Text(strings.httpsOnlyDesc, style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(
                                checked = prefs.showHttpsOnly,
                                onCheckedChange = onToggleHttpsOnly,
                                colors = SwitchDefaults.colors(checkedTrackColor = NovaMainBlue, checkedThumbColor = NovaLightBlue),
                                modifier = Modifier.testTag("https_only_switch"),
                            )
                        }
                    }
                }

                item {
                    NovaSectionCard(strings.catalogSection, Icons.Filled.Storage) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(strings.catalogSourceLabel, style = MaterialTheme.typography.bodySmall, color = NovaLightBlue)
                            Text(
                                if (clearedNote) strings.cacheCleared else strings.cachedChannelsLabel(cachedCount),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NovaTextPrimary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = onRefreshCatalog,
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.refreshCatalog, color = Color.White, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onClearCache()
                                        clearedNote = true
                                    },
                                    border = BorderStroke(1.dp, NovaOutline),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaTextSecondary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.clearCache, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                item {
                    NovaSectionCard(strings.catalogStatsTitle, Icons.Filled.Storage) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatRow(strings.statDiscovered, catalogStats.totalDiscovered)
                            StatRow(strings.statUnique, catalogStats.totalUnique)
                            StatRow(strings.statArabic, catalogStats.totalArabic)
                            StatRow(strings.statSports, catalogStats.totalSports)
                            StatRow(strings.statMorocco, catalogStats.totalMorocco)
                            StatRow(strings.statPlayable, catalogStats.totalPlayable)
                            StatRow(strings.statVerifiedLive, catalogStats.totalVerifiedLive)
                            StatRow(strings.statUnavailable, catalogStats.totalUnavailable)
                            StatRow(strings.statAuthorized, catalogStats.totalAuthorizedForRedistribution)
                            StatRow(strings.statExternalApp, catalogStats.totalExternalAppRequired)
                        }
                    }
                }

                item {
                    NovaSectionCard(strings.legalSection, Icons.Filled.Gavel) {
                        Text(strings.legalNoticeBody, style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = NovaLightBlue,
        )
    }
}

@Composable
private fun NovaSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NovaSurface,
        border = BorderStroke(1.dp, NovaOutline),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(NovaDarkBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = NovaLightBlue, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NovaTextPrimary)
            }
            content()
        }
    }
}
