package com.cutetool.cutestore.data.catalog

import android.content.Context
import android.util.Log
import com.cutetool.cutestore.data.model.AppSummaryItem
import com.cutetool.cutestore.data.model.CuratedApp
import com.cutetool.cutestore.data.model.ExternalCatalog
import com.cutetool.cutestore.data.model.toSummary
import com.cutetool.cutestore.data.prefs.AppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Remote administrator feed. It is intentionally independent from the built-in
 * sources: the endpoint may return any developers/apps using the documented JSON
 * shape. A disk cache and a bundled fallback keep the catalog usable offline.
 */
class ExternalCatalogService(
    private val context: Context,
    private val client: OkHttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val cacheFile by lazy { File(context.filesDir, "external_catalog_cache.json") }
    private val networkClient by lazy {
        client.newBuilder()
            .callTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedCatalog: ExternalCatalog? = null

    val apps: List<CuratedApp>
        get() = cachedCatalog?.apps ?: emptyList()

    val developers
        get() = cachedCatalog?.developers ?: emptyList()

    val summaries: List<AppSummaryItem>
        get() = apps.map { it.toSummary() }

    suspend fun load(force: Boolean = false): ExternalCatalog = withContext(Dispatchers.IO) {        if (!force && cachedCatalog != null) return@withContext cachedCatalog!!

        val url = AppPreferences.externalCatalogUrl.value.trim()
        if (url.isNotEmpty()) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "CuteStore/1.0")
                    .build()
                networkClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val raw = response.body?.string().orEmpty()
                        if (raw.isNotBlank()) {
                            val parsed = json.decodeFromString<ExternalCatalog>(raw)
                            cacheFile.writeText(raw)
                            cachedCatalog = parsed
                            return@withContext parsed
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("ExternalCatalog", "Remote catalog unavailable, using cache/fallback", e)
            }
        }

        val fromCache = readCache()
        if (fromCache != null) {
            cachedCatalog = fromCache
            return@withContext fromCache
        }

        val fallback = readBundledFallback()
        cachedCatalog = fallback
        fallback
    }

    fun loadCachedOrFallback(): ExternalCatalog {
        val fromCache = readCache()
        val result = fromCache ?: readBundledFallback()
        cachedCatalog = result
        return result
    }

    private fun readCache(): ExternalCatalog? = try {
        if (cacheFile.exists()) {
            val raw = cacheFile.readText()
            if (raw.isNotBlank()) json.decodeFromString<ExternalCatalog>(raw) else null
        } else null
    } catch (e: Exception) {
        Log.w("ExternalCatalog", "Failed to read external catalog cache", e)
        null
    }

    private fun readBundledFallback(): ExternalCatalog = try {
        val raw = context.assets.open("external_catalog_fallback.json")
            .bufferedReader().use { it.readText() }
        json.decodeFromString<ExternalCatalog>(raw)
    } catch (e: Exception) {
        Log.w("ExternalCatalog", "Failed to read bundled external catalog fallback", e)
        ExternalCatalog()
    }
}
