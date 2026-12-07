> 🇧🇷 **Português** | 🇺🇸 [English](docs/en/DESIGN.md)

# Design System — ArchiveStream (Android TV)

**Versão:** 5.0 (Design System Consolidado via `unslop` — 30 Temas em 4 Famílias)  
**Plataforma:** Android TV / Google TV (`androidx.tv.material3` — *10-Foot UI*)

---

## 1. Sistema Multi-Temas (`AppTheme` + `DataStore`)

O usuário pode alternar instantaneamente nas **Configurações** entre **30 temas completos** organizados em 4 famílias, persistidos no `DataStore` sob a chave `app_theme`:

| # | Tema (`storageKey`) | Família | Selo de Firmware | Polaridade | Tipografia / Cantos |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `cabo-90s` *(Padrão)* | TV a Cabo & Satélite | `DIGITAL BOX v4.2` | Escuro | Chakra Petch · `8 dp` |
| 2 | `satellite-2000` | TV a Cabo & Satélite | `SAT-DIGITAL 2000` | Escuro | Chakra Petch · `10 dp` |
| 3 | `cable-crimson` | TV a Cabo & Satélite | `RUBI-BOX DIGITAL v6.0` | Escuro | Chakra Petch · `6 dp` |
| 4 | `sky-brasil-2000` | TV a Cabo & Satélite | `NUVEM BRASIL • 2000` | Escuro | Chakra Petch · `6 dp` |
| 5 | `directv-hd-2008` | TV a Cabo & Satélite | `DIRETOTV HD • 2008` | Escuro | Chakra Petch · `4 dp` |
| 6 | `sat-aqua-2003` | TV a Cabo & Satélite | `SAT-TEAL • 2003` | Escuro | Chakra Petch · `2 dp` |
| 7 | `prevue-classic` | TV a Cabo & Satélite | `CUEVUE GUIDE • 24H` | Escuro | Chakra Petch · `8 dp` |
| 8 | `dtv-emerald-2000` | TV a Cabo & Satélite | `DTV CLASSIC • 2000` | Escuro | Chakra Petch · `4 dp` |
| 9 | `rca-jade-2004` | TV a Cabo & Satélite | `ARC GUIDE • 2004` | Escuro | Chakra Petch · `6 dp` |
| 10 | `program-guide-2005` | TV a Cabo & Satélite | `PROG GUIDE • 2005` | Escuro | Chakra Petch · `4 dp` |
| 11 | `dtv-midnight-2005` | TV a Cabo & Satélite | `DTV BANNER • 2005` | Escuro | Chakra Petch · `6 dp` |
| 12 | `tvguide-silver-2006` | TV a Cabo & Satélite | `TUBE GUIDE • 2006` | **Claro** | Chakra Petch (sem sombra OSD) · `6 dp` |
| 13 | `tivo-classic-2001` | DVR, TV Interativa & Cinema | `TEVO DVR • 2001` | Escuro | Chakra Petch · `8 dp` |
| 14 | `tivo-steel-2001` | DVR, TV Interativa & Cinema | `TEVO GUIDE • 2001` | Escuro | Chakra Petch · `6 dp` |
| 15 | `webtv-dish-2000` | DVR, TV Interativa & Cinema | `TEIATV PLUS • 2000` | Escuro | Chakra Petch · `4 dp` |
| 16 | `ultimatetv-slate-2002` | DVR, TV Interativa & Cinema | `PENULTIMATV • 2002` | Escuro | Chakra Petch · `6 dp` |
| 17 | `dtv-tivo-ppv-2001` | DVR, TV Interativa & Cinema | `DIRETOTV PPV • 2001` | Escuro | Chakra Petch · `8 dp` |
| 18 | `ppv-gold` | DVR, TV Interativa & Cinema | `PPV CINEMA • SURROUND 5.1` | Escuro | Chakra Petch · `6 dp` |
| 19 | `teletext-green` | Telas CRT, VHS & Teletexto | `TELETEXT P100 • ZEEFAX` | Escuro | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 20 | `vhs-blue` | Telas CRT, VHS & Teletexto | `VHS HI-FI • SP AUTO` | Escuro | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 21 | `amber-studio` | Telas CRT, VHS & Teletexto | `BROADCAST MON • CH-A` | Escuro | Share Tech Mono · `0 dp` (Flat `2 dp`) |
| 22 | `win95` | Sistemas, Players & Estéticas Retrô | `SHELL95 • 4.0` | **Claro** | Chakra Petch (sem sombra OSD) · `0 dp` |
| 23 | `macos-aqua` | Sistemas, Players & Estéticas Retrô | `PERA OS • 10.2` | **Claro** | Chakra Petch (sem sombra OSD) · `12 dp` |
| 24 | `wmp-9` | Sistemas, Players & Estéticas Retrô | `VMP 10 • DIGITAL MEDIA` | Escuro | Chakra Petch · `14 dp` |
| 25 | `mpc-hc` | Sistemas, Players & Estéticas Retrô | `VMP CLASSIC • v6.4.9` | **Claro** | Chakra Petch (sem sombra OSD) · `0 dp` |
| 26 | `media-center-aero` | Sistemas, Players & Estéticas Retrô | `MEDIA CENTER HD • 720p` | Escuro | Chakra Petch · `14 dp` |
| 27 | `frutiger-aero` | Sistemas, Players & Estéticas Retrô | `AERO GLASS • 2007` | Escuro/Médio | Chakra Petch · `16 dp` |
| 28 | `genx-soft-club` | Sistemas, Players & Estéticas Retrô | `SOFT CLUB • 1999` | Escuro/Médio | Chakra Petch · `10 dp` |
| 29 | `y2k-chrome` | Sistemas, Players & Estéticas Retrô | `Y2K CYBER • 2000` | Escuro | Chakra Petch · `14 dp` |
| 30 | `skeuomorphism` | Sistemas, Players & Estéticas Retrô | `SKEUO HD • LEATHER` | Escuro | Chakra Petch · `12 dp` |

## 2. Tipografia Offline (`app/src/main/res/font/`)

- **Chakra Petch** (`Medium 500`, `SemiBold 600`, `Bold 700`): Base dos temas gráficos, metálicos, vítreos e claros.
- **Share Tech Mono** (`Regular 400`): Metadados, badges técnicos, controles e **fonte base integral dos temas `teletext-green`, `vhs-blue` e `amber-studio`**.
- **VT323** (`Regular 400`): Emblema `AS`, selos OSD do player (`PLAY`/`PAUSE` e `CC: PT`/`CC: OFF` com ícones vetoriais) e capas tipográficas retrô.
- **Hierarquia Tipográfica (`Type.kt`):** headings em `Bold 700` com `OsdTextShadow` nos temas escuros (e sem sombra nos temas claros), títulos de cards/linhas em `SemiBold 600` e badges em *sentence case* (mínimo `12 sp`).
- **Temas Claros (`tvguide-silver-2006`, `mpc-hc`, `macos-aqua`, `win95`):** sombra OSD removida (`shadow = null`) e leitura legível sobre capas e vídeos (`MediaOverlayBg` / `MediaOverlayFg`) garantindo texto branco sobre miniaturas e vídeo.

## 3. Grade, Cromo Silencioso & Primitivas (`ui/theme/` e `ui/components/`)

- **Grade de Espaçamento de `4 dp` (`Spacing.kt`):** todos os paddings, gaps e margens seguem múltiplos de `4 dp` (`4, 8, 12, 16, 20, 24, 32 dp`), com ícones padronizados em `16 dp` (compacto), `18 dp` (navegação/botões) e `20 dp` (controles do player).
- **Croma Broadcast & Cores Highlight:** títulos principais, badges destacados e metadados de foco usam as cores de destaque de cada um dos 30 temas (`HighlightYellowBright`, `VaultCeladon`, `OsdGreenBright`), combinados com bordas em relevo 3D `2 dp` (`bevelPanel`/`bevelInset`) e contornos sólidos (`SlateOutline`/`RimOuter`), mantendo a assinatura visual retrô.
- **Menu Lateral Compacto Fixo (`TvAppShell.kt`) + Cabeçalho Compacto em uma Linha + Botão Voltar Inteligente (`BackKeyLongPressDetector.kt`):** barra lateral compacta de `72 dp` visível em todas as telas fora do Player (`showSideRail = !isPlayerRoute`), cabeçalho de linha única `[← Voltar] + Título` em Coleções e Detalhes, toque curto em `Back` voltando 1 tela, **segurar `Back` (`>= 450 ms`)** retornando direto ao Início e botão Voltar inteligente sem telas duplicadas em `ArchiveNavHost`.
- **Cards com Barra de Título Inferior (`ArchiveMediaCard.kt`):** capa limpa em proporção ~16:9 no topo com etiqueta discreta (ano/RSS) no canto superior direito, barra de progresso `4 dp` na base da imagem e rodapé sólido `CardTitleFooter` (`EpgHeaderBar` em repouso, acendendo em `HighlightYellow` + `ManilaInk` no foco).
- **Player Retrô TV a Cabo / VCR OSD (`PlayerScreen.kt`):** banner OSD horizontal limpo estilo decodificador anos 90/2000 com aba opcional de relógio (`HH:mm`), **informações do arquivo no topo**, **`OsdSeekBar` retangular no meio** (`1.5–2 dp`), **controles *ghost* sem fundo em repouso na base** (Play/Pause e CC só com ícone, `+ Sinopse` flutuante, contador compacto de Playlist `02/12`, sem `-10s`/`+10s`) e menu suspenso `OsdScanlineMenu` com foco automático no filtro ativo — adaptável aos 30 temas via `resolveOsdBannerPalette()`.
- **Primitivas Unificadas & Geometria por Era (`VaultComponents.kt`, `VaultButtonShapeStyle`):** todos os 76 botões do app usam `vaultButtonShape()` (unificada a `ghostVaultButtonShape()`): `SHARP` (`0 dp`) para 5 temas CRT/Win32 (`teletext-green`, `vhs-blue`, `amber-studio`, `win95`, `mpc-hc`), `PILL` (`CircleShape`) apenas nos 6 temas pós-2000 (`macos-aqua`, `frutiger-aero`, `media-center-aero`, `wmp-9`, `y2k-chrome`, `genx-soft-club`) e `SOFT_RECT` (`4–8 dp`) para os 19 temas de TV a Cabo, EPG e DVR. Inclui ainda `ActiveFiltersStrip`, `VaultChipBadge`, `VaultKeycap`, `VaultStateCard` e `VaultListRow`.
- `VaultPalette` (`Color.kt`): delega para `activeScheme` (`mutableStateOf<VaultColorScheme>`), recompondo todas as telas instantaneamente ao trocar de tema. Inclui `rimOuter` (contraste ≥ 3:1) e `mediaOverlayBg`/`mediaOverlayFg`.
- `BevelModifiers.kt`: `bevelPanel`, `bevelInset` e `bevelHighlight` alternam automaticamente entre blocos retos `0 dp` (`isFlatSharp`), chanfro Win32 `0 dp` (`mpc-hc`/`win95`) e chanfro 3D arredondado `2 dp` com contorno `rimOuter`.
- `ScrollingText.kt`: substitui reticências por marquee no foco e `TextOverflow.Ellipsis` leve quando sem foco.
- `ScanlineOverlay.kt`: overlay estático em pixels físicos (`BitmapShader` repetido) com 10 presets CRT.
- `Theme.kt`: `ArchiveStreamTvTheme(appTheme)` injeta `lightColorScheme` ou `darkColorScheme`, `archiveTvTypographyFor(appTheme)` e `LocalDensity` escalado (`TvSpacing.UiScale = 0.85f`).

## 4. Identidade Visual, TV Banner & Ícone Adaptativo (`app/src/main/res/`)

- **Identidade Oficial:** tipografia display **`VT323`** (`app/src/main/res/font/vt323_regular.ttf`) em branco sólido (`#FFFFFF`) sobre fundo preto puro (`#000000`), emoldurada por linha geométrica branca (`0 px` de raio) consistente com o selo da sidebar.
- **TV Banner (`@drawable/tv_banner`):** Opção D2 (`ARCHIVESTREAM` em caixa alta) exportada em `drawable-xhdpi` (`640×360`), `drawable-xxhdpi` (`960×540`) e `drawable-xxxhdpi` (`1280×720`).
- **Ícone Adaptativo (`@mipmap/ic_launcher`):** versão reduzida espaçada `A S` sobre fundo `#000000` (`drawable/ic_launcher_background.xml`) com camada frontal transparente (`drawable-{xhdpi,xxhdpi,xxxhdpi}/ic_launcher_foreground.png`) dimensionada em `46×46 dp` dentro da *safe zone* circular de `66 dp`.

---

## 5. Splash Screen Oficial & Arquétipos por Tema (`ArchiveSplashOverlay` — v5.4.1)

- **Boot em 2 Camadas:**
  1. **System Splash (`androidx.core:core-splashscreen`):** `Theme.ArchiveStream.Splash` sobre `#000000` com `@drawable/splash_wordmark_d2` (logo horizontal oficial `ARCHIVESTREAM` D2 dentro da *safe zone* circular), segurando a saída apenas até o `DataStore` resolver `AppTheme` e `SplashStyle` iniciais (`timeout` de `300 ms`).
  2. **Compose TV Splash (`ArchiveSplashOverlay.kt`):** suporta dois modos selecionáveis em **Configurações → Aparência & Temas** (com botão **`Testar Splash`**):
     - **`SplashStyle.THEME_ADAPTIVE` *(padrão)*:** consolida os **30 temas** em **6 arquétipos** (`DECODER_EPG`, `PHOSPHOR_VCR`, `DVR_CINEMA`, `CLASSIC_WIN32`, `AERO_AQUA`, `Y2K_SOFTCLUB`), sem nomes de tema ou referências a `archive.org`, com cópia contextual de carregamento → pronto e 4 barras cromáticas puras sem texto no Teletexto.
     - **`SplashStyle.BRAND_SMPTE`:** Broadcast Slate & SMPTE Bar monocromática oficial (`#000000`, moldura `0 dp` em `VT323`, barra SMPTE `4 dp` e rodapé `CH 01 · archive.org`).
- **Versão Dinâmica (`formatSplashVersion`):** todas as splash screens leem `BuildConfig.VERSION_NAME` dinamicamente, garantindo atualização automática em qualquer release.
- **Temporização & Foco (`SplashTimingPolicy`):** `1200 ms` mínimos, encerramento antecipado assim que a Home emite o primeiro conteúdo, teto máximo de `2000 ms`, atalho silencioso por D-Pad (`OK`/`Back`) após `500 ms` e entrega imediata de foco no primeiro card da Home ao final do *crossfade* (`280 ms`).
