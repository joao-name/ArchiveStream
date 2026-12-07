> 🇧🇷 **Português** | 🇺🇸 [English](README.md)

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
  1. Baixe o arquivo `ArchiveStream-v6.0.0-c62-debug.apk` em [GitHub Releases](https://github.com/joao-name/ArchiveStream/releases/download/6.0.0/ArchiveStream-v6.0.0-c62-debug.apk) (ou [Últimas Releases](https://github.com/joao-name/ArchiveStream/releases/latest)).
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
- **Escopo & Métricas do Desenvolvimento (Pré-Abertura):** construído de forma iterativa entre 25 de novembro e 7 de dezembro de 2026 ao longo de **111+ commits de desenvolvimento** e **61 iterações internas de build**, totalizando **83+ arquivos Kotlin (~24.000+ linhas)**, **26+ arquivos de testes unitários (~3.300+ linhas)**, interface web de controle remoto embutida e landing page interativa em `/docs`.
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

## Licença

Distribuído sob a [Licença MIT](LICENSE).
