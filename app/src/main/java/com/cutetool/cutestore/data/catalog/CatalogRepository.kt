package com.cutetool.cutestore.data.catalog

import com.cutetool.cutestore.data.api.RuStoreApiService
import com.cutetool.cutestore.data.model.AppDetail
import com.cutetool.cutestore.data.model.AppSummaryItem
import com.cutetool.cutestore.data.model.CatalogSources
import com.cutetool.cutestore.data.model.CuratedApp
import com.cutetool.cutestore.data.model.displaySource
import com.cutetool.cutestore.data.model.toDetail
import com.cutetool.cutestore.data.model.toSummary
import com.cutetool.cutestore.data.prefs.AppPreferences
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

data class CatalogHome(
    val apps: List<AppSummaryItem>,
    val recommended: List<AppSummaryItem>,
    val newApps: List<AppSummaryItem>,
    val games: List<AppSummaryItem>,
    val cuteToolApps: List<AppSummaryItem>
)

/**
 * Single entry point for every catalog source. UI code never needs to know which
 * network API or local file an app came from.
 */
class CatalogRepository(
    private val ruStore: RuStoreApiService,
    private val fdroid: FdroidCatalogService,
    private val cuteTool: CuteToolCatalogService,
    private val external: ExternalCatalogService
) {
    private val summaryCache = ConcurrentHashMap<String, AppSummaryItem>()
    private val detailCache = ConcurrentHashMap<String, AppDetail>()

    private fun AppSummaryItem.asRuStore(): AppSummaryItem = copy(
        source = CatalogSources.RUSTORE,
        developer = companyName
    )

    private fun AppDetail.asRuStore(): AppDetail = copy(
        source = CatalogSources.RUSTORE,
        developer = companyName
    )

    private fun enabled(app: CuratedApp): Boolean = when (app.source) {
        CatalogSources.RUSTORE -> AppPreferences.showRuStoreSource.value
        CatalogSources.FDROID -> AppPreferences.showFdroidSource.value
        CatalogSources.CUTETOOL -> AppPreferences.showCuteToolSource.value
        else -> true
    }

    private fun curatedApps(): List<CuratedApp> {
        val result = mutableListOf<CuratedApp>()
        result += fdroid.entries
        result += cuteTool.entries
        result += external.apps
        return result.filter { enabled(it) }.distinctBy { it.packageName }
    }

    private fun localSummaries(): List<AppSummaryItem> = curatedApps().map { app ->
        summaryCache.getOrPut(app.packageName) { app.toSummary() }
    }

    val cuteToolSummaries: List<AppSummaryItem>
        get() = if (AppPreferences.showCuteToolSource.value) {
            cuteTool.entries.map { app -> summaryCache.getOrPut(app.packageName) { app.toSummary() } }
        } else emptyList()

    fun findCurated(packageName: String): CuratedApp? =
        cuteTool.find(packageName) ?: fdroid.find(packageName)
            ?: external.apps.firstOrNull { it.packageName == packageName }

    suspend fun loadHomeCatalog(): CatalogHome = coroutineScope {
        val externalDeferred = async {
            withTimeoutOrNull(3_000) { external.load(force = true) } ?: external.loadCachedOrFallback()
        }
        val mainDeferred = async {
            if (AppPreferences.showRuStoreSource.value) {
                ruStore.searchApps(query = "Банк", pageNumber = 0, pageSize = 24).content
            } else emptyList()
        }
        val recDeferred = async {
            if (AppPreferences.showRuStoreSource.value) {
                ruStore.searchApps(query = "Популярное", pageNumber = 0, pageSize = 12).content
            } else emptyList()
        }
        val newDeferred = async {
            if (AppPreferences.showRuStoreSource.value) {
                ruStore.searchApps(query = "Новинки", pageNumber = 0, pageSize = 12).content
            } else emptyList()
        }
        val gamesDeferred = async {
            if (AppPreferences.showRuStoreSource.value) {
                ruStore.searchApps(query = "Игры", pageNumber = 0, pageSize = 12).content
            } else emptyList()
        }

        externalDeferred.await()
        val main = mainDeferred.await().map { it.asRuStore() }
        val recommended = recDeferred.await().map { it.asRuStore() }
        val newApps = newDeferred.await().map { it.asRuStore() }
        val games = gamesDeferred.await().map { it.asRuStore() }

        val cute = cuteToolSummaries
        val local = localSummaries()
        val curatedMain = local.filter { it.displaySource != CatalogSources.RUSTORE }
        val all = (main + curatedMain + cute).distinctBy { it.packageName }

        (all + recommended + newApps + games + cute).forEach { summaryCache[it.packageName] = it }

        CatalogHome(
            apps = all,
            recommended = recommended.ifEmpty { local.take(12) },
            newApps = newApps.ifEmpty { local.takeLast(12) },
            games = games,
            cuteToolApps = cute
        )
    }

    suspend fun search(query: String, page: Int = 0, pageSize: Int = 30): List<AppSummaryItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        val ruStoreResults = if (AppPreferences.showRuStoreSource.value) {
            ruStore.searchApps(trimmed, pageNumber = page, pageSize = pageSize).content
                .map { it.asRuStore() }
        } else emptyList()

        val queryLower = trimmed.lowercase()
        val localMatches = if (page == 0) {
            curatedApps()
                .filter { app ->
                    app.name.lowercase().contains(queryLower) ||
                        app.developer.lowercase().contains(queryLower) ||
                        app.summary.lowercase().contains(queryLower) ||
                        app.description.lowercase().contains(queryLower) ||
                        app.categories.any { it.lowercase().contains(queryLower) } ||
                        app.packageName.contains(queryLower)
                }
                .map { app -> summaryCache.getOrPut(app.packageName) { app.toSummary() } }
        } else emptyList()

        return (ruStoreResults + localMatches).distinctBy { it.packageName }.also { list ->
            list.forEach { summaryCache[it.packageName] = it }
        }
    }

    suspend fun loadMore(query: String, page: Int, pageSize: Int = 20): List<AppSummaryItem> {
        if (!AppPreferences.showRuStoreSource.value) return emptyList()
        return ruStore.searchApps(query, pageNumber = page, pageSize = pageSize).content
            .map { it.asRuStore() }
            .also { list -> list.forEach { summaryCache[it.packageName] = it } }
    }

    suspend fun getDetail(packageName: String, knownAppId: Long = 0L): AppDetail? {
        detailCache[packageName]?.let { return it }

        val curated = findCurated(packageName)
        if (curated != null) {
            val detail = when (curated.source) {
                CatalogSources.CUTETOOL -> cuteTool.detail(curated)
                CatalogSources.FDROID -> fdroid.detail(curated)
                else -> curated.toDetail()
            }
            detailCache[packageName] = detail
            return detail
        }

        val ruDetail = ruStore.getAppDetail(packageName)?.asRuStore()
        if (ruDetail != null) detailCache[packageName] = ruDetail
        return ruDetail
    }

    suspend fun resolveDownloadUrl(packageName: String, appId: Long = 0L): String? {
        val curated = findCurated(packageName)
        if (curated != null) {
            if (!curated.downloadUrl.isNullOrBlank()) {
                return curated.downloadUrl
            }
            val detail = when (curated.source) {
                CatalogSources.CUTETOOL -> cuteTool.detail(curated)
                CatalogSources.FDROID -> fdroid.detail(curated)
                else -> curated.toDetail()
            }
            detailCache[packageName] = detail
            return detail.downloadUrl
        }

        var targetAppId = appId
        if (targetAppId <= 0L) {
            targetAppId = ruStore.getAppDetail(packageName)?.appId ?: 0L
        }
        return if (targetAppId > 0L) ruStore.getDownloadLink(targetAppId) else null
    }

    suspend fun isInCatalog(packageName: String): Boolean {
        if (summaryCache.containsKey(packageName) || detailCache.containsKey(packageName)) return true
        if (findCurated(packageName) != null) return true
        return ruStore.getAppDetail(packageName) != null
    }

    fun cachedSummary(packageName: String): AppSummaryItem? = summaryCache[packageName]
}
