package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.HiTvIcons
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWhite

/**
 * Extracts an 11-character YouTube video or live ID from standard YouTube URLs or raw IDs.
 */
fun extractYouTubeId(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return null
    val rawIdRegex = Regex("^[a-zA-Z0-9_-]{11}$")
    if (rawIdRegex.matches(trimmed)) return trimmed

    val patterns = listOf(
        Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
        Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Regex("youtube(?:-nocookie)?\\.com/embed/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/live/([a-zA-Z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})"),
    )
    for (p in patterns) {
        val match = p.find(trimmed)
        if (match != null) return match.groupValues[1]
    }
    return null
}

/**
 * In-app WebView player supporting BOTH:
 * - Official YouTube embedded iframe (youtubeMode = true)
 * - Broadcaster's official web page with fullscreen HTML5 video (youtubeMode = false)
 *
 * Strictly keeps navigation inside the app, never extracts streams, and never blocks ads.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppWebVideoPlayer(
    url: String,
    youtubeMode: Boolean,
    retryToken: Int,
    onRetry: () -> Unit,
    onCustomFullscreenChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val youtubeId = remember(url, youtubeMode) {
        if (youtubeMode) extractYouTubeId(url) else null
    }

    var isLoading by remember(url, retryToken) { mutableStateOf(true) }
    var hasError by remember(url, retryToken) { mutableStateOf(false) }
    var errorMessage by remember(url, retryToken) { mutableStateOf<String?>(null) }
    var progressPercent by remember(url, retryToken) { mutableIntStateOf(0) }

    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    val webViewHolder = remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = customView != null) {
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        onCustomFullscreenChanged(false)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val wv = webViewHolder.value ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> wv.onPause()
                Lifecycle.Event.ON_RESUME -> wv.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            customViewCallback?.onCustomViewHidden()
            customViewCallback = null
            customView = null
            onCustomFullscreenChanged(false)
            webViewHolder.value?.apply {
                stopLoading()
                loadUrl("about:blank")
                removeAllViews()
                destroy()
            }
            webViewHolder.value = null
        }
    }

    if (youtubeMode && youtubeId == null) {
        PlayerErrorOverlay(
            title = strings.playerErrorTitle,
            message = strings.playerYoutubeInvalid,
            onRetry = onRetry,
            modifier = modifier,
        )
        return
    }

    Box(modifier = modifier.fillMaxSize().background(HiBlack)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        javaScriptCanOpenWindowsAutomatically = false
                        setSupportMultipleWindows(false)
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val reqUrl = request?.url ?: return true
                            val scheme = reqUrl.scheme?.lowercase().orEmpty()
                            // Keep web navigation strictly inside WebView; never open external browser
                            return scheme != "https" && scheme != "http"
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?,
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true) {
                                hasError = true
                                isLoading = false
                                errorMessage = error?.description?.toString()
                            }
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progressPercent = newProgress
                            if (newProgress >= 85) {
                                isLoading = false
                            }
                        }

                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                            if (customView != null) {
                                callback?.onCustomViewHidden()
                                return
                            }
                            customView = view
                            customViewCallback = callback
                            onCustomFullscreenChanged(true)
                        }

                        override fun onHideCustomView() {
                            customView = null
                            customViewCallback?.onCustomViewHidden()
                            customViewCallback = null
                            onCustomFullscreenChanged(false)
                        }
                    }
                    webViewHolder.value = this
                }
            },
            update = { webView ->
                val tagKey = "${youtubeMode}_${url}_$retryToken"
                if (webView.tag != tagKey) {
                    webView.tag = tagKey
                    hasError = false
                    isLoading = true
                    errorMessage = null
                    if (youtubeMode && youtubeId != null) {
                        val embedHtml = """
                            <!DOCTYPE html>
                            <html>
                            <head>
                              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                              <style>
                                html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
                                iframe { border:0; width:100%; height:100%; }
                              </style>
                            </head>
                            <body>
                              <iframe
                                src="https://www.youtube-nocookie.com/embed/$youtubeId?playsinline=1&rel=0&modestbranding=1&autoplay=1"
                                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                                allowfullscreen>
                              </iframe>
                            </body>
                            </html>
                        """.trimIndent()
                        webView.loadDataWithBaseURL(
                            "https://www.youtube-nocookie.com",
                            embedHtml,
                            "text/html",
                            "utf-8",
                            null,
                        )
                    } else {
                        webView.loadUrl(url)
                    }
                }
            },
        )

        // Fullscreen HTML5 custom video overlay when broadcaster page enters fullscreen
        val fsView = customView
        if (fsView != null) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HiBlack),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { container ->
                    if (fsView.parent !== container) {
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        container.removeAllViews()
                        container.addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            ),
                        )
                    }
                },
            )
        }

        if (isLoading && !hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(HiBlack.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(color = HiRed)
                    Text(
                        text = if (progressPercent in 1..99) {
                            "${strings.playerLoading} $progressPercent%"
                        } else {
                            strings.playerLoading
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = HiWhite,
                    )
                }
            }
        }

        if (hasError) {
            PlayerErrorOverlay(
                title = strings.playerErrorTitle,
                message = errorMessage?.takeIf { it.isNotBlank() } ?: strings.playerWebError,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
fun PlayerErrorOverlay(
    title: String,
    message: String,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HiBlack.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = HiTvIcons.Tv,
                contentDescription = null,
                tint = HiRed,
                modifier = Modifier.size(44.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = HiWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = HiTextSecondary,
                textAlign = TextAlign.Center,
            )
            if (onRetry != null) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HiRed)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .testTag("player_retry_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.retry,
                        style = MaterialTheme.typography.labelLarge,
                        color = HiWhite,
                    )
                }
            }
        }
    }
}
