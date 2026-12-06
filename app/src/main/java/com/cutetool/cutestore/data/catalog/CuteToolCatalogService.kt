package com.cutetool.cutestore.data.catalog

import android.content.Context
import android.util.Log
import com.cutetool.cutestore.data.model.AppDetail
import com.cutetool.cutestore.data.model.AppSummaryItem
import com.cutetool.cutestore.data.model.CuratedApp
import com.cutetool.cutestore.data.model.CuratedCatalog
import com.cutetool.cutestore.data.model.GithubRelease
import com.cutetool.cutestore.data.model.toDetail
import com.cutetool.cutestore.data.model.toSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * First-party CuteTool applications. APK links are resolved from GitHub Releases,
 * with the last known good link kept as an offline fallback.
 */
class CuteToolCatalogService(
    private val context: Context,
    private val client: OkHttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private data class CacheEntry(val app: CuratedApp, val releaseBody: String?, val time: Long)

    private val cache = java.util.concurrent.ConcurrentHashMap<String, CacheEntry>()

    val entries: List<CuratedApp> by lazy {
        try {
            val text = context.assets.open("cute_tool_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<CuratedCatalog>(text).apps
        } catch (e: Exception) {
            Log.e("CuteToolCatalog", "Failed to read bundled CuteTool catalog", e)
            emptyList()
        }
    }

    val summaries: List<AppSummaryItem>
        get() = entries.map { it.toSummary() }

    fun find(packageName: String): CuratedApp? =
        cache[packageName]?.app ?: entries.firstOrNull { it.packageName == packageName }

    private fun repoPath(app: CuratedApp): String? {
        val repo = app.repoUrl ?: app.externalUrl ?: return null
        val marker = "github.com/"
        val index = repo.indexOf(marker)
        if (index < 0) return null
        return repo.substring(index + marker.length)
            .trim('/')
            .split('/')
            .take(2)
            .joinToString("/")
            .takeIf { it.contains('/') }
    }

    suspend fun refresh(app: CuratedApp): Pair<CuratedApp, String?> = withContext(Dispatchers.IO) {
        val cached = cache[app.packageName]
        if (cached != null && System.currentTimeMillis() - cached.time < 30 * 60 * 1000L) {
            return@withContext cached.app to cached.releaseBody
        }
        val repo = repoPath(app)
        if (repo == null) {
            cache[app.packageName] = CacheEntry(app, null, System.currentTimeMillis())
            return@withContext app to null
        }
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$repo/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "CuteStore/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    cache[app.packageName] = CacheEntry(app, null, System.currentTimeMillis())
                    return@withContext app to null
                }
                val body = response.body?.string() ?: return@withContext app to null
                val release = json.decodeFromString<GithubRelease>(body)
                val apk = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                val version = release.tag_name.removePrefix("v").ifBlank { app.versionName }
                val updated = app.copy(
                    versionName = version,
                    downloadUrl = apk?.browser_download_url ?: app.downloadUrl,
                    sizeBytes = apk?.size?.takeIf { it > 0 } ?: app.sizeBytes,
                    externalUrl = app.externalUrl ?: release.html_url
                )
                cache[app.packageName] = CacheEntry(updated, release.body, System.currentTimeMillis())
                updated to release.body
            }
        } catch (e: Exception) {
            Log.w("CuteToolCatalog", "GitHub release refresh failed for ${app.packageName}", e)
            app to null
        }
    }

    suspend fun detail(app: CuratedApp): AppDetail {
        val (updated, notes) = refresh(app)
        return updated.toDetail().copy(whatsNew = notes?.takeIf { it.isNotBlank() })
    }
}
