package com.archivestream.tv.domain.repository

import com.archivestream.tv.domain.model.ApkDownloadEvent
import com.archivestream.tv.domain.model.AppReleaseInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

interface AppUpdateRepository {
    suspend fun fetchLatestRelease(): Result<AppReleaseInfo?>
    fun downloadReleaseApk(release: AppReleaseInfo): Flow<ApkDownloadEvent> = emptyFlow()
    fun clearCachedUpdates() {}
}
