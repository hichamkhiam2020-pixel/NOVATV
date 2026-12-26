package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.example.data.model.ChannelItem
import com.example.data.model.HiTvCategory
import com.example.data.network.IptvOrgSource
import com.example.data.network.PlaylistSourceStatus
import com.example.ui.components.HonestStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiLiveGreen
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWarningAmber
import com.example.ui.theme.HiWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Channel Management, Official IPTV-org Public Playlists & Authorized M3U Importer.
 */
@Composable
fun ChannelManagerScreen(
    isArabic: Boolean,
    pagingItems: LazyPagingItems<ChannelItem>,
    sourceStatuses: Map<IptvOrgSource, PlaylistSourceStatus>,
    brokenCount: Int,
    isValidating: Boolean,
    validationSummary: String?,
    onBack: () -> Unit,
    onSyncIptvSource: (IptvOrgSource) -> Unit,
    onSyncAllPriority: () -> Unit,
    onSaveChannel: (id: String?, name: String, country: String, category: String, logo: String, streamType: String, url: String) -> Unit,
    onDeleteChannel: (String) -> Unit,
    onImportM3uUrl: (String, (Result<Int>) -> Unit) -> Unit,
    onImportM3uFile: (Uri, (Result<Int>) -> Unit) -> Unit,
    onValidateStreams: () -> Unit,
    onRetestBroken: () -> Unit,
    onDeleteBroken: () -> Unit,
) {
    val strings = LocalHiTvStrings.current
    var m3uUrlInput by rememberSaveable { mutableStateOf("") }
    var importFeedback by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingChannel by remember { mutableStateOf<ChannelItem?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            isImporting = true
            importFeedback = null
            onImportM3uFile(uri) { result ->
                isImporting = false
                importFeedback = result.fold(
                    onSuccess = { count ->
                        if (isArabic) "تم استيراد $count قناة بنجاح (غير مفحوصة بعد)"
                        else "$count chaînes importées (non vérifiées)"
                    },
                    onFailure = { err -> err.localizedMessage ?: "Import error" },
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(HiBlack)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("manager_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = HiWhite)
            }
            Text(
                text = if (isArabic) "إدارة القنوات واستيراد M3U" else "Gestion des chaînes & M3U",
                style = MaterialTheme.typography.titleLarge,
                color = HiWhite,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(
                onClick = {
                    editingChannel = null
                    showEditorDialog = true
                },
                modifier = Modifier.testTag("manager_add_channel"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add channel", tint = HiRed)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Official IPTV-org Public Playlists (lazy on-demand, cached in Room)
            item(key = "iptv_org_sources_card") {
                val dateFmt = remember(isArabic) {
                    val loc = if (isArabic) Locale.forLanguageTag("ar") else Locale.FRENCH
                    SimpleDateFormat("MM-dd HH:mm", loc)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiRed.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(
                            title = if (isArabic) "مصادر IPTV-org الرسمية (تحميل ذكي)" else "Playlists IPTV-org officielles (lazy-load)",
                        )
                        Text(
                            text = if (isArabic) {
                                "يتم تحديث المغرب فقط تلقائياً في الخلفية عند الحاجة. باقي الدول تُحمّل عند فتحها أو عند الطلب لتبقى البداية سريعة جداً."
                            } else {
                                "Seul le Maroc est actualisé en arrière-plan si obsolète. Les autres pays et le catalogue mondial sont chargés à la demande."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                        IptvOrgSource.entries.forEach { src ->
                            val st = sourceStatuses[src] ?: PlaylistSourceStatus(source = src)
                            val syncText = when {
                                st.isSyncing -> if (isArabic) "جاري المزامنة..." else "Synchronisation..."
                                st.lastError != null -> st.lastError
                                st.lastSyncMillis > 0L -> {
                                    val timeStr = dateFmt.format(Date(st.lastSyncMillis))
                                    if (isArabic) "${st.channelCount} قناة • $timeStr"
                                    else "${st.channelCount} chaînes • $timeStr"
                                }
                                src.isHeavyGlobal -> if (isArabic) "عند الطلب (لتجنب بطء التشغيل)" else "À la demande (démarrage rapide)"
                                else -> if (isArabic) "لم يُزامَن بعد" else "Pas encore synchronisé"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HiBlack.copy(alpha = 0.5f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isArabic) src.labelAr else src.labelFr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = HiWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = syncText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            st.lastError != null -> HiWarningAmber
                                            st.lastSyncMillis > 0L -> HiLiveGreen
                                            else -> HiTextMuted
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onSyncIptvSource(src) },
                                    enabled = !st.isSyncing,
                                    border = BorderStroke(1.dp, if (src == IptvOrgSource.MOROCCO) HiRed else HiOutline),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(48.dp).testTag("sync_${src.key}"),
                                ) {
                                    if (st.isSyncing) {
                                        CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    } else {
                                        Text(
                                            text = if (isArabic) "مزامنة" else "Sync",
                                            color = HiWhite,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = onSyncAllPriority,
                            colors = ButtonDefaults.buttonColors(containerColor = HiRed, contentColor = HiWhite),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sync_priority_countries"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (isArabic) "تحديث الدول الأساسية (المغرب، فرنسا، ألمانيا، إسبانيا)" else "Actualiser MA, FR, DE, ES",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // M3U Importer Card
            item(key = "m3u_import_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeader(
                            title = if (isArabic) "استيراد قائمة M3U مرخصة" else "Importer une playlist M3U autorisée",
                        )
                        OutlinedTextField(
                            value = m3uUrlInput,
                            onValueChange = { m3uUrlInput = it },
                            label = { Text(if (isArabic) "رابط HTTPS لقائمة M3U" else "URL HTTPS de la playlist M3U") },
                            placeholder = { Text("https://example.com/authorized.m3u8", color = HiTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HiRed,
                                unfocusedBorderColor = HiOutline,
                                focusedLabelColor = HiRed,
                                focusedTextColor = HiWhite,
                                unfocusedTextColor = HiWhite,
                                cursorColor = HiRed,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("manager_m3u_url_input"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    isImporting = true
                                    importFeedback = null
                                    onImportM3uUrl(m3uUrlInput) { res ->
                                        isImporting = false
                                        importFeedback = res.fold(
                                            onSuccess = { count ->
                                                if (isArabic) "تم استيراد $count قناة بنجاح" else "$count chaînes importées"
                                            },
                                            onFailure = { err -> err.localizedMessage ?: "Error" },
                                        )
                                    }
                                },
                                enabled = !isImporting && m3uUrlInput.trim().isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = HiRed, contentColor = HiWhite),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("manager_import_m3u_url"),
                            ) {
                                Text(if (isArabic) "استيراد الرابط" else "Importer URL", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                                enabled = !isImporting,
                                border = BorderStroke(1.dp, HiOutline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("manager_import_m3u_file"),
                            ) {
                                Text(if (isArabic) "ملف محلي" else "Fichier M3U", color = HiWhite, maxLines = 1)
                            }
                        }
                        if (isImporting) {
                            CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        }
                        if (importFeedback != null) {
                            Text(
                                text = importFeedback!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = HiLiveGreen,
                            )
                        }
                    }
                }
            }

            // Stream Validation & Broken Exclusion Card
            item(key = "validation_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onValidateStreams,
                            enabled = !isValidating,
                            colors = ButtonDefaults.buttonColors(containerColor = HiSurface, contentColor = HiWhite),
                            border = BorderStroke(1.dp, HiRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("manager_validate_streams"),
                        ) {
                            if (isValidating) {
                                CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = HiRed, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (isValidating) strings.checkingStatus else (if (isArabic) "فحص الروابط واستبعاد المعطلة" else "Vérifier et exclure les flux cassés"),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (brokenCount > 0) {
                            Text(
                                text = if (isArabic) "قنوات معطلة مخفية حالياً: $brokenCount" else "Flux indisponibles actuellement masqués : $brokenCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = HiWarningAmber,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onRetestBroken,
                                    enabled = !isValidating,
                                    border = BorderStroke(1.dp, HiOutline),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("manager_retest_broken"),
                                ) {
                                    Text(if (isArabic) "إعادة فحص المعطلة" else "Revérifier", color = HiWhite, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onDeleteBroken,
                                    enabled = !isValidating,
                                    border = BorderStroke(1.dp, HiRed.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("manager_delete_broken"),
                                ) {
                                    Text(if (isArabic) "حذف المعطلة" else "Supprimer", color = HiRed, maxLines = 1)
                                }
                            }
                        }
                        if (validationSummary != null) {
                            Text(
                                text = validationSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = HiTextSecondary,
                            )
                        }
                    }
                }
            }

            item(key = "db_header") {
                SectionHeader(
                    title = if (isArabic) "القنوات في قاعدة البيانات" else "Chaînes en base de données",
                )
            }

            items(
                count = pagingItems.itemCount,
                key = pagingItems.itemKey { it.id },
                contentType = { "manager_row" },
            ) { index ->
                val ch = pagingItems[index] ?: return@items
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(ch.name, style = MaterialTheme.typography.titleSmall, color = HiWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${strings.countryLabel(ch.country)} • ${ch.streamType.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HiTextSecondary,
                                    maxLines = 1,
                                )
                                HonestStatusBadge(channel = ch)
                            }
                        }
                        IconButton(
                            onClick = {
                                editingChannel = ch
                                showEditorDialog = true
                            },
                            modifier = Modifier.testTag("edit_ch_${ch.id}"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = HiWhite, modifier = Modifier.size(19.dp))
                        }
                        IconButton(
                            onClick = { onDeleteChannel(ch.id) },
                            modifier = Modifier.testTag("del_ch_${ch.id}"),
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = HiRed, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        ChannelEditorDialog(
            isArabic = isArabic,
            initial = editingChannel,
            onDismiss = { showEditorDialog = false },
            onSave = { name, country, category, logo, streamType, url ->
                onSaveChannel(editingChannel?.id, name, country, category, logo, streamType, url)
                showEditorDialog = false
            },
        )
    }
}

@Composable
private fun ChannelEditorDialog(
    isArabic: Boolean,
    initial: ChannelItem?,
    onDismiss: () -> Unit,
    onSave: (name: String, country: String, category: String, logo: String, streamType: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var country by remember { mutableStateOf(initial?.country ?: "Morocco") }
    var category by remember { mutableStateOf(initial?.category ?: HiTvCategory.ENTERTAINMENT.key) }
    var logo by remember { mutableStateOf(initial?.logo.orEmpty()) }
    var streamType by remember { mutableStateOf(initial?.streamType ?: "hls") }
    var url by remember { mutableStateOf(initial?.url.orEmpty()) }

    val formats = listOf("hls", "youtube", "web")
    val cats = HiTvCategory.ordered.map { it.key }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HiSurface,
        title = {
            Text(
                text = if (initial == null) {
                    if (isArabic) "إضافة قناة جديدة" else "Nouvelle chaîne"
                } else {
                    if (isArabic) "تعديل القناة" else "Modifier la chaîne"
                },
                color = HiWhite,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactField(name, { name = it }, if (isArabic) "اسم القناة" else "Nom")
                CompactField(country, { country = it }, if (isArabic) "الدولة" else "Pays")
                CompactField(url, { url = it }, if (isArabic) "رابط البث الرسمي (HTTPS)" else "URL officielle (HTTPS)")
                CompactField(logo, { logo = it }, if (isArabic) "رابط الشعار (اختياري)" else "Logo URL (optionnel)")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(formats) { f ->
                        val active = streamType.equals(f, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) HiRed else HiBlack)
                                .clickable { streamType = f }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(f.uppercase(), color = HiWhite, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        val active = category.equals(c, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) HiRed else HiBlack)
                                .clickable { category = c }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Text(c, color = HiWhite, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, country, category, logo, streamType, url) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HiRed, contentColor = HiWhite),
            ) {
                Text(if (isArabic) "حفظ" else "Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Annuler", color = HiTextSecondary)
            }
        },
    )
}

@Composable
private fun CompactField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HiRed,
            unfocusedBorderColor = HiOutline,
            focusedTextColor = HiWhite,
            unfocusedTextColor = HiWhite,
            cursorColor = HiRed,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
