package com.archivestream.tv.data.repository

import android.content.ContextWrapper
import android.content.pm.PackageManager
import com.archivestream.tv.data.remote.GitHubReleaseService
import com.archivestream.tv.domain.model.ApkDownloadEvent
import com.archivestream.tv.domain.model.AppReleaseInfo
import com.archivestream.tv.domain.model.AppUpdateErrorReason
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

class AppUpdateRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var tempCacheDir: File
    private lateinit var repository: AppUpdateRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        tempCacheDir = Files.createTempDirectory("archivestream_update_test").toFile()

        val fakeContext = object : ContextWrapper(null) {
            override fun getCacheDir(): File = tempCacheDir
            override fun getPackageManager(): PackageManager? = null
        }
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            explicitNulls = false
        }
        val client = OkHttpClient.Builder().build()
        val service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GitHubReleaseService::class.java)

        repository = AppUpdateRepositoryImpl(
            context = fakeContext,
            gitHubReleaseService = service,
            okHttpClient = client
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
        tempCacheDir.deleteRecursively()
    }

    @Test
    fun `fetchLatestRelease extracts apk asset metadata when present`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "tag_name": "v6.1.0",
                      "html_url": "https://github.com/joao-name/ArchiveStream/releases/tag/v6.1.0",
                      "published_at": "2026-12-07T18:00:00Z",
                      "body": "## Highlights\n- In-app updater",
                      "draft": false,
                      "prerelease": false,
                      "assets": [
                        {
                          "name": "checksums.txt",
                          "browser_download_url": "https://example.com/checksums.txt",
                          "content_type": "text/plain",
                          "size": 128,
                          "state": "uploaded"
                        },
                        {
                          "name": "ArchiveStream-v6.1.0-c63-release.apk",
                          "browser_download_url": "https://example.com/ArchiveStream-v6.1.0-c63-release.apk",
                          "content_type": "application/vnd.android.package-archive",
                          "size": 24500000,
                          "state": "uploaded"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val release = repository.fetchLatestRelease().getOrThrow()
        assertNotNull(release)
        assertEquals("6.1.0", release!!.versionName)
        assertEquals("ArchiveStream-v6.1.0-c63-release.apk", release.apkFileName)
        assertEquals(
            "https://example.com/ArchiveStream-v6.1.0-c63-release.apk",
            release.apkDownloadUrl
        )
        assertEquals(24500000L, release.apkSizeBytes)
    }

    @Test
    fun `downloadReleaseApk streams valid zip-header apk and emits Completed`() = runTest {
        val fakeApkBytes = ByteArray(64) { 0x01 }
        fakeApkBytes[0] = 0x50 // 'P'
        fakeApkBytes[1] = 0x4B // 'K'
        val buffer = Buffer().write(fakeApkBytes)
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(buffer)
        )

        val release = AppReleaseInfo(
            versionName = "6.1.0",
            tagName = "v6.1.0",
            htmlUrl = "https://github.com/joao-name/ArchiveStream/releases/tag/v6.1.0",
            publishedAt = null,
            releaseNotes = null,
            apkDownloadUrl = server.url("/ArchiveStream-v6.1.0-c63-release.apk").toString(),
            apkFileName = "ArchiveStream-v6.1.0-c63-release.apk",
            apkSizeBytes = fakeApkBytes.size.toLong()
        )

        val events = repository.downloadReleaseApk(release).toList()
        val completed = events.last() as ApkDownloadEvent.Completed
        val downloadedFile = File(completed.apkPath)
        assertTrue(downloadedFile.exists())
        assertEquals(fakeApkBytes.size.toLong(), downloadedFile.length())
        assertFalse(File(downloadedFile.parentFile, "ArchiveStream-update.apk.tmp").exists())
    }

    @Test
    fun `downloadReleaseApk fails cleanly on invalid non-apk payload`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("<html>Not an APK</html>")
        )

        val release = AppReleaseInfo(
            versionName = "6.1.0",
            tagName = "v6.1.0",
            htmlUrl = "https://github.com/joao-name/ArchiveStream/releases/tag/v6.1.0",
            publishedAt = null,
            releaseNotes = null,
            apkDownloadUrl = server.url("/broken.apk").toString(),
            apkFileName = "broken.apk",
            apkSizeBytes = 23L
        )

        val events = repository.downloadReleaseApk(release).toList()
        assertEquals(
            ApkDownloadEvent.Failed(AppUpdateErrorReason.UNKNOWN),
            events.last()
        )
    }
}
