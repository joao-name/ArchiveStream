> 🇺🇸 **English** | 🇧🇷 [Português (histórico completo)](../../CHANGELOG.md)

# Changelog

Notable changes to **ArchiveStream (Android TV / Google TV)** are documented here following [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [6.2.0] - 2026-12-19

### Added
- **Public archive.org lists as Home rails (`UserListsRepository`, `HomeViewModel`, `SettingsHomeTab`):**
  - Reads the configured account's public lists from `services/users/@{username}/lists` and shows each one as an `IA · LIST` rail, in the list's archive.org order, paged 20 items at a time.
  - Items are resolved in one `advancedsearch.php` call per page (`identifier:(...)`); removed or non-playable items (texts, images) are skipped.
  - Each list can be hidden from Home and reordered in Settings › Home.
- **ArchTV fork:** `applicationId` `com.theinfamousfx.archtv` (installs next to ArchiveStream), app name `ArchTV`, updater pointed at `theinfamousfx/ArchTV`, and a GitHub Actions workflow that runs the unit tests and builds the debug APK.

---

## [6.1.0] - 2026-12-07

### Added
- **In-App Updates via GitHub Releases (`AppUpdateRepositoryImpl`, `SettingsViewModel`, `SettingsAboutTab`, `ApkInstaller`):**
  - Added `assets` parsing to `GitHubReleaseService` and automatic `.apk` asset selection from the latest GitHub Release.
  - Added streaming APK download to internal cache (`cacheDir/updates/`) with real-time progress bar, cancellation, basic package integrity verification, and temporary file cleanup.
  - Declared `REQUEST_INSTALL_PACKAGES` and `FileProvider` (`@xml/file_paths`) to guide the user through Android TV's unknown-app-sources permission and launch the native system installer (`ACTION_VIEW`), keeping the QR Code as a fallback.
- **Dedicated Release Signing (`app/build.gradle.kts`, `keystore.properties.example`):**
  - Configured `signingConfigs.release` via `keystore.properties` (or `KEYSTORE_*` environment variables) outside Git and updated `exportVersionedApk` to output `ArchiveStream-v{version}-c{code}-release.apk` when release signing is configured.
- **Unit Tests:**
  - Added `AppUpdateRepositoryImplTest` (with `MockWebServer`) and expanded `SettingsViewModelTest` covering download progress, cancellation, permission flow, and install error handling.

---

## [6.0.0] - 2026-12-07

### Added
- **Settings `About` Tab & On-Demand Update Checker (`SettingsAboutTab`, `SettingsViewModel`, `AppUpdateRepositoryImpl`, `GitHubReleaseService`):**
  - Added a 5th **`About`** tab (`SettingsTab.ABOUT`) showing installed version/build, **MIT** license badge, and on-demand update checking via the public **GitHub Releases API** (`repos/joao-name/ArchiveStream/releases/latest`) with states for up-to-date, new release available, no release published yet, and network/rate-limit errors.
  - Added local **QR Codes** (`QrCodeGenerator`) for the GitHub repository (`github.com/joao-name/ArchiveStream`) and direct **Internet Archive** donations (`archive.org/donate`).
  - Included community project notes, AI transparency summary, explicit legal disclaimers (no media ownership, no monetization, no donations accepted), and full credits for libraries, SIL OFL fonts, and tools/skills.
- **MIT License, `.gitattributes` & Unix `gradlew` Wrapper:**
  - Added root `LICENSE` (**MIT License**), `.gitattributes` keeping `LF` line endings on `gradlew`, and the Unix `gradlew` script for Linux/macOS builds.

### Changed
- **Open-Source Audit & Portable Build Configuration:**
  - Untracked historical debug APKs (`releases/apks/`), internal drafts (`.docs/`, `PRODUCT.md`), and local agent folders (`.agent/`, `.agents/`, `.impeccable/`), moving APK distribution to **GitHub Releases**.
  - Removed the hardcoded Windows `org.gradle.java.home` path from `gradle.properties` and made the non-ASCII path workaround in `build.gradle.kts` environment-driven (`PUBLIC` / `java.io.tmpdir`).
  - Updated `OkHttpClient` `User-Agent` in `AppModule` to use `BuildConfig.VERSION_NAME` and enhanced `SettingsTabButtonContent` with `ScrollingText` so all 5 tabs fit cleanly across all 30 themes in EN and PT-BR.
- **Bilingual Documentation & Landing Page:**
  - Rewrote `README.md` (EN) and `README.pt-BR.md` (PT-BR) with *About the Project*, *New User Guide — How to Personalize Your Experience*, ownership & Internet Archive donation disclaimers, *AI Transparency*, full credits, and public-only doc links.
  - Synchronized `docs/index.html`, `docs/scripts/data.js`, `APRESENTACAO.md`, `docs/en/PRESENTATION.md`, `DESIGN.md`, `docs/en/DESIGN.md`, and `AGENTS.md` to `v6.0.0`.

---

## [5.9.0] - 2026-12-07

### Changed
- **Expanded Curated Home Catalog (14 Curated Sections):**
  - Replaced the previous 9 curated sections with the new 14-collection lineup in exact order: `vhsvault`, `dvdtray`, `musictelevision`, `anime`, `saturdaymorningcartoons`, `classic_tv_1990s`, `classic_tv_1980s`, `vhskids`, `anime_miscellaneous`, `vhsmovies`, `musicvideobin`, `additional_collections_video`, `classic_cartoons`, and `etree` (`HomeViewModel`, `LocalizedCatalogStrings`, `strings.xml`, `values-pt/strings.xml`).
  - Updated the 2 collection-based **Quick explore** shortcuts on the empty Search screen (`saturdaymorningcartoons` and `dvdtray`) in `SearchScreen` and EN/PT string resources.
- **Tests, Documentation & Landing Page:**
  - Updated unit tests in `HomeViewModelTest` and `SearchViewModelTest`, including an explicit test verifying the exact 14-collection order.
  - Synchronized `README.md`, `README.pt-BR.md`, `APRESENTACAO.md`, `docs/en/PRESENTATION.md`, `PRODUCT.md`, `.docs/interfaces.md`, and the landing page (`docs/index.html`, `docs/scripts/data.js`, `docs/styles/layout.css`).

---

## [5.8.2] - 2026-12-07

### Fixed & Changed
- **Media3 GPU Pipeline Initialization Before `prepare()` (`PlayerScreen`, `PlayerViewModel`, `RetroVideoGlEffect`, `RetroFragmentShaders`):**
  - Moved `exoPlayer.setVideoEffects(listOf(retroGlEffect))` strictly before `exoPlayer.setMediaItem(...)` and `exoPlayer.prepare()` so `MediaCodecVideoRenderer` initializes its `VideoSink` reliably whenever **Advanced visual effects (Experimental)** is enabled, keeping passthrough when a lightweight mode is chosen.
  - Pre-compiled mode `0` on init, disabled `GL_BLEND` in `drawFrame`, dispatched fallback errors onto the main thread with diagnostic logging, and boosted visual contrast/chroma separation in `Arcade CRT`, `VHS Tape`, and `70s Film`.
- **Deduplicated Filter Names & Badges (`ArchiveModels`, `strings.xml`, `values-pt/strings.xml`):**
  - Renamed the 3 lightweight scanlines and 90s CRT mode to remove duplicate `480i` labels: **`Scanlines · Bold (240p)`** (`SL 240p`), **`Scanlines · Fine`** (`SL FINE`), **`Scanlines · RGB Grid`** (`SL RGB`), **`Living Room CRT · 90s`** (`CRT 90s`), **`RF Signal · VHF Antenna`**, **`Green Monitor · P39`**, and **`70s Film · Color`**, while keeping full backward compatibility with legacy storage keys.

---

## [5.8.1] - 2026-12-07

### Changed & Fixed
- **Player CRT Filter Menu (`PlayerOsdBanner`, `PlayerScreen`, `ArchiveModels`):**
  - Removed the inline descriptions from the player’s `CRT` quick menu for a cleaner, more compact list during playback.
  - Replaced the top intensity bar with direct **◀ / ▶** D-Pad intensity stepping on the focused filter (with a theme-matched footer showing the active intensity so users can preview intensity without scrolling past other filters).
- **Theme Typography & Visual Identity Rule (`Type.kt`, `RetroFilterPreviewCard`, `AGENTS.md`):**
  - Added the `labelSmall` typography token in `Type.kt` so small labels always inherit the active theme font family instead of falling back to the system default.
  - Added a mandatory rule in `AGENTS.md` requiring all new features and UI components to strictly follow the Design System and adapt to all 30 themes.

---

## [5.8.0] - 2026-12-06

### Added
- **3 New Pixel-Perfect Scanlines (Zero GPU) & Consolidated 13-Mode Retro Filter Catalog:**
  - Added 3 crisp integer-pixel scanline filters at the top of the catalog with zero impact on playback smoothness: **`Scanlines 240p · Pixel-Perfect`** (`240p PX`), **`Scanlines 480i · Clean`** (`480i PX`), and **`RGB Grille · Pixel-Perfect`** (`RGB PX`), alongside **`Off`** and 9 distinct retro looks (**`Tube TV · 480i`**, **`Arcade CRT · 80s`**, **`VHS Tape · Analog`**, **`RF Signal · Antenna`**, **`Green Phosphor · P39`**, **`Amber Monitor · P3`**, **`16mm Cinema · B&W`**, **`70s Color Film`**, and **`Studio PVM · Trinitube`**), with automatic migration of legacy keys in `DataStore` and `.json` backups.
- **3-Level Intensity, In-Player Live Preview, SMPTE Preview & TV/VCR OSD Stamp:**
  - Added **`Subtle` / `Normal` / `Strong`** intensity selector in both the player `CRT` menu and **Settings → Appearance & Themes**, D-Pad **Live Preview**, an interactive **SMPTE** mini monitor preview in Settings, and a classic **TV/VCR OSD stamp** + quick tuning flash when starting or switching videos with a retro filter active.
- **Advanced Visual Effects (Experimental) via `media3-effect` (`RetroVideoGlEffect`):**
  - Added the **`Advanced visual effects (Experimental)`** toggle in **Settings → Appearance & Themes** (off by default) backed by per-mode `mediump` GPU shaders, double-buffering, `720p` internal shader cap, and automatic fallback to the lightweight static overlay.

---

## [5.7.2] - 2026-12-06

### Changed
- **Parody Renames for Themes, Firmware Badges, CRT Filters & Search Placeholder (`ArchiveModels`, `strings.xml`, `values-pt/strings.xml`):**
  - Replaced trademarked theme and badge names with parodies while preserving internal `storageKey` values and `.json` backup compatibility: *Nuvem Brasil 2000*, *DiretoTV HD 2008*, *DirSat PPV Indigo 2001* (`DIRETOTV PPV • 2001`), *TeeVoo Classic 2001* (`TEVO DVR • 2001`), *TeeVoo Steel 2001* (`TEVO GUIDE • 2001`), *ARC Jade 2004* (`ARC GUIDE • 2004`), *PeekVue Guide 90s* (`CUEVUE GUIDE • 24H`), *SurfTV / Plate 2000* (`TEIATV PLUS • 2000`), *PenultimateTV Slate 2002* (`PENULTIMATV • 2002`), *Tube Guide Silver 2006* (`TUBE GUIDE • 2006`), *Doors 95* (`SHELL95 • 4.0`), *Pear OS Hydro* (`PERA OS • 10.2`), *VMP 9/10* (`VMP 10 • DIGITAL MEDIA`), and *VMP Classic* (`VMP CLASSIC • v6.4.9`), plus firmware badges `TELETEXT P100 • ZEEFAX`, `RUBI-BOX DIGITAL v6.0`, and `PPV CINEMA • SURROUND 5.1`.
  - Updated CRT filter strings (`Studio PVM · Trinitube`, `Warm 70s celluloid color grade + fine grain`, and brand-free CRT picture tube loading message) and search creator hint (`e.g. Chaplin`).
- **Reorganized 30 Themes into 4 Balanced Families (`AppThemeGroup`, `SettingsComponents`, `AppThemeCatalogTest`):**
  - Regrouped all 30 themes into exact multiples of 3 to avoid orphan cards in the 3-column TV grid: **Cable & Satellite TV (12)**, **DVR, Interactive TV & Cinema (6)**, **CRT, VHS & Teletext Screens (3)**, and **OS, Players & Retro Aesthetics (9)**.
- **Documentation & Landing Page (`PRESENTATION.md`, `DESIGN.md`, `README*`, `docs/`):**
  - Synced parody names, updated families, CRT filters, and `v5.7.2` across EN/PT documentation and the interactive `docs/` landing page.

---

## [5.7.1] - 2026-12-06

### Added
- **In-App Language Selector (`SettingsGeneralTab`, `MainActivity`, `AppLocale`):**
  - Added **App Language** under **Settings → General** with 3 options: **System default**, **English**, and **Português**.
  - Persisted in `DataStore` (`app_language`) and `.json` backups (`BackupPreferencesDto.appLanguage`), switching the entire Compose TV interface instantaneously without Activity restart (`LocalizedActivityContextWrapper` + `LocalConfiguration`/`LocalContext`).
  - Synced automatically with `StreamSelector` **`CC`** track sorting and the Phone Web Remote (`RemoteControlManager` + `/api/status`).

---

## [5.7.0] - 2026-12-06

### Added & Changed
- **Full Internationalization with English as Global Default (`res/values/` & `res/values-pt/`):**
  - Moved Portuguese resources to `app/src/main/res/values-pt/strings.xml` (automatically activated when the device locale is `pt-BR` or `pt-PT`) and promoted `app/src/main/res/values/strings.xml` as the global **English** default, removing the redundant `values-en/` directory.
  - Translated all **54 previously missing keys** (v5.0 themes, 6 extra CRT modes, playlist/autoplay, synopsis/clock, profile tabs, and media badges) and expanded all 6 nostalgic loading message arrays in English to **21 phrases each (126 total)** for 100% parity.
  - Added `resourceConfigurations += listOf("en", "pt")` in `app/build.gradle.kts`.
- **Removed Subtitle Language Setting (`SettingsGeneralTab`, `StreamSelector`):**
  - Removed *Preferred Subtitle Language* from **Settings → General**, preserving backward compatibility when importing older `.json` backups.
  - Video playback now starts with **subtitles off by default**, while the player’s **`CC`** track list automatically sorts tracks prioritizing the TV’s system language (`AppLocale.kt`).
- **Eliminated Hardcoded Portuguese Strings in Kotlin (`LocalizedCatalogStrings`, ViewModels, Repositories):**
  - Localized the 9 curated section titles/badges, Favorites sections, RSS suggestions, Collection/Profile headers, audio track counts, and error/fallback messages across ViewModels and repositories.
- **Bilingual Phone Web Remote (`remote.html`, `RemoteControlManager`, `RemoteControlServer`):**
  - Added an `I18N` dictionary (`en` default / `pt` automatic) in `remote.html`, added `locale` to `/api/status` (`RemoteStatusResponse`), updated `version` to `BuildConfig.VERSION_NAME`, and localized all JSON action responses via `strings.xml`.
- **Bilingual Documentation & Parity Test (`StringResourcesParityTest`):**
  - Translated [`README.md`](../../README.md) to English (with [`README.pt-BR.md`](../../README.pt-BR.md) in Portuguese) and added [`PRESENTATION.md`](PRESENTATION.md), [`DESIGN.md`](DESIGN.md), and [`CHANGELOG.md`](CHANGELOG.md) under `docs/en/`.
  - Added `StringResourcesParityTest` verifying 100% parity of keys, `string-array` counts, and format placeholders between English and Portuguese.

---

## [5.6.4] - 2026-12-06

### Fixed & Improved
- Unified **Início** / **Tela Inicial** terminology in Portuguese UI strings, switched English `rails` → `sections`, and updated remote theme count to `30 themes`.
- Updated web remote shortcuts (`INÍCIO`, `BUSCA`, and `OPÇÕES` next to the D-Pad).
- Rewrote `APRESENTACAO.md`, `DESIGN.md`, and `README.md` with user-friendly terminology and up-to-date counts.

## [5.6.3] - 2026-12-06

### Fixed
- Fixed secondary navigation back-stack handling (`SecondaryNavigationPolicy`) when reopening previously visited items or collections (`MAX_SECONDARY_BACK_STACK_DEPTH = 10`).

## [5.6.2] - 2026-12-06

### Refactored
- Standardized SonarQube Cognitive Complexity (`CC <= 15`) and nesting depth (`<= 2`) across 100% of `app/src/main/java` and modularized `SettingsScreen` and `PlayerScreen`.

## [5.6.0] - 2026-12-06

### Added & Improved
- Compact single-line header (`Back` + Title) on Collections and Details, era-accurate button shapes across all 30 themes, streamlined `MediaFiltersPanel` with `ActiveFiltersStrip` chips, and deterministic player playlist focus restoration.

## [5.4.0] - 2026-12-05 & [5.5.0] - 2026-12-05

### Added
- Two-layer boot splash (`core-splashscreen` + 6 theme archetypes covering 30 themes, `Preview Splash`, and 50 randomized splash messages) plus progressive partial Home loading.

## [5.0.0] - 2026-12-05

### Added
- Expanded theme catalog to **30 themes** across 4 families (including 13 EPG/DVR/WebTV themes and 4 light themes).

> For the complete release history back to `v1.0.0`, see the [Portuguese Changelog](../../CHANGELOG.md).
