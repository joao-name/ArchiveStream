# Diretrizes de Agentes — ArchiveStream (Android TV)

Este arquivo define as regras técnicas, arquiteturais e de UX que todos os agentes devem seguir ao desenvolver o **ArchiveStream**, um aplicativo nativo para **Android TV / Google TV** focado em assistir a vídeos públicos do **Internet Archive** (`archive.org`).

Documentação de produto e design: [`APRESENTACAO.md`](APRESENTACAO.md) e [`DESIGN.md`](DESIGN.md).

---

## 1. Visão do Produto e Escopo

- **Abordagem Híbrida:**
  - **Home curada:** trilhos horizontais por coleções confiáveis do Internet Archive (ex.: `feature_films`, `classic_cartoons`, etc.) + canais Media RSS importados pelo usuário.
  - **Exploração aberta:** aba de Busca textual com filtros avançados e abertura direta de links/identificadores do Internet Archive.
  - **Favoritos híbridos:** leitura de favoritos públicos do Internet Archive via username (`fav-{username}`) combinada com favoritos/playlists locais editáveis no dispositivo.
- **Arquitetura Client-Only no MVP (v1):** o app consome diretamente as APIs públicas do Internet Archive, sem backend intermediário.
- **Escopo MVP (v1):** Home com trilhos curados, Tela de Detalhes, Player Media3 com controles D-Pad, legendas e filtro de scanlines CRT, Busca textual com filtros avançados, Favoritos (`fav-{username}` + Room) e importação de feeds Media RSS (`collection-rss.php`).
- **Evolução (v2 — não antecipar antes do MVP estável):** "Continuar assistindo" com timestamp em ms, múltiplos episódios por item, pareamento web via QR Code para envio de username/RSS e eventual BFF (Cloud Run + Firestore).

---

## 2. Stack Obrigatória e Restrições

| Camada | Obrigatório | Proibido / Evitar |
| :--- | :--- | :--- |
| **Linguagem & Concorrência** | Kotlin, Coroutines, `StateFlow` | Java, RxJava, callbacks legados |
| **UI para TV** | **Exclusivamente `androidx.tv.material3`** (Jetpack Compose for TV) | Android Leanback (XML), Flutter/RN, ou componentes touch de `androidx.compose.material3` sem tratamento explícito de foco D-Pad |
| **Player de Vídeo** | **Exclusivamente `androidx.media3`** (ExoPlayer + `MediaSession`) | Pacote legado `com.google.android.exoplayer2` |
| **Arquitetura** | MVVM + Clean Architecture enxuta (`UI -> ViewModel/StateFlow -> Domain -> Repository -> DataSources`) | Acoplar telas/ViewModels diretamente a Retrofit/Ktor ou Room |
| **Rede & Serialização** | Retrofit ou Ktor + Kotlinx Serialization (ou Moshi) | Parsing manual frágil de JSON |
| **Imagens** | Coil (com cache de thumbnails) | Carregamento síncrono sem cache |
| **Persistência Local** | **Room** (favoritos locais, canais RSS, histórico em ms, cache de metadados) + **DataStore** (preferências: qualidade, idioma de legenda, username IA) | `SharedPreferences` legado ou armazenar segredos/senhas |

### Regras de Arquitetura
- **Desacoplamento por `Repository`:** toda fonte de dados (API do IA, RSS, Room, DataStore) deve ficar atrás de interfaces de `Repository` na camada de domínio/dados, permitindo futura migração para um BFF sem alterar telas ou ViewModels.
- **Separação de modelos:** diferenciar DTOs de rede/entidades Room dos modelos de domínio expostos para a UI.

### Qualidade de Código (SonarQube)
- **Complexidade Cognitiva e Aninhamento:** nenhuma função ou método deve ultrapassar **15 pontos** de Complexidade Cognitiva no padrão SonarQube (alvo preventivo **<= 12**) nem **2 níveis** de aninhamento de estruturas de controle (`if`, `when`, `for`, `while`, `try/catch`).
- **Práticas obrigatórias:** usar *Guard Clauses* (*Early Return*), *Extract Method* e variáveis booleanas descritivas para quebrar cadeias longas de `&&`/`||`. Em telas e componentes Compose, extrair sub-composables `private`/`internal` ou modularizar telas extensas por responsabilidade para evitar penalidade de lambdas aninhadas.
- **Auditoria:** em refatorações ou alterações amplas, quando a skill local `sonar-refactor-audit` estiver disponível no ambiente, auditar os arquivos modificados para garantir conformidade.

---

## 3. Regras de UX e Navegação para Android TV (10-Foot UI)

1. **100% Navegável via D-Pad:** todas as telas, menus laterais, trilhos, diálogos e controles do player devem funcionar perfeitamente apenas com controle remoto (setas direcionais, OK/Center, Back). Nunca assumir interação por toque ou mouse.
2. **Gestão Explícita de Foco:**
   - Usar `FocusRequester` e restauração de foco adequadamente para evitar perda de cursor ao navegar entre menu lateral, trilhos horizontais, telas de detalhes e modais.
   - Garantir estado visual inequívoco de foco (escala, borda/glow, contraste) em todos os elementos interativos.
3. **Ergonomia a 3 Metros:**
   - Respeitar margens de segurança (*overscan*) em 16:9.
   - Priorizar tipografia legível à distância, alto contraste e hierarquia visual limpa.
   - Exibir estados claros de carregamento (*skeletons*/placeholders) e erros amigáveis para a TV (sem jargão técnico).
4. **Mínima Digitação na TV:** priorizar navegação por coleções, filtros rápidos e sugestões com 1 clique para importar feeds RSS.
5. **Skill de Design:** ao criar ou refinar telas e componentes de UI, se a skill local `impeccable` estiver instalada no ambiente, aproveitar suas referências mantendo fidelidade ao `DESIGN.md`.
6. **Pilha de Navegação Secundária (`details/*` e `collection/*`):** nunca passar `NavBackStackEntry.id` (UUID) para `NavHostController.popBackStack(route: String, ...)`. Toda decisão de navegação secundária deve passar por `resolveSecondaryNavigationAction` (`SecondaryNavigationPolicy.kt`): ignorar apenas se o destino já estiver no topo, usar `popBackStack()` (com fallback para `navigate`) quando for a tela imediatamente anterior, reempilhar via `navigate(...)` em revisitas mais antigas e respeitar o teto `MAX_SECONDARY_BACK_STACK_DEPTH = 10` ancorado na aba principal ativa.
7. **Fidelidade Rigorosa ao Design System e aos 30 Temas:** toda nova funcionalidade, tela, menu, diálogo, overlay ou componente deve seguir à risca a identidade visual do projeto (`DESIGN.md`) e adaptar-se corretamente a todos os **30 temas** (incluindo temas claros e monoespaçados). É obrigatório usar exclusivamente os tokens oficiais do tema ativo — tipografia (`MaterialTheme.typography` de `Type.kt`), cores (`VaultPalette` / `resolveOsdBannerPalette()`), formas e raios (`vaultButtonShape`, `vaultEffectiveRadius`), espaçamentos (`TvSpacing`, `compactVaultButtonPadding`) e bordas (`bevelPanel`, `vaultHairlineColor`) — sem fontes padrão do sistema, tamanhos arbitrários ou cores fixas fora do tema.

---

## 4. Regras de Domínio — Internet Archive

### Endpoints Públicos
- **Busca e Trilhos:** `https://archive.org/advancedsearch.php` — filtrar por `mediatype:(movies OR audio OR etree)` (ou `mediatype:collection` ao explorar coleções/sub-coleções), suporte a filtro por período de ano (`year:[start TO end]`) e paginação (`rows`, `page`, `output=json`).
- **Metadados e Arquivos:** `https://archive.org/metadata/{identifier}` — retorna `metadata.mediatype` (`movies`, `audio`, `etree`, `collection`) e o array `files` com formatos, resoluções, faixas de áudio e legendas.
- **Itens Similares (*Similar Items*):** `https://be-api.us.archive.org/mds/v1/get_related/all/{identifier}` (com fallback por coleção na `advancedsearch.php`).
- **Streaming / Download:** `https://archive.org/download/{identifier}/{filename}`.
- **Favoritos Públicos:** `advancedsearch.php?q=collection:fav-{username} AND mediatype:(movies OR audio OR etree)`.
- **Media RSS:** `https://archive.org/services/collection-rss.php` (parâmetros `collection`, `mediatype`, `query`).

### Autenticação e Favoritos
- **Nunca** implementar login com senha via `xauthn` ou chaves IA-S3.
- Favoritos da conta do Internet Archive são **somente leitura** via `fav-{username}`. Favoritos criados na TV são persistidos localmente no **Room**.

### Regra de Canais Media RSS
- O feed RSS monta apenas a vitrine (título, capa, identificador/link).
- **Obrigatório:** ao abrir/reproduzir qualquer item vindo de RSS, consultar `archive.org/metadata/{identifier}` e passar pelo `StreamSelector` para escolher o melhor stream e legendas.

### Heurística do `StreamSelector` (Camada de Domínio)
Dado o array `files` da Metadata API, aplicar estritamente esta prioridade:
1. Derivado `h.264` ou `MPEG4` (`.mp4`) em resolução compatível (`720p`/`1080p`) para início rápido.
2. Arquivo `.mkv` ou `.webm` suportado pelo Media3.
3. Fallback para o arquivo original **apenas** se o codec for suportado; caso contrário, retornar erro amigável para a UI.
4. **Em paralelo:** buscar arquivos de legenda `.vtt` ou `.srt` no mesmo item (priorizando o idioma salvo no `DataStore`) e anexá-los ao `MediaItem`.

---

## 5. Estratégia de Desenvolvimento e Validação

1. **Desenvolvimento em Fatias Verticais (Vertical Slices):**
   - Validar primeiro o fluxo ponta a ponta mínimo:
     `Advanced Search API -> Lista simples na TV -> Clique chama Metadata API -> StreamSelector escolhe MP4 + legendas -> Media3 reproduz o vídeo real`.
   - Só expandir para telas secundárias, busca, favoritos e RSS após o núcleo de reprodução estar sólido.
2. **Testes Automatizados:**
   - Priorizar testes unitários para `StreamSelector` (cenários com MP4/H.264, MKV/WebM, fallback, arquivos incompatíveis e seleção de legendas), parsers de API/RSS e `ViewModel`s.
3. **Validação em Dispositivo/Emulador Android TV:**
   - Testar continuamente em Emulador Android TV (Google TV API 33+) ou TV Box via ADB para validar foco D-Pad, overscan/legibilidade a 3m e comportamento de buffer/controles do Media3.

---

## 6. Finalização de Cada Plano (Release)

Ao concluir qualquer plano/tarefa que altere o app, sempre executar estes passos, nesta ordem:

1. **Validar:** compilar (`./gradlew :app:compileDebugKotlin`) e rodar os testes relevantes.
2. **Versionar:** incrementar `versionCode` e `versionName` em `app/build.gradle.kts` (SemVer: fix/style = patch, feat/mudança visual ampla = minor).
3. **Documentar:**
   - Adicionar a entrada da nova versão no topo de `CHANGELOG.md`.
   - **Atualizar `APRESENTACAO.md` (documentação viva do produto):** manter sempre sincronizados a versão atual, pitch, lista de funcionalidades, diferenciais e temas sempre que houver novidades ou mudanças relevantes no aplicativo.
   - Atualizar `README.md`, `README.pt-BR.md` ou `DESIGN.md` se o tema, configuração ou escopo público for afetado.
4. **Gerar APK (local para GitHub Releases):** rodar `./gradlew exportVersionedApk`, que gera `releases/apks/ArchiveStream-v{versao}-c{code}-debug.apk` fora do Git (`.gitignore` ignora `*.apk`) para posterior upload em **GitHub Releases**.
5. **Commit:** `git add` do código-fonte e da documentação (sem incluir `.apk`), com mensagem no padrão `tipo(escopo): descrição (vX.Y.Z)`, onde `escopo` é a área do app em que o commit atuou (ex.: `fix(player)`, `fix(colecao)`, `feat(catalogo)`, `style(tema)`, `feat(busca)`, `docs(agents)`). Ex.: `style(tema): reduz a escala global da interface em 25% (v3.3.0)`. Não fazer `push` sem pedido do usuário.
6. **Resumir:** informar ao usuário o commit, o APK e a documentação gerados.