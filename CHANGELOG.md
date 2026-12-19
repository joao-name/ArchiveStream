> 🇧🇷 **Português** | 🇺🇸 [English](docs/en/CHANGELOG.md)

# Changelog

Todas as mudanças notáveis do **ArchiveStream (Android TV / Google TV)** são documentadas neste arquivo seguindo o formato [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e [Versionamento Semântico](https://semver.org/lang/pt-BR/).

---

## [6.2.0] - 2026-12-19

### Adicionado
- **Listas públicas do archive.org como trilhos da Home (`UserListsRepository`, `HomeViewModel`, `SettingsHomeTab`):**
  - Lê as listas públicas da conta configurada em `services/users/@{username}/lists` e mostra cada uma como um trilho `IA · LISTA`, na ordem da lista no archive.org, com paginação de 20 itens.
  - Os itens são resolvidos em lote por `advancedsearch.php` (`identifier:(...)`); itens removidos ou não reproduzíveis (textos, imagens) ficam de fora.
  - Cada lista pode ser ocultada da Home e reordenada em Configurações › Home.
- **Fork ArchTV:** `applicationId` `com.theinfamousfx.archtv` (instala ao lado do ArchiveStream), nome `ArchTV`, atualizador apontando para `theinfamousfx/ArchTV` e workflow do GitHub Actions que roda os testes e gera o APK de debug.

---

## [6.1.0] - 2026-12-07

### Adicionado
- **Atualização Direta pelo App via GitHub Releases (`AppUpdateRepositoryImpl`, `SettingsViewModel`, `SettingsAboutTab`, `ApkInstaller`):**
  - Suporte ao array `assets` em `GitHubReleaseService` e seleção automática de `.apk` da release mais recente no GitHub Releases.
  - Download via streaming em cache interno (`cacheDir/updates/`) com barra de progresso em tempo real, cancelamento, validação básica de integridade do pacote e limpeza de arquivos temporários.
  - Declaração de `REQUEST_INSTALL_PACKAGES` e `FileProvider` (`@xml/file_paths`) para solicitar permissão de instalação de fontes desconhecidas na Android TV e abrir o instalador nativo do sistema (`ACTION_VIEW`), mantendo o QR Code como fallback.
- **Assinatura Dedicada de Release (`app/build.gradle.kts`, `keystore.properties.example`):**
  - Configurado `signingConfigs.release` via `keystore.properties` (ou variáveis de ambiente `KEYSTORE_*`) fora do Git e atualizado `exportVersionedApk` para gerar `ArchiveStream-v{versao}-c{code}-release.apk` quando a keystore de release estiver presente.
- **Testes Unitários:**
  - Adicionado `AppUpdateRepositoryImplTest` (com `MockWebServer`) e novos casos em `SettingsViewModelTest` cobrindo download, progresso, cancelamento, permissão e erro de instalação.

---

## [6.0.0] - 2026-12-07

### Adicionado
- **Aba `Sobre` em Configurações & Verificador de Atualizações (`SettingsAboutTab`, `SettingsViewModel`, `AppUpdateRepositoryImpl`, `GitHubReleaseService`):**
  - Adicionada a 5ª aba **`Sobre`** (`SettingsTab.ABOUT`) exibindo versão instalada (`BuildConfig.VERSION_NAME` / `VERSION_CODE`), licença **MIT** e verificação de atualizações sob demanda contra a API pública do **GitHub Releases** (`repos/joao-name/ArchiveStream/releases/latest`), com estados dedicados para atualizado, nova versão disponível, nenhuma release publicada e falhas de rede/rate-limit.
  - Adicionados **QR Codes** gerados localmente (`QrCodeGenerator`) para o repositório no GitHub (`github.com/joao-name/ArchiveStream`) e para doações diretas ao **Internet Archive** (`archive.org/donate`).
  - Adicionadas as seções de projeto pessoal aberto à comunidade, transparência sobre o uso de Inteligência Artificial, aviso legal explícito (não posse de arquivos, ausência de monetização e de recebimento de doações) e créditos completos (Internet Archive, bibliotecas Android TV, fontes SIL OFL e ferramentas/skills).
- **Licença MIT, `.gitattributes` e Wrapper Unix `gradlew`:**
  - Adicionado arquivo `LICENSE` (**MIT License**) na raiz, `.gitattributes` preservando fim de linha `LF` em `gradlew` e `gradlew` para compatibilidade com Linux/macOS.

### Alterado
- **Auditoria Open Source & Portabilidade de Build:**
  - Removidos do controle de versão os APKs binários históricos (`releases/apks/`), rascunhos internos (`.docs/`, `PRODUCT.md`) e ferramentas locais de agente (`.agent/`, `.agents/`, `.impeccable/`), mantendo apenas documentação pública e distribuindo APKs via **GitHub Releases**.
  - Removido `org.gradle.java.home` fixo de `gradle.properties` e substituído o caminho literal em `build.gradle.kts` por fallback dinâmico via variáveis de ambiente (`PUBLIC` / `java.io.tmpdir`).
  - Atualizado `User-Agent` em `AppModule` para usar `BuildConfig.VERSION_NAME` dinamicamente e ajustada a barra de abas em `SettingsComponents` com `ScrollingText` para comportar as 5 abas nos 30 temas em EN e PT-BR.
- **Documentação Bilíngue & Landing Page:**
  - Reescritos `README.md` (EN) e `README.pt-BR.md` (PT-BR) com *Sobre o Projeto*, *Guia do Novo Usuário — Como Personalizar sua Experiência*, disclaimers de autoria/não monetização/doações ao Internet Archive, seção de *Transparência sobre IA*, créditos completos e referências apenas a documentos públicos.
  - Sincronizados `docs/index.html`, `docs/scripts/data.js`, `APRESENTACAO.md`, `docs/en/PRESENTATION.md`, `DESIGN.md`, `docs/en/DESIGN.md` e `AGENTS.md` para `v6.0.0`.

---

## [5.9.0] - 2026-12-07

### Alterado
- **Catálogo Curado da Tela Inicial Expandido (14 Seções Curadas):**
  - Substituídas as 9 seções anteriores pela nova seleção curada de 14 coleções em ordem definida: `vhsvault`, `dvdtray`, `musictelevision`, `anime`, `saturdaymorningcartoons`, `classic_tv_1990s`, `classic_tv_1980s`, `vhskids`, `anime_miscellaneous`, `vhsmovies`, `musicvideobin`, `additional_collections_video`, `classic_cartoons` e `etree` (`HomeViewModel`, `LocalizedCatalogStrings`, `strings.xml`, `values-pt/strings.xml`).
  - Atualizados os 2 atalhos de coleção da seção **Explorar em 1 clique** na Busca (`saturdaymorningcartoons` e `dvdtray`) em `SearchScreen` e nos recursos PT/EN.
- **Testes, Documentação & Landing Page:**
  - Atualizados os testes unitários em `HomeViewModelTest` e `SearchViewModelTest` (incluindo validação da ordem exata das 14 coleções).
  - Sincronizados `README.md`, `README.pt-BR.md`, `APRESENTACAO.md`, `docs/en/PRESENTATION.md`, `PRODUCT.md`, `.docs/interfaces.md` e a landing page (`docs/index.html`, `docs/scripts/data.js`, `docs/styles/layout.css`).

---

## [5.8.2] - 2026-12-07

### Corrigido & Alterado
- **Correção do Pipeline GPU Media3 antes do `prepare()` (`PlayerScreen`, `PlayerViewModel`, `RetroVideoGlEffect`, `RetroFragmentShaders`):**
  - Movido `exoPlayer.setVideoEffects(listOf(retroGlEffect))` para antes de `exoPlayer.setMediaItem(...)` e `exoPlayer.prepare()`, garantindo a inicialização correta do `VideoSink` quando **Efeitos visuais avançados (Experimental)** está ativo e mantendo o shader em *passthrough* quando selecionado um filtro leve.
  - Pré-compilado o programa base na inicialização, adicionado `GLES20.glDisable(GLES20.GL_BLEND)` no `drawFrame`, `Handler(Looper.getMainLooper())` + log diagnóstico em falhas de shader e reforço visual em `Arcade CRT`, `Fita VHS` e `Película 70s`.
- **Nomenclatura sem Duplicidade nos Filtros (`ArchiveModels`, `strings.xml`, `values-pt/strings.xml`):**
  - Renomeados os 3 filtros leves e o modo de TV dos anos 90 para eliminar termos repetidos (`480i` duplicado): **`Scanlines · Forte (240p)`** (`SL 240p`), **`Scanlines · Fino`** (`SL FINE`), **`Scanlines · Grade RGB`** (`SL RGB`), **`TV de Tubo · Sala 90s`** (`CRT 90s`), **`Sinal RF · Antena VHF`**, **`Monitor Verde · P39`** e **`Película 70s · Colorida`**, mantendo compatibilidade total com chaves antigas.

---

## [5.8.1] - 2026-12-07

### Alterado & Corrigido
- **Menu de Filtros CRT no Player (`PlayerOsdBanner`, `PlayerScreen`, `ArchiveModels`):**
  - Removidas as linhas de descrição do menu rápido `CRT` no player para manter a lista limpa e compacta durante a reprodução.
  - Substituída a barra superior de intensidade por ajuste direto com **◀ / ▶** no controle remoto sobre o filtro focado (com rodapé no tema indicando a intensidade atual e preview ao vivo sem passar por outros filtros).
- **Tipografia do Tema & Regra de Identidade Visual (`Type.kt`, `RetroFilterPreviewCard`, `AGENTS.md`):**
  - Configurado o token `labelSmall` na tipografia do tema para evitar recaída na fonte padrão do sistema.
  - Registrada no `AGENTS.md` a regra obrigatória de fidelidade estrita ao Design System e aos 30 temas em toda nova funcionalidade.

---

## [5.8.0] - 2026-12-06

### Adicionado
- **3 Novos Filtros Scanlines Pixel-Perfect (Zero GPU) & Catálogo Consolidado (13 Modos):**
  - Adicionados ao topo do catálogo 3 filtros leves desenhados em pixels físicos inteiros sem alterar cores nem impactar a fluidez do vídeo: **`Scanlines 240p · Pixel-Perfect`** (`240p PX`), **`Scanlines 480i · Limpo`** (`480i PX`) e **`Grade RGB · Pixel-Perfect`** (`RGB PX`), somados a **`Desligado`** e aos 9 estilos retrô diferenciados (**`TV de Tubo · 480i`**, **`Arcade CRT · 80s`**, **`Fita VHS · Analógico`**, **`Sinal RF · Antena`**, **`Fósforo Verde · P39`**, **`Monitor Âmbar · P3`**, **`Cinema 16mm · P&B`**, **`Película Colorida 70s`** e **`Estúdio PVM · Trinitubo`**), com migração automática de chaves antigas no `DataStore` e backups `.json`.
- **Intensidade em 3 Níveis, Live Preview no Player, Prévia SMPTE & Carimbo OSD TV/VCR:**
  - Adicionado seletor de intensidade (**`Sutil`**, **`Normal`**, **`Forte`**) tanto no menu `CRT` do player quanto em **Configurações → Aparência & Temas**, acompanhado de **Live Preview** ao navegar via D-Pad, **mini monitor SMPTE** interativo em Configurações e **carimbo OSD clássico** (`AV1 · 480i`, `PLAY ▶ SP · VHS`, `240p · PIXEL`, etc.) + pulso rápido de sintonia ao iniciar ou trocar de vídeo com filtro ativo.
- **Efeitos Visuais Avançados (Experimental) via `media3-effect` (`RetroVideoGlEffect`):**
  - Adicionada opção **`Efeitos visuais avançados (Experimental)`** em **Configurações → Aparência & Temas** (desativada por padrão) para habilitar shaders GPU `mediump` otimizados por modo com *double-buffering*, teto interno de `720p` e fallback automático para o overlay estático leve.

---

## [5.7.2] - 2026-12-06

### Alterado
- **Renomeação em Paródia de Temas, Selos, Filtros CRT & Placeholder (`ArchiveModels`, `strings.xml`, `values-pt/strings.xml`):**
  - Substituídos nomes de marcas registradas por paródias mantendo intactos os `storageKey` internos e a compatibilidade com backups `.json`: *Nuvem Brasil 2000*, *DiretoTV HD 2008*, *DirSat PPV Índigo 2001* (`DIRETOTV PPV • 2001`), *TeeVoo Classic 2001* (`TEVO DVR • 2001`), *TeeVoo Steel 2001* (`TEVO GUIDE • 2001`), *ARC Jade 2004* (`ARC GUIDE • 2004`), *PeekVue Guide 90s* (`CUEVUE GUIDE • 24H`), *SurfTV / Plate 2000* (`TEIATV PLUS • 2000`), *PenultimateTV Slate 2002* (`PENULTIMATV • 2002`), *Tube Guide Silver 2006* (`TUBE GUIDE • 2006`), *Doors 95* (`SHELL95 • 4.0`), *Pear OS Hydro* (`PERA OS • 10.2`), *VMP 9/10* (`VMP 10 • DIGITAL MEDIA`) e *VMP Classic* (`VMP CLASSIC • v6.4.9`), além dos selos `TELETEXT P100 • ZEEFAX`, `RUBI-BOX DIGITAL v6.0` e `PPV CINEMA • SURROUND 5.1`.
  - Atualizados os filtros CRT (`Estúdio PVM · Trinitubo` / `Studio PVM · Trinitube`, descrição `Paleta de película quente anos 70 + grão fino` e frase de carregamento sem marca) e o placeholder de autor na Busca (`ex: Chaplin`).
- **Reorganização dos 30 Temas em 4 Famílias Balanceadas (`AppThemeGroup`, `SettingsComponents`, `AppThemeCatalogTest`):**
  - Reagrupados os 30 temas em múltiplos exatos de 3 para eliminar linhas incompletas na grade de 3 colunas da TV: **TV a Cabo & Satélite (12)**, **DVR, TV Interativa & Cinema (6)**, **Telas CRT, VHS & Teletexto (3)** e **Sistemas, Players & Estéticas Retrô (9)**.
- **Documentação & Landing Page (`APRESENTACAO.md`, `DESIGN.md`, `README*`, `docs/`):**
  - Sincronizados os nomes em paródia, novas famílias, filtros CRT e versão `v5.7.2` nos documentos PT/EN e no estúdio interativo em `docs/`.

---

## [5.7.1] - 2026-12-06

### Adicionado
- **Seletor Manual de Idioma do Aplicativo (`SettingsGeneralTab`, `MainActivity`, `AppLocale`):**
  - Adicionada a opção **Idioma do Aplicativo** (*App Language*) em **Configurações → Geral** com 3 escolhas: **Idioma do sistema** (padrão), **English** e **Português**.
  - Persistido no `DataStore` (`app_language`) e incluído no backup `.json` (`BackupPreferencesDto.appLanguage`), com troca instantânea na interface Compose sem reiniciar a Activity nem perder o foco no controle remoto (`LocalizedActivityContextWrapper` + `LocalConfiguration`/`LocalContext`).
  - Sincronizado automaticamente com a ordenação de legendas **`CC`** no `StreamSelector` e com o Controle Remoto Web (`RemoteControlManager` + `/api/status`).

---

## [5.7.0] - 2026-12-06

### Adicionado & Alterado
- **Internacionalização Completa com Inglês como Padrão Global (`res/values/` e `res/values-pt/`):**
  - Movidos os recursos em Português para `app/src/main/res/values-pt/strings.xml` (ativado automaticamente quando o sistema estiver em `pt-BR` ou `pt-PT`) e promovido `app/src/main/res/values/strings.xml` como idioma padrão global em **Inglês**, removendo a pasta redundante `values-en/`.
  - Traduzidas todas as **54 chaves** anteriormente faltantes (temas v5.0, 6 modos CRT extras, playlist/autoplay, sinopse/relógio, abas de perfil e badges) e expandidas todas as mensagens nostálgicas de carregamento em Inglês para **21 frases por cenário (126 no total)**, atingindo 100% de paridade.
  - Configurado `resourceConfigurations += listOf("en", "pt")` em `app/build.gradle.kts`.
- **Remoção da Seleção de Idioma de Legendas nas Configurações (`SettingsGeneralTab`, `StreamSelector`):**
  - Removida a seção *Idioma Preferido de Legendas* de **Configurações → Geral**, mantendo compatibilidade retroativa na importação de backups `.json` antigos.
  - A reprodução passa a iniciar com **legendas desativadas por padrão**, mantendo o seletor **`CC`** no player ordenado automaticamente pelo idioma do sistema (`AppLocale.kt`).
- **Eliminação de Textos Hardcoded em Kotlin (`LocalizedCatalogStrings`, ViewModels, Repositories):**
  - Localizados os títulos/badges das 9 seções curadas, Favoritos, sugestões RSS, subtítulos de Coleção/Perfil, contagem de faixas de áudio e mensagens de erro/fallback nos ViewModels e repositórios.
- **Controle Remoto Web Bilíngue (`remote.html`, `RemoteControlManager`, `RemoteControlServer`):**
  - Adicionado dicionário `I18N` (`en` padrão / `pt` automático) em `remote.html`, campo `locale` em `/api/status` (`RemoteStatusResponse`), versão dinâmica via `BuildConfig.VERSION_NAME` e respostas JSON localizadas via `strings.xml`.
- **Documentação Bilíngue & Teste de Paridade (`StringResourcesParityTest`):**
  - Criados [`README.pt-BR.md`](README.pt-BR.md), [`docs/en/PRESENTATION.md`](docs/en/PRESENTATION.md), [`docs/en/DESIGN.md`](docs/en/DESIGN.md) e [`docs/en/CHANGELOG.md`](docs/en/CHANGELOG.md), além de [`README.md`](README.md) em Inglês na raiz.
  - Adicionado `StringResourcesParityTest` validando 100% de paridade de chaves, contagens de `string-array` e placeholders entre EN e PT.

---

## [5.6.4] - 2026-12-06

### Corrigido & Melhorado
- **Unificação de Nomenclatura na Interface (`strings.xml`, `values-en/strings.xml`):**
  - Unificado o uso de **Início** (botões e navegação curta: `Fixar no Início`, `Fixada no Início`, `Visível no Início`, `Oculto no Início`, `Canais Ativos no Início`) e **Tela Inicial** (títulos e descrições) em Português, removendo ocorrências soltas de `Home`.
  - Atualizado o inglês para usar `sections` / `Home Section Order` no lugar de `rails` / `Home Rail Order` e corrigida a referência de `17 themes` para `30 themes`.
- **Controle Remoto Web (`remote.html`):**
  - Renomeados os atalhos superiores de `HOME` → **`INÍCIO`** e `GUIA` → **`BUSCA`**, alinhando os rótulos ao menu lateral da TV.
  - Substituído o botão duplicado `MENU` ao lado do D-Pad por **`OPÇÕES`**, dando acesso direto com o polegar ao modal de busca, RSS, `@username` e backup `.json`.
- **Documentação do Produto e Engenharia (`APRESENTACAO.md`, `DESIGN.md`, `README.md`):**
  - Reescrita a apresentação e o guia do usuário em linguagem simples voltada a benefícios (substituindo jargões como *Trilhos*, *Palco de Inspeção*, *Facetas Dinâmicas*, *Home Híbrida*, *Deduplicação de pilha*, *10-Foot UI* e termos internos de código), concentrando os detalhes técnicos na seção de Arquitetura.
  - Sincronizados números e fatos em toda a documentação (**30 temas**, **4 temas claros**, **4 abas** em Configurações, **10 modos CRT** e **9 seções curadas**), removendo referências obsoletas ao MVP v1 / *Cofre de Conservação 35mm*.

---

## [5.6.3] - 2026-12-06

### Corrigido
- **Reabertura de Itens e Coleções já Visitados na Navegação (`ArchiveNavHost`, `SecondaryNavigationPolicy`, `SecondaryNavigationPolicyTest`):**
  - Removido o bug em que `popBackStack(existing.id, inclusive = false)` passava o UUID interno da `NavBackStackEntry` para a sobrecarga por rota, fazendo cliques em itens ou coleções já visitados na sessão falharem silenciosamente.
  - Adotada a política **Abordagem 1** via `resolveSecondaryNavigationAction`:
    - Ignora apenas se o destino clicado já estiver no **topo atual** da pilha;
    - Executa `popBackStack()` direto quando o destino for a tela **imediatamente anterior** (`A -> B -> A` ou chip da coleção pai);
    - Reempilha normalmente via `navigate(...)` ao reabrir itens/coleções visitados mais abaixo (`A -> B -> C -> A`), preservando o botão **Voltar** do controle remoto;
    - Aplica teto de profundidade (`MAX_SECONDARY_BACK_STACK_DEPTH = 10`) ancorado na última aba principal (com fallback para `home`), prevenindo crescimento ilimitado em loops profundos.
  - Adicionados 7 testes unitários em `SecondaryNavigationPolicyTest` e validada conformidade SonarQube com 0 violações.

---

## [5.6.2] - 2026-12-06

### Refatorado & Qualidade de Código
- **Padronização Estrita de Complexidade Cognitiva (SonarQube `CC <= 15` e aninhamento `<= 2`) em 100% do App:**
  - Aplicados *Extract Method*, *Guard Clauses (Early Return)* e simplificação de condicionais em todas as camadas (`domain`, `data`, `ui/components`, `ui/screens`, `ui/navigation`), zerando violações em auditoria estática de todo `app/src/main/java`.
  - **Domínio & Dados:** modularizados `StreamSelector`, `ArchiveModels`, `RssFeedParser`, `RemoteControlServer`, `RemoteControlManager`, `CatalogRepositoryImpl` e `BackupRepositoryImpl`.
  - **ViewModels & Navegação:** simplificados `PlayerViewModel`, `SearchViewModel`, `HomeViewModel`, `CollectionViewModel`, `BackKeyLongPressDetector`, `MainActivity`, `ArchiveNavHost` e `TvAppShell`.
  - **Componentes & Telas:** fatiados `MediaFiltersPanel`, `VaultComponents`, `ArchiveMediaCard`, `TvVaultTextField`, `YearRangeFilterBar`, `ArchiveSplashOverlay`, `ScanlineOverlay`, `RetroVolumeOsd`, `QrCodeGenerator`, além das telas `HomeScreen`, `SearchScreen`, `FavoritesScreen`, `DetailsScreen`, `CollectionScreen`, `RssChannelsScreen` e `HistoryScreen`.
  - **Modularização de Telas Extensas:** dividida `SettingsScreen` por abas (`SettingsComponents.kt`, `SettingsGeneralTab.kt`, `SettingsHomeTab.kt`, `SettingsAppearanceTab.kt`, `SettingsRemoteBackupTab.kt`) e `PlayerScreen` por responsabilidades (`PlayerOsdBanner.kt`, `PlayerOverlays.kt`, `PlayerPlaylists.kt`), preservando integralmente o comportamento D-Pad, foco pós-overlay e assinaturas de testes.

---

## [5.6.1] - 2026-12-06

### Corrigido
- **Topo Sempre Visível na Tela de Detalhes (`DetailsScreen`, `DetailsViewModelTest`):**
  - Movida a linha única **`[← Voltar]` + Título** para fora da `LazyColumn` (alinhada ao comportamento da `CollectionScreen`), mantendo o cabeçalho permanentemente visível no topo da tela.
  - Aplicado o `LocalBringIntoViewSpec` diretamente em volta da `LazyColumn` por meio da função testável `calculateDetailsBringIntoViewDistance`, evitando que o foco inicial em **Assistir agora** ou o carregamento assíncrono de **Itens Similares** role a tela para baixo e esconda o pôster e o topo; restaurado o comportamento horizontal padrão na `LazyRow` de **Itens Similares** e adicionados 3 testes unitários em `DetailsViewModelTest`.

---

## [5.6.0] - 2026-12-06

### Adicionado & Melhorado
- **Cabeçalho Compacto em Linha Única (`Voltar` + Título — `CollectionScreen`, `DetailsScreen`):** movido o título da coleção, perfil `@user` e detalhes do arquivo para a mesma linha horizontal do botão **`Voltar`**, liberando ~`50–70 dp` verticais logo na primeira dobra da TV.
- **Geometria de Botões por Era nos 30 Temas (`VaultButtonShapeStyle`, `vaultButtonShape`):** eliminadas as *pills* automáticas fora de contexto através do controle explícito em todos os **76 botões** do app (`SHARP` `0 dp` nos 5 temas Teletexto/VHS/Âmbar/Win95/MPC, `PILL` nos 6 temas pós-2000 *Mac OS Aqua*, *Frutiger Aero*, *Media Center 2006*, *WMP 9/10*, *Y2K Chrome* e *Gen X Soft Club*, e `SOFT_RECT` `4–8 dp` nos 19 temas de TV a Cabo, Satélite, EPG e DVR).
- **Filtros sem Atrito & Busca Rápida (`MediaFiltersPanel`, `ActiveFiltersStrip`, `SearchScreen`, `CollectionScreen`):**
  - Agrupamento claro com rótulos (`Tipo`, `Idioma`, `Período`), seletor único por abas para facetas (`Assuntos`, `Criadores`, `Coleções`) e campos de texto avançados recolhidos sob **`Mais filtros (texto)`**.
  - **Recolhimento automático** do painel ao aplicar qualquer filtro (devolvendo foco D-Pad ao botão **`Filtros (N)`**) + faixa **`ActiveFiltersStrip`** acima da lista para remoção individual de cada filtro em 1 clique.
  - Botão **`Limpar`** rápido ao lado da barra de busca e **6 chips de exploração em 1 clique** na Busca inicial.
- **Correção de Foco na Playlist do Player (`PlayerScreen`):** substituído `exit = fadeOut()` por `ExitTransition.None` no `VideoPlaylistDrawer` e implementada restauração determinística pós-overlay (`BannerFocusTarget`: `PLAY_PAUSE` ao trocar de item pela playlist, `PLAYLIST` / `SUBTITLES` / `SCANLINE` ao fechar sem trocar, além de ancoragem segura ao concluir troca assíncrona de `videoStream`).

---

## [5.5.1] - 2026-12-05

### Corrigido & Simplificado
- **Remoção de Menções à Pesquisa por Voz (`strings.xml`, `values-en/strings.xml`, `SearchViewModelTest`):** atualizado o texto inicial da aba de Busca (`search_empty_prompt`) para orientar apenas a pesquisa por texto, assunto, link ou `@username`, e removidas as strings legadas sem uso de busca por voz (`search_voice_button`, `search_voice_prompt`, `search_voice_unavailable`).
- **Remoção de "Qualidade Preferida de Reprodução" em Configurações (`SettingsScreen`, `SettingsViewModel`):** removida a seção da aba **Geral** que sugeria troca manual entre 720p/1080p onde os itens do Internet Archive oferecem apenas stream direto único, mantendo a seleção automática no `StreamSelector` e compatibilidade total com backups `.json` existentes.

---

## [5.5.0] - 2026-12-05

### Adicionado & Melhorado
- **Foco `Sidebar → Home (▶)` Corrigido (`HomeScreen`, `TvAppShell`):** removido o aninhamento de `Modifier.focusRestorer()` entre `LazyColumn` e `LazyRow` em favor de `.focusGroup()` + `.focusProperties { enter = ... }` com registro seguro dos cards montados (`resolveHomeReturnFocusKey`), garantindo que voltar da barra lateral para a direita restaure imediatamente o destaque visual no último card focado (ou no primeiro disponível).
- **Cold Start Mais Rápido com Logo D2 (`splash_wordmark_d2.xml`, `ArchiveStreamApp`, `MainActivity`):** convertido `@drawable/splash_wordmark_d2` de PNGs densos para um **VectorDrawable XML leve (~5 KB)** sem decodificação de bitmap, pré-aquecido o `DataStore` em `Dispatchers.IO` logo no `Application.onCreate()` e adiada a inicialização do `RemoteControlController` via `dagger.Lazy` fora da Main Thread.
- **Splash Screen Estendida Aguardando Home Parcial + Mensagens Aleatórias (`SplashTimingPolicy`, `SplashLoadingMessages`, `HomeViewModel`):**
  - `HomeViewModel.loadCuratedRails()` agora emite cada trilho curado progressivamente assim que sua API responde, e `isHomePartiallyReadyForSplash()` só libera a splash após **pelo menos 2 trilhos de rede** carregarem (ou conclusão total / modo offline).
  - Janela adaptativa ampliada para `2,4 s` mínimos e `7,5 s` máximos (`4,8 s` no **`Testar Splash`**), mantendo skip silencioso em `OK`/`Back` após `500 ms` e barra de progresso viva até 100%.
  - Adicionadas **50 mensagens engraçadas e contextuais** (**5 por splash**, em PT-BR e EN) exibidas em ordem aleatória com rotação suave a cada `2,1 s` em todos os 10 visuais (`BRAND_SMPTE`, os 6 arquétipos e suas subvariantes), com testes unitários em `SplashTimingPolicyTest` e `HomeViewModelTest`.

---

## [5.4.1] - 2026-12-05

### Corrigido & Melhorado
- **Cold Start com Logo Horizontal `ARCHIVESTREAM` (D2):** substituído o ícone reduzido `A S` de *cold start* em `Theme.ArchiveStream.Splash` pelo novo ativo `@drawable/splash_wordmark_d2` (canvas transparente nas densidades `xhdpi`/`xxhdpi`/`xxxhdpi` dentro da *safe zone* circular do Android 12+ TV), alinhando a transição inicial diretamente com as Splash Screens do app.
- **Tela de Detalhes Sempre com o Topo Visível (`DetailsScreen`):** adicionado `rememberLazyListState()`, `DetailsTopLockedBringIntoViewSpec` (`0f`) no bloco superior (`Voltar` + Hero), `scrollToItem(0, 0)` no carregamento inicial, retorno suave ao topo ao subir das listas inferiores e compactação do Hero para evitar que o foco em `Assistir agora` oculte o cabeçalho e o topo do pôster.
- **Navegação Simplificada (Opção C — `BackKeyLongPressDetector`):** removido o `NavigationBreadcrumbBar` de Coleções e Detalhes em favor de um topo limpo apenas com o botão **`Voltar`**; toque curto em `Back` no controle volta 1 página preservando a posição e **segurar `Back` (`>= 450 ms`)** retorna direto à Home (com cobertura em `BackKeyLongPressDetectorTest`).

---

## [5.4.0] - 2026-12-05

### Adicionado
- **6 Arquétipos Consolidados de Splash Screen por Tema (`ThemeSplashArchetype`, `ArchiveSplashOverlay`):**
  - Todos os **30 temas** agora possuem Splash Screen dedicada agrupada em **6 arquétipos visuais** (`DECODER_EPG` [14], `PHOSPHOR_VCR` [3], `DVR_CINEMA` [5], `CLASSIC_WIN32` [2], `AERO_AQUA` [4] e `Y2K_SOFTCLUB` [2]), mantendo `VT323`, cópia contextual de carregamento → estado pronto, zero nomes de tema ou menções a `archive.org` na tela e barras cromáticas puras sem texto no `Teletexto P100`.
- **Versão Dinâmica em Todas as Splash Screens (`formatSplashVersion`):**
  - Centralizada a formatação de `BuildConfig.VERSION_NAME` em todas as telas de splash (`BRAND_SMPTE` e os 6 arquétipos), garantindo que qualquer atualização de versão do app reflita automaticamente em todas elas.
- **Seletor & Prévia ao Vivo em Configurações (`SplashStyle`):**
  - Adicionado em **Configurações → Aparência & Temas** o seletor **Estilo da Splash Screen** (`Seguir tema ativo` / `Oficial da Marca (SMPTE)`) persistido no `DataStore` e no backup `.json`, além do botão **`Testar Splash`** para pré-visualização imediata.
- **Documentação & Testes:**
  - Registrados os 6 arquétipos finalizados em `.docs/brand/splash_conceitos.md` e `DESIGN.md`, e adicionados testes unitários para mapeamento exaustivo dos 30 temas, `SplashStyle`, `formatSplashVersion`, `SettingsViewModel` e `BackupModels`.

---

## [5.3.0] - 2026-12-05

### Adicionado
- **Splash Screen Oficial Broadcast SMPTE em 2 Camadas (`ArchiveSplashOverlay`, `Theme.ArchiveStream.Splash`):**
  - **Camada 1 (Cold Start):** integração de `androidx.core:core-splashscreen:1.0.1` com fundo `#000000` e `@drawable/ic_launcher_foreground`, mantendo a transição contínua até a resolução inicial do tema no `DataStore` (teto de `300 ms`), eliminando flash inicial e recortes indesejados.
  - **Camada 2 (Broadcast Slate & SMPTE Bar):** entrada com moldura branca `0 dp` em `VT323` (`ARCHIVESTREAM`), faixa única de `4 dp` com 7 barras SMPTE dessaturadas e rodapé discreto (`CH 01 · archive.org` / `16:9 · v5.3.0`) dentro das margens de *overscan*, animada na curva única `CubicBezierEasing(0.22f, 1f, 0.36f, 1f)`.
  - **Pré-carregamento Paralelo & Foco D-Pad Limpo (`SplashTimingPolicy`):** a `HomeScreen` carrega em paralelo por baixo da splash (`1200 ms` mínimos, saída imediata ao primeiro conteúdo pronto com teto rígido de `2000 ms`, e skip silencioso por `OK`/`Back` após `500 ms`), entregando foco D-Pad diretamente no primeiro card ao final do *crossfade*.
  - **Conceito Futuro por Tema Registrado:** especificação da **Opção 3 (`DECODER_THEME_POST`)** preservada em `.docs/brand/splash_conceitos.md` e `DESIGN.md` para futura splash adaptável aos 30 temas.
- **Testes Unitários:** adicionado `SplashTimingPolicyTest` cobrindo janela de skip, tempo mínimo, teto máximo em rede lenta e cálculo de espera.

---

## [5.2.0] - 2026-12-05

### Adicionado
- **Banner Oficial do Android TV (`@drawable/tv_banner` — Opção D2):**
  - Substituído o vetor placeholder antigo pelo banner oficial **`ARCHIVESTREAM`** renderizado na fonte `VT323` em branco sobre fundo preto puro (`#000000`) com moldura retangular branca nas densidades `drawable-xhdpi` (`640×360 px`), `drawable-xxhdpi` (`960×540 px`) e `drawable-xxxhdpi` (`1280×720 px`).
- **Ícone Adaptativo Oficial (`@mipmap/ic_launcher` — Logo `A S` Espaçada):**
  - Integrado o novo ícone adaptativo seguindo a mesma identidade monocromática em `VT323` (`drawable/ic_launcher_background.xml` em `#000000` + `drawable-{xhdpi,xxhdpi,xxxhdpi}/ic_launcher_foreground.png` transparentes), enquadrado em `46×46 dp` dentro da *safe zone* circular de `66 dp` para recorte perfeito em launchers circulares e arredondados do Android TV / Google TV.
- **Brand Kit Oficial (`.docs/brand/`):**
  - Registrados em repositório o banner oficial D2 (`tv_banner_oficial_d2.png`), a variação oficial D1 (`tv_banner_variacao_d1.png`), a logo reduzida oficial (`logo_as_spaced.png`), a variação compacta (`logo_as_compact.png`), o ícone Play Store `512×512 px` (`play_store_icon_512.png`) e os conceitos alternativos em `conceitos/`.

---

## [5.1.0] - 2026-12-04

### Adicionado
- **Navegação Global Sem Becos Sem Saída (`NavigationBreadcrumbBar`, `ArchiveNavHost`):**
  - Mantida a **barra lateral compacta de `72 dp`** visível também em **Coleções** e **Detalhes** (ocultando apenas no Player), permitindo retornar direto para **Início**, **Busca**, **Favoritos**, **Histórico**, **Canais RSS** ou **Configurações** em 1 clique mesmo após navegar por múltiplos níveis.
  - Adicionada trilha clicável (**Breadcrumb**) no topo de `CollectionScreen` e `DetailsScreen` com os títulos humanos registrados reativamente e atalho rápido para `Início` ou níveis intermediários.
  - Adicionada deduplicação inteligente da pilha de navegação: revisitar uma coleção ou item já presente na trilha volta até ele em vez de empilhar ciclos duplicados.
- **Hierarquia Completa do Internet Archive (`CollectionScreen`, `DetailsScreen`, `CatalogRepositoryImpl`):**
  - **Perfis de Usuário com 3 Abas (`Uploads` · `Coleções` · `Favoritos Públicos`):** ao abrir `@username` ou `uploader:`, agora é possível explorar também os **favoritos públicos** do perfil (`pageElements.favorites` / `collection:fav-{user}`).
  - **Coleções-Pai & Múltiplas Coleções:** `CollectionScreen` exibe chips clicáveis **Pertence a:** para subir na hierarquia do Internet Archive; `DetailsScreen` exibe até 3 coleções reais clicáveis além do perfil do uploader.
  - **Busca Direta por Criador:** o nome do criador/diretor em `DetailsScreen` agora é clicável (`Mais de <Criador>`), abrindo a Busca já filtrada por aquele autor.

### Melhorado
- **Fluidez em Itens Multi-Arquivo & Play Rápido na Coleção:**
  - Em itens multi-vídeo na `DetailsScreen`, o episódio salvo no histórico recebe destaque visual (**`EM ANDAMENTO`**) e o botão principal indica exatamente o episódio que será retomado (`Continuar · Ep. XX (mm:ss)`), removendo nomes técnicos crus redundantes.
  - Na `CollectionScreen`, o modo Lista preserva o índice focado ao voltar de Detalhes (`rememberSaveable`) e permite **Play direto** do item focado pelo controle (`PLAY` / `PLAY_PAUSE`) ou pelo botão **`Assistir`** no painel lateral.

---

## [5.0.1] - 2026-12-04

### Melhorado
- **Proporções Físicas Originais no Controle Remoto Mobile (`remote.html`):**
  - Restauradas as alturas táteis originais dos botões (`48 px`, `38 px` e `36 px`) para preservar a sensação de controle remoto IR físico real, mantendo o chassi ocupando toda a tela (`min-height: 100dvh`) com distribuição equilibrada entre os blocos (sem espaços mortos e sem distorcer os botões) e preservando o atalho **`OPÇÕES`** em modal.

---

## [5.0.0] - 2026-12-04

### Adicionado
- **13 Novos Temas Históricos — Coleção *Guias EPG, DVR & WebTV (1998–2008)* (Total: 30 Temas):**
  - Criada a 4ª família de temas (`AppThemeGroup.EPG_GUIDES_2000S`) em **Configurações → Aparência & Temas**, levando o catálogo de 17 para **30 temas completos** (26 escuros + 4 claros):
    - **DirecTV HD 2008**, **RCA Jade 2004**, **Satélite Turquesa 2003**, **Program Guide 2005**, **DTV Esmeralda 2000**, **Banner Cobalto 2005**, **TiVo Clássico 2001**, **TiVo Steel 2001**, **SKY Brasil 2000**, **TV Guide Silver 2006** *(novo tema claro)*, **WebTV / Dish 2000**, **UltimateTV Slate 2002** e **DirecTV PPV Índigo 2001**.
  - Sincronização automática de todos os 30 temas com o **Banner OSD do Player** e com o **Controle Remoto Web pelo celular**.

### Melhorado
- **Controle Remoto Mobile em Tela Cheia (`remote.html`):**
  - Redesenho *edge-to-edge* ocupando **100% da tela (`100vw × 100dvh`)** com `viewport-fit=cover` e `safe-area-inset-*`, eliminando espaços vazios nas laterais, topo e base.
  - Removidos os painéis inferiores fixos de **Busca / RSS / `@user`** e **Backup (Exportar / Importar `.json`)** da tela principal do controle; todas essas funções agora abrem por meio do botão de atalho **`OPÇÕES`** no cabeçalho em um modal limpo (`<dialog>`) sincronizado ao tema ativo.

---

## [4.7.3] - 2026-12-04

### Corrigido
- **Restauração de Foco ao Selecionar Filtro CRT no Player (`PlayerScreen`):**
  - Corrigido o bug em que o cursor D-Pad perdia o foco após escolher um filtro no menu suspenso `OsdScanlineMenu` (impedindo continuar navegando pelo banner do player). O menu agora fecha sem atraso de animação sobre o nó focado (`ExitTransition.None`) e restaura o foco de forma garantida no botão `CRT` via `LaunchedEffect`.

### Melhorado
- **Estilo *Ghost* nos Botões Secundários e Utilitários (Grupo A — `unslop`):**
  - Removido o fundo em pílula em repouso (`ghostVaultButtonColors` + `ghostVaultButtonShape`) dos botões secundários/utilitários em **Coleção** (`Voltar`, `Visão Lista/Grade`, `Favoritar`, `Perfil do Uploader`, `Filtros` inativo, `Limpar`, sub-coleções), **Detalhes** (`Voltar`, `Salvar nos Favoritos`, `Abrir Coleção`, `Perfil`), **Histórico** (`Limpar Histórico`), **Favoritos** (`Fixar na Home`), **Canais RSS** (`Remover`, sugestões já adicionadas), **Configurações** (`Limpar`, `Restaurar ordem`, `↑`/`↓`, `Testar OSD`, `Gerar Novo Código`), **Filtros** (`Limpar`) e **Player** (`Fechar` drawer, `Cancelar` Up Next, `Voltar` erro).

---

## [4.7.2] - 2026-12-04

### Melhorado
- **Botões Transparentes em Repouso (`ghostVaultButtonColors` / `ghostVaultButtonShape`):**
  - Aplicado estilo *ghost* (sem fundo em pílula quando sem foco, acendendo em `HighlightYellow` ao focar no D-Pad) nos botões de ação do **Banner OSD do Player** e no botão **`Abrir Coleção`** na Tela Inicial (`HomeScreen`).
- **Hierarquia do Banner OSD do Player (`PlayerScreen`):**
  - Reordenado o layout interno do banner: **informações do arquivo no topo** → **barra de progresso (`OsdSeekBar`) no meio** → **controles de ação sem fundo na base**, deixando o seeker imediatamente acima dos botões para navegação D-Pad ainda mais direta.

---

## [4.7.1] - 2026-12-04

### Melhorado
- **Refinamento `unslop` do Banner OSD do Player (`PlayerScreen`, `PlayerViewModel`):**
  - Removido o cartão esquerdo de canal (`OsdChannelBox`) e o indicador `▶`/`❚❚` redundante da faixa do título, tornando o banner horizontal único, mais largo e livre de rótulos variáveis.
  - **Botões compactos sem redundância:** **Play/Pause** e **Closed Caption (`CC`)** exibidos apenas com ícone (sem label); o botão `CC` aparece somente quando há legendas disponíveis e diferencia visualmente o estado ativo do desativado.
  - **Playlist compacta à direita:** exibida na linha de ações inferiores como ícone + contador tabular (`02/12`), mantendo a navegação D-Pad em 2 níveis diretos (barra de progresso ↔ ações).
  - **Menu Suspenso de Filtros CRT (`OsdScanlineMenu`):** pressionar o botão `CRT` agora abre um menu suspenso OSD acima do botão com todos os 10 filtros e move o foco automaticamente para o filtro ativo.

---

## [4.7.0] - 2026-12-04

### Adicionado
- **Novo Visual do Player — Estilo Retrô TV a Cabo / VCR OSD (`PlayerScreen`, `PlayerViewModel`):**
  - Substituídos os gradientes genéricos de topo e base por um **Banner OSD de Decodificador** inspirado na TV a cabo brasileira dos anos 90 e 2000 (SKY / NET / DirecTV), com moldura nítida `2 dp`, cartão de canal/coleção encaixado à esquerda (com número tabular e setas amarelas `▲`/`▼` quando há playlist) e faixa rebaixada de programa com indicador `▶`.
  - **Aba de Relógio (`HH:mm`) Configurável:** exibida no canto superior direito do banner OSD (habilitada por padrão), com controle para ligar/desligar em **Configurações → Aparência & Temas** (persistido em `DataStore` e incluído no Backup `.json`).
  - **Painel Flutuante `+ Sinopse`:** novo botão com ícone `+` em destaque que exibe uma caixa OSD acima do banner com sinopse completa, ano, criador, resolução e formato do stream (sem requisições extras de rede).
  - **Adaptação Integral aos 17 Temas:** a paleta do banner OSD acompanha automaticamente todos os 17 temas do app (`VaultPalette`), incluindo contraste dedicado para os temas claros (`WMP Classic`, `Mac OS Aqua` e `Windows 95`).

### Alterado
- **Controles Enxutos & Barra de Progresso Retangular (`OsdSeekBar`):**
  - Removidos os botões redundantes `-10s` e `+10s` (no vídeo e no áudio), priorizando o seek direto na nova barra de progresso retangular emoldurada (`DPAD_LEFT` / `DPAD_RIGHT` com dica `◀ -15s / +15s ▶` no foco; teclas físicas `REWIND`/`FAST_FORWARD` seguem ativas).
  - Selo VCR `PAUSE` exibido no canto superior direito apenas quando o vídeo está pausado com o banner oculto, sem glow borrado (`OsdTextShadow` nítido).

---

## [4.6.2] - 2026-12-04

### Melhorado
- **Barra de Título Inferior nos Cards (`ArchiveMediaCard`):**
  - Adicionado o rodapé sólido `CardTitleFooter` (estilo `EpgHeaderBar`) na parte inferior de todos os cards, exibindo o **título do vídeo/arquivo** com alto contraste sem sobrepor texto à capa.
  - Ao focar no D-Pad, a barra inferior acende em `HighlightYellow` com texto em `ManilaInk` (e `ScrollingText` rolando títulos longos), mantendo a capa limpa no topo (proporção ~16:9), carimbo discreto de ano/RSS no canto superior direito e barra de progresso de `4 dp` na base da miniatura.

---

## [4.6.1] - 2026-12-04

### Melhorado
- **Restauração da Estética Broadcast/Retrô com Croma 3D e Cores Highlight (`BevelModifiers`, `Type`, `VaultComponents`, `TvAppShell`, todas as telas):**
  - Restaurado o croma 3D completo em `bevelPanel`/`bevelInset` (`2 dp` com cores vivas do tema e contorno `rimOuter` sólido) e a tipografia OSD (`Bold` + `OsdTextShadow` nos headings de temas escuros).
  - Restaurada a logo `AS` com moldura em gradiente (`HighlightYellow → BrandAmber → BrandOrange`) e o destaque preenchido no item selecionado da sidebar — **mantendo a barra lateral permanentemente recolhida em `72 dp`**.
  - Restaurados os títulos e metadados em `HighlightYellowBright`/`VaultCeladon`, os badges coloridos (`VaultChipBadge`), as bordas `1.5 dp` `RimOuter` nos cards, o `OsdGreenGlowShadow` nos badges OSD do player e a caixa `bevelInset` ao redor da sinopse no `InspectionStage` e em `DetailsScreen`.
  - Mantidos os ganhos estruturais da `v4.6.0`: **cards 100% capa (full-bleed)** com carimbo discreto no canto superior direito, grade de espaçamento `4 dp`, ícones padronizados (`16 / 18 / 20 dp`) e primitivas unificadas em `VaultComponents.kt`.

---

## [4.6.0] - 2026-12-02

### Melhorado
- **Auditoria Completa `unslop` & Consolidação do Design System (`VaultComponents.kt`, `Spacing.kt`, `Type.kt`, `BevelModifiers.kt`):**
  - Alinhamento estrito de espaçamentos, paddings e gaps à grade de `4 dp` (`RailHeadingBottom = 12 dp`, `CompactPadding = 8 dp`, `PanelPadding = 20 dp`, `RowPaddingH = 16 dp`, `RowPaddingV = 12 dp`) e padronização de ícones em `16 dp`, `18 dp` e `20 dp`.
  - Hierarquia visual unificada em todas as telas: títulos de página e de seção padronizados em `ManilaFocus` (cor primária neutra), reservando a cor de acento (`HighlightYellow`) para foco D-Pad, item selecionado e barras de progresso.
  - Redução de cromo pesado: bordas inativas convertidas para *hairlines* sutis (`vaultHairlineColor()`), remoção de caixas `bevelInset` ao redor de sinopses e suavização dos traços internos de `bevelPanel`/`bevelInset` (preservando os blocos retos `0 dp` em temas Teletexto/Flat).
  - Tipografia refinada (`SemiBold` para headings, `Medium` para títulos de cards/linhas, sem sombra OSD em headings comuns, badges e subtítulos em *sentence case*).
  - Extração de primitivas compartilhadas em `VaultComponents.kt` (`VaultChipBadge`, `VaultKeycap`, `VaultStateCard`, `VaultListRow` e helpers de botão).
- **Barra Lateral Fixa Recolhida (`TvAppShell`):**
  - Sidebar mantida permanentemente recolhida em `72 dp` (sem animação de expansão e sem relayout do conteúdo ao navegar), com emblema plano `AS` sem gradiente multicolorido, divisor `1 dp` em hairline e itens inativos sem borda em repouso.
- **Home, Palco de Inspeção & Cards Full-Bleed (`HomeScreen`, `InspectionStage`, `ArchiveMediaCard`):**
  - Removido o cabeçalho redundante `CardProvenanceHeader` dos cards: as capas agora ocupam 100% do card com carimbo catalográfico discreto (ano / ícone RSS) no canto superior direito e barra de progresso `4 dp`.
  - `InspectionStage` limpo sem caixa interna na sinopse, sem `ID:` técnico na Home e com keycap `[OK]` + `"Abrir detalhes"`.
- **Demais Telas (`Details`, `Collection`, `Search`, `Favorites`, `History`, `RssChannels`, `Settings`, `Player`):**
  - Unificação de listas com `VaultListRow` (arquivos/faixas em Detalhes, visão Playlist em Coleção, faixas de áudio e drawer de playlist no Player) e estados vazios/erro com `VaultStateCard`.
  - Localização dos rótulos de `MediaKind` (`Vídeo`, `Áudio`, `Coleção`), remoção de `★` decorativos em Configurações, ícone `Check` em sugestões RSS já adicionadas, remoção de bordas duplas em drawers/previews e remoção de glow excessivo nos badges OSD do Player.

---

## [4.5.0] - 2026-11-29

### Adicionado
- **Acesso ao Perfil do Uploader (Arquivo e Collection):**
  - Extraído o campo oficial `uploader` da Metadata API do Internet Archive (`ItemMetadataHeaderDto` → `ArchiveMediaDetails`) com formatação amigável que oculta o domínio de e-mail na exibição.
  - Suporte nativo a consultas `uploader:` no `CatalogRepositoryImpl`, listando todos os uploads públicos e coleções criadas pelo usuário dentro da `CollectionScreen` (com filtros, grade/lista, playlist e favoritos).
  - Novo botão **`Perfil: <handle>`** adicionado nas telas de **Detalhes** (com `FlowRow` adaptável) e de **Coleção**.
- **+90 novas mensagens nostálgicas de carregamento (`+15` por cenário):**
  - Cada um dos 6 cenários de carregamento (`Home`, `Detalhes`, `Player`, `Coleção`, `Busca` e `Favoritos`) passou de 6 para **21 frases aleatórias**, totalizando **126 mensagens temáticas** de TV de tubo, VHS, videolocadora, antena e broadcast.

---

## [4.4.1] - 2026-11-29

### Corrigido
- **Travamento (ANR) e fechamento ao navegar pela Sidebar para Home e Favoritos (`TvAppShell`, `HomeScreen`, `FavoritesScreen`):**
  - Removidos `.focusProperties { enter = Cancel }`, `.focusGroup()` e `.focusRestorer()` da barra lateral e do wrapper raiz do `NavHost`, que entravam em conflito de busca de foco no Compose 1.7 ao navegar para telas com `LazyColumn`/`LazyRow`.
  - Transferência de foco ao clicar em um menu da sidebar agora usa `focusManager.moveFocus(FocusDirection.Right)` de forma nativa, recolhendo a barra sem destruir elementos focados durante o clique.
  - Foco inicial em `HomeScreen` e `FavoritesScreen` entregue diretamente ao primeiro elemento focável real.
- **Re-subscrição e recomposição pesada ao alternar temas (`MainActivity`, `Theme`):** memorizados o `Flow` de tema (`remember` + `distinctUntilChanged`), `ColorScheme`, `Typography` e `Density`.
- **Bloqueio de Main Thread ao ativar Controle Remoto (`RemoteControlManager`):** abertura do `ServerSocket` e detecção de IP local movidas para `Dispatchers.IO`.

### Adicionado
- **Diagnóstico leve de crash (`ArchiveStreamApp`, `RemoteControlServer`):** gravação do último stacktrace não tratado em `filesDir/last_crash.txt`, consultável via `GET /api/crash?token=...` pelo navegador do celular quando o controle remoto estiver ativo.

---

## [4.4.0] - 2026-11-29

### Corrigido
- **Fechamento inesperado ao navegar pelos menus (`TvAppShell`):** removido `.focusRestorer()` do `Box` raiz que envolvia todo o `NavHost` (que retinha referências a nós destruídos de telas anteriores no Compose 1.7) e restringida a recuperação automática de foco a telas com sidebar ativa.
- **Fechamento inesperado após alguns segundos de reprodução (`PlayerScreen`, `ArchiveStreamApp`, `ArchiveMediaCard`, `InspectionStage`):**
  - Configurado `DefaultLoadControl` no `ExoPlayer` com teto de **16 MB** (`targetBufferBytes`) e janela de buffer otimizada (10s–25s) para evitar estourar a RAM/LMK em TV Boxes durante vídeos de alto bitrate.
  - Implementado `ImageLoaderFactory` (Coil) em `ArchiveStreamApp` limitando o cache de memória a **12% da RAM**, cache em disco a 40 MB e formato `RGB_565` (metade da RAM por imagem), somado a redimensionamento explícito nos cards (`360×220`) e no Palco de Inspeção (`480×280`).
- **Foco imediato ao abrir a Playlist no Player (`PlayerScreen`):** a barra de controles inferior é ocultada enquanto o painel `VideoPlaylistDrawer` está aberto e o seletor D-Pad rola e foca imediatamente no item ativo dentro da playlist.

### Melhorado
- **Performance de GPU e fluidez nos menus (`ScrollingText`, `PlayerScreen`):**
  - Removidos `CompositingStrategy.Offscreen` e `BlendMode.DstIn` dos textos sem foco (eliminando dezenas de framebuffers offscreen simultâneos na GPU), usando `TextOverflow.Ellipsis` nativo quando sem foco e mantendo `basicMarquee` quando focado.
  - Loop de progresso no `PlayerScreen` otimizado para `1000ms`, evitando recomposições em tela cheia enquanto os controles estão ocultos, com persistência de histórico a cada `15s`.
- **Controles do Player simplificados (`PlayerScreen`):** removidos os botões **Anterior** e **Próximo** da barra de controles (substituídos pelo acesso direto à **Playlist**; teclas físicas `MEDIA_NEXT`/`MEDIA_PREVIOUS` continuam ativas).

---

## [4.3.0] - 2026-11-29

### Adicionado
- **Painel de Playlist de Vídeos dentro do Player (`PlayerScreen`, `PlayerViewModel`, `PlayerQueueHolder`):**
  - Novo botão **Playlist · X/Y** nos controles do reprodutor de vídeo (exibido tanto para itens multi-vídeo quanto para listas da Home, Coleções, Favoritos e Busca).
  - Painel lateral direito navegável por D-Pad (`VideoPlaylistDrawer`) listando todos os vídeos da lista atual com badge **TOCANDO**, seleção direta por `OK` e fechamento por `Voltar` sem sair da reprodução.
- **Opção "A seguir" (Reprodução em Sequência) configurável (`DataStore`, `SettingsScreen`, `PlayerScreen`):**
  - Novo controle **Reprodução em Sequência (A seguir)** em **Configurações → Geral** e toggle rápido **`A seguir: ON / OFF`** dentro da Playlist do Player (também sincronizado no backup `.json`).
  - Card flutuante **"A SEGUIR"** com contagem regressiva nos últimos 15 segundos agora funciona de forma unificada tanto para múltiplos arquivos do mesmo item quanto para o próximo vídeo da lista/coleção.

### Corrigido
- **Perda de foco D-Pad ao retornar para a Home (de qualquer tela):**
  - Em `TvAppShell`, adicionada recuperação global de foco em toda mudança de `currentRoute` (retorno do Player, Configurações, Detalhes, Coleção, Busca, Favoritos, Histórico ou RSS).
  - Em `HomeScreen`, `initialFocusDelivered` deixou de usar `rememberSaveable`, garantindo restauração imediata do foco na lista/card ao voltar para a Home.

---

## [4.2.0] - 2026-11-29

### Adicionado
- **Exportação e Importação de Backup `.json` via Celular / QR Code (`BackupRepositoryImpl`, `RemoteControlServer`, `remote.html`):**
  - Novos endpoints locais autenticados por token no servidor do controle remoto: `GET /api/backup` (gera e baixa `archivestream-backup-YYYY-MM-DD.json` com `schemaVersion = 1`) e `POST /api/backup?mode=merge|replace` (restaura preferências do `DataStore` + favoritos locais, coleções favoritas, canais Media RSS e histórico do `Room` em transação atômica).
  - Novo painel **BACKUP (.JSON)** adicionado na parte inferior da interface web do controle remoto (`assets/remote.html`), adaptado a todos os 17 temas, com seletor de modo (**Mesclar** padrão ou **Substituir tudo**), botões **EXPORTAR .JSON** e **IMPORTAR .JSON**, atualização automática do tema após restauração e feedback ao vivo no card do QR Code na TV.

### Melhorado
- **Sidebar com recolhimento automático e foco direto na tela selecionada (`TvAppShell`):** ao abrir qualquer menu pela barra lateral expandida, ela agora se recolhe automaticamente e transfere o foco D-Pad direto para a interface principal selecionada.

---

## [4.1.0] - 2026-11-29

### Adicionado
- **Catálogo expandido de filtros CRT / Scanlines (anos 70, 80, 90 e 2000):**
  - 6 novos presets icônicos somados aos 4 existentes (total de 10 opções, todos via `BitmapShader` estático em pixels físicos e zero impacto de FPS): **Shadow Mask · TV 70s**, **Fósforo Verde · P39 (70s/80s)**, **Arcade CRT · 80s**, **Slot Mask · TV 90s**, **Sony PVM · Broadcast** e **VHS · Tubo Quente**, além de **Sony Trinitron · RGB**, **CRT 240p · Clássico**, **TV 480i · Anos 2000** e **Desligado**.
  - Largura fixa do badge `CRT:` no player ajustada para `"CRT: ARCADE"`, evitando pulo de layout ao ciclar presets.
- **Favoritos na Tela Inicial (Home) com ordenação nas Configurações:**
  - Novas seções configuráveis na Home: **Meus Favoritos (Salvos nesta TV)** (atualizada em tempo real) e **Favoritos de `@username`** (quando a conta pública do Internet Archive estiver configurada).
  - Controles de ligar/desligar e ordenação (**Subir / Descer**) em **Configurações → Tela Inicial** para posicionar **Meus Favoritos**, **Favoritos Públicos** e **Coleções Favoritas** em qualquer posição da Home.
  - Botão de fixar na Home nos cards de **Coleções Favoritas** (`FavoritesScreen`) agora exibe rótulo explícito (**Fixar na Home** / **Fixada na Home**).

### Melhorado
- **Ajustes de textos nas interfaces (UX Copy):**
  - Removido `(Somente Leitura)` de **Conta Pública do Internet Archive** e `(Sem Instalar App)` de **Controle Remoto pelo Celular**.
  - Qualidade de reprodução simplificada para **`HD · 720p (Recomendado)`** e **`Full HD · 1080p`**.
  - Termo técnico *"trilhos"* substituído por **"seções"** em **Canais Media RSS** e **Configurações → Tela Inicial**.
- **Visão Lista em Coleções (`CollectionScreen`):** removidos os botões redundantes/inacessíveis *Reproduzir* e *Detalhes* do painel de preview à direita, ampliando a capa, o badge de metadados e a sinopse (com dica de rodapé para abrir Detalhes via OK).

### Corrigido
- **Sidebar expandindo sozinha (`TvAppShell`, `SettingsScreen`, `TvVaultTextField`):**
  - Adicionada guarda de foco na barra lateral (`focusGroup` + `focusProperties.enter`), permitindo expansão apenas quando o usuário navega explicitamente para a esquerda (`D-Pad Left`) ou já está dentro da sidebar.
  - Unificado o botão **Ativar Controle pelo Celular / Desativar Servidor** em um único componente persistente, eliminando a perda de foco que abria a sidebar ao alternar o servidor.
  - Corrigida a restauração de foco ao sair da edição do `TvVaultTextField` (via `LaunchedEffect` pós-recomposição) e mantida a retenção de foco ao limpar username, restaurar ordem padrão e mover seções até o topo/fundo em Configurações.

---

## [4.0.1] - 2026-11-29

### Melhorado
- **Interface mobile do Controle Remoto (`assets/remote.html`):**
  - Removido o botão `⌨ TECLADO` da barra superior de status, deixando o cabeçalho mais limpo.
  - Campo de texto para buscas de filmes, links do `archive.org`, feeds Media RSS e `@username` reposicionado e mantido sempre visível na parte inferior do controle, adaptado a todos os 17 temas.

---

## [4.0.0] - 2026-11-28

### Adicionado
- **Controle Remoto Web pelo Celular — `ARCHIVESTREAM IR` (sem instalar app no celular):**
  - **Servidor HTTP local embutido (`RemoteControlServer` + `RemoteControlManager`):** roda 100% na rede Wi-Fi da casa (`ServerSocket` nativo em Kotlin na porta `8765`, sem nuvem e sem dependências pesadas), protegido por token temporário de 6 caracteres renovável.
  - **Nova aba `Configurações → Controle Remoto` + QR Code (`QrCodeGenerator`):** exibe o QR Code de pareamento, URL local, botões **Ativar/Desativar Servidor** e **Gerar Novo Código** com instruções em 3 passos.
  - **Interface Web `ARCHIVESTREAM IR` adaptável aos 17 temas em tempo real (`assets/remote.html`):** adapta paleta, cantos, selo de firmware e acabamento automaticamente conforme o tema ativo na TV (*Frutiger Aero / Aqua* vítreo, *Win95 / MPC* chanfro 3D Win32, *Teletexto / VHS / Âmbar* neon flat `0 px`, *Cabo 90s / Satélite / Skeuomorphism* 3D), incluindo LED infravermelho animado, feedback háptico, D-Pad completo, mídia, volume, botão **CRT**, botão **TEMA** ao vivo, **4 teclas coloridas** (Favoritos, Histórico, RSS, Configurações) e **gaveta de teclado do celular** para enviar buscas, abrir links `archive.org`, adicionar canais Media RSS e salvar `@username`.

---

## [3.9.1] - 2026-11-28

### Corrigido
- **Tela em espera durante reprodução (`PlayerScreen`):** ativados `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` e `keepScreenOn` enquanto vídeo ou áudio estiver reproduzindo/carregando sem erro, impedindo que a Android TV entre em descanso ou Modo Ambiente após ~10 min de inatividade; a flag é limpa automaticamente ao pausar, ocorrer erro ou sair do player.

---

## [3.9.0] - 2026-11-28

### Adicionado
- **Teclado virtual sob demanda (`TvVaultTextField`):** navegar ou focar qualquer campo de texto com o D-Pad não abre mais o teclado automaticamente — o teclado só aparece quando o usuário pressiona **OK / Center** no campo, fechando ao confirmar, pressionar Voltar ou sair do foco.
- **Filtros dinâmicos vindos do Internet Archive (`MediaFiltersPanel`, `Search`, `Collection`):** `advancedsearch.php` passa a retornar também `subject` e `creator` junto com `collection` (sem requisições extras); as opções mais frequentes nos resultados atuais aparecem como **chips clicáveis com 1 clique** (além de manter os campos manuais).

### Corrigido
- **Indicador de Volume Retrô Verde (`MainActivity` + `SettingsScreen`):**
  - Adicionado `BroadcastReceiver` para `android.media.VOLUME_CHANGED_ACTION` e `android.media.STREAM_MUTE_CHANGED_ACTION`, além do fallback `onKeyDown` e remoção do bloqueio antecipado de `isVolumeFixed` no `dispatchKeyEvent`.
  - Adicionados na aba **Aparência & Temas** o botão **"Testar OSD"** (dispara a barra verde real na hora) e um indicador de diagnóstico de áudio do dispositivo (`Áudio do sistema` vs `Áudio fixo HDMI-CEC / IR`).

---

## [3.8.1] - 2026-11-28

### Corrigido
- **Ancoragem travada dos trilhos na Home (`HomeScreen`):** bloqueado o `LocalBringIntoViewSpec` vertical no `LazyColumn` da Home (preservando o `BringIntoViewSpec` padrão nos `LazyRow` horizontais), evitando que o foco ou o scroll vertical desloquem ao passar do botão **"Abrir Coleção"** para os cards da mesma seção ou ao navegar entre cards.

---

## [3.8.0] - 2026-11-28

### Adicionado
- **Indicador de Volume Retrô Verde (`RetroVolumeOsd` + `MainActivity` + `DataStore`):**
  - Novo OSD de volume clássico em tom verde fósforo (`#52FF68` / `VT323` com glow OSD e 20 segmentos verticais), independente do tema visual ativo, com auto-ocultação após `2,4 s` e suporte a `MUTE`.
  - Quando ativado em **Configurações → Aparência & Temas** (com prévia visual ao vivo), intercepta `KEYCODE_VOLUME_UP`, `KEYCODE_VOLUME_DOWN` e `KEYCODE_VOLUME_MUTE` via `AudioManager` sem `FLAG_SHOW_UI`, suprimindo a barra nativa do Android TV em dispositivos com controle de volume pelo sistema (respeitando `isVolumeFixed` e TVs com IR/HDMI-CEC).

---

## [3.7.0] - 2026-11-28

### Adicionado
- **Configurações organizadas em abas D-Pad (`SettingsScreen`):** substituída a lista vertical única por um cabeçalho fixo com selo do tema ativo e barra de 3 abas navegáveis por controle remoto (`SettingsTabBar`), com reset automático de scroll ao trocar de aba:
  - **Geral:** Conta Pública do Internet Archive (`@username`), Qualidade Preferida (`720p`/`1080p`) e Idioma Preferido de Legendas (`PT`/`EN`/`OFF`).
  - **Tela Inicial:** visibilidade das categorias/coleções na Home e ordenação dos trilhos (**↑ Subir / ↓ Descer**).
  - **Aparência & Temas:** catálogo completo dos **17 Temas** (3 famílias) + **Filtro CRT / Scanlines no Player**.

---

## [3.6.3] - 2026-11-28

### Melhorado
- **Ancoragem dos trilhos na Home (`HomeScreen`):** ao navegar verticalmente entre `"Continuar Assistindo"` e as seções de catálogo, a seção focada (cabeçalho, botão `"Abrir Coleção"` e linha de cards) rola suavemente para ficar sempre ancorada no topo logo abaixo do painel de destaque (`InspectionStage`), com preenchimento inferior dinâmico para suportar inclusive o último trilho.
- **Sidebar sempre recolhida na inicialização (`TvAppShell` + `HomeScreen`):** ao abrir o aplicativo, a barra lateral começa sempre recolhida (`72 dp`), impedindo captura acidental de foco durante o carregamento inicial da Home e expandindo apenas quando o usuário navega intencionalmente para a esquerda.

---

## [3.6.2] - 2026-11-28

### Corrigido
- **Retomada de minutagem entre arquivos da mesma lista (`PlayerViewModel`, `PlayerScreen`, `ArchiveNavHost`, `DetailsScreen`):**
  - Ao sair do player e selecionar outro arquivo de vídeo ou outra faixa de áudio do mesmo item, a reprodução agora inicia em `00:00` em vez de reutilizar a minutagem salva do arquivo anterior.
  - A retomada automática de posição só é aplicada quando o arquivo/faixa selecionado corresponde exatamente ao progresso salvo no histórico (ou ao abrir via "Continuar Assistindo").
  - Garantida a limpeza de `positionMs`/`durationMs` ao trocar de stream e a parada/limpeza de itens do `ExoPlayer` no `onDispose`.
- **Título do arquivo no Player (`PlayerViewModel`, `PlayerScreen`, `SelectedStream`):**
  - Em itens com múltiplos vídeos, o HUD superior do player e o `MediaMetadata` passam a exibir o **título do arquivo atual** (`SelectedStream.displayTitle`) como título principal, mantendo o nome do item/coleção pai e o contador (`X/N`) como subtítulo.
  - Em itens de vídeo único, o título curado da obra continua sendo exibido normalmente.

---

## [3.6.1] - 2026-11-27

### Corrigido
- **Carregamento no Player (`PlayerScreen`):** removida a borda ao redor da caixa de mensagem de carregamento/buffering, mantendo apenas o fundo translúcido limpo sobre o vídeo.

---

## [3.6.0] - 2026-11-27

### Adicionado
- **Sistema Multi-Temas Completo (17 Temas do Design System v3.0):** adicionados 14 novos temas aos 3 existentes (`Cabo Anos 90`, `Satélite Digital 2000s`, `Teletexto P100`), organizados em 3 famílias na `SettingsScreen` (grade 3 colunas 100% D-Pad):
  - **TV a Cabo, Satélite & Broadcast:** `VHS Blue Screen`, `Operadora Rubi 2000s`, `Prevue Guide 90s`, `Broadcast Âmbar`.
  - **Media Centers & Cinema em Casa:** `Media Center 2006`, `Pay-Per-View Gold`.
  - **Sistemas, Players & Estéticas Retrô:** `Frutiger Aero`, `WMP 9/10`, `WMP Classic (MPC)`, `Gen X Soft Club`, `Y2K Chrome`, `Mac OS Aqua`, `Windows 95`, `Skeuomorphism`.
- **Suporte nativo a Temas Claros (`lightColorScheme`):** `WMP Classic (MPC)`, `Mac OS Aqua` e `Windows 95` removem automaticamente a sombra OSD em títulos e ativam **isolamento de mídia** (`MediaOverlayBg` / `MediaOverlayFg`) sobre miniaturas de cards e controles do player para manter contraste impecável.
- **Tipografia monoespaçada automática:** `Teletexto P100`, `VHS Blue Screen` e `Broadcast Âmbar` utilizam `Share Tech Mono` e blocos retos `0 dp` com borda sólida `2 dp`.

---

## [3.5.1] - 2026-11-27

### Corrigido
- **Barra inferior do Player (`PlayerScreen`):**
  - Largura fixa padronizada no botão **Play / Pause** (medindo ambos os rótulos "Reproduzir" e "Pausar"), evitando mudança de tamanho ao alternar o estado.
  - Botões de transporte (**Anterior / -10s / Play-Pause / +10s / Próximo**) centralizados de forma exata na barra inferior.
  - Botão de filtro de imagem (**`CRT: ...`**) isolado no canto inferior direito (também com largura fixa), e botão de **Legendas** alinhado à esquerda quando disponível.

---

## [3.5.0] - 2026-11-27

### Adicionado
- **Mensagens nostálgicas de carregamento (`NostalgicLoadingMessage`):** 36 frases temáticas de TV a cabo, VHS, vídeos, música e cartoons (6 por cenário: Home, Detalhes, Player/Buffering, Coleções, Busca e Favoritos) exibidas em ordem aleatória e alternadas automaticamente a cada 5 segundos durante carregamentos longos.
- **Visão "Tocar a seguir" (*Up Next*) para itens multi-mídia:** quando um item do Internet Archive contém múltiplos arquivos de vídeo (`availableVideos`), o `PlayerScreen` exibe um card no canto inferior direito nos últimos 15 segundos com contagem regressiva, botão D-Pad **"Reproduzir agora"**, **"Cancelar"** e avanço automático ao fim do episódio, além de navegação Anterior/Próximo entre os arquivos do mesmo item.
- **Filtros avançados de mídia (`MediaFiltersPanel` + `MediaFilterCriteria`):** novos filtros por **Collection**, **Subject**, **Language**, **Creator** e tipo (**Todos / Vídeos / Áudio**) integrados à Busca e ao painel retrátil de Coleções.
- **Ordenação dos trilhos da Home nas Configurações:** controles D-Pad **↑ Subir**, **↓ Descer** e **Restaurar ordem padrão** na `SettingsScreen`, persistidos no `DataStore` (`home_rail_order`) e refletidos em tempo real na `HomeScreen`.

---

## [3.4.1] - 2026-11-27

### Melhorado
- **Escala global da interface ajustada para 85% (`UiScale = 0.85f`):** aumentada a legibilidade geral em relação a `0.75f`, mantendo a compensação automática das margens de overscan.

---

## [3.4.0] - 2026-11-27

### Adicionado
- **Simulação de Scanlines CRT no Player (`ScanlineOverlay` + `DataStore`):** 4 modos (`OFF`, `TV 480i`, `CRT 240p`, `Trinitron RGB`) desenhados via `BitmapShader` estático em pixels físicos (`px`), evitando efeito *moiré* e mantendo decodificação de hardware *zero-copy* sem queda de FPS. Botão compacto `CRT: ...` na barra inferior do player (cicla ao vivo) e seletor espelhado em Configurações.
- **Indicador de Legendas no Player:** badge `CC: PT` / `CC: OFF` fixado logo abaixo do indicador Play/Pause no canto superior direito.
- **Texto longo com rolagem (`ScrollingText`):** substitui reticências (`…`) por efeito *marquee* quando o item está focado e *fade* suave na borda final quando sem foco (respeitando "Remover animações").

### Melhorado
- **Badges de status do Player:** ícones vetoriais consistentes (`PlayArrow` / `Pause` / `ClosedCaption`), largura fixa medida pelos rótulos (sem mudança de tamanho ao alternar) e fixados no canto superior direito; badge de Pause permanece visível enquanto pausado e botão de Legendas movido para a barra inferior.
- **Contraste de bordas e Sidebar:** novos tokens `rimOuter` e `bevelDark`/`bevelInsetDark` calibrados para contraste ≥ 3:1 nos temas Cabo 90s e Satélite 2000, contorno `1 dp` nos 4 lados em `bevelPanel`/`bevelInset`, borda `RimOuter` nos cards e separador explícito de `2 dp` na borda direita da Sidebar (`TvAppShell`).

### Removido
- **QR Code RSS:** removidos `RssQrDialog`, `QrCodeGenerator`, botões nas telas de Coleção, Detalhes, Favoritos e Canais RSS, strings associadas e dependência `zxing-core`.

---

## [3.3.0] - 2026-11-27

### Melhorado
- **Escala global da interface reduzida em 25%:** `ArchiveStreamTvTheme` agora sobrescreve `LocalDensity` com o fator `TvSpacing.UiScale = 0.75f`, reduzindo proporcionalmente textos, botões, cards, ícones, paddings e a Sidebar em todas as telas (Home, Detalhes, Player, Busca, Configurações etc.).
- **Overscan preservado:** `OverscanHorizontal` e `OverscanVertical` são divididos por `UiScale`, mantendo as margens de segurança reais da TV (48 dp / 27 dp).
- Para ajustar o tamanho, basta alterar `TvSpacing.UiScale` (ex.: `0.8f`).

---

## [3.2.2] - 2026-11-26

### Melhorado
- **Visões de Lista sem efeito pop/zoom:** removida a escala de foco (`focusedScale = 1f`) nas linhas de lista da `CollectionScreen`, lista de vídeos/faixas da `DetailsScreen` e lista de faixas do `PlayerScreen`, mantendo apenas o destaque limpo de cor e borda ao selecionar.

---

## [3.2.1] - 2026-11-26

### Corrigido
- **Hierarquia de Navegação na `CollectionScreen` e `FavoritesScreen`:** clicar em um item na visão de Lista (ou Grade) de coleções/perfis `@username` (como `@claiipy` → `DragonBallCNBR`) agora abre a `DetailsScreen` exibindo a lista completa de episódios/mídias internas (ou abre a `CollectionScreen` quando for sub-coleção/perfil), em vez de pular direto para o player reproduzindo apenas o primeiro arquivo.

---

## [3.2.0] - 2026-11-26

### Adicionado
- **Sistema Multi-Temas nas Configurações (`DataStore`):** o usuário agora pode alternar instantaneamente entre 3 temas visuais completos na `SettingsScreen` com amostras de cor ao vivo:
  - **Cabo Anos 90** (`DIGITAL BOX v4.2` — Azul Clássico & Amarelo EPG)
  - **Satélite Digital 2000s** (`SAT-DIGITAL 2000` — Alumínio Escovado, Chanfro Cromado & Azul-Gelo Vítreo)
  - **Teletexto P100** (`TELETEXT P100 • CEEFAX` — Preto Absoluto, Cantos Retos `0 dp`, Verde Fósforo, Amarelo, Ciano & Tipografia `Share Tech Mono`)
- **Motor Reativo (`VaultPalette` + `BevelModifiers` + `archiveTvTypographyFor`):** troca em tempo real de cores, cantos, chanfros 3D/planos, selo de firmware na Sidebar e família tipográfica sem reiniciar o app.

---

## [3.1.0] - 2026-11-26

### Melhorado
- **Sidebar (`TvAppShell`):** reduzido o tamanho do nome `ARCHIVESTREAM` (`14.sp`) e ajustada a largura expandida (`236.dp`) para eliminar cortes com reticências; ícones reduzidos (`19.dp`) e centralizados perfeitamente dentro de cada box quando recolhido.
- **`CollectionScreen`:**
  - Aberta por padrão na **visão de Lista** (`CollectionViewMode.PLAYLIST`).
  - Reorganização do cabeçalho em 2 linhas (título no topo; ações compactas na linha abaixo).
  - Novo painel retrátil de **Filtros** (botão toggle `Filtros` + `Limpar`) liberando espaço vertical para a lista de mídias.
  - Escala de foco (`1.03x`), padding e tipografia compactos (`compactVaultButtonScale`, `compactVaultButtonPadding`) nos botões de ação, filtros de ano e botões `Reproduzir` / `Detalhes` do painel lateral, eliminando sobreposições.
- **Textos de Carregamento:** separados em chaves dedicadas por tela (`details_loading`, `collection_loading`, `search_loading`, `favorites_loading` e `player_buffering`).

---

## [3.0.0] - 2026-11-26

### Refatoração Visual (Design System Digital Box / EPG 90s–2000s)
- **Documentação Oficial (`DESIGN.md`):** criado o guia oficial de tokens, superfícies chanfradas e tipografia do ArchiveStream.
- **Tipografia Autêntica Offline (`res/font/`):** adicionadas as fontes Google Fonts **Chakra Petch** (interface e títulos), **Share Tech Mono** (badges técnicos, metadados e rótulos) e **VT323** (emblema `AS`, selo OSD do player e capas tipográficas), com sombra OSD dura (`2px 2px`).
- **Paleta & Superfícies 3D Chanfradas (`ui/theme/`):** substituída a paleta anterior pela paleta **Digital Box** (`#020817`, painéis `#0B265C → #051638` com `bevelPanel`, áreas rebaixadas `bevelInset` `#030D21`, foco amarelo-ouro `#FACC15` com texto `#04122E` e verde fósforo OSD `#4ADE80`).
- **Coerência Completa em Todas as Telas:** atualizados `TvAppShell` (emblema `AS` e rail azul chanfrado), `InspectionStage`, `ArchiveMediaCard`, `TvVaultTextField`, `RssQrDialog`, `HomeScreen`, `DetailsScreen`, `CollectionScreen`, `PlayerScreen` (selo `▶ PLAY` / `⏸ PAUSE` em verde fósforo `VT323`), telas secundárias e `tv_banner.xml` — preservando 100% das funcionalidades existentes.

---

## [2.3.0] - 2026-11-26

### Adicionado & Corrigido
- **Foco D-Pad na Home:** alinhamento do botão **`Abrir Coleção`** à esquerda junto ao título de cada trilho para permitir navegação por `Cima` em todas as coleções da tela inicial.
- **Busca Simplificada:** removida a busca por voz da `SearchScreen` e a permissão/feature de microfone do manifesto, direcionando o foco inicial para o campo de pesquisa.
- **Suporte a Mega-Itens (`nindrivev2.0_201706`):** `readTimeout` elevado para `180s` no `OkHttpClient`, proteção contra overflow do `CursorWindow` no cache Room para payloads > 1 MB, filtragem de clipes curtos de menu DVD (`VIDEO_TS` < 2s) no `StreamSelector` e exibição da mensagem real de erro na `DetailsScreen`.
- **Lista Rica de Mídias na `DetailsScreen`:** exibição vertical detalhada de múltiplas mídias (vídeo e áudio) com título, nome do arquivo, formato, resolução, duração e tamanho.
- **Perfis de Usuário como Catálogo (`@username`):** abertura direta de perfis como `https://archive.org/details/@mtvmediaarchivesbr` na `CollectionScreen` via endpoint público `account_details`, com suporte a Grade, Playlist, sub-coleções e fixação na Home.

---

## [2.2.0] - 2026-11-26

### Adicionado
- **Continuar Assistindo:** salvamento contínuo de progresso (`positionMs`, arquivo de vídeo e faixa de áudio) no Room, com trilho **`Continuar Assistindo`** no topo da `HomeScreen`, barra de progresso nos cards e retomada automática no `PlayerScreen`.
- **Aba "Histórico" (`HistoryScreen`):** nova seção no menu lateral listando mídias em andamento e todo o histórico de reprodução, com opção para limpar o histórico.
- **Retomada na `DetailsScreen`:** botão principal exibindo **`Continuar de MM:SS`** quando houver progresso salvo.

---

## [2.1.0] - 2026-11-26

### Adicionado & Corrigido
- **Proteção de Sub-collections na Busca e Detalhes:** abrir qualquer sub-collection (`mediatype:collection`) pela Busca, Favoritos ou links agora abre sempre a `CollectionScreen` listando todos os seus arquivos e sub-collections, sem tentar reproduzir.
- **Seleção de Múltiplas Mídias dentro do Mesmo Item:** itens com vários vídeos/episódios ou várias faixas de áudio agrupam seus derivados por nome-base no `StreamSelector` e exibem a lista completa na `DetailsScreen` para seleção direta no `PlayerScreen`.

---

## [2.0.0] - 2026-11-26

### Adicionado
- **Foco em VHS, Shows ao Vivo, Desenhos & Música:** nova curadoria padrão da Tela Inicial (`vhsconcerts_music`, `musictelevision`, `musicvideobin`, `vhsvault`, `vhskids`, `classic_cartoons`, `vhstvshows`, `etree` e `folksoundomy`) com suporte unificado a `mediatype:(movies OR audio OR etree)`.
- **Player Nativo de Áudio (Todos os Formatos) & Playlist:** suporte completo no `Media3` (`ExoPlayer` + `MediaSession`) para faixas e álbuns/shows em `FLAC`, `ALAC`, `WAV`, `MP3`, `AAC/M4A`, `Ogg Vorbis` e `Opus`, com fila de faixas navegável por D-Pad.
- **Navegação Hierárquica em Collections (`CollectionScreen`):**
  - Abertura direta de links `https://archive.org/details/{id}` identificando automaticamente se é Collection ou Mídia.
  - Navegação em cascata entre **Sub-collections** com *breadcrumb* de profundidade e busca/filtro interno (essencial para acervos como `etree` e `vhsvault`).
  - **Visão & Reprodução em Playlist:** alternância `Grade ↔ Playlist` e reprodução contínua sequencial de vídeos/shows da coleção no Player.
- **Collections Favoritas & Personalização da Home:** capacidade de favoritar Collections no Room e escolher nas **Configurações** quais categorias padrão e Collections favoritas permanecem visíveis na Tela Inicial.
- **Itens Similares (`Similar Items`):** trilho horizontal na Tela de Detalhes alimentado pelo endpoint oficial `get_related/all/{identifier}` do Internet Archive.
- **Filtro por Período de Ano (`YearRange`):** barra D-Pad de 1 clique (`Pré-1970`, `Anos 70`, `Anos 80`, `Anos 90`, `Anos 2000+` e `Período personalizado`) na Busca e dentro de Collections.
- **Governança de Releases:** histórico de versões em `CHANGELOG.md` e exportação automática de APKs versionados em `releases/apks/`.

---

## [1.0.0] - 2026-11-26

### Adicionado
- **MVP Inicial (Android TV / Google TV):**
  - Sistema visual *Cofre de Conservação 35mm* exclusivo em `androidx.tv.material3` com navegação 100% D-Pad e margens de *overscan*.
  - `HomeScreen` com *Palco de Inspeção* sincronizado ao foco e 5 trilhos curados iniciais paginados.
  - `DetailsScreen` com sanitização de metadados HTML e pré-seleção via `StreamSelector`.
  - `PlayerScreen` em `androidx.media3` (`ExoPlayer` + `MediaSession`) com legendas `.vtt`/`.srt` e controles remotos (`-10s`, `Play/Pause`, `+10s`, barra de progresso e seletor `CC`).
  - `SearchScreen` com pesquisa por voz nativa (`RecognizerIntent`) e busca textual paginada.
  - `FavoritesScreen` híbrida (Room local + `fav-{username}` público somente leitura).
  - `RssChannelsScreen` e `RssQrDialog` (`ZXing` offline) para feeds `collection-rss.php`.
  - `SettingsScreen` persistida em `DataStore` com localização completa em Português (`PT-BR`) e Inglês (`EN`).
