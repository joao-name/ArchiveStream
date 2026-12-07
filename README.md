<p align="center">
  <img src="app/src/main/res/drawable-xxxhdpi/tv_banner.png" alt="ArchiveStream" width="520" />
</p>

<p align="center">
  <strong>🇧🇷 <a href="#-português">Português (Brasil)</a></strong> · <strong>🇺🇸 <a href="#-english">English</a></strong>
</p>

---

## 🇧🇷 Português

# ArchiveStream — Android TV / Google TV

Aplicativo nativo para **Android TV e Google TV** desenvolvido em Kotlin com **Jetpack Compose for TV (`androidx.tv.material3`)** e **AndroidX Media3 (`ExoPlayer` + `MediaSession`)** para levar o imenso acervo audiovisual público do **Internet Archive (`archive.org`)** — uma verdadeira Biblioteca de Alexandria digital e um bazar cultural de achados de época — para o conforto da sua sala, 100% navegável pelo controle remoto (D-Pad).

---

## Sobre o Projeto

- **Versão Atual:** `v6.0.0` (`versionCode 62`) · **Licença:** [MIT](LICENSE)
- **Código-Fonte & Releases:** [`github.com/joao-name/ArchiveStream`](https://github.com/joao-name/ArchiveStream) · [Últimas Releases](https://github.com/joao-name/ArchiveStream/releases/latest)
- **Página do Projeto:** [`joao-name.github.io/ArchiveStream`](https://joao-name.github.io/ArchiveStream/) *(com jornadas animadas, simulador dos 13 filtros CRT e estúdio dos 30 temas)*
- **Atualizações e Informações no App:** acesse **Configurações → Sobre** na TV para conferir a versão instalada, escanear os QR Codes do repositório e de doação ao Internet Archive e verificar novas versões no GitHub Releases sob demanda.
- **Projeto Pessoal para a Comunidade:** este é um projeto pessoal aberto para compartilhar com a comunidade. **Qualquer feedback, relato de bug, sugestão ou contribuição (Pull Request) é muito bem-vindo** — fique à vontade para abrir uma Issue no GitHub.

> [!IMPORTANT]
> **Aviso Legal (Disclaimer) — Autoria dos Arquivos, Uso Não Comercial e Apoio ao Internet Archive**
>
> - **Eu não possuo, hospedo nem armazeno nenhum dos arquivos indexados ou reproduzidos pelo aplicativo.** Todos os vídeos, áudios, capas e metadados pertencem exclusivamente aos seus respectivos criadores originais e são reproduzidos diretamente do acervo público do **Internet Archive (`archive.org`)**.
> - **Projeto pessoal, sem monetização e sem doações:** o ArchiveStream foi criado com o único intuito de ajudar a comunidade a explorar acervos públicos na Android TV. **Não monetizo o projeto (zero anúncios, zero assinaturas, zero rastreamento) e não aceito doações.**
> - **Quer apoiar?** Se mesmo assim você quiser fazer uma doação, **doe diretamente para o [Internet Archive (`archive.org/donate`)](https://archive.org/donate)** para ajudar a manter a cultura e o conhecimento humano acessíveis para todos.

---

## Principais Funcionalidades (`v6.0.0`)

- **Tela Inicial Personalizável:**
  - **Destaque superior** sincronizado à seleção das seções com *debounce* de `120 ms`, exibindo coleção, ano, sinopse sanitizada e imagem de capa em cor original.
  - **14 Seções Curadas:** `vhsvault`, `dvdtray`, `musictelevision`, `anime`, `saturdaymorningcartoons`, `classic_tv_1990s`, `classic_tv_1980s`, `vhskids`, `anime_miscellaneous`, `vhsmovies`, `musicvideobin`, `additional_collections_video`, `classic_cartoons` e `etree` com paginação incremental, visibilidade/ordem configurável e capas tipográficas de fallback (`TypographicVaultCover`).
  - **Continuar Assistindo, Coleções Fixadas & Canais Media RSS:** retomada por timestamp salvo localmente, coleções favoritas fixadas e feeds RSS adicionados aparecem como seções no Início.
- **Seleção Inteligente de Vídeo e Legendas (`StreamSelector`):**
  - Resolve automaticamente a heterogeneidade do Internet Archive priorizando derivados `MP4 / H.264` (`720p`/`1080p`) → `MKV / WebM` → fallback seguro de codecs suportados pelo Media3, bloqueando formatos legados incompatíveis (`OGV`, `AVI/Cinepak`, `MPEG2` bruto) com aviso amigável.
  - Inicia a reprodução com **legendas desativadas por padrão**, ordenando as faixas `.vtt`/`.srt` disponíveis no botão **`CC`** do player de acordo com o idioma ativo.
- **Player Nativo `Media3` com Estética Retrô:**
  - Barra retrô adaptável aos **30 temas**, barra de progresso para avançar e voltar no vídeo pelo controle remoto, seletor `CC` de legendas, **Playlist** lateral, reprodução em sequência (**A seguir**), relógio opcional, player de áudio multi-faixa e **13 modos de filtro retrô e CRT** (incluindo 3 presets leves de scanlines pixel-perfect e **3 níveis de intensidade**: *Sutil*, *Normal*, *Forte*) com prévia ao vivo.
- **Busca, Coleções e Perfis `@username`:**
  - Busca textual paginada por mídias ou coleções, **filtros rápidos por assunto, autor e coleção**, filtros por tipo/idioma/período, visão em Grade ou Lista, navegação por sub-coleções e abertura direta de URLs/identificadores do `archive.org`.
- **Favoritos Híbridos, 30 Temas Retrô, Controle Remoto Web & Aba Sobre:**
  - Favoritos locais editáveis na TV (**Room**) combinados à leitura pública de `fav-{username}` (zero uso de senhas ou `xauthn`), **30 temas em 4 famílias** (incluindo **4 temas claros**), tela de abertura adaptada ao tema, **Controle Remoto Web (`ARCHIVESTREAM IR`)** via Wi-Fi com QR Code e backup/restauração `.json`, além da aba **Sobre** com verificação de atualizações no GitHub Releases.
- **Internacionalização Automática (`EN` padrão + `PT-BR`/`PT-PT` + Seletor Manual):**
  - **Inglês** como idioma padrão global (`res/values/`) e **Português** (`res/values-pt/`) ativado automaticamente quando o sistema da Android TV estiver configurado em `pt-BR` ou `pt-PT`, além de seletor instantâneo **Idioma do Aplicativo** (`Idioma do sistema`, `English`, `Português`) em **Configurações → Geral**.

---

## Instalação e Atualizações

- **Opção 1 — GitHub Releases (Recomendado):**
  1. Baixe o arquivo [`ArchiveStream-v6.0.0-c62-debug.apk`](https://github.com/joao-name/ArchiveStream/releases/download/6.0.0/ArchiveStream-v6.0.0-c62-debug.apk) (ou confira as [Últimas Releases](https://github.com/joao-name/ArchiveStream/releases/latest)).
  2. Transfira para a sua Android TV / Google TV (pendrive, gerenciador de arquivos na rede ou `adb install`) e autorize a instalação pelo gerenciador escolhido.
- **Opção 2 — AFTVnews Downloader:** abra o app **Downloader** na sua Android TV / Google TV e digite o código **`9861048`** (`go.aftvnews.com/9861048`) para baixar o APK direto pela TV Box.
- **Como verificar atualizações:** dentro do app, acesse **Configurações → Sobre** e pressione **Verificar Atualizações** para consultar o GitHub Releases sob demanda (zero polling em segundo plano ou telemetria).

---

## Guia do Novo Usuário — Como Personalizar sua Experiência

O ArchiveStream funciona imediatamente ao abrir, mas fica ainda melhor quando você organiza as seções da **Tela Inicial**, conecta seus **Favoritos** do Internet Archive e adiciona **Canais Media RSS** — tudo sem precisar digitar senhas na TV.

### 1. Favoritos (Salvos na TV + Conta Pública do Internet Archive)

Você conta com dois tipos de favoritos que aparecem juntos na aba **Favoritos**:

1. **Favoritos Locais (salvos nesta TV):**
   - Abra qualquer vídeo, filme ou show na tela de **Detalhes** e clique em **Salvar nos Favoritos**.
   - Eles ficam disponíveis imediatamente em **Favoritos → Salvos nesta TV**.
2. **Favoritos Públicos da sua conta no Internet Archive (somente leitura, sem senha):**
   - **Como preparar no site `archive.org`:**
     - Acesse [archive.org](https://archive.org/) logado na sua conta e confira seu **nome de usuário fixo** (identificador que começa com `@`, ex.: `@meu_usuario`, exibido na URL do seu perfil `https://archive.org/details/@meu_usuario`). *Nota: o nome de exibição pode ser alterado em **Edit settings**, mas o `@usuario` fixo não muda.*
     - Para favoritar uma obra no site, abra a página do vídeo e clique no **ícone de estrela (★)** próximo ao player — a estrela ficará amarela. Para remover depois, acesse **Perfil → My Favorites → Remove items**.
     - **Atenção à visibilidade e ao tipo de mídia:** a lista padrão **My Favorites** do site é pública (por isso o app consegue lê-la sem pedir senha), enquanto listas marcadas como **Private** não aparecem. O ArchiveStream exibe automaticamente apenas itens reproduzíveis na TV (vídeos e áudios).
   - **Como conectar no ArchiveStream:**
     - Vá em **Configurações → Geral → Conta Pública do Internet Archive**, informe seu `@usuario` (com ou sem `@`) e clique em **Salvar Username**.
     - Seus favoritos do site passam a aparecer em **Favoritos → Favoritos Públicos de @usuario**.

### 2. Coleções, Perfis `@username` e Ordenação da Tela Inicial

1. **Encontrando e favoritando coleções no app:**
   - Você pode abrir coleções clicando em **Abrir Coleção** em qualquer seção do **Início**, usando a aba **Busca** (no modo **Explorar Coleções** ou colando um link como `https://archive.org/details/classic_cartoons` ou `@nome_perfil`), ou pela tela de **Detalhes** de qualquer item.
   - Dentro da coleção, clique em **Favoritar Coleção**.
   - Depois, acesse **Favoritos → Coleções Favoritas** e clique em **Fixar no Início** — a coleção passa a aparecer como uma nova seção na sua Tela Inicial.
2. **Ocultando e reordenando seções na Tela Inicial:**
   - Em **Configurações → Tela Inicial**, ative ou oculte qualquer categoria padrão, favoritos locais/públicos ou coleção fixada.
   - Em **Ordem das Seções na Tela Inicial**, use **↑ Subir** e **↓ Descer** com o controle remoto para deixar seus canais favoritos no topo (ou clique em **Restaurar ordem padrão**).
3. **Como identificar e preparar coleções/itens no `archive.org`:**
   - O **identificador** de uma coleção é sempre o último trecho da URL no site: em `https://archive.org/details/vhsmovies`, o identificador é `vhsmovies`.
   - Para acompanhar as publicações de um curador específico, digite o `@usuario` do perfil diretamente na **Busca** do ArchiveStream.
   - Caso você suba vídeos ou áudios no Internet Archive para assistir na TV, deixe o item **público** e aguarde o site gerar a versão compatível (**`MP4 / H.264`** em `720p`/`1080p`, ou `MKV`/`WebM` para vídeo; `FLAC`/`MP3`/`M4A`/`OGG` para áudio). Para legendas automáticas, inclua arquivos `.vtt` ou `.srt` no mesmo item com o idioma no nome (ex.: `episodio01.pt.vtt`, `episodio01.en.srt`).

### 3. Canais Media RSS (`collection-rss.php`)

Os **Canais Media RSS** permitem transformar qualquer coleção, busca avançada ou lista de favoritos do Internet Archive em uma nova seção na Tela Inicial.

1. **Como adicionar no ArchiveStream:**
   - Abra a aba **Canais RSS** no menu lateral.
   - **Com 1 clique:** selecione qualquer canal em **Canais sugeridos**.
   - **Personalizado:** digite um dos três formatos aceitos e clique em **Adicionar Canal**:
     - **Identificador de coleção:** ex. `Film_Noir` *(o app monta automaticamente o link RSS de vídeos dessa coleção)*.
     - **Favoritos de um usuário (`@`):** ex. `@meu_usuario` *(monta o canal RSS dos favoritos públicos desse perfil)*.
     - **Link RSS completo do Internet Archive:** ex. `https://archive.org/services/collection-rss.php?...`.
2. **Como montar links RSS personalizados no `archive.org`:**
   - O endereço oficial do Internet Archive é `https://archive.org/services/collection-rss.php`, combinando os parâmetros:
     - `collection=IDENTIFICADOR` — traz os itens mais recentes de uma coleção (ex.: `https://archive.org/services/collection-rss.php?collection=classic_cartoons&mediatype=movies`).
     - `mediatype=movies` (ou `audio` / `etree`) — **recomendado incluir sempre**, garantindo que o canal traga apenas vídeos ou áudios reproduzíveis na TV.
     - `query=CONSULTA` — aceita consultas da Busca Avançada do Internet Archive para criar canais temáticos por assunto, década ou autor (ex.: `https://archive.org/services/collection-rss.php?mediatype=movies&query=subject%3A%22sci-fi%22+AND+year%3A%5B1950+TO+1969%5D`).
   - Ao abrir qualquer item de um canal RSS, o ArchiveStream consulta os metadados do item (`StreamSelector`) e escolhe automaticamente o melhor vídeo compatível e as legendas disponíveis.

### 4. Aparência, Filtros CRT, Controle pelo Celular & Backup `.json`

Em **Configurações**, há **5 abas** navegáveis pelo controle remoto (**Geral**, **Tela Inicial**, **Aparência & Temas**, **Controle Remoto**, **Sobre**):
- **Aparência & Temas:** escolha entre os **30 temas** (incluindo **4 temas claros** e estilos monoespaçados), **Estilo da Splash Screen** (`Acompanhar tema` ou `Oficial da marca`, com **`Testar Splash`**), os **13 modos de Filtro Retrô / CRT** com **prévia SMPTE**, **3 níveis de intensidade**, toggle **`Efeitos visuais avançados (Experimental)`** em GPU, **Indicador de Volume Retrô (OSD Verde)** e **Relógio no Banner OSD do Player**.
- **Controle Remoto pelo Celular (`ARCHIVESTREAM IR`):** ative o servidor Wi-Fi em **Configurações → Controle Remoto**, escaneie o **QR Code** com a câmera do celular e controle a TV direto pelo navegador (sem instalar nada) — incluindo envio de buscas, links do `archive.org`, feeds RSS, `@usuario` e backup/restauração em `.json` (**Mesclar** ou **Substituir tudo**).

---

## Transparência sobre Inteligência Artificial

Para manter total transparência com a comunidade open-source, **o ArchiveStream foi desenvolvido com uso intensivo de Inteligência Artificial**:

- **IDE e Ambiente Agêntico:** **Google Antigravity** IDE.
- **Modelos Utilizados:** modelos **Google Gemini** aplicados em planejamento de arquitetura, implementação Kotlin / Jetpack Compose for TV, shaders OpenGL ES retrô, testes unitários automatizados, localização EN/PT-BR, landing page e documentação.
- **Escopo & Métricas do Desenvolvimento (Pré-Abertura):** construído de forma iterativa entre 25 de novembro e 7 de dezembro de 2026 ao longo de **111+ commits de desenvolvimento** e **62 iterações internas de build**, totalizando **83+ arquivos Kotlin (~24.000+ linhas)**, **26+ arquivos de testes unitários (~3.300+ linhas)**, interface web de controle remoto embutida e landing page interativa em `/docs`.
- **Papel Humano vs. Papel da IA:** toda a visão de produto, curadoria das coleções do Internet Archive, direção estética dos 30 temas, decisões de ergonomia para TV a 3 metros, testes reais em Android TV / TV Box e revisão de cada entrega foram conduzidos por `@joao-name`; a IA atuou acelerando implementação, refatoração, testes, tradução e documentação.
- **Sobre Tokens e Gastos:** os contadores exatos acumulados de tokens e faturamento não ficam registrados no repositório Git (portanto não são estimados artificialmente aqui), mas o desenvolvimento de um projeto desse porte ao longo de mais de 110 iterações envolveu uso extensivo de múltiplas sessões e grande volume de tokens.
- **Workflows & Guardrails de Qualidade:** refinamento visual apoiado pelas skills **Impeccable** e **Unslop**, além de auditoria contínua de Complexidade Cognitiva **SonarQube** (`<= 15`, alvo `<= 12`) e aninhamento (`<= 2`).

---

## Créditos e Referências

- **Acervo & Preservação Digital:** [**Internet Archive (`archive.org`)**](https://archive.org/) e todos os arquivistas, curadores e colaboradores que mantêm a cultura e o conhecimento abertos.
- **Bibliotecas & SDKs Open Source:**
  - [Kotlin](https://kotlinlang.org/), [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines) e [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) *(Apache 2.0)*
  - [AndroidX](https://developer.android.com/jetpack/androidx) (`Core KTX`, `Core Splashscreen`, `AppCompat`, `Activity Compose`, `Lifecycle`, `Navigation Compose`, `Room`, `DataStore Preferences`) e [Jetpack Compose for TV (`androidx.tv:tv-material`)](https://developer.android.com/training/tv/playback/compose) *(Apache 2.0)*
  - [AndroidX Media3 (`ExoPlayer`, `HLS`, `Effect`, `UI`, `MediaSession`)](https://developer.android.com/media/media3) *(Apache 2.0)*
  - [Dagger Hilt](https://dagger.dev/hilt/), [Retrofit 2](https://square.github.io/retrofit/), [OkHttp 4 & MockWebServer](https://square.github.io/okhttp/), [Coil](https://coil-kt.github.io/coil/), [ZXing Core](https://github.com/zxing/zxing), [App Cash Turbine](https://github.com/cashapp/turbine), [JUnit 4](https://junit.org/junit4/) *(EPL-1.0)* e [kxml2](https://github.com/stefanhaustein/kxml2) *(MIT)*
- **Tipografia (SIL Open Font License 1.1):**
  - **Chakra Petch** (Cadson Demak) · **Share Tech Mono** (Carrois Apostrophe) · **VT323** (Peter Hull)
- **Ferramentas, Metodologias & Skills:**
  - **Google Antigravity** & **Google Gemini**
  - [**Impeccable**](https://impeccable.style/) *(Apache 2.0)* — craft de interface e auditoria visual
  - [**Unslop**](https://heydamir.design/unslop) por Damir Sokolovsky ([`@heydamir`](https://x.com/heydamir)) *(CC-BY-4.0)* — diretrizes de polimento e estética intencional
  - Regras de Complexidade Cognitiva **SonarQube**

---

## Arquitetura & Stack

```mermaid
flowchart LR
    UI["UI (androidx.tv.material3)"] --> VM["Hilt ViewModels + StateFlow"]
    VM --> Domain["Domain + StreamSelector"]
    Domain --> Repo["Interfaces Repository"]
    Repo --> API["Retrofit + Kotlinx Serialization (archive.org & GitHub Releases)"]
    Repo --> RSS["RssFeedParser (XmlPullParser)"]
    Repo --> DB["Room SQLite + DataStore"]
```

- **UI:** `androidx.tv:tv-material`, Navigation Compose, Coil
- **Mídia:** `androidx.media3` (`exoplayer`, `exoplayer-hls`, `effect`, `ui`, `session`)
- **Dados & DI:** Hilt (KSP), Retrofit 2 + OkHttp 4, Kotlinx Serialization, Room (KSP), Jetpack DataStore Preferences, ZXing Core
- **Localização:** Inglês (`EN`, padrão global) e Português (`PT-BR` / `PT-PT` automático + seletor manual)

---

## Como Compilar e Executar Testes

**Pré-requisitos:** JDK 17 (`JAVA_HOME` configurado ou `org.gradle.java.home` definido no seu `~/.gradle/gradle.properties` pessoal) e Android SDK 35.

Na raiz do repositório:

```powershell
# Windows PowerShell — Executar testes unitários, gerar APK ou exportar APK versionado localmente
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
.\gradlew.bat exportVersionedApk   # Gera em releases/apks/ (ignorado pelo Git)
```

```bash
# Linux / macOS
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew installDebug
```

---

## Documentação Pública do Repositório

- [`docs/index.html`](docs/index.html) *(PT-BR / EN)* — Landing page promocional pronta para GitHub Pages (`/docs`) com jornadas animadas, simulador dos 13 filtros retrô e estúdio dos 30 temas.
- [`APRESENTACAO.md`](APRESENTACAO.md) *(🇧🇷)* · [`docs/en/PRESENTATION.md`](docs/en/PRESENTATION.md) *(🇺🇸)* — Apresentação viva do produto, funcionalidades e guia detalhado.
- [`CHANGELOG.md`](CHANGELOG.md) *(🇧🇷)* · [`docs/en/CHANGELOG.md`](docs/en/CHANGELOG.md) *(🇺🇸)* — Histórico de releases versão a versão.
- [`DESIGN.md`](DESIGN.md) *(🇧🇷)* · [`docs/en/DESIGN.md`](docs/en/DESIGN.md) *(🇺🇸)* — Sistema visual retrô multi-temas (**30 temas**) e tokens normativos.
- [`AGENTS.md`](AGENTS.md) — Regras obrigatórias de engenharia, UX de TV, qualidade SonarQube e processo de release.

---

---

## 🇺🇸 English

# ArchiveStream — Android TV / Google TV

Native **Android TV and Google TV** app built in Kotlin with **Jetpack Compose for TV (`androidx.tv.material3`)** and **AndroidX Media3 (`ExoPlayer` + `MediaSession`)** to bring the vast public audiovisual catalog of the **Internet Archive (`archive.org`)** — a modern digital Library of Alexandria and a treasure trove of cultural finds — into the comfort of your living room, 100% navigable via remote control (D-Pad).

---

## About the Project

- **Current Version:** `v6.0.0` (`versionCode 62`) · **License:** [MIT](LICENSE)
- **Source Code & Releases:** [`github.com/joao-name/ArchiveStream`](https://github.com/joao-name/ArchiveStream) · [Latest Releases](https://github.com/joao-name/ArchiveStream/releases/latest)
- **Project Landing Page:** [`joao-name.github.io/ArchiveStream`](https://joao-name.github.io/ArchiveStream/) *(with animated user journeys, 13-filter CRT player simulator, and 30-theme studio)*
- **In-App Updates & Info:** open **Settings → About** on your TV to check the installed build, scan QR codes for GitHub Releases or Internet Archive donations, and run an on-demand check against GitHub Releases.
- **Personal Community Project:** this is a personal open-source project built to share with the community. **Any feedback, bug report, suggestion, or pull request is very welcome** — feel free to open an Issue or Discussion on GitHub.

> [!IMPORTANT]
> **Disclaimer — Content Ownership, Non-Monetization & Supporting the Internet Archive**
>
> - **I do not own, host, or store any of the indexed or streamed files.** All videos, audio recordings, thumbnails, and metadata belong exclusively to their original creators and rights holders and are streamed directly from the public **Internet Archive (`archive.org`)**.
> - **Personal & non-commercial:** ArchiveStream is a personal project created solely to help the community enjoy public cultural archives on Android TV. **I do not monetize this app (no ads, no subscriptions, no tracking) and I do not accept donations.**
> - **Want to donate?** If you would still like to contribute financially, **please donate directly to the [Internet Archive (`archive.org/donate`)](https://archive.org/donate)** so they can keep preserving open culture and knowledge for everyone.

---

## Key Features (`v6.0.0`)

- **Customizable Home Screen:**
  - **Top spotlight** synced to section focus with a `120 ms` debounce, displaying collection, year, sanitized synopsis, and full-color cover art.
  - **14 Curated Sections:** `vhsvault`, `dvdtray`, `musictelevision`, `anime`, `saturdaymorningcartoons`, `classic_tv_1990s`, `classic_tv_1980s`, `vhskids`, `anime_miscellaneous`, `vhsmovies`, `musicvideobin`, `additional_collections_video`, `classic_cartoons`, and `etree` with incremental pagination, toggleable visibility/custom ordering, and typographic fallback covers (`TypographicVaultCover`).
  - **Continue Watching, Pinned Collections & Media RSS Channels:** local timestamp resume, pinned favorite collections, and imported RSS feeds appear as sections on Home.
- **Smart Video & Subtitle Selection (`StreamSelector`):**
  - Automatically handles Internet Archive file heterogeneity by prioritizing `MP4 / H.264` (`720p`/`1080p`) derivatives → `MKV / WebM` → safe Media3-supported fallbacks, blocking incompatible legacy formats (`OGV`, `AVI/Cinepak`, raw `MPEG2`) with a friendly notice.
  - Starts playback with **subtitles off by default**, sorting available `.vtt`/`.srt` tracks in the player’s **`CC`** selector according to the active language.
- **Native `Media3` Player with Retro Aesthetics:**
  - Retro OSD bar adapting to **30 themes**, progress bar for D-Pad seeking, **`CC`** subtitle picker, side **Playlist** drawer, sequential playback (**Up Next**), optional clock tab, multi-track audio player, and **13 retro & CRT filter modes** (including 3 lightweight pixel-perfect scanline presets and **3 intensity levels**: *Subtle*, *Normal*, *Strong*) with live preview.
- **Search, Collections & `@username` Profiles:**
  - Paginated search for media or collections, **quick filters by subject, creator, and collection**, type/language/era filters, Grid or List view, sub-collection browsing, and direct opening of `archive.org` links and handles.
- **Passwordless Hybrid Favorites, 30 Retro Themes, Web Remote & About Tab:**
  - Local favorites editable on TV (**Room**) combined with read-only public `fav-{username}` browsing (zero passwords or `xauthn`), **30 themes across 4 families** (including **4 light themes**), theme-adaptive splash screen, a **Phone Web Remote Control (`ARCHIVESTREAM IR`)** over Wi-Fi via QR Code with `.json` backup/restore, and an **About** tab with on-demand GitHub Releases update checking.
- **Internationalization (`EN` Default + Auto `PT-BR`/`PT-PT` + In-App Selector):**
  - **English** as the global default (`res/values/`) and **Portuguese** (`res/values-pt/`) enabled automatically when the Android TV system language is set to `pt-BR` or `pt-PT`, plus an instant **App Language** selector (`System default`, `English`, `Português`) under **Settings → General**.

---

## Installation & Updates

- **Option 1 — GitHub Releases (Recommended):**
  1. Download [`ArchiveStream-v6.0.0-c62-debug.apk`](https://github.com/joao-name/ArchiveStream/releases/download/6.0.0/ArchiveStream-v6.0.0-c62-debug.apk) (or check [Latest Releases](https://github.com/joao-name/ArchiveStream/releases/latest)).
  2. Transfer it to your Android TV / Google TV (USB drive, local file manager, or `adb install`) and allow installation from your chosen file manager.
- **Option 2 — AFTVnews Downloader:** open the **Downloader** app on your Android TV / Google TV and enter code **`9861048`** (`go.aftvnews.com/9861048`) to download the APK straight onto your TV box.
- **Checking for Updates:** inside the app, open **Settings → About** and press **Check for Updates** to query GitHub Releases on demand (no background polling or telemetry).

---

## New User Guide — How to Personalize Your Experience

ArchiveStream works right out of the box, and becomes even better when you tailor your **Home** sections, connect your Internet Archive **Favorites**, and add **Media RSS Channels** — all without typing passwords on the TV.

### 1. Favorites (Saved on TV + Public Internet Archive Account)

Two types of favorites appear side by side under the **Favorites** tab:

1. **Local Favorites (saved on this TV):**
   - Open any video, movie, or concert on the **Details** screen and select **Save to Favorites**.
   - It appears immediately under **Favorites → Saved on this TV**.
2. **Public Favorites from your Internet Archive account (read-only, no password):**
   - **How to prepare on `archive.org`:**
     - Sign in to [archive.org](https://archive.org/) and check your **fixed system username** (starts with `@`, e.g., `@my_user`, shown in your profile URL `https://archive.org/details/@my_user`). *Note: your Screen Name can be changed in **Edit settings**, but your `@username` handle never changes.*
     - To favorite an item on the website, open its page and click the **star icon (★)** near the player — it turns yellow. To remove items later, open **Profile → My Favorites → Remove items**.
     - **Visibility & media types:** the default **My Favorites** list is public (so ArchiveStream reads it without needing your password), whereas lists marked **Private** are not publicly accessible. ArchiveStream automatically filters for TV-playable video and audio items.
   - **How to connect in ArchiveStream:**
     - Go to **Settings → General → Internet Archive Public Account**, enter your `@username` (with or without `@`), and select **Save Username**.
     - Your website favorites appear automatically under **Favorites → Public Favorites of @username**.

### 2. Collections, `@username` Profiles & Home Screen Ordering

1. **Finding and favoriting collections in the app:**
   - Open collections via **Open Collection** on any **Home** section, in **Search** (**Explore Collections** mode or pasting a link like `https://archive.org/details/classic_cartoons` or `@profile_name`), or from any item’s **Details** screen.
   - Inside a collection, select **Favorite Collection**.
   - Then open **Favorites → Favorite Collections** and click **Pin to Home** — the collection appears as a new section on your Home screen.
2. **Hiding and reordering sections on Home:**
   - Open **Settings → Home Screen** to toggle any default category, local/public favorites, or pinned collection on or off.
   - Under **Home Section Order**, use **Up** and **Down** with your remote to move your favorite channels to the top (or select **Reset default order**).
3. **Identifying and preparing collections/items on `archive.org`:**
   - A collection’s **identifier** is always the last segment of its URL: in `https://archive.org/details/vhsmovies`, the identifier is `vhsmovies`.
   - To browse a specific curator’s uploads, enter their `@username` directly in ArchiveStream’s **Search**.
   - If you upload videos or audio to the Internet Archive for TV playback, keep the item **public** and wait for `archive.org` to generate compatible derivatives (**`MP4 / H.264`** at `720p`/`1080p`, or `MKV`/`WebM` for video; `FLAC`/`MP3`/`M4A`/`OGG` for audio). For automatic subtitle sorting, upload `.vtt` or `.srt` files in the same item with the language code in the filename (e.g., `episode01.en.vtt`, `episode01.pt.srt`).

### 3. Media RSS Channels (`collection-rss.php`)

**Media RSS Channels** turn any Internet Archive collection, advanced search, or public favorites list into a dynamic section on your Home screen.

1. **Adding a channel in ArchiveStream:**
   - Open the **RSS Channels** tab in the side menu.
   - **One-click add:** pick any feed under **Suggested Channels**.
   - **Custom:** enter any of the three accepted formats and select **Add Channel**:
     - **Collection identifier:** e.g., `Film_Noir` *(automatically builds the video RSS feed for that collection)*.
     - **User favorites (`@`):** e.g., `@my_user` *(builds the RSS feed for that user’s public favorites)*.
     - **Full Internet Archive RSS URL:** e.g., `https://archive.org/services/collection-rss.php?...`.
2. **Building custom RSS links on `archive.org`:**
   - The official endpoint is `https://archive.org/services/collection-rss.php`, supporting:
     - `collection=IDENTIFIER` — fetches the latest items in a collection (e.g., `https://archive.org/services/collection-rss.php?collection=classic_cartoons&mediatype=movies`).
     - `mediatype=movies` (or `audio` / `etree`) — **always recommended** so the channel only returns TV-playable items.
     - `query=QUERY` — accepts Internet Archive Advanced Search queries to build custom channels by subject, decade, or creator (e.g., `https://archive.org/services/collection-rss.php?mediatype=movies&query=subject%3A%22sci-fi%22+AND+year%3A%5B1950+TO+1969%5D`).
   - Opening any item from an RSS channel automatically queries item metadata (`StreamSelector`) to pick the best playable video and subtitles.

### 4. Appearance, CRT Filters, Phone Remote & `.json` Backup

**Settings** provides **5 remote-friendly tabs** (**General**, **Home Screen**, **Appearance & Themes**, **Remote Control**, **About**):
- **Appearance & Themes:** choose among **30 themes** (including **4 light themes** and monospace CRT/Teletext styles), **Splash Screen Style** (`Theme-adaptive` or `Official Brand`, with **`Preview Splash`**), **13 Retro / Scanline Filter modes** with live **SMPTE preview**, **3 intensity levels**, **`Advanced visual effects (Experimental)`** GPU shader toggle, **Retro Volume Indicator (Green OSD)**, and **Clock in Player OSD Banner**.
- **Phone Web Remote (`ARCHIVESTREAM IR`):** enable the local Wi-Fi server under **Settings → Remote Control**, scan the **QR Code** with your phone, and use your mobile browser (no app install required) to control D-Pad/media/volume, send search text or `archive.org` links/RSS feeds/usernames, and export or import `.json` backups (**Merge** or **Replace all**).

---

## AI Transparency

In the interest of full openness with the open-source community, **ArchiveStream was built with extensive AI-assisted development**:

- **IDE & Agentic Environment:** **Google Antigravity** IDE.
- **AI Models:** **Google Gemini** models used across architecture planning, Kotlin / Jetpack Compose for TV implementation, OpenGL ES retro shaders, automated unit testing, bilingual EN/PT-BR localization, landing page authoring, and documentation.
- **Development Metrics (Pre-Public Audit):** built iteratively from November 25 to December 7, 2026 across **111+ development commits** and **62 internal build iterations**, resulting in **83+ Kotlin source files (~24,000+ lines)**, **26+ unit test files (~3,300+ lines)**, an embedded web remote UI, and the interactive `/docs` landing page.
- **Human Direction vs. AI Execution:** all product vision, Internet Archive collection curation, 30-theme aesthetic direction, 10-foot TV UX decisions, real-device Android TV / TV Box testing, and code/design reviews were led by `@joao-name`; AI acted as the coding, refactoring, localization, and documentation accelerator.
- **Token Usage & Cost Note:** exact cumulative token counts and billing figures are not stored in the repository and therefore are not fabricated here, though building a codebase of this scope over 110+ iterations involved substantial multi-session AI token consumption.
- **Workflows & Quality Guardrails:** UI polish and visual auditing guided by **Impeccable** and **Unslop**, alongside strict **SonarQube** Cognitive Complexity (`<= 15`, target `<= 12`) and nesting (`<= 2`) checks.

---

## Credits & Acknowledgments

- **Catalog & Digital Preservation:** [**Internet Archive (`archive.org`)**](https://archive.org/) and the archivists, uploaders, and communities preserving public cultural heritage.
- **Open-Source Libraries & SDKs:**
  - [Kotlin](https://kotlinlang.org/), [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines) & [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) *(Apache 2.0)*
  - [AndroidX](https://developer.android.com/jetpack/androidx) (`Core KTX`, `Core Splashscreen`, `AppCompat`, `Activity Compose`, `Lifecycle`, `Navigation Compose`, `Room`, `DataStore Preferences`) & [Jetpack Compose for TV (`androidx.tv:tv-material`)](https://developer.android.com/training/tv/playback/compose) *(Apache 2.0)*
  - [AndroidX Media3 (`ExoPlayer`, `HLS`, `Effect`, `UI`, `MediaSession`)](https://developer.android.com/media/media3) *(Apache 2.0)*
  - [Dagger Hilt](https://dagger.dev/hilt/), [Retrofit 2](https://square.github.io/retrofit/), [OkHttp 4 & MockWebServer](https://square.github.io/okhttp/), [Coil](https://coil-kt.github.io/coil/), [ZXing Core](https://github.com/zxing/zxing), [App Cash Turbine](https://github.com/cashapp/turbine), [JUnit 4](https://junit.org/junit4/) *(EPL-1.0)* & [kxml2](https://github.com/stefanhaustein/kxml2) *(MIT)*
- **Fonts (SIL Open Font License 1.1):**
  - **Chakra Petch** (Cadson Demak) · **Share Tech Mono** (Carrois Apostrophe) · **VT323** (Peter Hull)
- **Tools, Methodologies & Skills:**
  - **Google Antigravity** & **Google Gemini**
  - [**Impeccable**](https://impeccable.style/) *(Apache 2.0)* — design craft and UI critique workflows
  - [**Unslop**](https://heydamir.design/unslop) by Damir Sokolovsky ([`@heydamir`](https://x.com/heydamir)) *(CC-BY-4.0)* — anti-slop visual refinement guidelines
  - **SonarQube** Cognitive Complexity & clean code guidelines

---

## Architecture & Tech Stack

```mermaid
flowchart LR
    UI["UI (androidx.tv.material3)"] --> VM["Hilt ViewModels + StateFlow"]
    VM --> Domain["Domain + StreamSelector"]
    Domain --> Repo["Repository Interfaces"]
    Repo --> API["Retrofit + Kotlinx Serialization (archive.org & GitHub Releases)"]
    Repo --> RSS["RssFeedParser (XmlPullParser)"]
    Repo --> DB["Room SQLite + DataStore"]
```

- **UI:** `androidx.tv:tv-material`, Navigation Compose, Coil
- **Media:** `androidx.media3` (`exoplayer`, `exoplayer-hls`, `effect`, `ui`, `session`)
- **Data & DI:** Hilt (KSP), Retrofit 2 + OkHttp 4, Kotlinx Serialization, Room (KSP), Jetpack DataStore Preferences, ZXing Core
- **Localization:** English (`EN`, global default) and Portuguese (`PT-BR` / `PT-PT` auto-detected + manual switch)

---

## Building and Running Tests

**Prerequisites:** JDK 17 (`JAVA_HOME` configured, or `org.gradle.java.home` set in your user `~/.gradle/gradle.properties`) and Android SDK 35.

From the repository root:

```bash
# Linux / macOS — Run unit tests & build debug APK
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew installDebug
```

```powershell
# Windows PowerShell — Run unit tests, build APK, or export versioned APK locally
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
.\gradlew.bat exportVersionedApk   # Outputs to releases/apks/ (ignored by Git)
```

---

## Public Repository Documentation

- [`docs/index.html`](docs/index.html) *(PT-BR / EN)* — Promotional landing page ready for GitHub Pages (`/docs`) with animated user journeys, 13-filter retro player simulator, and 30-theme studio.
- [`docs/en/PRESENTATION.md`](docs/en/PRESENTATION.md) *(🇺🇸)* · [`APRESENTACAO.md`](APRESENTACAO.md) *(🇧🇷)* — Living product presentation, features, and detailed guide.
- [`docs/en/CHANGELOG.md`](docs/en/CHANGELOG.md) *(🇺🇸)* · [`CHANGELOG.md`](CHANGELOG.md) *(🇧🇷)* — Release history and version-by-version changes.
- [`docs/en/DESIGN.md`](docs/en/DESIGN.md) *(🇺🇸)* · [`DESIGN.md`](DESIGN.md) *(🇧🇷)* — Multi-theme retro Design System (**30 themes**) and normative tokens.
- [`AGENTS.md`](AGENTS.md) — Engineering, Android TV UX, SonarQube complexity, and release process guidelines *(PT-BR)*.

---

## License

Released under the [MIT License](LICENSE).
