package com.archivestream.tv.data.repository

import com.archivestream.tv.data.remote.GitHubLatestReleaseDto
import com.archivestream.tv.data.remote.GitHubReleaseService
import com.archivestream.tv.domain.model.AppProjectLinks
import com.archivestream.tv.domain.model.AppReleaseInfo
import com.archivestream.tv.domain.repository.AppUpdateRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import retrofit2.Response

class GitHubRateLimitException : Exception("GitHub API rate limit exceeded")

class AppUpdateRepositoryImpl @Inject constructor(
    private val gitHubReleaseService: GitHubReleaseService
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
        return AppReleaseInfo(
            versionName = dto.tagName.trim().removePrefix("v").removePrefix("V"),
            tagName = dto.tagName.trim(),
            htmlUrl = dto.htmlUrl.ifBlank { AppProjectLinks.GITHUB_RELEASES_URL },
            publishedAt = dto.publishedAt,
            releaseNotes = sanitizeReleaseNotes(dto.body)
        )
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
        private val MARKDOWN_SYNTAX_REGEX = Regex("[#*`>_~\\[\\]]+")
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
