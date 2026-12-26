package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.HiTvWordmark
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiRedGlowBrush
import com.example.ui.theme.HiTextMuted
import com.example.ui.theme.HiTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val strings = LocalHiTvStrings.current
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        launch { alpha.animateTo(1f, animationSpec = tween(320)) }
        delay(900L)
        onFinished()
    }

    val previewLogo = if (LocalInspectionMode.current) {
        painterResource(R.drawable.hitv_icon_fg_1798320285122)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HiBlack)
            .background(HiRedGlowBrush),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.scale(scale.value).alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AsyncImage(
                model = R.drawable.hitv_icon_fg_1798320285122,
                contentDescription = strings.appName,
                placeholder = previewLogo,
                error = previewLogo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(116.dp).clip(RoundedCornerShape(26.dp)),
            )
            Spacer(modifier = Modifier.height(18.dp))
            HiTvWordmark(compact = false)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = HiTextSecondary,
            )
        }

        Text(
            text = strings.developerCredit,
            style = MaterialTheme.typography.labelMedium,
            color = HiTextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(alpha.value),
        )
    }
}
