> 🇺🇸 **English** | 🇧🇷 [Português](../../DESIGN.md)

# Design System — ArchiveStream (Android TV)

**Version:** 5.0 (Consolidated Design System via `unslop` — 30 Themes across 4 Families)  
**Platform:** Android TV / Google TV (`androidx.tv.material3` — *10-Foot UI*)

---

## 1. Multi-Theme System (`AppTheme` + `DataStore`)

Users can switch instantaneously in **Settings** among **30 complete themes** organized into 4 families, persisted in `DataStore` under the `app_theme` key:

| # | Theme (`storageKey`) | Family | Firmware Badge | Polarity | Typography / Corners |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `cabo-90s` *(Default)* | Cable & Satellite TV | `DIGITAL BOX v4.2` | Dark | Chakra Petch · `8 dp` |
| 2 | `satellite-2000` | Cable & Satellite TV | `SAT-DIGITAL 2000` | Dark | Chakra Petch · `10 dp` |
| 3 | `cable-crimson` | Cable & Satellite TV | `RUBI-BOX DIGITAL v6.0` | Dark | Chakra Petch · `6 dp` |
| 4 | `sky-brasil-2000` | Cable & Satellite TV | `NUVEM BRASIL • 2000` | Dark | Chakra Petch · `6 dp` |
| 5 | `directv-hd-2008` | Cable & Satellite TV | `DIRETOTV HD • 2008` | Dark | Chakra Petch · `4 dp` |
| 6 | `sat-aqua-2003` | Cable & Satellite TV | `SAT-TEAL • 2003` | Dark | Chakra Petch · `2 dp` |
| 7 | `prevue-classic` | Cable & Satellite TV | `CUEVUE GUIDE • 24H` | Dark | Chakra Petch · `8 dp` |
| 8 | `dtv-emerald-2000` | Cable & Satellite TV | `DTV CLASSIC • 2000` | Dark | Chakra Petch · `4 dp` |
| 9 | `rca-jade-2004` | Cable & Satellite TV | `ARC GUIDE • 2004` | Dark | Chakra Petch · `6 dp` |
| 10 | `program-guide-2005` | Cable & Satellite TV | `PROG GUIDE • 2005` | Dark | Chakra Petch · `4 dp` |
| 11 | `dtv-midnight-2005` | Cable & Satellite TV | `DTV BANNER • 2005` | Dark | Chakra Petch · `6 dp` |
| 12 | `tvguide-silver-2006` | Cable & Satellite TV | `TUBE GUIDE • 2006` | **Light** | Chakra Petch (no OSD shadow) · `6 dp` |
| 13 | `tivo-classic-2001` | DVR, Interactive TV & Cinema | `TEVO DVR • 2001` | Dark | Chakra Petch · `8 dp` |
| 14 | `tivo-steel-2001` | DVR, Interactive TV & Cinema | `TEVO GUIDE • 2001` | Dark | Chakra Petch · `6 dp` |
| 15 | `webtv-dish-2000` | DVR, Interactive TV & Cinema | `TEIATV PLUS • 2000` | Dark | Chakra Petch · `4 dp` |
| 16 | `ultimatetv-slate-2002` | DVR, Interactive TV & Cinema | `PENULTIMATV • 2002` | Dark | Chakra Petch · `6 dp` |
| 17 | `dtv-tivo-ppv-2001` | DVR, Interactive TV & Cinema | `DIRETOTV PPV • 2001` | Dark | Chakra Petch · `8 dp` |
| 18 | `ppv-gold` | DVR, Interactive TV & Cinema | `PPV CINEMA • SURROUND 5.1` | Dark | Chakra Petch · `6 dp` |
| 19 | `teletext-green` | CRT, VHS & Teletext Screens | `TELETEXT P100 • ZEEFAX` | Dark | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 20 | `vhs-blue` | CRT, VHS & Teletext Screens | `VHS HI-FI • SP AUTO` | Dark | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 21 | `amber-studio` | CRT, VHS & Teletext Screens | `BROADCAST MON • CH-A` | Dark | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 22 | `win95` | OS, Players & Retro Aesthetics | `SHELL95 • 4.0` | **Light** | Chakra Petch (no OSD shadow) · `0 dp` |
| 23 | `macos-aqua` | OS, Players & Retro Aesthetics | `PERA OS • 10.2` | **Light** | Chakra Petch (no OSD shadow) · `12 dp` |
| 24 | `wmp-9` | OS, Players & Retro Aesthetics | `VMP 10 • DIGITAL MEDIA` | Dark | Chakra Petch · `14 dp` |
| 25 | `mpc-hc` | OS, Players & Retro Aesthetics | `VMP CLASSIC • v6.4.9` | **Light** | Chakra Petch (no OSD shadow) · `0 dp` |
| 26 | `media-center-aero` | OS, Players & Retro Aesthetics | `MEDIA CENTER HD • 720p` | Dark | Chakra Petch · `14 dp` |
| 27 | `frutiger-aero` | OS, Players & Retro Aesthetics | `AERO GLASS • 2007` | Dark/Mid | Chakra Petch · `16 dp` |
| 28 | `genx-soft-club` | OS, Players & Retro Aesthetics | `SOFT CLUB • 1999` | Dark/Mid | Chakra Petch · `10 dp` |
| 29 | `y2k-chrome` | OS, Players & Retro Aesthetics | `Y2K CYBER • 2000` | Dark | Chakra Petch · `14 dp` |
| 30 | `skeuomorphism` | OS, Players & Retro Aesthetics | `SKEUO HD • LEATHER` | Dark | Chakra Petch · `12 dp` |

## 2. Offline Typography (`app/src/main/res/font/`)

- **Chakra Petch** (`Medium 500`, `SemiBold 600`, `Bold 700`): Base font for graphic, metallic, glass, and light themes.
- **Share Tech Mono** (`Regular 400`): Metadata, technical badges, controls, and **full base font for `teletext-green`, `vhs-blue`, and `amber-studio`**.
- **VT323** (`Regular 400`): `AS` emblem, player OSD badges (`PLAY`/`PAUSE` and `CC: PT`/`CC: OFF` with vector icons), and retro typographic covers.
- **Typographic Hierarchy (`Type.kt`):** headings in `Bold 700` with `OsdTextShadow` on dark themes (no shadow on light themes), card/row titles in `SemiBold 600`, and badges in *sentence case* (minimum `12 sp`).
- **Light Themes (`tvguide-silver-2006`, `mpc-hc`, `macos-aqua`, `win95`):** OSD drop shadow removed (`shadow = null`) and media overlay isolation (`MediaOverlayBg` / `MediaOverlayFg`) ensuring crisp white text over thumbnails and video.

## 3. Grid, Quiet Chrome & Primitives (`ui/theme/` & `ui/components/`)

- **`4 dp` Spacing Grid (`Spacing.kt`):** all paddings, gaps, and margins follow `4 dp` multiples (`4, 8, 12, 16, 20, 24, 32 dp`), with standardized icon sizes at `16 dp` (compact), `18 dp` (navigation/buttons), and `20 dp` (player controls).
- **Broadcast Chroma & Highlight Colors:** main headings, active badges, and focused metadata use each of the 30 themes’ highlight accents (`HighlightYellowBright`, `VaultCeladon`, `OsdGreenBright`), paired with 3D `2 dp` bevels (`bevelPanel`/`bevelInset`) and solid outlines (`SlateOutline`/`RimOuter`).
- **Compact Fixed Side Rail (`TvAppShell.kt`) + Single-Line Header + Smart Back Navigation (`BackKeyLongPressDetector.kt`):** compact `72 dp` sidebar visible on all screens outside the Player (`showSideRail = !isPlayerRoute`), single-line `[← Back] + Title` header on Collections and Details, short `Back` tap stepping back 1 screen, **long-pressing `Back` (`>= 450 ms`)** returning directly to Home, and smart back-stack deduplication in `ArchiveNavHost`.
- **Bottom-Bar Media Cards (`ArchiveMediaCard.kt`):** clean ~16:9 cover art on top with a discreet tag (year/RSS) in the top-right corner, a `4 dp` progress bar at the bottom edge of the thumbnail, and a solid `CardTitleFooter` (`EpgHeaderBar` at rest, lighting up in `HighlightYellow` + `ManilaInk` on focus).
- **Retro Cable TV / VCR OSD Player (`PlayerScreen.kt`):** clean horizontal OSD banner inspired by 90s/2000s set-top boxes with an optional clock tab (`HH:mm`), **file metadata on top**, **rectangular `OsdSeekBar` in the middle** (`1.5–2 dp`), **transparent ghost controls at rest on the bottom** (icon-only Play/Pause and CC, floating `+ Synopsis`, compact Playlist counter `02/12`, no `-10s`/`+10s` clutter), and `OsdScanlineMenu` dropdown auto-focusing the active filter — adapting to all 30 themes via `resolveOsdBannerPalette()`.
- **Unified Primitives & Era-Accurate Button Geometry (`VaultComponents.kt`, `VaultButtonShapeStyle`):** all 76 buttons use `vaultButtonShape()` (unified with `ghostVaultButtonShape()`): `SHARP` (`0 dp`) for 5 CRT/Win32 themes (`teletext-green`, `vhs-blue`, `amber-studio`, `win95`, `mpc-hc`), `PILL` (`CircleShape`) exclusively on the 6 post-2000 themes (`macos-aqua`, `frutiger-aero`, `media-center-aero`, `wmp-9`, `y2k-chrome`, `genx-soft-club`), and `SOFT_RECT` (`4–8 dp`) for the 19 Cable TV, EPG, and DVR themes. Also includes `ActiveFiltersStrip`, `VaultChipBadge`, `VaultKeycap`, `VaultStateCard`, and `VaultListRow`.
- `VaultPalette` (`Color.kt`): delegates to `activeScheme` (`mutableStateOf<VaultColorScheme>`), recomposing every screen immediately on theme switch. Includes `rimOuter` (contrast ≥ 3:1) and `mediaOverlayBg`/`mediaOverlayFg`.
- `BevelModifiers.kt`: `bevelPanel`, `bevelInset`, and `bevelHighlight` switch automatically between flat `0 dp` blocks (`isFlatSharp`), Win32 `0 dp` bevels (`mpc-hc`/`win95`), and rounded `2 dp` 3D bevels with `rimOuter`.
- `ScrollingText.kt`: replaces truncation with smooth marquee on focus and lightweight `TextOverflow.Ellipsis` when unfocused.
- `ScanlineOverlay.kt`: static physical-pixel overlay (`BitmapShader` repeat) with 10 CRT presets.
- `Theme.kt`: `ArchiveStreamTvTheme(appTheme)` injects `lightColorScheme` or `darkColorScheme`, `archiveTvTypographyFor(appTheme)`, and scaled `LocalDensity` (`TvSpacing.UiScale = 0.85f`).

## 4. Brand Identity, TV Banner & Adaptive Icon (`app/src/main/res/`)

- **Official Identity:** **`VT323`** display typography (`app/src/main/res/font/vt323_regular.ttf`) in solid white (`#FFFFFF`) over pure black (`#000000`), framed by a crisp white geometric border (`0 px` radius) matching the sidebar badge.
- **TV Banner (`@drawable/tv_banner`):** Option D2 (`ARCHIVESTREAM` uppercase) exported in `drawable-xhdpi` (`640×360`), `drawable-xxhdpi` (`960×540`), and `drawable-xxxhdpi` (`1280×720`).
- **Adaptive Icon (`@mipmap/ic_launcher`):** spaced `A S` monogram over `#000000` (`drawable/ic_launcher_background.xml`) with transparent foreground (`drawable-{xhdpi,xxhdpi,xxxhdpi}/ic_launcher_foreground.png`) sized at `46×46 dp` inside the `66 dp` circular safe zone.

---

## 5. Official Splash Screen & Theme Archetypes (`ArchiveSplashOverlay` — v5.4.1)

- **Two-Layer Boot:**
  1. **System Splash (`androidx.core:core-splashscreen`):** `Theme.ArchiveStream.Splash` on `#000000` with `@drawable/splash_wordmark_d2` (official `ARCHIVESTREAM` D2 wordmark inside the circular safe zone), holding only until `DataStore` resolves initial `AppTheme` and `SplashStyle` (`300 ms` timeout).
  2. **Compose TV Splash (`ArchiveSplashOverlay.kt`):** supports two modes selectable in **Settings → Appearance & Themes** (with **`Preview Splash`**):
     - **`SplashStyle.THEME_ADAPTIVE` *(default)*:** consolidates all **30 themes** into **6 archetypes** (`DECODER_EPG`, `PHOSPHOR_VCR`, `DVR_CINEMA`, `CLASSIC_WIN32`, `AERO_AQUA`, `Y2K_SOFTCLUB`), with zero theme names or `archive.org` references, contextual loading → ready copy, and 4 pure color blocks without text on Teletext.
     - **`SplashStyle.BRAND_SMPTE`:** official monochrome Broadcast Slate & SMPTE Bar (`#000000`, `0 dp` frame in `VT323`, `4 dp` SMPTE bar, and `CH 01 · archive.org` footer).
- **Dynamic Versioning (`formatSplashVersion`):** all splash screens read `BuildConfig.VERSION_NAME` dynamically so every release updates automatically.
- **Timing & Focus (`SplashTimingPolicy`):** `1200 ms` minimum (`2400 ms` partial-Home window in v5.5.0), early exit once Home emits initial content, hard ceiling, silent D-Pad skip (`OK`/`Back`) after `500 ms`, and immediate focus handoff to the first Home card after the `280 ms` crossfade.
