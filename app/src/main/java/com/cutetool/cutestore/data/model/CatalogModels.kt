package com.cutetool.cutestore.data.model

import kotlinx.serialization.Serializable

/**
 * A single entry of a curated catalog (F-Droid, CuteTool or a custom JSON feed).
 * The schema is intentionally forgiving so an administrator can publish a partial
 * JSON document without breaking the client.
 */
@Serializable
data class CuratedApp(
    val packageName: String,
    val name: String,
    val developer: String = "CuteTool",
    val source: String = "CuteTool",
    val summary: String = "",
    val description: String = "",
    val iconUrl: String? = null,
    val screenshots: List<String> = emptyList(),
    val versionName: String = "",
    val versionCode: Long = 0L,
    val downloadUrl: String? = null,
    val externalUrl: String? = null,
    val repoUrl: String? = null,
    val categories: List<String> = emptyList(),
    val sizeBytes: Long = 0L,
    val rating: Double? = null,
    val license: String? = null,
    val isOpenSource: Boolean = true
)

@Serializable
data class CuratedCatalog(
    val source: String = "",
    val apps: List<CuratedApp> = emptyList()
)

@Serializable
data class ExternalDeveloper(
    val name: String = "",
    val url: String? = null
)

@Serializable
data class ExternalCatalog(
    val version: Int = 1,
    val updatedAt: String? = null,
    val developers: List<ExternalDeveloper> = emptyList(),
    val apps: List<CuratedApp> = emptyList()
)

object CatalogSources {
    const val RUSTORE = "RuStore"
    const val FDROID = "F-Droid"
    const val CUTETOOL = "CuteTool"
    val primary = listOf(RUSTORE, FDROID, CUTETOOL)
}

val AppSummaryItem.displaySource: String
    get() = source.ifBlank { CatalogSources.RUSTORE }

val AppSummaryItem.displayDeveloper: String?
    get() = developer?.takeIf { it.isNotBlank() }
        ?: companyName?.takeIf { it.isNotBlank() }

val AppDetail.displaySource: String
    get() = source.ifBlank { CatalogSources.RUSTORE }

val AppDetail.displayDeveloper: String?
    get() = developer?.takeIf { it.isNotBlank() }
        ?: companyName?.takeIf { it.isNotBlank() }

fun CuratedApp.toSummary(): AppSummaryItem = AppSummaryItem(
    appId = 0L,
    packageName = packageName,
    appName = name,
    shortDescription = summary,
    iconUrl = iconUrl,
    companyName = developer,
    averageUserRating = rating,
    roundedDownloadsText = source,
    source = source,
    developer = developer,
    downloadUrl = downloadUrl,
    externalUrl = externalUrl,
    repoUrl = repoUrl
)

fun CuratedApp.toDetail(): AppDetail = AppDetail(
    appId = 0L,
    packageName = packageName,
    appName = name,
    companyName = developer,
    categories = categories,
    shortDescription = summary,
    fullDescription = description.ifBlank { summary },
    fileSize = sizeBytes.takeIf { it > 0 },
    versionName = versionName,
    versionCode = versionCode.takeIf { it > 0 },
    downloads = null,
    price = null,
    appVerUpdatedAt = null,
    iconUrl = iconUrl,
    whatsNew = null,
    fileUrls = screenshots.mapIndexed { index, url ->
        AppScreenshot(fileUrl = url, ordinal = index)
    },
    source = source,
    developer = developer,
    downloadUrl = downloadUrl,
    externalUrl = externalUrl,
    repoUrl = repoUrl,
    isOpenSource = isOpenSource,
    license = license
)
