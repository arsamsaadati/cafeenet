package com.example.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

private const val TAG = "CatalogServerClient"
private val ALLOWED_LOCAL_HTTP_HOSTS = setOf("10.0.2.2", "127.0.0.1", "localhost")
private const val MAX_CATALOG_BYTES = 1_500_000

sealed interface CatalogSyncResult {
    data class Success(val json: String, val version: Int) : CatalogSyncResult
    data object Unchanged : CatalogSyncResult
    data class Error(val messageFa: String) : CatalogSyncResult
}

class CatalogServerClient {
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    private fun validateBaseUrl(raw: String): String? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        val host = uri.host?.lowercase() ?: return null
        // Security: enforce HTTPS for all remote hosts; HTTP only for local emulator/loopback
        val allowed = scheme == "https" || (scheme == "http" && host in ALLOWED_LOCAL_HTTP_HOSTS)
        return if (allowed) trimmed else null
    }

    suspend fun fetchCatalog(baseUrl: String, knownVersion: Int = -1): CatalogSyncResult =
        withContext(Dispatchers.IO) {
            val safeBase = validateBaseUrl(baseUrl)
                ?: return@withContext CatalogSyncResult.Error("نشانی سرور نامعتبر یا ناامن است.")
            val url = "$safeBase/api/catalog"
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .apply {
                        if (knownVersion > 0) header("X-Catalog-Version", knownVersion.toString())
                    }
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.code == 304) {
                        return@withContext CatalogSyncResult.Unchanged
                    }
                    if (!response.isSuccessful) {
                        return@withContext CatalogSyncResult.Error("ارتباط با سرور برقرار نشد.")
                    }
                    val contentLength = response.body?.contentLength() ?: 0L
                    if (contentLength > MAX_CATALOG_BYTES) {
                        return@withContext CatalogSyncResult.Error("حجم داده دریافتی بیش از حد مجاز است.")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.length > MAX_CATALOG_BYTES) {
                        return@withContext CatalogSyncResult.Error("حجم داده دریافتی بیش از حد مجاز است.")
                    }
                    val root = runCatching { JSONObject(body) }.getOrNull()
                        ?: return@withContext CatalogSyncResult.Error("ساختار داده نامعتبر است.")
                    val version = root.optInt("version", 1)
                    if (knownVersion > 0 && version == knownVersion) {
                        return@withContext CatalogSyncResult.Unchanged
                    }
                    if (root.has("categories") && root.has("services")) {
                        CatalogSyncResult.Success(body, version)
                    } else {
                        CatalogSyncResult.Error("ساختار کاتالوگ نامعتبر است.")
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Silent auto-sync skipped (server unavailable)")
                CatalogSyncResult.Error("سرور در دسترس نیست.")
            }
        }

    suspend fun pushOrder(baseUrl: String, payloadJson: String): Boolean = withContext(Dispatchers.IO) {
        val safeBase = validateBaseUrl(baseUrl) ?: return@withContext false
        val url = "$safeBase/api/orders"
        try {
            val body = payloadJson.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .post(body)
                .build()
            client.newCall(request).execute().use { response -> response.isSuccessful }
        } catch (e: Exception) {
            Log.d(TAG, "Order mirror queued offline")
            false
        }
    }
}
