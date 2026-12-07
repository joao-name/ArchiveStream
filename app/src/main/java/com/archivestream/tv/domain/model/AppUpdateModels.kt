package com.archivestream.tv.domain.model

data class AppReleaseInfo(
    val versionName: String,
    val tagName: String,
    val htmlUrl: String,
    val publishedAt: String?,
    val releaseNotes: String?,
    val apkDownloadUrl: String? = null,
    val apkFileName: String? = null,
    val apkSizeBytes: Long? = null
)

enum class AppUpdateErrorReason {
    NETWORK,
    RATE_LIMITED,
    UNKNOWN
}

sealed interface ApkDownloadEvent {
    data class Progress(val bytesDownloaded: Long, val totalBytes: Long) : ApkDownloadEvent
    data class Completed(val apkPath: String) : ApkDownloadEvent
    data class Failed(val reason: AppUpdateErrorReason) : ApkDownloadEvent
}

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data class UpToDate(val currentVersion: String) : AppUpdateState
    data class UpdateAvailable(val currentVersion: String, val latest: AppReleaseInfo) : AppUpdateState
    data class Downloading(
        val latest: AppReleaseInfo,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : AppUpdateState
    data class PermissionRequired(val latest: AppReleaseInfo, val apkPath: String) : AppUpdateState
    data class ReadyToInstall(val latest: AppReleaseInfo, val apkPath: String) : AppUpdateState
    data class DownloadError(val latest: AppReleaseInfo, val reason: AppUpdateErrorReason) : AppUpdateState
    data class NoReleasePublished(val currentVersion: String) : AppUpdateState
    data class Error(val reason: AppUpdateErrorReason) : AppUpdateState
}

fun normalizeSemanticVersion(raw: String): List<Int>? {
    val cleaned = raw.trim()
        .removePrefix("v")
        .removePrefix("V")
        .substringBefore('-')
        .substringBefore('+')
        .trim()
    if (cleaned.isEmpty()) return null
    val parts = cleaned.split('.').take(4)
    val numbers = parts.map { it.toIntOrNull() ?: return null }
    return if (numbers.isEmpty()) null else numbers
}

fun isNewerSemanticVersion(current: String, latest: String): Boolean {
    val currentParts = normalizeSemanticVersion(current) ?: return false
    val latestParts = normalizeSemanticVersion(latest) ?: return false
    val maxLen = maxOf(currentParts.size, latestParts.size)
    for (index in 0 until maxLen) {
        val currentSeg = currentParts.getOrElse(index) { 0 }
        val latestSeg = latestParts.getOrElse(index) { 0 }
        if (latestSeg != currentSeg) return latestSeg > currentSeg
    }
    return false
}
