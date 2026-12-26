package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalNovaStrings.current
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_novatv_logo) else null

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaLightBlue)
                }
                Spacer(Modifier.width(4.dp))
                Text(strings.aboutTitle, style = MaterialTheme.typography.titleLarge, color = NovaTextPrimary)
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item { Spacer(Modifier.height(8.dp)) }
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = NovaSurface,
                        border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.verticalGradient(listOf(NovaDarkBlue.copy(alpha = 0.7f), NovaSurface)))
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AsyncImage(
                                model = R.drawable.ic_novatv_logo,
                                contentDescription = strings.appName,
                                placeholder = preview,
                                error = preview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                            )
                            Text(
                                text = "NOVATV",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 3.sp,
                                    brush = Brush.horizontalGradient(listOf(NovaLightBlue, NovaTextPrimary, NovaMainBlue)),
                                ),
                            )
                            Text(
                                text = "Developed by HICHAM KM",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NovaLightBlue,
                            )
                            Text(
                                text = "Version 1.0",
                                style = MaterialTheme.typography.labelLarge,
                                color = NovaTextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(NovaDarkBlue)
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "A worldwide free-to-watch TV channel directory.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = NovaTextPrimary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NovaSurface,
                        border = BorderStroke(1.dp, NovaOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.aboutDisclaimerTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NovaLightBlue,
                            )
                            Text(
                                text = strings.aboutDisclaimerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                            )
                            Text(
                                text = strings.legalNoticeBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
