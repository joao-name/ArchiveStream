package com.archivestream.tv.domain.repository

import com.archivestream.tv.domain.model.AppReleaseInfo

interface AppUpdateRepository {
    suspend fun fetchLatestRelease(): Result<AppReleaseInfo?>
}
