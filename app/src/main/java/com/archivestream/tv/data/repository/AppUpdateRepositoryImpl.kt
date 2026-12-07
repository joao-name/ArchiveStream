package com.archivestream.tv.data.repository

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.data.remote.GitHubLatestReleaseDto
import com.archivestream.tv.data.remote.GitHubReleaseAssetDto
import com.archivestream.tv.data.remote.GitHubReleaseService
import com.archivestream.tv.domain.model.ApkDownloadEvent
import com.archivestream.tv.domain.model.AppProjectLinks
import com.archivestream.tv.domain.model.AppReleaseInfo
import com.archivestream.tv.domain.model.AppUpdateErrorReason
import com.archivestream.tv.domain.repository.AppUpdateRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import retrofit2.Response

class GitHubRateLimitException : Exception("GitHub API rate limit exceeded")

class AppUpdateRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gitHubReleaseService: GitHubReleaseService,
    private val okHttpClient: OkHttpClient
) : AppUpdateRepository {

    override suspend fun fetchLatestRelease(): Result<AppReleaseInfo?> {
        return try {
            val response = gitHubReleaseService.getLatestRelease(
                owner = AppProjectLinks.GITHUB_OWNER,
                repo = AppProjectLinks.GITHUB_REPO
            )
            Result.success(parseReleaseResponse(response))
        } catch (ce: CancellationException) {
            throw ce
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override fun downloadReleaseApk(release: AppReleaseInfo): Flow<ApkDownloadEvent> = flow {
        val downloadUrl = release.apkDownloadUrl
        if (downloadUrl.isNullOrBlank()) {
            emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.UNKNOWN))
            return@flow
        }

        val updatesDir = ensureUpdatesDir()
        clearDirectoryContents(updatesDir)
        val tmpFile = File(updatesDir, TMP_APK_FILE_NAME)
        val targetFile = File(updatesDir, FINAL_APK_FILE_NAME)

        try {
            val request = Request.Builder().url(downloadUrl).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    emit(ApkDownloadEvent.Failed(mapHttpError(response.code)))
                    return@flow
                }
                val body = response.body
                if (body == null) {
                    emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.UNKNOWN))
                    return@flow
                }
                val expectedTotal = body.contentLength().takeIf { it > 0L }
                    ?: release.apkSizeBytes?.takeIf { it > 0L }
                    ?: -1L
                streamBodyToFile(body, tmpFile, expectedTotal) { downloaded, total ->
                    emit(ApkDownloadEvent.Progress(downloaded, total))
                }
            }

            if (!isValidDownloadedApk(tmpFile) || !tmpFile.renameTo(targetFile)) {
                tmpFile.delete()
                emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.UNKNOWN))
                return@flow
            }
            emit(ApkDownloadEvent.Completed(targetFile.absolutePath))
        } catch (ce: CancellationException) {
            tmpFile.delete()
            throw ce
        } catch (_: IOException) {
            tmpFile.delete()
            emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.NETWORK))
        } catch (_: Exception) {
            tmpFile.delete()
            emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.UNKNOWN))
        }
    }.flowOn(Dispatchers.IO)

    override fun clearCachedUpdates() {
        val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME)
        if (updatesDir.exists()) {
            clearDirectoryContents(updatesDir)
        }
    }

    private suspend fun streamBodyToFile(
        body: ResponseBody,
        destination: File,
        totalBytes: Long,
        onProgress: suspend (Long, Long) -> Unit
    ) {
        val buffer = ByteArray(STREAM_BUFFER_SIZE)
        var downloaded = 0L
        var lastEmitAtMs = 0L

        onProgress(0L, totalBytes)
        body.byteStream().use { input ->
            destination.outputStream().use { output ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    downloaded += read
                    val now = System.currentTimeMillis()
                    if (now - lastEmitAtMs >= PROGRESS_EMIT_INTERVAL_MS) {
                        lastEmitAtMs = now
                        onProgress(downloaded, totalBytes)
                    }
                }
                output.flush()
            }
        }
        onProgress(downloaded, totalBytes.takeIf { it > 0L } ?: downloaded)
    }

    private fun isValidDownloadedApk(file: File): Boolean {
        if (!file.exists() || file.length() < MIN_APK_BYTES) return false
        if (!hasZipMagicBytes(file)) return false
        val pkgInfo = readPackageArchiveInfo(file) ?: return true
        return pkgInfo.packageName == BuildConfig.APPLICATION_ID
    }

    private fun hasZipMagicBytes(file: File): Boolean {
        val header = ByteArray(2)
        val read = file.inputStream().use { it.read(header) }
        return read == 2 && header[0] == ZIP_MAGIC_0 && header[1] == ZIP_MAGIC_1
    }

    @Suppress("DEPRECATION")
    private fun readPackageArchiveInfo(file: File): PackageInfo? {
        val pm = context.packageManager ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(0))
        } else {
            pm.getPackageArchiveInfo(file.absolutePath, 0)
        }
    }

    private fun ensureUpdatesDir(): File =
        File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }

    private fun clearDirectoryContents(dir: File) {
        dir.listFiles()?.forEach { it.delete() }
    }

    private fun mapHttpError(code: Int): AppUpdateErrorReason = when (code) {
        HTTP_FORBIDDEN, HTTP_TOO_MANY_REQUESTS -> AppUpdateErrorReason.RATE_LIMITED
        else -> AppUpdateErrorReason.UNKNOWN
    }

    private fun parseReleaseResponse(response: Response<GitHubLatestReleaseDto>): AppReleaseInfo? {
        if (response.code() == HTTP_NOT_FOUND) return null
        if (response.code() == HTTP_FORBIDDEN || response.code() == HTTP_TOO_MANY_REQUESTS) {
            throw GitHubRateLimitException()
        }
        if (!response.isSuccessful) {
            throw IllegalStateException("GitHub API HTTP ${response.code()}")
        }
        val dto = response.body() ?: return null
        if (dto.draft || dto.prerelease || dto.tagName.isBlank()) return null

        val apkAsset = selectApkAsset(dto.assets)
        return AppReleaseInfo(
            versionName = dto.tagName.trim().removePrefix("v").removePrefix("V"),
            tagName = dto.tagName.trim(),
            htmlUrl = dto.htmlUrl.ifBlank { AppProjectLinks.GITHUB_RELEASES_URL },
            publishedAt = dto.publishedAt,
            releaseNotes = sanitizeReleaseNotes(dto.body),
            apkDownloadUrl = apkAsset?.browserDownloadUrl?.takeIf { it.isNotBlank() },
            apkFileName = apkAsset?.name?.takeIf { it.isNotBlank() },
            apkSizeBytes = apkAsset?.size?.takeIf { it > 0L }
        )
    }

    private fun selectApkAsset(assets: List<GitHubReleaseAssetDto>): GitHubReleaseAssetDto? {
        val candidates = assets.filter { asset ->
            val validState = asset.state.isBlank() || asset.state.equals("uploaded", ignoreCase = true)
            validState &&
                asset.name.endsWith(".apk", ignoreCase = true) &&
                asset.browserDownloadUrl.isNotBlank()
        }
        if (candidates.isEmpty()) return null
        val preferredSuffix = if (BuildConfig.DEBUG) "debug" else "release"
        return candidates.firstOrNull { it.name.contains(preferredSuffix, ignoreCase = true) }
            ?: candidates.first()
    }

    private fun sanitizeReleaseNotes(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        val normalized = rawBody
            .replace(MARKDOWN_SYNTAX_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
        if (normalized.isEmpty()) return null
        return if (normalized.length > MAX_NOTES_LENGTH) {
            normalized.take(MAX_NOTES_LENGTH - 1).trimEnd() + "…"
        } else {
            normalized
        }
    }

    companion object {
        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val MAX_NOTES_LENGTH = 220
        private const val UPDATES_DIR_NAME = "updates"
        private const val TMP_APK_FILE_NAME = "ArchiveStream-update.apk.tmp"
        private const val FINAL_APK_FILE_NAME = "ArchiveStream-update.apk"
        private const val STREAM_BUFFER_SIZE = 8 * 1024
        private const val PROGRESS_EMIT_INTERVAL_MS = 100L
        private const val MIN_APK_BYTES = 16L
        private const val ZIP_MAGIC_0 = 0x50.toByte() // 'P'
        private const val ZIP_MAGIC_1 = 0x4B.toByte() // 'K'
        private val MARKDOWN_SYNTAX_REGEX = Regex("[#*`>_~\\[\\]]+")
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
