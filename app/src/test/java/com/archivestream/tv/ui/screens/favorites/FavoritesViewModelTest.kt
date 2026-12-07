package com.archivestream.tv.ui.screens.favorites

import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `combines favorite collections local room favorites and public fav-username items`() = runTest {
        val localFlow = MutableStateFlow(
            listOf(
                ArchiveMediaSummary(
                    identifier = "charade_1963",
                    title = "Charade",
                    year = "1963",
                    cleanSynopsis = "Suspense comedy",
                    primaryCollection = "FEATURE FILMS",
                    thumbnailUrl = "https://archive.org/services/img/charade_1963"
                )
            )
        )
        val favColFlow = MutableStateFlow(
            listOf(
                FavoriteCollection(
                    collectionId = "vhsvault",
                    title = "The VHS Vault",
                    description = "VHS",
                    thumbnailUrl = "https://archive.org/services/img/vhsvault",
                    showOnHome = true
                )
            )
        )
        val prefsFlow = MutableStateFlow(
            UserPreferences(iaUsername = "archive_fan")
        )

        val fakeFavoritesRepo = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = localFlow
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(true)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(
                username: String,
                page: Int,
                rows: Int
            ): Result<List<ArchiveMediaSummary>> = Result.success(
                listOf(
                    ArchiveMediaSummary(
                        identifier = "his_girl_friday",
                        title = "His Girl Friday",
                        year = "1940",
                        cleanSynopsis = "Comedy",
                        primaryCollection = "@$username",
                        thumbnailUrl = "https://archive.org/services/img/his_girl_friday"
                    )
                )
            )
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = favColFlow
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = favColFlow
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(true)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }

        val fakePrefsRepo = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
        }

        val vm = FavoritesViewModel(fakeFavoritesRepo, fakePrefsRepo)
        assertEquals(1, vm.uiState.value.favoriteCollections.size)
        assertEquals(1, vm.uiState.value.localFavorites.size)
        assertEquals("archive_fan", vm.uiState.value.iaUsername)
        assertEquals("his_girl_friday", vm.uiState.value.publicIaFavorites.first().identifier)
    }
}
