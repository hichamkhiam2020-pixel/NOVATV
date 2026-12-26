package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.M3uParser
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.i18n.LocalNovaStrings
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.NovaBackground
import com.example.ui.theme.NovaDarkBlue
import com.example.ui.theme.NovaLightBlue
import com.example.ui.theme.NovaMainBlue
import com.example.ui.theme.NovaOutline
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusWarning
import com.example.utils.OfficialLinks

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerScreen(
    channel: TvChannel,
    isFavorite: Boolean,
    isChecking: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCheckAvailability: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalNovaStrings.current
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    val canAttemptPlayback = channel.hasPlayableUrl

    var isFullscreen by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(canAttemptPlayback) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember(channel.id) {
        mutableStateOf(
            when {
                channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED -> strings.playerErrorSubscription
                channel.streamUrl.isBlank() -> strings.playerErrorNoStream
                !channel.isHttps -> strings.playerErrorHttp
                else -> null
            }
        )
    }
    var volume by remember { mutableFloatStateOf(1f) }
    var isMuted by remember { mutableStateOf(false) }
    var showOverlayControls by remember { mutableStateOf(true) }

    val exoPlayer = remember(channel.id) {
        val headers = HashMap<String, String>()
        channel.sourceReferer?.takeIf { it.isNotBlank() }?.let { headers["Referer"] = it }
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(channel.sourceUserAgent?.ifBlank { null } ?: "NOVATV/1.0 Android")
            .setDefaultRequestProperties(headers)
            .setAllowCrossProtocolRedirects(false)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .apply {
                playWhenReady = true
                if (canAttemptPlayback) {
                    setMediaItem(MediaItem.fromUri(channel.streamUrl))
                    prepare()
                }
            }
    }

    fun toggleFullscreen() {
        isFullscreen = !isFullscreen
        activity?.let { act ->
            val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
            if (isFullscreen) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler {
        if (isFullscreen) {
            toggleFullscreen()
        } else {
            onBack()
        }
    }

    LaunchedEffect(volume, isMuted) {
        exoPlayer.volume = if (isMuted) 0f else volume
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                playbackError = when {
                    !channel.isHttps -> strings.playerErrorHttp
                    channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED -> strings.playerErrorSubscription
                    else -> strings.playerErrorGeneric
                }
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, act.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val retryPlayback: () -> Unit = {
        if (canAttemptPlayback) {
            playbackError = null
            isBuffering = true
            exoPlayer.setMediaItem(MediaItem.fromUri(channel.streamUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    val verifiedLive = channel.availability == StreamAvailability.VERIFIED_LIVE && !channel.isVodOrDelayed

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBackground),
    ) {
        // Video Player Surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFullscreen) Modifier.weight(1f)
                    else Modifier.aspectRatio(16f / 9f)
                )
                .background(Color.Black)
                .clickable { showOverlayControls = !showOverlayControls }
                .testTag("video_player_surface"),
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        player = exoPlayer
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            // Buffering Spinner
            if (isBuffering && playbackError == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = NovaLightBlue, trackColor = NovaDarkBlue)
                    Spacer(Modifier.height(10.dp))
                    Text(strings.playerBuffering, color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
            }

            // Playback Error / Official App Overlay
            if (playbackError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NovaBackground.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED) {
                                Icons.Filled.Lock
                            } else {
                                Icons.Filled.ErrorOutline
                            },
                            contentDescription = null,
                            tint = if (channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED) FavoriteGold else StatusOffline,
                            modifier = Modifier.size(38.dp),
                        )
                        Text(
                            text = if (channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED) {
                                strings.statusSubscriptionRequired
                            } else {
                                strings.playerErrorTitle
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NovaTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = playbackError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (canAttemptPlayback) {
                                Button(
                                    onClick = retryPlayback,
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("player_retry_button"),
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.playerRetry, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (!channel.officialAppPackage.isNullOrBlank()) {
                                Button(
                                    onClick = {
                                        OfficialLinks.openOfficialAppOrStore(
                                            context,
                                            channel.officialAppPackage,
                                            channel.officialWebUrl,
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("player_open_app_overlay"),
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.openOfficialApp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } else if (!channel.officialWebUrl.isNullOrBlank()) {
                                Button(
                                    onClick = { OfficialLinks.openOfficialWebsite(context, channel.officialWebUrl) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.openOfficialWeb, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Controls Overlay
            if (showOverlayControls) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f),
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { if (isFullscreen) toggleFullscreen() else onBack() },
                            modifier = Modifier.testTag("player_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        // Honest live badge — only red/green LIVE when verified!
                        val badgeColor = when {
                            verifiedLive -> StatusOnline
                            channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED -> FavoriteGold
                            channel.availability == StreamAvailability.OFFLINE -> StatusOffline
                            else -> StatusWarning
                        }
                        val badgeText = when {
                            verifiedLive -> strings.statusVerifiedLive
                            channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED -> strings.statusSubscriptionRequired
                            channel.availability == StreamAvailability.OFFLINE -> strings.statusOffline
                            channel.availability == StreamAvailability.REGION_RESTRICTED -> strings.statusRegionRestricted
                            channel.availability == StreamAvailability.BROKEN_STREAM -> strings.statusBrokenStream
                            channel.availability == StreamAvailability.NOT_AUTHORIZED -> strings.statusNotAuthorized
                            channel.availability == StreamAvailability.HTTP_BLOCKED -> strings.statusHttpBlocked
                            else -> strings.statusPlayableUnverified
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(badgeColor.copy(alpha = 0.90f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (badgeColor == FavoriteGold || badgeColor == StatusWarning) NovaBackground else Color.White,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    // Bottom bar inside player
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                if (playbackError != null) {
                                    retryPlayback()
                                } else if (exoPlayer.isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            },
                            modifier = Modifier.testTag("player_play_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.testTag("player_mute_button"),
                        ) {
                            Icon(
                                imageVector = if (isMuted || volume == 0f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = strings.playerMute,
                                tint = Color.White,
                            )
                        }
                        Slider(
                            value = if (isMuted) 0f else volume,
                            onValueChange = {
                                volume = it
                                if (it > 0f) isMuted = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = NovaLightBlue,
                                activeTrackColor = NovaLightBlue,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                            ),
                            modifier = Modifier.weight(1f).testTag("player_volume_slider"),
                        )
                        IconButton(
                            onClick = { toggleFullscreen() },
                            modifier = Modifier.testTag("player_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = if (isFullscreen) strings.playerExitFullscreen else strings.playerFullscreen,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }

        // Channel Details Panel
        if (!isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NovaSurface,
                    border = BorderStroke(1.dp, NovaOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ChannelLogoBadge(channel.name, channel.logoUrl, sizeDp = 62)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = NovaTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!channel.nameArabic.isNullOrBlank() && !channel.nameArabic.equals(channel.name, ignoreCase = true)) {
                                Text(
                                    text = channel.nameArabic,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NovaLightBlue,
                                )
                            }
                            Text(
                                text = "${M3uParser.countryCodeToFlag(channel.countryCode)} ${channel.countryName} • ${channel.language}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NovaTextSecondary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = strings.categoryName(channel.category),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NovaLightBlue,
                                )
                                if (!channel.streamQuality.isNullOrBlank()) {
                                    Text(
                                        text = channel.streamQuality.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = NovaTextPrimary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(NovaMainBlue.copy(alpha = 0.5f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                    )
                                }
                                AvailabilityBadge(channel.availability)
                            }
                            if (!channel.statusDetail.isNullOrBlank()) {
                                Text(
                                    text = channel.statusDetail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaTextSecondary,
                                )
                            }
                        }
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("player_fav_button")) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = strings.favoritesTitle,
                                tint = if (isFavorite) FavoriteGold else NovaTextSecondary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                // Stream check & Retry buttons
                if (canAttemptPlayback) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onCheckAvailability,
                            enabled = !isChecking,
                            border = BorderStroke(1.dp, NovaLightBlue.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaLightBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("player_check_status_button"),
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isChecking) strings.verifying else strings.playerCheckStatus, maxLines = 1)
                        }
                        Button(
                            onClick = retryPlayback,
                            colors = ButtonDefaults.buttonColors(containerColor = NovaMainBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.playerRetry, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }

                // Official Broadcaster App / Website Links
                if (!channel.officialAppPackage.isNullOrBlank() || !channel.officialWebUrl.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!channel.officialAppPackage.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    OfficialLinks.openOfficialAppOrStore(
                                        context,
                                        channel.officialAppPackage,
                                        channel.officialWebUrl,
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NovaDarkBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("player_open_official_app"),
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = NovaLightBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.openOfficialApp, color = NovaTextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                        if (!channel.officialWebUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { OfficialLinks.openOfficialWebsite(context, channel.officialWebUrl) },
                                border = BorderStroke(1.dp, NovaOutline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaTextPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("player_open_official_web"),
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = NovaLightBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.openOfficialWeb, maxLines = 1)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NovaDarkBlue.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, NovaOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.latencyNote,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NovaLightBlue,
                        )
                        if (!channel.rightsNote.isNullOrBlank()) {
                            Text(
                                text = channel.rightsNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = FavoriteGold,
                            )
                        }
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
