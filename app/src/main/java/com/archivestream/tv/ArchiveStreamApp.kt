package com.archivestream.tv

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.util.activeAppLanguage
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@HiltAndroidApp
class ArchiveStreamApp : Application(), ImageLoaderFactory {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialPreferencesDeferred = CompletableDeferred<UserPreferences?>()

    @Volatile
    var cachedInitialPreferences: UserPreferences? = null
        private set

    override fun onCreate() {
        super.onCreate()
        startupScope.launch {
            val prefs = runCatching { preferencesRepository.userPreferences.first() }.getOrNull()
            if (prefs != null) {
                activeAppLanguage = prefs.appLanguage
            }
            cachedInitialPreferences = prefs
            initialPreferencesDeferred.complete(prefs)
        }
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val sw = StringWriter()
                val pw = PrintWriter(sw)
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                pw.println("ArchiveStream v${BuildConfig.VERSION_NAME} (c${BuildConfig.VERSION_CODE})")
                pw.println("Timestamp: $ts | Thread: ${thread.name}")
                throwable.printStackTrace(pw)
                pw.flush()
                crashLogFile(this).writeText(sw.toString())
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    suspend fun awaitInitialPreferences(timeoutMs: Long = 150L): UserPreferences? =
        cachedInitialPreferences ?: withTimeoutOrNull(timeoutMs) {
            initialPreferencesDeferred.await()
        }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.12)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(40L * 1024L * 1024L)
                    .build()
            }
            .allowRgb565(true)
            .bitmapConfig(Bitmap.Config.RGB_565)
            .respectCacheHeaders(false)
            .build()

    companion object {
        fun crashLogFile(context: Context): File = File(context.filesDir, "last_crash.txt")

        fun readLastCrashLog(context: Context): String =
            runCatching {
                val file = crashLogFile(context)
                if (file.exists()) file.readText() else "Nenhum crash registrado."
            }.getOrDefault("Nenhum crash registrado.")
    }
}
