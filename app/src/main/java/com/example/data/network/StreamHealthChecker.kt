package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.model.StreamStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Checks whether stream endpoints are actually reachable and return valid HLS manifests
 * or HTTP 2xx responses. Uses bounded concurrency so large playlists validate quickly
 * without stalling low-end devices. HI TV never marks a channel LIVE unless verified.
 */
class StreamHealthChecker {
    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun probeStream(url: String, streamType: String, isPaidAuthRequired: Boolean): StreamStatus =
        withContext(Dispatchers.IO) {
            if (isPaidAuthRequired) return@withContext StreamStatus.AUTH_REQUIRED
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return@withContext StreamStatus.NOT_CONFIGURED
            if (!trimmed.startsWith("https://", ignoreCase = true)) return@withContext StreamStatus.UNAVAILABLE

            return@withContext try {
                val req = Request.Builder()
                    .url(trimmed)
                    .header("Range", "bytes=0-1024")
                    .header("User-Agent", "HI-TV-Android/2.0")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        return@use StreamStatus.UNAVAILABLE
                    }
                    if (streamType.equals("hls", ignoreCase = true)) {
                        val contentType = res.header("Content-Type").orEmpty().lowercase()
                        val rawBytes = res.body?.byteStream()?.use { stream ->
                            val buf = ByteArray(1024)
                            val read = stream.read(buf)
                            if (read > 0) String(buf, 0, read, Charsets.UTF_8) else ""
                        }.orEmpty()
                        if (rawBytes.contains("#EXTM3U", ignoreCase = true) ||
                            contentType.contains("mpegurl") ||
                            contentType.contains("x-mpegurl")
                        ) {
                            StreamStatus.VERIFIED_LIVE
                        } else {
                            StreamStatus.UNAVAILABLE
                        }
                    } else {
                        StreamStatus.VERIFIED_LIVE
                    }
                }
            } catch (_: Exception) {
                StreamStatus.UNAVAILABLE
            }
        }

    /**
     * Validates a batch of streams concurrently (max [concurrency] at a time) so broken
     * links are quickly detected and excluded from working lists.
     */
    suspend fun <T> probeBatch(
        items: List<T>,
        concurrency: Int = 6,
        selector: (T) -> Triple<String, String, Boolean>,
        onEachResult: suspend (T, StreamStatus) -> Unit,
    ): Pair<Int, Int> = coroutineScope {
        val semaphore = Semaphore(concurrency)
        val results = items.map { item ->
            async(Dispatchers.IO) {
                semaphore.withPermit {
                    val (url, type, isPaid) = selector(item)
                    val status = probeStream(url, type, isPaid)
                    onEachResult(item, status)
                    status
                }
            }
        }.awaitAll()
        val liveCount = results.count { it == StreamStatus.VERIFIED_LIVE }
        val brokenCount = results.count { it == StreamStatus.UNAVAILABLE }
        liveCount to brokenCount
    }
}

/**
 * Observes device network connectivity and connection quality (unmetered/Wi-Fi vs cellular)
 * so ExoPlayer can tune buffering and automatically reconnect when the connection returns.
 */
class NetworkMonitor(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val _isOnline = MutableStateFlow(checkCurrentlyOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isUnmeteredFast = MutableStateFlow(checkUnmeteredFast())
    val isUnmeteredFast: StateFlow<Boolean> = _isUnmeteredFast.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
            _isUnmeteredFast.value = checkUnmeteredFast()
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentlyOnline()
            _isUnmeteredFast.value = checkUnmeteredFast()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _isOnline.value =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            _isUnmeteredFast.value =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
                    (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        }
    }

    init {
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm?.registerNetworkCallback(request, callback)
        }
    }

    private fun checkCurrentlyOnline(): Boolean {
        val active = cm?.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun checkUnmeteredFast(): Boolean {
        val active = cm?.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
            (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    }
}
