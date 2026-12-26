package com.example.data.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class AuthorizedPlaybackResponse(
    @Json(name = "channelId") val channelId: String? = null,
    @Json(name = "streamUrl") val streamUrl: String? = null,
    @Json(name = "streamType") val streamType: String? = null,
    @Json(name = "expiresAtEpochSec") val expiresAtEpochSec: Long? = null,
    @Json(name = "requiresDrm") val requiresDrm: Boolean = false,
)

/**
 * Optional Retrofit contract for your own AUTHORIZED HTTPS backend proxy.
 *
 * SECURITY MODEL:
 * - No API keys, signing secrets, or broadcaster credentials are stored inside the Android APK.
 * - Your backend holds any official SNRT_API_KEY / signing certificates securely server-side
 *   and exposes short-lived playback URLs via GET channels/{channelId}/playback.
 * - If unconfigured or disabled, HI TV stays 100% functional using cached and verified public sources.
 */
interface SnrtAuthorizedApi {
    @GET("channels/{channelId}/playback")
    suspend fun getAuthorizedPlayback(
        @Path("channelId") channelId: String,
    ): AuthorizedPlaybackResponse
}

sealed interface SnrtResolutionResult {
    data class Ready(val streamUrl: String, val streamType: String) : SnrtResolutionResult
    data object NotConfigured : SnrtResolutionResult
    data object DrmOrAgreementRequired : SnrtResolutionResult
    data class Failed(val reason: String) : SnrtResolutionResult
}

sealed interface BackendCheckResult {
    data class Reachable(val httpCode: Int) : BackendCheckResult
    data class Error(val message: String) : BackendCheckResult
}

class SnrtIntegrationClient {
    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var cachedBaseUrl: String = ""

    @Volatile
    private var cachedApi: SnrtAuthorizedApi? = null

    val buildDefaultBaseUrl: String
        get() = BuildConfig.SNRT_API_BASE_URL.trim()

    @Volatile
    private var runtimeBaseUrl: String = ""

    @Volatile
    private var runtimeEnabled: Boolean = false

    fun updateRuntimeConfig(enabled: Boolean, backendProxyUrl: String) {
        runtimeEnabled = enabled
        runtimeBaseUrl = backendProxyUrl.trim()
        if (effectiveBaseUrl() != cachedBaseUrl) {
            cachedApi = null
            cachedBaseUrl = ""
        }
    }

    fun effectiveBaseUrl(): String {
        val candidate = runtimeBaseUrl.ifBlank { buildDefaultBaseUrl }
        return candidate.trim()
    }

    val isConfigured: Boolean
        get() {
            val url = effectiveBaseUrl()
            return runtimeEnabled && url.startsWith("https://", ignoreCase = true)
        }

    private fun getOrBuildApi(): SnrtAuthorizedApi? {
        if (!isConfigured) return null
        val url = effectiveBaseUrl()
        val normalizedBase = if (url.endsWith("/")) url else "$url/"
        val existing = cachedApi
        if (existing != null && cachedBaseUrl == normalizedBase) return existing
        return runCatching {
            Retrofit.Builder()
                .baseUrl(normalizedBase)
                .client(okHttp)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SnrtAuthorizedApi::class.java)
        }.getOrNull()?.also { built ->
            cachedBaseUrl = normalizedBase
            cachedApi = built
        }
    }

    suspend fun resolveStream(channelId: String): SnrtResolutionResult = withContext(Dispatchers.IO) {
        val service = getOrBuildApi() ?: return@withContext SnrtResolutionResult.NotConfigured
        return@withContext try {
            val response = service.getAuthorizedPlayback(channelId = channelId)
            if (response.requiresDrm) {
                return@withContext SnrtResolutionResult.DrmOrAgreementRequired
            }
            val url = response.streamUrl?.trim().orEmpty()
            if (url.startsWith("https://", ignoreCase = true)) {
                SnrtResolutionResult.Ready(
                    streamUrl = url,
                    streamType = response.streamType ?: "hls",
                )
            } else {
                SnrtResolutionResult.Failed("Empty or non-HTTPS authorized URL")
            }
        } catch (e: Exception) {
            SnrtResolutionResult.Failed(e.message ?: "Authorized backend request failed")
        }
    }

    /**
     * Checks reachability of an administrator-entered HTTPS backend proxy URL.
     * Never sends any secret keys from the APK.
     */
    suspend fun testBackendProxy(url: String): BackendCheckResult = withContext(Dispatchers.IO) {
        val clean = url.trim()
        if (!clean.startsWith("https://", ignoreCase = true)) {
            return@withContext BackendCheckResult.Error("HTTPS URL required")
        }
        val normalized = if (clean.endsWith("/")) "${clean}health" else "$clean/health"
        return@withContext try {
            val req = Request.Builder()
                .url(normalized)
                .header("User-Agent", "HI-TV-Android/2.0")
                .get()
                .build()
            okHttp.newCall(req).execute().use { res ->
                if (res.isSuccessful || res.code == 404 || res.code == 401 || res.code == 403) {
                    BackendCheckResult.Reachable(res.code)
                } else {
                    BackendCheckResult.Error("HTTP ${res.code}")
                }
            }
        } catch (e: Exception) {
            BackendCheckResult.Error(e.message ?: "Connection failed")
        }
    }
}
