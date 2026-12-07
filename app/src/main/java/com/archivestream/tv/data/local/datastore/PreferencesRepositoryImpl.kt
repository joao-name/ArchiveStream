package com.archivestream.tv.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.domain.util.activeAppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.archivePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "archivestream_preferences"
)

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    override val userPreferences: Flow<UserPreferences> =
        context.archivePreferencesDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences()) else throw exception
            }
            .map { prefs ->
                val resolvedLanguage = AppLanguage.fromKey(prefs[KEY_APP_LANGUAGE])
                activeAppLanguage = resolvedLanguage
                UserPreferences(
                    preferredQuality = PlaybackQuality.fromKey(prefs[KEY_QUALITY]),
                    preferredSubtitle = SubtitlePreference.fromCode(prefs[KEY_SUBTITLE_LANG]),
                    iaUsername = prefs[KEY_IA_USERNAME].orEmpty(),
                    hiddenHomeCollectionIds = prefs[KEY_HIDDEN_HOME_COLLECTIONS].orEmpty(),
                    appTheme = AppTheme.fromKey(prefs[KEY_APP_THEME]),
                    scanlineMode = ScanlineMode.fromKey(prefs[KEY_SCANLINE_MODE]),
                    scanlineIntensity = RetroFilterIntensity.fromKey(prefs[KEY_SCANLINE_INTENSITY]),
                    gpuRetroFiltersEnabled = prefs[KEY_GPU_RETRO_FILTERS_ENABLED] ?: false,
                    homeRailOrder = prefs[KEY_HOME_RAIL_ORDER]
                        .orEmpty()
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() },
                    retroVolumeOsdEnabled = prefs[KEY_RETRO_VOLUME_OSD] ?: false,
                    showLocalFavoritesOnHome = prefs[KEY_SHOW_LOCAL_FAVORITES_ON_HOME] ?: true,
                    showPublicFavoritesOnHome = prefs[KEY_SHOW_PUBLIC_FAVORITES_ON_HOME] ?: true,
                    autoPlayNextEnabled = prefs[KEY_AUTO_PLAY_NEXT] ?: true,
                    playerClockEnabled = prefs[KEY_PLAYER_CLOCK_ENABLED] ?: true,
                    splashStyle = SplashStyle.fromKey(prefs[KEY_SPLASH_STYLE]),
                    appLanguage = resolvedLanguage
                )
            }

    override suspend fun setPreferredQuality(quality: PlaybackQuality) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_QUALITY] = quality.storageKey
        }
    }

    override suspend fun setPreferredSubtitle(preference: SubtitlePreference) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SUBTITLE_LANG] = preference.code
        }
    }

    override suspend fun setIaUsername(rawUsername: String) {
        val clean = ArchiveMetadataSanitizer.normalizeUsername(rawUsername)
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_IA_USERNAME] = clean
        }
    }

    override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) {
        val cleanId = collectionId.trim()
        if (cleanId.isEmpty()) return
        context.archivePreferencesDataStore.edit { prefs ->
            val current = prefs[KEY_HIDDEN_HOME_COLLECTIONS].orEmpty().toMutableSet()
            if (visible) {
                current.remove(cleanId)
            } else {
                current.add(cleanId)
            }
            prefs[KEY_HIDDEN_HOME_COLLECTIONS] = current
        }
    }

    override suspend fun setAppTheme(theme: AppTheme) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_APP_THEME] = theme.storageKey
        }
    }

    override suspend fun setScanlineMode(mode: ScanlineMode) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SCANLINE_MODE] = mode.storageKey
        }
    }

    override suspend fun setScanlineIntensity(intensity: RetroFilterIntensity) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SCANLINE_INTENSITY] = intensity.storageKey
        }
    }

    override suspend fun setGpuRetroFiltersEnabled(enabled: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_GPU_RETRO_FILTERS_ENABLED] = enabled
        }
    }

    override suspend fun setHomeRailOrder(orderedKeys: List<String>) {
        val clean = orderedKeys.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_HOME_RAIL_ORDER] = clean.joinToString(",")
        }
    }

    override suspend fun setRetroVolumeOsdEnabled(enabled: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_RETRO_VOLUME_OSD] = enabled
        }
    }

    override suspend fun setShowLocalFavoritesOnHome(visible: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SHOW_LOCAL_FAVORITES_ON_HOME] = visible
        }
    }

    override suspend fun setShowPublicFavoritesOnHome(visible: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SHOW_PUBLIC_FAVORITES_ON_HOME] = visible
        }
    }

    override suspend fun setAutoPlayNextEnabled(enabled: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_AUTO_PLAY_NEXT] = enabled
        }
    }

    override suspend fun setPlayerClockEnabled(enabled: Boolean) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_PLAYER_CLOCK_ENABLED] = enabled
        }
    }

    override suspend fun setSplashStyle(style: SplashStyle) {
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_SPLASH_STYLE] = style.storageKey
        }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        activeAppLanguage = language
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = language.storageKey
        }
    }

    override suspend fun replaceAllPreferences(preferences: UserPreferences) {
        val cleanUsername = ArchiveMetadataSanitizer.normalizeUsername(preferences.iaUsername)
        val cleanHidden = preferences.hiddenHomeCollectionIds
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        val cleanOrder = preferences.homeRailOrder
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        context.archivePreferencesDataStore.edit { prefs ->
            prefs[KEY_QUALITY] = preferences.preferredQuality.storageKey
            prefs[KEY_SUBTITLE_LANG] = preferences.preferredSubtitle.code
            prefs[KEY_IA_USERNAME] = cleanUsername
            prefs[KEY_HIDDEN_HOME_COLLECTIONS] = cleanHidden
            prefs[KEY_APP_THEME] = preferences.appTheme.storageKey
            prefs[KEY_SCANLINE_MODE] = preferences.scanlineMode.storageKey
            prefs[KEY_SCANLINE_INTENSITY] = preferences.scanlineIntensity.storageKey
            prefs[KEY_GPU_RETRO_FILTERS_ENABLED] = preferences.gpuRetroFiltersEnabled
            prefs[KEY_HOME_RAIL_ORDER] = cleanOrder.joinToString(",")
            prefs[KEY_RETRO_VOLUME_OSD] = preferences.retroVolumeOsdEnabled
            prefs[KEY_SHOW_LOCAL_FAVORITES_ON_HOME] = preferences.showLocalFavoritesOnHome
            prefs[KEY_SHOW_PUBLIC_FAVORITES_ON_HOME] = preferences.showPublicFavoritesOnHome
            prefs[KEY_AUTO_PLAY_NEXT] = preferences.autoPlayNextEnabled
            prefs[KEY_PLAYER_CLOCK_ENABLED] = preferences.playerClockEnabled
            prefs[KEY_SPLASH_STYLE] = preferences.splashStyle.storageKey
            prefs[KEY_APP_LANGUAGE] = preferences.appLanguage.storageKey
        }
        activeAppLanguage = preferences.appLanguage
    }

    private companion object {
        val KEY_QUALITY = stringPreferencesKey("preferred_quality")
        val KEY_SUBTITLE_LANG = stringPreferencesKey("preferred_subtitle_lang")
        val KEY_IA_USERNAME = stringPreferencesKey("ia_username")
        val KEY_HIDDEN_HOME_COLLECTIONS = stringSetPreferencesKey("hidden_home_collections")
        val KEY_APP_THEME = stringPreferencesKey("app_theme")
        val KEY_SCANLINE_MODE = stringPreferencesKey("scanline_mode")
        val KEY_SCANLINE_INTENSITY = stringPreferencesKey("scanline_intensity")
        val KEY_GPU_RETRO_FILTERS_ENABLED = booleanPreferencesKey("gpu_retro_filters_enabled")
        val KEY_HOME_RAIL_ORDER = stringPreferencesKey("home_rail_order")
        val KEY_RETRO_VOLUME_OSD = booleanPreferencesKey("retro_volume_osd_enabled")
        val KEY_SHOW_LOCAL_FAVORITES_ON_HOME = booleanPreferencesKey("show_local_favorites_on_home")
        val KEY_SHOW_PUBLIC_FAVORITES_ON_HOME = booleanPreferencesKey("show_public_favorites_on_home")
        val KEY_AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next_enabled")
        val KEY_PLAYER_CLOCK_ENABLED = booleanPreferencesKey("player_clock_enabled")
        val KEY_SPLASH_STYLE = stringPreferencesKey("splash_style")
        val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
    }
}
