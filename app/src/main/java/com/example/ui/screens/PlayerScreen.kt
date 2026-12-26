package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.model.ChannelItem
import com.example.data.model.StreamType
import com.example.data.network.SnrtResolutionResult
import com.example.ui.components.ChannelLogoBox
import com.example.ui.components.HiTvIcons
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiFavoriteGold
import com.example.ui.theme.HiLiveGreen
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWhite
import kotlinx.coroutines.delay

private data class VideoQualityOption(
    val label: String,
    val height: Int,
    val trackGroup: TrackGroup? = null,
    val trackIndex: Int = -1,
)

@Composable
fun PlayerScreen(
    title: String,
    subtitle: String,
    logoUrl: String,
    streamType: StreamType,
    initialUrl: String,
    isFavorite: Boolean,
    showFavoriteButton: Boolean,
    isSnrt: Boolean,
    isPaidAuthRequired: Boolean,
    isOnline: Boolean,
    isUnmeteredFast: Boolean = true,
    channelIdForSnrt: String?,
    hasPrevChannel: Boolean,
    hasNextChannel: Boolean,
    onPrevChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onResolveSnrt: suspend (String) -> SnrtResolutionResult,
    onReportPlaybackStatus: (com.example.data.model.StreamStatus) -> Unit = {},
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val strings = LocalHiTvStrings.current
    val context = LocalContext.current
    val view = LocalView.current
    val activity = remember(context) { context.findActivity() }

    var isLandscapeFullscreen by remember { mutableStateOf(false) }
    var webCustomFullscreen by remember { mutableStateOf(false) }
    var overlayVisible by remember { mutableStateOf(true) }
    var retryToken by remember { mutableIntStateOf(0) }
    var isActuallyPlayingLive by remember(initialUrl, channelIdForSnrt) { mutableStateOf(false) }

    // SNRT authorized API resolution state
    var resolvedUrl by remember(initialUrl, channelIdForSnrt) { mutableStateOf(initialUrl) }
    var resolvedType by remember(streamType, channelIdForSnrt) { mutableStateOf(streamType) }
    var snrtResolving by remember(channelIdForSnrt, initialUrl) { mutableStateOf(false) }
    var snrtStatusError by remember(channelIdForSnrt, initialUrl) { mutableStateOf<SnrtResolutionResult?>(null) }

    LaunchedEffect(channelIdForSnrt, initialUrl, retryToken) {
        if (isSnrt && initialUrl.isBlank() && channelIdForSnrt != null) {
            snrtResolving = true
            snrtStatusError = null
            when (val res = onResolveSnrt(channelIdForSnrt)) {
                is SnrtResolutionResult.Ready -> {
                    resolvedUrl = res.streamUrl
                    resolvedType = StreamType.fromWire(res.streamType)
                }
                else -> snrtStatusError = res
            }
            snrtResolving = false
        } else {
            resolvedUrl = initialUrl
            resolvedType = streamType
            snrtStatusError = null
        }
    }

    // Shared pro-player controls state for ExoPlayer
    var isPlaying by remember { mutableStateOf(true) }
    var volume by remember { mutableFloatStateOf(1f) }
    var isMuted by remember { mutableStateOf(false) }
    var showVolumeSlider by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var qualityOptions by remember { mutableStateOf<List<VideoQualityOption>>(emptyList()) }
    var selectedQualityLabel by remember { mutableStateOf("Auto") }
    var applyQualityCallback by remember { mutableStateOf<((VideoQualityOption) -> Unit)?>(null) }
    var togglePlayCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val applyFullscreen = remember(activity, view) {
        { fullscreen: Boolean ->
            activity?.let { act ->
                act.requestedOrientation = if (fullscreen) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
                val controller = WindowCompat.getInsetsController(act.window, view)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (fullscreen) controller.hide(WindowInsetsCompat.Type.systemBars())
                else controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    DisposableEffect(Unit) {
        activity?.let { act ->
            val controller = WindowCompat.getInsetsController(act.window, view)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                val controller = WindowCompat.getInsetsController(act.window, view)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Auto-reconnect when device returns online after an error
    var lastOnline by remember { mutableStateOf(isOnline) }
    LaunchedEffect(isOnline) {
        if (!lastOnline && isOnline && resolvedUrl.isNotBlank()) {
            retryToken++
        }
        lastOnline = isOnline
    }

    BackHandler {
        if (isLandscapeFullscreen) {
            isLandscapeFullscreen = false
            applyFullscreen(false)
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HiBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                overlayVisible = !overlayVisible
                if (!overlayVisible) showVolumeSlider = false
            },
    ) {
        when {
            snrtResolving -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(color = HiRed)
                        Text(strings.playerLoading, color = HiWhite, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            isPaidAuthRequired && resolvedUrl.isBlank() -> {
                PlayerErrorOverlay(
                    title = strings.playerPaidAuthTitle,
                    message = strings.playerPaidAuthBody,
                    onRetry = null,
                )
            }
            isSnrt && resolvedUrl.isBlank() -> {
                val msg = when (val err = snrtStatusError) {
                    is SnrtResolutionResult.Failed -> "${strings.playerSnrtAuthBody}\n(${err.reason})"
                    else -> strings.playerSnrtAuthBody
                }
                PlayerErrorOverlay(
                    title = strings.playerSnrtAuthTitle,
                    message = msg,
                    onRetry = { retryToken++ },
                )
            }
            resolvedUrl.isBlank() -> {
                PlayerErrorOverlay(
                    title = strings.playerEmptyUrlTitle,
                    message = strings.playerEmptyUrlBody,
                    onRetry = null,
                )
            }
            resolvedType == StreamType.HLS -> {
                HlsProExoPlayer(
                    url = resolvedUrl,
                    retryToken = retryToken,
                    isOnline = isOnline,
                    isUnmeteredFast = isUnmeteredFast,
                    effectiveVolume = if (isMuted) 0f else volume,
                    onRetry = { retryToken++ },
                    onPlaybackLiveState = { playing, live ->
                        isPlaying = playing
                        isActuallyPlayingLive = live
                    },
                    onReportPlaybackStatus = onReportPlaybackStatus,
                    onTracksReady = { options, applyFn ->
                        qualityOptions = options
                        applyQualityCallback = applyFn
                    },
                    onBindPlayToggle = { fn -> togglePlayCallback = fn },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            resolvedType == StreamType.YOUTUBE -> {
                InAppWebVideoPlayer(
                    url = resolvedUrl,
                    youtubeMode = true,
                    retryToken = retryToken,
                    onRetry = { retryToken++ },
                    onCustomFullscreenChanged = { webCustomFullscreen = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                InAppWebVideoPlayer(
                    url = resolvedUrl,
                    youtubeMode = false,
                    retryToken = retryToken,
                    onRetry = { retryToken++ },
                    onCustomFullscreenChanged = { webCustomFullscreen = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Offline notice pill
        if (!isOnline && !webCustomFullscreen) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(HiRed.copy(alpha = 0.9f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = strings.playerOfflineNotice,
                    style = MaterialTheme.typography.labelSmall,
                    color = HiWhite,
                )
            }
        }

        // Top Overlay Bar
        AnimatedVisibility(
            visible = overlayVisible && !webCustomFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(HiBlack.copy(alpha = 0.88f), HiBlack.copy(alpha = 0f)))
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = {
                        if (isLandscapeFullscreen) {
                            isLandscapeFullscreen = false
                            applyFullscreen(false)
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.testTag("player_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = HiWhite)
                }

                ChannelLogoBox(
                    channelName = title,
                    logoUrl = logoUrl,
                    size = 36.dp,
                    accentSnrt = isSnrt,
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = HiWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        // Honest LIVE indicator: ONLY shown when ExoPlayer confirms active playback
                        if (isActuallyPlayingLive) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(HiRed)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(HiLiveGreen))
                                Text(
                                    text = strings.liveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HiWhite,
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = HiTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (showFavoriteButton) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("player_favorite_button"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else HiTvIcons.StarOutline,
                            contentDescription = if (isFavorite) strings.removeFromFavorites else strings.addToFavorites,
                            tint = if (isFavorite) HiFavoriteGold else HiWhite,
                        )
                    }
                }
            }
        }

        // Center Pro Transport Controls (Play/Pause, Previous, Next)
        AnimatedVisibility(
            visible = overlayVisible && !webCustomFullscreen && resolvedType == StreamType.HLS && resolvedUrl.isNotBlank() && !snrtResolving,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                IconButton(
                    onClick = onPrevChannel,
                    enabled = hasPrevChannel,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HiBlack.copy(alpha = 0.55f))
                        .testTag("player_prev_channel"),
                ) {
                    Icon(
                        HiTvIcons.SkipPrev,
                        contentDescription = strings.playerPrevious,
                        tint = if (hasPrevChannel) HiWhite else HiTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(26.dp),
                    )
                }

                IconButton(
                    onClick = { togglePlayCallback?.invoke() },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(HiRed)
                        .testTag("player_play_pause"),
                ) {
                    Icon(
                        imageVector = if (isPlaying) HiTvIcons.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) strings.playerPause else strings.playerPlay,
                        tint = HiWhite,
                        modifier = Modifier.size(34.dp),
                    )
                }

                IconButton(
                    onClick = onNextChannel,
                    enabled = hasNextChannel,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HiBlack.copy(alpha = 0.55f))
                        .testTag("player_next_channel"),
                ) {
                    Icon(
                        HiTvIcons.SkipNext,
                        contentDescription = strings.playerNext,
                        tint = if (hasNextChannel) HiWhite else HiTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }

        // Bottom Controls Bar (Volume, Quality, Fullscreen/Landscape)
        AnimatedVisibility(
            visible = overlayVisible && !webCustomFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(HiBlack.copy(alpha = 0f), HiBlack.copy(alpha = 0.9f)))
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (showVolumeSlider && resolvedType == StreamType.HLS) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { isMuted = !isMuted }) {
                            Icon(
                                imageVector = if (isMuted || volume == 0f) HiTvIcons.VolumeOff else HiTvIcons.VolumeUp,
                                contentDescription = strings.playerVolume,
                                tint = HiWhite,
                            )
                        }
                        Slider(
                            value = if (isMuted) 0f else volume,
                            onValueChange = {
                                volume = it
                                if (it > 0f) isMuted = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = HiRed,
                                activeTrackColor = HiRed,
                                inactiveTrackColor = HiWhite.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (resolvedType == StreamType.HLS && resolvedUrl.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showVolumeSlider = !showVolumeSlider },
                                modifier = Modifier.testTag("player_volume_button"),
                            ) {
                                Icon(
                                    imageVector = if (isMuted || volume == 0f) HiTvIcons.VolumeOff else HiTvIcons.VolumeUp,
                                    contentDescription = strings.playerVolume,
                                    tint = HiWhite,
                                )
                            }
                            if (qualityOptions.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showQualityDialog = true }
                                        .padding(horizontal = 10.dp, vertical = 12.dp)
                                        .testTag("player_quality_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(HiTvIcons.SettingsTune, contentDescription = strings.playerQuality, tint = HiWhite, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (selectedQualityLabel == "Auto") strings.playerQualityAuto else selectedQualityLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HiWhite,
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    IconButton(
                        onClick = {
                            isLandscapeFullscreen = !isLandscapeFullscreen
                            applyFullscreen(isLandscapeFullscreen)
                        },
                        modifier = Modifier.testTag("player_fullscreen_button"),
                    ) {
                        Icon(
                            imageVector = if (isLandscapeFullscreen) HiTvIcons.FullscreenExit else HiTvIcons.Fullscreen,
                            contentDescription = if (isLandscapeFullscreen) strings.playerExitFullscreen else strings.playerEnterFullscreen,
                            tint = HiWhite,
                        )
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = HiSurface,
            title = { Text(strings.playerQuality, color = HiWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    qualityOptions.forEach { opt ->
                        val isSelected = selectedQualityLabel == opt.label
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedQualityLabel = opt.label
                                    applyQualityCallback?.invoke(opt)
                                    showQualityDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (opt.label == "Auto") strings.playerQualityAuto else opt.label,
                                color = if (isSelected) HiRed else HiWhite,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            )
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = HiRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text(strings.back, color = HiRed)
                }
            },
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun HlsProExoPlayer(
    url: String,
    retryToken: Int,
    isOnline: Boolean,
    isUnmeteredFast: Boolean,
    effectiveVolume: Float,
    onRetry: () -> Unit,
    onPlaybackLiveState: (isPlaying: Boolean, isLiveReady: Boolean) -> Unit,
    onReportPlaybackStatus: (com.example.data.model.StreamStatus) -> Unit,
    onTracksReady: (List<VideoQualityOption>, (VideoQualityOption) -> Unit) -> Unit,
    onBindPlayToggle: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isBuffering by remember(url, retryToken) { mutableStateOf(true) }
    var hasError by remember(url, retryToken) { mutableStateOf(false) }
    var errorDetail by remember(url, retryToken) { mutableStateOf<String?>(null) }
    var autoRetryAttempt by remember(url) { mutableIntStateOf(0) }
    var isAutoReconnecting by remember(url, retryToken) { mutableStateOf(false) }

    // Connection-aware buffering: fast start on Wi-Fi, deeper cushion on cellular
    val exoPlayer = remember(url, retryToken) {
        val minBuf = if (isUnmeteredFast) 10_000 else 16_000
        val maxBuf = if (isUnmeteredFast) 32_000 else 45_000
        val startBuf = if (isUnmeteredFast) 1_000 else 2_000
        val rebuf = if (isUnmeteredFast) 2_000 else 4_000
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(minBuf, maxBuf, startBuf, rebuf)
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .build()
            .apply {
                volume = effectiveVolume
                setMediaItem(MediaItem.fromUri(url))
                playWhenReady = true
                prepare()
            }
    }

    LaunchedEffect(exoPlayer, effectiveVolume) {
        exoPlayer.volume = effectiveVolume
    }

    // Automatic retry with exponential backoff on temporary network errors (up to 3 attempts)
    LaunchedEffect(hasError, isOnline, autoRetryAttempt) {
        if (hasError && isOnline && autoRetryAttempt < 3) {
            isAutoReconnecting = true
            val backoffMs = when (autoRetryAttempt) {
                0 -> 1_500L
                1 -> 3_000L
                else -> 5_000L
            }
            delay(backoffMs)
            autoRetryAttempt++
            onRetry()
        } else {
            isAutoReconnecting = false
        }
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        onBindPlayToggle {
            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        }

        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> isBuffering = true
                    Player.STATE_READY -> {
                        isBuffering = false
                        hasError = false
                        errorDetail = null
                        autoRetryAttempt = 0
                        onPlaybackLiveState(exoPlayer.isPlaying, true)
                        onReportPlaybackStatus(com.example.data.model.StreamStatus.VERIFIED_LIVE)
                    }
                    Player.STATE_ENDED -> {
                        isBuffering = false
                        onPlaybackLiveState(false, false)
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onPlaybackLiveState(isPlaying, exoPlayer.playbackState == Player.STATE_READY)
            }

            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                val options = mutableListOf(VideoQualityOption(label = "Auto", height = Int.MAX_VALUE))
                val seenHeights = mutableSetOf<Int>()
                for (group in tracks.groups) {
                    if (group.type == C.TRACK_TYPE_VIDEO) {
                        for (i in 0 until group.length) {
                            val h = group.getTrackFormat(i).height
                            if (h > 0 && seenHeights.add(h)) {
                                options.add(
                                    VideoQualityOption(
                                        label = "${h}p",
                                        height = h,
                                        trackGroup = group.mediaTrackGroup,
                                        trackIndex = i,
                                    )
                                )
                            }
                        }
                    }
                }
                val sorted = options.sortedByDescending { it.height }
                onTracksReady(sorted) { chosen ->
                    val params = exoPlayer.trackSelectionParameters.buildUpon()
                    if (chosen.trackGroup == null || chosen.trackIndex < 0) {
                        params.clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                    } else {
                        params.setOverrideForType(
                            TrackSelectionOverride(chosen.trackGroup, chosen.trackIndex)
                        )
                    }
                    exoPlayer.trackSelectionParameters = params.build()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                hasError = true
                errorDetail = error.errorCodeName
                onPlaybackLiveState(false, false)
                val permanent = error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ||
                    error.errorCode == PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED
                if (permanent || autoRetryAttempt >= 2) {
                    onReportPlaybackStatus(com.example.data.model.StreamStatus.UNAVAILABLE)
                }
            }
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> if (!hasError) exoPlayer.play()
                else -> Unit
            }
        }
        exoPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(HiBlack)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    useController = false // Custom HI TV Netflix-style overlay handles all controls
                    player = exoPlayer
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) view.player = exoPlayer
            },
        )

        if ((isBuffering && !hasError) || isAutoReconnecting) {
            Box(
                modifier = Modifier.fillMaxSize().background(HiBlack.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(color = HiRed)
                    Text(
                        text = if (isAutoReconnecting) strings.playerReconnecting else strings.playerLoading,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HiWhite,
                    )
                }
            }
        }

        if (hasError && !isAutoReconnecting) {
            val detail = errorDetail?.let { "${strings.playerErrorGeneric}\n($it)" } ?: strings.playerErrorGeneric
            PlayerErrorOverlay(
                title = strings.playerErrorTitle,
                message = detail,
                onRetry = onRetry,
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
