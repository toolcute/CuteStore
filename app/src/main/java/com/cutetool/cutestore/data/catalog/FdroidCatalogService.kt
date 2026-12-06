package com.cutetool.cutestore.data.catalog

import android.content.Context
import android.util.Log
import com.cutetool.cutestore.data.model.AppDetail
import com.cutetool.cutestore.data.model.AppSummaryItem
import com.cutetool.cutestore.data.model.CuratedApp
import com.cutetool.cutestore.data.model.CuratedCatalog
import com.cutetool.cutestore.data.model.toDetail
import com.cutetool.cutestore.data.model.toSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * F-Droid part of the unified catalog. The bundled JSON is generated from the
 * official F-Droid index and is used as an instant, offline fallback. Version
 * information is refreshed against the public F-Droid API when available.
 */
class FdroidCatalogService(
    private val context: Context,
    private val client: OkHttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val refreshed = java.util.concurrent.ConcurrentHashMap<String, CuratedApp>()

    val entries: List<CuratedApp> by lazy {
        try {
            val text = context.assets.open("fdroid_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<CuratedCatalog>(text).apps
        } catch (e: Exception) {
            Log.e("FdroidCatalog", "Failed to read bundled F-Droid catalog", e)
            emptyList()
        }
    }

    val summaries: List<AppSummaryItem>
        get() = entries.map { it.toSummary() }

    fun find(packageName: String): CuratedApp? =
        refreshed[packageName] ?: entries.firstOrNull { it.packageName == packageName }

    suspend fun refresh(entry: CuratedApp): CuratedApp = withContext(Dispatchers.IO) {
        refreshed[entry.packageName]?.let { return@withContext it }
        try {
            val request = Request.Builder()
                .url("https://f-droid.org/api/v1/packages/${entry.packageName}")
                .header("User-Agent", "CuteStore/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext entry
                val body = response.body?.string() ?: return@withContext entry
                val info = json.decodeFromString<FdroidPackageInfo>(body)
                val latest = info.packages.firstOrNull()
                if (latest == null) {
                    refreshed[entry.packageName] = entry
                    return@withContext entry
                }
                val updated = entry.copy(
                    versionName = latest.versionName.ifBlank { entry.versionName },
                    versionCode = latest.versionCode.takeIf { it > 0 } ?: entry.versionCode,
                    downloadUrl = "https://f-droid.org/repo/${entry.packageName}_${latest.versionCode}.apk"
                )
                refreshed[entry.packageName] = updated
                updated
            }
        } catch (e: Exception) {
            Log.w("FdroidCatalog", "F-Droid refresh failed for ${entry.packageName}", e)
            entry
        }
    }

    suspend fun detail(entry: CuratedApp): AppDetail = refresh(entry).toDetail()
}

@kotlinx.serialization.Serializable
private data class FdroidPackageInfo(
    val packageName: String = "",
    val suggestedVersionCode: Long = 0L,
    val packages: List<FdroidVersion> = emptyList()
)

@kotlinx.serialization.Serializable
private data class FdroidVersion(
    val versionName: String = "",
    val versionCode: Long = 0L
)
