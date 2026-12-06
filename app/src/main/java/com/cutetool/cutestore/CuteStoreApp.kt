package com.cutetool.cutestore

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.cutetool.cutestore.data.api.RuStoreApiService
import com.cutetool.cutestore.data.catalog.CatalogRepository
import com.cutetool.cutestore.data.catalog.CuteToolCatalogService
import com.cutetool.cutestore.data.catalog.ExternalCatalogService
import com.cutetool.cutestore.data.catalog.FdroidCatalogService
import com.cutetool.cutestore.data.installer.AppInstaller
import com.cutetool.cutestore.data.network.NetworkClientProvider
import com.cutetool.cutestore.data.prefs.AppPreferences
import com.cutetool.cutestore.data.updater.SelfUpdateManager
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath

class CuteStoreApp : Application(), SingletonImageLoader.Factory {

    lateinit var okHttpClient: OkHttpClient
        private set

    lateinit var standardClient: OkHttpClient
        private set

    lateinit var apiService: RuStoreApiService
        private set

    lateinit var appInstaller: AppInstaller
        private set

    lateinit var selfUpdateManager: SelfUpdateManager
        private set

    lateinit var catalogRepository: CatalogRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        AppPreferences.init(this)

        okHttpClient = NetworkClientProvider.createRuStoreClient(this)
        val standardClient = NetworkClientProvider.createStandardClient()
        this.standardClient = standardClient
        apiService = RuStoreApiService(okHttpClient)
        appInstaller = AppInstaller(this, okHttpClient)
        selfUpdateManager = SelfUpdateManager(this, standardClient, appInstaller)
        catalogRepository = CatalogRepository(
            ruStore = apiService,
            fdroid = FdroidCatalogService(this, standardClient),
            cuteTool = CuteToolCatalogService(this, standardClient),
            external = ExternalCatalogService(this, standardClient)
        )
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { standardClient }
                    )
                )
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizePercent(0.05)
                    .build()
            }
            .build()
    }

    companion object {
        lateinit var instance: CuteStoreApp
            private set
    }
}
