package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HiTvPrefs
import com.example.data.network.BackendCheckResult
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

/**
 * Administrator Configuration Page for optional future SNRT / broadcaster backend proxy integration.
 *
 * SECURITY RULE:
 * API keys, signing tokens, and private credentials are NEVER entered or stored inside the APK.
 * This screen only configures the public HTTPS base URL of your secure backend proxy server.
 */
@Composable
fun AdminConfigScreen(
    isArabic: Boolean,
    prefs: HiTvPrefs,
    buildDefaultBaseUrl: String,
    isSnrtProxyActive: Boolean,
    onBack: () -> Unit,
    onSaveConfig: (enabled: Boolean, backendProxyUrl: String) -> Unit,
    onTestConnection: (String, (BackendCheckResult) -> Unit) -> Unit,
) {
    val strings = LocalHiTvStrings.current
    var enabled by rememberSaveable(prefs.snrtIntegrationEnabled) {
        mutableStateOf(prefs.snrtIntegrationEnabled)
    }
    var urlInput by rememberSaveable(prefs.snrtBackendProxyUrl) {
        mutableStateOf(prefs.snrtBackendProxyUrl)
    }
    var localError by remember { mutableStateOf<String?>(null) }
    var saveFeedback by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }
    var testFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val effectiveUrl = urlInput.trim().ifBlank { buildDefaultBaseUrl }

    Column(modifier = Modifier.fillMaxSize().background(HiBlack)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_config_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = HiWhite)
            }
            Text(
                text = if (isArabic) "إعدادات الإدارة (SNRT API الاختياري)" else "Admin API (SNRT optionnel)",
                style = MaterialTheme.typography.titleLarge,
                color = HiWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Current Status Card
            item(key = "admin_status") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSnrtProxyActive) HiLiveGreen.copy(alpha = 0.6f) else HiOutline,
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isSnrtProxyActive) {
                                if (isArabic) "الوضع: متصل بخادم وسيط مرخّص" else "Statut : Proxy backend autorisé actif"
                            } else {
                                if (isArabic) "الوضع: مستقل (المصادر العامة المعتمدة فقط)" else "Statut : Mode autonome (sources publiques)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSnrtProxyActive) HiLiveGreen else HiWhite,
                        )
                        Text(
                            text = if (isArabic) {
                                "يعمل تطبيق HI TV بالكامل بدون أي مفاتيح SNRT API. يتم عرض دليل القنوات المغربية واستخدام الروابط العامة المصرح بها."
                            } else {
                                "HI TV fonctionne intégralement sans identifiants SNRT API. Le catalogue marocain reste accessible via les sources publiques autorisées."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                    }
                }
            }

            // Optional Backend Proxy Configuration Card
            item(key = "admin_proxy_form") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiOutline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = if (isArabic) "ربط خادم وسيط رسمي (اختياري)" else "Proxy backend officiel (optionnel)",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = if (isArabic) "تفعيل تكامل SNRT الخلفي" else "Activer l'intégration SNRT backend",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HiWhite,
                                )
                                Text(
                                    text = if (isArabic) "اتركه معطّلاً لاستخدام القوائم العامة فقط." else "Laisser désactivé pour utiliser uniquement les flux publics.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HiTextMuted,
                                )
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = {
                                    enabled = it
                                    saveFeedback = null
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = HiWhite,
                                    checkedTrackColor = HiRed,
                                    uncheckedThumbColor = HiTextSecondary,
                                    uncheckedTrackColor = HiBlack,
                                ),
                                modifier = Modifier.testTag("admin_snrt_switch"),
                            )
                        }

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = {
                                urlInput = it
                                localError = null
                                saveFeedback = null
                                testFeedback = null
                            },
                            label = {
                                Text(
                                    if (isArabic) "رابط الخادم الوسيط (HTTPS)" else "URL du proxy backend (HTTPS)"
                                )
                            },
                            placeholder = {
                                Text("https://api.your-domain.com/", color = HiTextMuted)
                            },
                            supportingText = {
                                val help = localError ?: if (buildDefaultBaseUrl.isNotBlank() && urlInput.isBlank()) {
                                    if (isArabic) "الافتراضي من البناء: $buildDefaultBaseUrl" else "Par défaut : $buildDefaultBaseUrl"
                                } else {
                                    if (isArabic) "لا تُدخل مفاتيح API هنا. تُحفظ الأسرار على الخادم فقط." else "N'entrez aucune clé API ici. Les secrets restent sur le serveur."
                                }
                                Text(help, color = if (localError != null) HiRed else HiTextMuted)
                            },
                            isError = localError != null,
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
                            modifier = Modifier.fillMaxWidth().testTag("admin_backend_url_input"),
                        )

                        Button(
                            onClick = {
                                val clean = urlInput.trim()
                                if (enabled && clean.isNotEmpty() && !clean.startsWith("https://", ignoreCase = true)) {
                                    localError = strings.urlInvalidHttps
                                } else if (clean.isNotEmpty() && !clean.startsWith("https://", ignoreCase = true)) {
                                    localError = strings.urlInvalidHttps
                                } else {
                                    localError = null
                                    onSaveConfig(enabled, clean)
                                    saveFeedback = if (isArabic) "تم حفظ الإعدادات بأمان (بدون مفاتيح سرية)" else "Configuration enregistrée (sans clé secrète)"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HiRed, contentColor = HiWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_config"),
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(if (isArabic) "حفظ الإعدادات" else "Enregistrer", fontWeight = FontWeight.Bold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (effectiveUrl.isBlank() || !effectiveUrl.startsWith("https://", ignoreCase = true)) {
                                        localError = strings.urlInvalidHttps
                                        return@OutlinedButton
                                    }
                                    isTesting = true
                                    testFeedback = null
                                    onTestConnection(effectiveUrl) { res ->
                                        isTesting = false
                                        testFeedback = when (res) {
                                            is BackendCheckResult.Reachable -> true to (
                                                if (isArabic) "الخادم متاح (HTTP ${res.httpCode})"
                                                else "Serveur joignable (HTTP ${res.httpCode})"
                                                )
                                            is BackendCheckResult.Error -> false to res.message
                                        }
                                    }
                                },
                                enabled = !isTesting,
                                border = BorderStroke(1.dp, HiOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("admin_test_backend"),
                            ) {
                                if (isTesting) {
                                    CircularProgressIndicator(color = HiRed, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = HiWhite, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(if (isArabic) "اختبار الاتصال" else "Tester", color = HiWhite, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    enabled = false
                                    urlInput = ""
                                    localError = null
                                    testFeedback = null
                                    onSaveConfig(false, "")
                                    saveFeedback = if (isArabic) "تم الرجوع للوضع المستقل" else "Retour au mode autonome"
                                },
                                border = BorderStroke(1.dp, HiOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("admin_reset_config"),
                            ) {
                                Text(if (isArabic) "مسح" else "Réinitialiser", color = HiTextSecondary, maxLines = 1)
                            }
                        }

                        if (saveFeedback != null) {
                            Text(saveFeedback!!, style = MaterialTheme.typography.bodySmall, color = HiLiveGreen)
                        }
                        if (testFeedback != null) {
                            val (ok, msg) = testFeedback!!
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = if (ok) HiLiveGreen else HiWarningAmber)
                        }
                    }
                }
            }

            // Security Architecture Notice Card
            item(key = "admin_security_info") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HiSurface,
                    border = BorderStroke(1.dp, HiWarningAmber.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isArabic) "سياسة الأمان — لا توجد أسرار داخل التطبيق" else "Sécurité — Aucun secret dans l'APK",
                            style = MaterialTheme.typography.titleSmall,
                            color = HiWarningAmber,
                        )
                        Text(
                            text = if (isArabic) {
                                "تم إزالة SNRT_API_KEY من التطبيق نهائياً. يجب حفظ جميع المفاتيح الرسمية وشهادات التوقيع على خادم خلفي آمن (Backend Proxy) فقط.\n\nالمسار المتوقع عند تفعيل الخادم:\nGET {BASE_URL}/channels/{channelId}/playback\nالاستجابة JSON:\n{ \"channelId\", \"streamUrl\" (HTTPS), \"streamType\", \"requiresDrm\", \"expiresAtEpochSec\" }"
                            } else {
                                "SNRT_API_KEY a été retiré de l'APK Android. Toutes les clés officielles et signatures doivent rester uniquement sur un serveur backend sécurisé.\n\nEndpoint attendu lorsque le proxy est activé :\nGET {BASE_URL}/channels/{channelId}/playback\nRéponse JSON :\n{ \"channelId\", \"streamUrl\" (HTTPS), \"streamType\", \"requiresDrm\", \"expiresAtEpochSec\" }"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = HiTextSecondary,
                        )
                    }
                }
            }
        }
    }
}
