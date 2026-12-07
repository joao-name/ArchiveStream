> 🇺🇸 **English** | 🇧🇷 [Português](../../APRESENTACAO.md)

# ArchiveStream — Product Presentation

> **Living documentation** · Updated on every release  
> **Current version:** `v6.0.0` (Android TV / Google TV)

---

## 1. Elevator Pitch

**ArchiveStream** brings the vast public library of the **Internet Archive (`archive.org`)** into the comfort of your living room on **Android TV and Google TV**. Classic films, vintage cartoons, TV broadcasts, live concerts, and VHS recordings become browsable shelves and open discovery paths controlled entirely from your remote — ad-free, no sign-up, no passwords, and wrapped in optional retro set-top box charm.

---

## 2. The Digital Library of Alexandria and the Joy of Discovery

The **Internet Archive** works as a modern **"Library of Alexandria"**, gathering and preserving as much of human knowledge and cultural memory as possible in one place. Where the ancient library safeguarded scrolls from a single era inside a building in Egypt, today's archive saves websites, books, music, films, television broadcasts, and software scattered across history.

Stepping into this catalog feels like wandering through a vast cultural warehouse, thrift shop, or vintage store full of treasures from decades past. Watching those finds on a living-room television, however, used to come with practical hurdles:

- The website was designed for a desktop browser with mouse and keyboard, not for a 16:9 screen viewed from 10 feet (3 meters) away.
- A single item often mixes incompatible legacy files (`OGV`, `AVI`, `MPEG2`) with TV-playable streams (`MP4/H.264`, `MKV`, `WebM`) and external subtitles (`.srt`/`.vtt`).
- Browsing long collections, multi-episode series, and `@username` curator libraries takes dozens of clicks.

**ArchiveStream’s mission:** open the audiovisual shelves of this living library right inside your living room — helping you wander, rummage for hidden gems, and press **OK** to play the best compatible `MP4` stream with `CC` subtitles, surrounded by optional classic set-top box nostalgia.

---

## 3. Overview

To make this journey through preserved media feel even more inviting, the interface draws tactile inspiration from **90s cable TV set-top boxes, 2000s satellite receivers, Teletext, and classic desktop operating systems**, blending curated shelves with open exploration of the Internet Archive:

```mermaid
flowchart LR
    A["Customizable Home Screen"] --> B["Collections, @user Profiles & Filtered Search"]
    B --> C["Details & Episode / Track List"]
    C --> D["Automatic Video & Subtitle Selection"]
    D --> E["Video & Audio Player (Subtitles + Up Next + CRT)"]
    E --> F["History & Continue Watching"]
```

- **No backend server:** the app connects directly to `archive.org`’s public catalog with no middleman, zero telemetry, and full independence.
- **Retro Visual Identity & Splash Screen:** classic wordmark (`ARCHIVESTREAM`), Android TV launcher icon, and a fast startup screen that preloads Home sections in the background while cycling lighthearted themed messages. In **Settings**, choose between a theme-adaptive splash (6 visual styles covering all 30 themes) or the official brand slate, with a live **`Preview Splash`** button.
- **Account-free privacy:** never asks for a login or password; public favorites from your Internet Archive account are read via `@username`, alongside local favorites and watch history saved on your TV.

---

## 4. Core Features

### Customizable Home Screen, Top Spotlight & Global Navigation
- **Compact fixed side menu, single-line header & quick return:** a slim side menu (`Home`, `Search`, `Favorites`, `History`, `RSS Channels`, `Settings`) stays within reach outside the player; Collections and Details use a single-line header (`Back` + Title) to maximize vertical space; a short press on `Back` goes up one screen, **holding `Back` on your remote** jumps straight to Home, and the smart Back stack prevents duplicate screens when browsing deep into collections.
- **Clean cards & Top spotlight:** each card displays a 16:9 cover image, a discreet year or RSS badge, and a bottom title bar that lights up on focus; at the top of the screen, the **Top spotlight** follows your selection with thumbnail, collection, year, synopsis, and an **`OK`** prompt to open details.
- **Curated sections, Favorites & custom lists:** 14 curated classic VHS, DVD, Music TV, anime, Saturday morning cartoons, 80s/90s classic TV, VHS movie, and live audio collections alongside **My Favorites (Saved on this TV)**, **Public Favorites (`@username`)**, **Pinned Favorite Collections**, and imported **Media RSS Channels**.
- **Home Screen ordering in Settings:** toggle any section on or off (including local/public favorites and pinned collections) and set their exact order on Home using **Up** and **Down** with your remote.
- **Continue Watching & History:** automatically saves where you left off so you can resume right from the exact moment.

### Open Exploration, Collections & Advanced Filters
- **Text search, 1-click shortcuts & direct links:** paginated search across videos, audio, and collections on `archive.org`, **6 one-click quick explore shortcuts** on the empty Search screen, a fast **`Clear`** button, and direct opening of URLs or `@username` profiles.
- **Frictionless filters with per-chip removal:** filters grouped into **Type**, **Language**, and **Period**, **quick filters by subject, creator, and collection** in tabbed selectors inside results, and optional text fields under **`More filters (text)`**; applying any filter collapses the panel automatically while keeping individual removable tags above the results.
- **Grid & List views in Collections, Public Profiles & Quick Play:** bidirectional browsing through parent collections (`Part of:`), sub-collections, an item’s multiple collections, **direct search by creator**, and **user profiles (`@username`) with 3 tabs (`Uploads` · `Collections` · `Public Favorites`)**. List view’s side preview starts playback immediately (**`Watch`** or `PLAY` key), and multi-video items highlight the **`IN PROGRESS`** episode on Details.

### Retro Cable TV Player with Subtitles, Playlist & CRT Filter
- **Automatic best video & subtitle sorting:** automatically picks the most TV-compatible `MP4/H.264` (`720p`/`1080p`) or `MKV`/`WebM` file, blocks incompatible legacy formats with a friendly notice, and makes `.vtt`/`.srt` subtitles available under the **`CC`** button (off by default and sorted by your TV’s system language).
- **90s/2000s set-top box control bar:** clean horizontal OSD bar adapting to all **30 themes**, organized with **file info on top**, a **progress bar in the middle** for seeking with left/right arrows, and **subtle bottom controls** (**Play/Pause**, **`CC`** subtitles, expandable **`+ Synopsis`**, compact **Playlist** counter `02/12`, and **CRT filter menu**), plus an optional clock tab.
- **Discreet `PAUSE` badge:** when paused with the control bar hidden, displays only a crisp `PAUSE` badge in the top-right corner.
- **In-player Playlist & Sequential Playback (`Up Next`):** open the side **Playlist** drawer directly inside the video player to jump between items in the current list (Home sections, Collections, Favorites, Search, or multi-video episodes) and toggle **`Up Next`** both in the player and in **Settings → General**.
- **Retro Filters, Pixel-Perfect Scanlines & Advanced Visual Effects:** **13 selectable modes** with **Live Preview** inside the player (direct **◀ / ▶** intensity stepping on the focused filter, plus a live **SMPTE color bars** preview in Settings) and **3 intensity levels (`Subtle`, `Normal`, `Strong`)** — **`Off`**, 3 zero-GPU pixel-perfect options (**`Scanlines · Bold (240p)`**, **`Scanlines · Fine`**, **`Scanlines · RGB Grid`**), and 9 retro looks (**`Living Room CRT · 90s`**, **`Arcade CRT · 80s`**, **`VHS Tape · Analog`**, **`RF Signal · VHF Antenna`**, **`Green Monitor · P39`**, **`Amber Monitor · P3`**, **`16mm Cinema · B&W`**, **`70s Film · Color`**, and **`Studio PVM · Trinitube`**), paired with a TV/VCR OSD stamp + quick tuning flash and the **`Advanced visual effects (Experimental)`** toggle.
- **Built-in Audio Player:** supports albums, concerts, and live recordings with a D-Pad navigable tracklist.

### Hybrid Favorites, RSS Channels & Phone Web Remote
- **Local + Public (`@username`) Favorites:** save videos and collections locally on your TV while simultaneously browsing your public Internet Archive account favorites.
- **Media RSS Channels:** import any Internet Archive collection or RSS feed in 1 click from suggestions or by entering a link; opening any item from an RSS channel automatically picks the best playable video and subtitles.
- **Phone Web Remote Control & `.json` Backup:** turn any phone on the same Wi-Fi network into a retro browser-based remote (no app install needed), with colors and language automatically synced to the TV and an **`OPTIONS`** button to send searches, `archive.org` links, RSS feeds, `@username`, and export or import backups (**Merge** or **Replace all**).

### Nostalgic Atmosphere & Multi-Theme System (30 Themes)
- **30 Themes across 4 Families** (instant switching without restart, saved on device):
  - **Cable & Satellite TV (12):** *90s Cable*, *2000s Satellite*, *Crimson Cable 2000s*, *Nuvem Brasil 2000*, *DiretoTV HD 2008*, *Satellite Teal 2003*, *PeekVue Guide 90s*, *DTV Emerald 2000*, *ARC Jade 2004*, *Program Guide 2005*, *Cobalt Banner 2005*, *Tube Guide Silver 2006* *(Light)*.
  - **DVR, Interactive TV & Cinema (6):** *TeeVoo Classic 2001*, *TeeVoo Steel 2001*, *SurfTV / Plate 2000*, *PenultimateTV Slate 2002*, *DirSat PPV Indigo 2001*, *Pay-Per-View Gold*.
  - **CRT, VHS & Teletext Screens (3):** *Teletext P100*, *VHS Blue Screen*, *Broadcast Amber*.
  - **OS, Players & Retro Aesthetics (9):** *Doors 95* *(Light)*, *Pear OS Hydro* *(Light)*, *VMP 9/10*, *VMP Classic* *(Light)*, *Media Center 2006*, *Frutiger Aero*, *Gen X Soft Club*, *Y2K Chrome*, *Skeuomorphism*.
- **4 Light Themes with guaranteed contrast:** *Tube Guide Silver 2006*, *VMP Classic*, *Pear OS Hydro*, and *Doors 95* adapt the entire UI to light polarity while keeping text readable over thumbnails and video.
- **Nostalgic loading messages:** **126 themed phrases** (21 per scenario: CRT TV, cable TV, VHS, video rental store, music, videos, and cartoons) cycled during longer loads.
- **Living-room friendly interface (10 feet / 3 meters):** consistent spacing, era-accurate button shapes (sharp corners on classic systems, soft rectangles on cable/EPG, and pills on post-2000 themes), and a compact fixed side menu.
- **TV Box optimized:** lightweight memory limits for video buffering and image caching, ensuring smooth navigation even on entry-level TV boxes.

---

## 5. New User Guide — Customizing Your Experience

ArchiveStream works right out of the box, and becomes even better when you tailor your **Home** sections, connect your Internet Archive **Favorites**, and add **Media RSS Channels** — all without typing passwords on the TV.

### 5.1. Favorites (Saved on TV + Public Internet Archive Account)

Two types of favorites work side by side under the **Favorites** tab:

1. **Local Favorites (saved on this TV):**
   - Open any video, movie, or concert on the **Details** screen and select **Save to Favorites**.
   - It appears immediately under **Favorites → Saved on this TV**.
2. **Public Favorites from your Internet Archive account (read-only, no password):**
   - **How to set up on `archive.org`:**
     - Sign in to [archive.org](https://archive.org/) and check your **fixed system username** (starts with `@`, e.g., `@my_user`, shown in your profile URL `https://archive.org/details/@my_user`). *Note: your Screen Name can be changed in **Edit settings**, but your `@username` handle never changes.*
     - To favorite an item on the website, open its page and click the **star icon (★)** near the player — it turns yellow. To remove items later, open **Profile → My Favorites → Remove items**.
     - **Visibility & media types:** the default **My Favorites** list is public (so ArchiveStream can read it without your password), whereas lists marked **Private** are not publicly accessible. ArchiveStream automatically shows only TV-playable video and audio items.
   - **How to connect in ArchiveStream:**
     - Go to **Settings → General → Internet Archive Public Account**, enter your `@username` (with or without `@`), and click **Save Username**.
     - Your website favorites appear automatically under **Favorites → Public Favorites of @username**.

### 5.2. Collections, `@username` Profiles & Home Screen Ordering

1. **Finding and favoriting collections in the app:**
   - Open collections via **Open Collection** on any **Home** section, in **Search** (**Explore Collections** mode or pasting a link like `https://archive.org/details/classic_cartoons` or `@profile_name`), or from any item’s **Details** screen.
   - Inside a collection, select **Favorite Collection**.
   - Then open **Favorites → Favorite Collections** and click **Pin to Home** — the collection appears as a new section on your Home screen.
2. **Hiding and reordering sections on Home:**
   - In **Settings → Home Screen**, toggle any default category or pinned collection on or off.
   - Under **Home Section Order**, use **Up** and **Down** with your remote to move your favorite channels to the top (or choose **Reset default order**).
3. **Identifying and preparing collections/items on `archive.org`:**
   - A collection’s **identifier** is always the last segment of its URL: in `https://archive.org/details/vhsmovies`, the identifier is `vhsmovies`.
   - To browse a specific curator’s uploads, enter their `@username` directly in ArchiveStream’s **Search**.
   - If you upload your own videos or audio to the Internet Archive for TV playback, keep the item **public**, set as video or audio, and wait for `archive.org` to generate compatible files (**`MP4 / H.264`** at `720p`/`1080p`, or `MKV`/`WebM` for video; `FLAC`/`MP3`/`M4A`/`OGG` for audio). For automatic subtitle listing, upload `.vtt` or `.srt` files in the same item with the language code in the filename (e.g., `episode01.en.vtt`, `episode01.pt.srt`).

### 5.3. Media RSS Channels (`collection-rss.php`)

**Media RSS Channels** turn any Internet Archive collection, advanced search, or public favorites list into a dynamic section on your Home screen.

1. **Adding a channel in ArchiveStream:**
   - Open the **RSS Channels** tab in the side menu.
   - **One-click add:** pick any feed under **Suggested Channels**.
   - **Custom:** enter any of the three accepted formats and click **Add Channel**:
     - **Collection identifier:** e.g., `Film_Noir` *(automatically builds the video RSS feed for that collection)*.
     - **User favorites (`@`):** e.g., `@my_user` *(builds the RSS feed for that user’s public favorites)*.
     - **Full Internet Archive RSS URL:** e.g., `https://archive.org/services/collection-rss.php?...`.
2. **Building custom RSS links on `archive.org`:**
   - The official endpoint is `https://archive.org/services/collection-rss.php`, supporting:
     - `collection=IDENTIFIER` — fetches the latest items in a collection (e.g., `https://archive.org/services/collection-rss.php?collection=classic_cartoons&mediatype=movies`).
     - `mediatype=movies` (or `audio` / `etree`) — **always recommended** so the channel only returns TV-playable items.
     - `query=QUERY` — accepts Internet Archive Advanced Search queries to build custom channels by subject, decade, or creator (e.g., `https://archive.org/services/collection-rss.php?mediatype=movies&query=subject%3A%22sci-fi%22+AND+year%3A%5B1950+TO+1969%5D`).
   - Opening any item from an RSS channel automatically fetches the best playable video and available subtitles.

### 5.4. Appearance, CRT Filter, Phone Remote & About Tab

**Settings** is organized into **5 tabs** navigated via remote control (**General**, **Home Screen**, **Appearance & Themes**, **Remote Control**, and **About**):
- **General Tab:** Internet Archive Public Account (`@username`), **App Language** (`System default`, `English`, or `Português`, switching instantaneously without restart), and **Sequential Playback (`Up Next`)**. *(Subtitles start off by default and can be enabled or switched anytime via the player’s **`CC`** button, automatically sorted by the active app language.)*
- **Home Screen Tab:** visibility toggles for categories, favorites, and collections plus **Home Section Order** (**Up / Down**).
- **Appearance & Themes Tab:** choose among **30 themes** (including **4 light themes** and monospace styles), **Splash Screen Style** (match active theme or official brand slate, with **`Preview Splash`**), **13 Retro / Scanline Filter modes** with **SMPTE preview**, **intensity (`Subtle`/`Normal`/`Strong`)**, and the **`Advanced visual effects (Experimental)`** toggle, **Retro Volume Indicator (Green OSD)**, and **Clock in Player OSD Banner**.
- **Remote Control Tab (`ARCHIVESTREAM IR`):** start the Wi-Fi remote, scan the **QR Code** with your phone camera, and control the TV right from your mobile browser — no app install required, live-synced to all **30 themes** and system language, with **`HOME`**, **`SEARCH`**, and **`OPTIONS`** buttons to send searches, `archive.org` links, RSS feeds, `@username`, and `.json` backup/restore.
- **About Tab:** displays the installed version (`v6.0.0`), checks **GitHub Releases** for newer versions on demand, includes **QR Codes** for the GitHub project (`github.com/joao-name/ArchiveStream`) and direct **Internet Archive** donations (`archive.org/donate`), and presents legal disclaimers (no media ownership, no monetization/donations), AI transparency, and open-source credits.

---

## 6. Key Differentiators

| Differentiator | Why it matters on TV |
| :--- | :--- |
| **100% Remote Control (10-Foot UI)** | Built natively for Android TV with readable living-room typography, safe overscan margins, and predictable D-Pad focus everywhere. |
| **Effortless Playback** | Automatically picks the best playable `MP4` or compatible video file and orders subtitles by your system language under **`CC`**, hiding archive format complexity. |
| **Retro & CRT Filters Without Stutter** | Vintage CRT tube, VHS, and pixel-perfect scanline filters with negligible overhead, keeping playback smooth even on entry-level TV boxes. |
| **Signature Visual Identity (30 Themes)** | Far beyond a generic dark mode: every theme transforms colors, 3D bevels, corner geometry, firmware badge, and typography. |
| **Serverless & Total Privacy** | Connects straight to the Internet Archive’s public APIs — no backend, no password logins, no ads, and no tracking. |
| **English Default + Auto PT-BR / PT-PT** | Interface, web remote, and 126 nostalgic loading messages default to English, switch automatically to Portuguese on `pt-BR`/`pt-PT` systems, and can also be chosen manually in **Settings → General**. |

---

## 7. Architecture & Tech Stack

- **Language & Concurrency:** Kotlin, Coroutines, `StateFlow`
- **TV UI:** Jetpack Compose for TV (`androidx.tv.material3`) + Coil (`RGB_565` memory-capped)
- **Playback:** AndroidX Media3 (`ExoPlayer` with `16 MB` `DefaultLoadControl` + `MediaSession`) and domain `StreamSelector`
- **Architecture:** MVVM + lean Clean Architecture (`UI → ViewModel → Domain → Repository → DataSources`) with Hilt DI and 100% *client-only* networking
- **Network & Persistence:** Retrofit + Kotlinx Serialization, `XmlPullParser` (Media RSS), Room SQLite, and Jetpack DataStore
- **Quality & Effects:** Static `BitmapShader` CRT overlay over `SurfaceView`, two-layer boot with `androidx.core:core-splashscreen`, and SonarQube compliance (`CC <= 15`, nesting depth `<= 2`)

---

## 8. Related Documents

- [`CHANGELOG.md`](CHANGELOG.md) *(🇺🇸)* / [`../../CHANGELOG.md`](../../CHANGELOG.md) *(🇧🇷 full history)* — Release history and version-by-version changes.
- [`DESIGN.md`](DESIGN.md) *(🇺🇸)* / [`../../DESIGN.md`](../../DESIGN.md) *(🇧🇷)* — Design System v5.0 specification and 30-theme table.
- [`../../README.md`](../../README.md) *(🇺🇸)* / [`../../README.pt-BR.md`](../../README.pt-BR.md) *(🇧🇷)* — Technical build, test, and run guide.
- [`../../AGENTS.md`](../../AGENTS.md) — Mandatory engineering, TV UX, and release process rules *(PT-BR)*.
