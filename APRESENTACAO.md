> 🇧🇷 **Português** | 🇺🇸 [English](docs/en/PRESENTATION.md)

# ArchiveStream — Apresentação do Produto

> **Documentação viva** · Atualizada automaticamente a cada release  
> **Versão atual:** `v6.0.0` (Android TV / Google TV)

---

## 1. Pitch de Elevador

O **ArchiveStream** leva a vasta biblioteca pública do **Internet Archive (`archive.org`)** para o conforto da sua sala de estar na **Android TV e Google TV**. Filmes clássicos, animações de época, programas de TV, shows ao vivo e fitas VHS ganham estantes organizadas e busca aberta para você assistir e garimpar pelo controle remoto — sem anúncios, sem cadastro, sem senhas e com atmosfera retrô opcional inspirada nos decodificadores clássicos.

---

## 2. A Biblioteca de Alexandria Digital e o Prazer de Garimpar

O **Internet Archive** funciona como uma **"Biblioteca de Alexandria" digital**, reunindo e preservando o máximo possível do conhecimento humano e da memória cultural em um só lugar. Enquanto a biblioteca antiga guardava pergaminhos de uma época em um prédio no Egito, o arquivo moderno salva sites, livros, músicas, filmes, programas de televisão e softwares espalhados pela rede.

Entrar nesse acervo é como caminhar por um grande depósito cultural, um bazar ou uma loja vintage cheia de achados de tempos passados. Assistir a tudo isso diretamente pela televisão da sala, porém, costumava esbarrar em barreiras práticas:

- O site foi pensado para navegador desktop com mouse e teclado, não para uma tela 16:9 vista a 3 metros de distância.
- Um mesmo item frequentemente mistura formatos antigos incompatíveis (`OGV`, `AVI`, `MPEG2`) com versões reproduzíveis na TV (`MP4/H.264`, `MKV`, `WebM`) e legendas externas (`.srt`/`.vtt`).
- Vasculhar coleções longas, séries com vários episódios e acervos de curadores (`@username`) exigia dezenas de cliques.

**Missão do ArchiveStream:** abrir as estantes audiovisuais dessa biblioteca viva direto na sua sala — ajudando você a vasculhar, garimpar raridades e dar play no melhor `MP4` compatível com legendas `CC`, envolto na nostalgia opcional de um decodificador clássico de sala.

---

## 3. Apresentação Geral

Para tornar essa viagem no tempo ainda mais acolhedora, a interface busca inspiração tátil nos **receptores de TV a cabo dos anos 90, decodificadores via satélite dos anos 2000, Teletexto e sistemas operacionais clássicos**, combinando estantes curadas com exploração aberta do Internet Archive:

```mermaid
flowchart LR
    A["Tela Inicial Personalizável"] --> B["Coleções, Perfis @user & Busca com Filtros"]
    B --> C["Detalhes & Lista de Episódios / Faixas"]
    C --> D["Seleção Automática de Vídeo e Legendas"]
    D --> E["Player de Vídeo e Áudio (Legendas + A Seguir + CRT)"]
    E --> F["Histórico & Continuar Assistindo"]
```

- **Sem servidor próprio:** o aplicativo acessa diretamente o acervo público do `archive.org`, sem intermediários, sem telemetria e com total independência.
- **Identidade visual retrô e tela de abertura (Splash Screen):** logo clássica (`ARCHIVESTREAM`), ícone para Android TV e abertura rápida que já prepara a Tela Inicial em segundo plano enquanto exibe mensagens temáticas bem-humoradas. Em **Configurações**, você escolhe entre a abertura adaptada ao tema ativo (6 estilos visuais cobrindo os 30 temas) ou a tela oficial da marca, com prévia em **`Testar Splash`**.
- **Privacidade sem conta:** não pede login nem senha; favoritos públicos da sua conta no Internet Archive são lidos pelo `@username`, somados aos favoritos e ao histórico salvos localmente na sua TV.

---

## 4. Funcionalidades Principais

### Tela Inicial Personalizável, Destaque Superior & Navegação Global
- **Menu lateral compacto fixo, cabeçalho compacto em uma linha e retorno rápido:** o menu lateral compacto (`Início`, `Busca`, `Favoritos`, `Histórico`, `Canais RSS`, `Configurações`) fica sempre acessível fora do player; Coleções e Detalhes usam cabeçalho em uma linha (`Voltar` + Título) para sobrar mais espaço na tela; um toque curto em `Voltar` retorna 1 tela, **segurar `Voltar` no controle** leva direto ao Início e o **botão Voltar inteligente** evita telas repetidas ao navegar fundo por coleções.
- **Cards limpos e Destaque superior:** cada card exibe imagem de capa em 16:9, etiqueta discreta de ano ou RSS e barra inferior com o título iluminado ao focar; no topo da tela, o **Destaque superior** acompanha a sua seleção exibindo miniatura, coleção, ano, sinopse e o botão **`OK`** para abrir os detalhes.
- **Seções curadas, Favoritos e listas personalizadas:** 14 coleções clássicas curadas de VHS, DVD, Music TV, animes, desenhos de sábado de manhã, TV clássica dos anos 80 e 90, filmes em VHS e áudio ao vivo, somadas às seções de **Meus Favoritos (Salvos nesta TV)**, **Favoritos Públicos (`@username`)**, **Coleções Favoritas fixadas** e **Canais Media RSS** importados.
- **Ordenação da Tela Inicial em Configurações:** ligue ou desligue qualquer seção (incluindo favoritos locais, públicos e coleções) e defina a ordem exata no Início usando **↑ Subir** e **↓ Descer** com o controle remoto.
- **Continuar Assistindo & Histórico:** salva automaticamente o ponto onde você parou para retomar a reprodução do mesmo instante.

### Exploração Aberta, Coleções & Filtros Avançados
- **Atalhos em 1 clique e busca aberta:** pesquisa paginada por vídeos, áudios ou coleções no `archive.org`, **6 atalhos de exploração imediata em 1 clique** na Busca inicial para começar a garimpar na hora, botão rápido **`Limpar`** e abertura direta de links ou perfis `@username`.
- **Filtros práticos com remoção individual:** filtros agrupados em **Tipo**, **Idioma** e **Período**, **filtros rápidos por assunto, autor e coleção** em abas dentro dos resultados e campos de texto extras sob demanda em **`Mais filtros (texto)`**; ao aplicar qualquer filtro, o painel recolhe automaticamente e mantém etiquetas individuais acima dos resultados para remover cada filtro em 1 clique.
- **Visão de Lista & Grade nas Coleções, Perfis Públicos e Play Rápido:** navegação entre coleções-pai (`Pertence a:`), sub-coleções, múltiplas coleções de um item, **busca direta por criador** e **perfis de usuário (`@username`) com 3 abas (`Uploads` · `Coleções` · `Favoritos Públicos`)**. Na visão em Lista, a prévia lateral oferece início imediato (botão **`Assistir`** ou tecla `PLAY`), e obras com vários vídeos destacam o episódio **`EM ANDAMENTO`** nos Detalhes.

### Player Retrô TV a Cabo com Legendas, Playlist e Filtro CRT
- **Seleção automática do melhor vídeo e legendas:** escolhe automaticamente a versão `MP4/H.264` (`720p`/`1080p`) ou `MKV`/`WebM` mais compatível com a TV, bloqueia arquivos antigos incompatíveis com aviso claro e disponibiliza legendas `.vtt`/`.srt` no botão **`CC`** (desativadas por padrão e ordenadas pelo idioma do sistema).
- **Barra de controles estilo decodificador anos 90/2000:** barra horizontal limpa que acompanha os **30 temas** do app, organizada com **informações do arquivo no topo**, **barra de progresso no meio** para avançar ou voltar no vídeo diretamente pelas setas do controle e **botões discretos na base** (**Play/Pause**, legendas **`CC`**, **`+ Sinopse`** flutuante, contador de **Playlist** `02/12` e **menu de filtro CRT**), além de relógio opcional no canto do player.
- **Selo `PAUSE` discreto:** quando o vídeo fica pausado com a barra oculta, exibe apenas um selo `PAUSE` no canto superior direito.
- **Playlist no Player e reprodução em sequência (`A seguir`):** abra a **Playlist** direto pelo player para trocar entre vídeos da lista atual (seções do Início, Coleções, Favoritos, Busca ou episódios do mesmo item) e ative ou desative a continuação automática (**A seguir**) tanto no player quanto em **Configurações → Geral**.
- **Filtros Retrô, Scanlines Pixel-Perfect & Efeitos Avançados:** **13 modos** selecionáveis com **Live Preview** no player (ajuste de intensidade com **◀ / ▶** direto no filtro focado, além da prévia em **barras SMPTE** em Configurações) e **3 níveis de intensidade (`Sutil`, `Normal`, `Forte`)** — **`Desligado`**, 3 opções leves sem GPU (**`Scanlines · Forte (240p)`**, **`Scanlines · Fino`**, **`Scanlines · Grade RGB`**) e 9 estilos retrô (**`TV de Tubo · Sala 90s`**, **`Arcade CRT · 80s`**, **`Fita VHS · Analógico`**, **`Sinal RF · Antena VHF`**, **`Monitor Verde · P39`**, **`Monitor Âmbar · P3`**, **`Cinema 16mm · P&B`**, **`Película 70s · Colorida`** e **`Estúdio PVM · Trinitubo`**), com carimbo OSD TV/VCR + pulso de sintonia ao abrir vídeos e toggle **`Efeitos visuais avançados (Experimental)`**.
- **Player de Áudio Integrado:** suporte a álbuns, shows e gravações ao vivo com lista de faixas navegável pelo controle remoto.

### Favoritos Híbridos, Canais RSS & Controle pelo Celular
- **Favoritos locais + públicos (`@username`):** salve vídeos e coleções na própria TV e acompanhe ao mesmo tempo os favoritos públicos da sua conta do Internet Archive.
- **Canais Media RSS:** importe qualquer coleção ou lista RSS do Internet Archive com 1 clique pelas sugestões ou informando o link; ao abrir qualquer título de um canal RSS, o app busca automaticamente o melhor arquivo de vídeo e legendas.
- **Controle Remoto pelo Celular e Backup em `.json`:** transforme qualquer celular na mesma rede Wi-Fi em um controle remoto retrô pelo navegador (sem instalar nenhum app), com visual e idioma sincronizados aos da TV e botão **`OPÇÕES`** para enviar buscas, links do `archive.org`, canais RSS, `@username` e exportar ou importar seu backup (modos **Mesclar** ou **Substituir tudo**).

### Atmosfera Nostálgica & Sistema Multi-Temas (30 Temas)
- **30 Temas em 4 Famílias** (troca instantânea sem reiniciar e salva no aparelho):
  - **TV a Cabo & Satélite (12):** *Cabo Anos 90*, *Satélite Digital 2000s*, *Operadora Rubi 2000s*, *Nuvem Brasil 2000*, *DiretoTV HD 2008*, *Satélite Turquesa 2003*, *PeekVue Guide 90s*, *DTV Esmeralda 2000*, *ARC Jade 2004*, *Program Guide 2005*, *Banner Cobalto 2005*, *Tube Guide Silver 2006* *(Claro)*.
  - **DVR, TV Interativa & Cinema (6):** *TeeVoo Classic 2001*, *TeeVoo Steel 2001*, *SurfTV / Plate 2000*, *PenultimateTV Slate 2002*, *DirSat PPV Índigo 2001*, *Pay-Per-View Gold*.
  - **Telas CRT, VHS & Teletexto (3):** *Teletexto P100*, *VHS Blue Screen*, *Broadcast Âmbar*.
  - **Sistemas, Players & Estéticas Retrô (9):** *Doors 95* *(Claro)*, *Pear OS Hydro* *(Claro)*, *VMP 9/10*, *VMP Classic* *(Claro)*, *Media Center 2006*, *Frutiger Aero*, *Gen X Soft Club*, *Y2K Chrome*, *Skeuomorphism*.
- **4 Temas Claros com leitura garantida:** *Tube Guide Silver 2006*, *VMP Classic*, *Pear OS Hydro* e *Doors 95* adaptam toda a interface para fundo claro mantendo leitura legível sobre capas e vídeos.
- **Mensagens nostálgicas de carregamento:** **126 frases temáticas** (21 por cenário: TV de tubo, TV a cabo, VHS, videolocadora, música, vídeos e desenhos) alternadas durante carregamentos longos.
- **Interface pensada para ver do sofá (a 3 metros):** espaçamento consistente, botões desenhados conforme a época de cada tema (cantos retos em sistemas clássicos, retângulos suaves na TV a cabo e pílulas arredondadas nos temas pós-2000) e menu lateral compacto fixo.
- **Otimizado para TV Boxes:** controle leve de memória para vídeos e capas, garantindo navegação fluida mesmo em aparelhos de entrada.

---

## 5. Guia do Novo Usuário — Como Personalizar sua Experiência

O ArchiveStream funciona imediatamente ao abrir, mas fica ainda melhor quando você organiza as seções da **Tela Inicial**, conecta seus **Favoritos** do Internet Archive e adiciona **Canais Media RSS** — tudo sem precisar digitar senhas na TV.

### 5.1. Favoritos (Salvos na TV + Conta Pública do Internet Archive)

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

### 5.2. Coleções, Perfis `@username` e Ordenação da Tela Inicial

1. **Encontrando e favoritando coleções no app:**
   - Você pode abrir coleções clicando em **Abrir Coleção** em qualquer seção do **Início**, usando a aba **Busca** (no modo **Explorar Coleções** ou colando um link como `https://archive.org/details/classic_cartoons` ou `@nome_perfil`), ou pela tela de **Detalhes** de qualquer item.
   - Dentro da coleção, clique em **Favoritar Coleção**.
   - Depois, acesse **Favoritos → Coleções Favoritas** e clique em **Fixar no Início** — a coleção passa a aparecer como uma nova seção na sua Tela Inicial.
2. **Ocultando e reordenando seções na Tela Inicial:**
   - Em **Configurações → Tela Inicial**, ative ou oculte qualquer categoria padrão ou coleção fixada.
   - Em **Ordem das Seções na Tela Inicial**, use **↑ Subir** e **↓ Descer** com o controle remoto para deixar seus canais favoritos no topo (ou clique em **Restaurar ordem padrão**).
3. **Como identificar e preparar coleções/itens no `archive.org`:**
   - O **identificador** de uma coleção é sempre o último trecho da URL no site: em `https://archive.org/details/vhsmovies`, o identificador é `vhsmovies`.
   - Para acompanhar as publicações de um curador específico, digite o `@usuario` do perfil diretamente na **Busca** do ArchiveStream.
   - Caso você suba vídeos ou áudios no Internet Archive para assistir na TV, deixe o item **público**, publicado como vídeo ou áudio, e aguarde o site gerar a versão compatível (**`MP4 / H.264`** em `720p`/`1080p`, ou `MKV`/`WebM` para vídeo; `FLAC`/`MP3`/`M4A`/`OGG` para áudio). Para legendas automáticas, inclua arquivos `.vtt` ou `.srt` no mesmo item com o idioma no nome (ex.: `episodio01.pt.vtt`, `episodio01.en.srt`).

### 5.3. Canais Media RSS (`collection-rss.php`)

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
   - Ao abrir qualquer item de um canal RSS, o ArchiveStream busca automaticamente o melhor vídeo compatível e as legendas disponíveis.

### 5.4. Aparência, Filtro CRT, Controle pelo Celular e Aba Sobre

Em **Configurações**, o menu é organizado em **5 abas** navegáveis pelo controle remoto (**Geral**, **Tela Inicial**, **Aparência & Temas**, **Controle Remoto** e **Sobre**):
- **Aba Geral:** Conta Pública do Internet Archive (`@usuario`), **Idioma do Aplicativo** (`Idioma do sistema`, `English` ou `Português` com troca instantânea sem reiniciar) e **Reprodução em Sequência (`A seguir`)**. *(As legendas iniciam desativadas por padrão e podem ser ativadas ou trocadas a qualquer momento pelo botão **`CC`** no player, já ordenadas pelo idioma escolhido.)*
- **Aba Tela Inicial:** visibilidade de categorias, favoritos e coleções e **Ordem das Seções na Tela Inicial** (**↑ Subir / ↓ Descer**).
- **Aba Aparência & Temas:** escolha entre os **30 temas** (incluindo **4 temas claros** e opções monoespaçadas), **Estilo da Splash Screen** (acompanhar o tema ativo ou usar a tela oficial da marca, com prévia em **`Testar Splash`**), os **13 modos de Filtro Retrô / CRT** com **prévia SMPTE**, **intensidade (`Sutil`/`Normal`/`Forte`)** e toggle **`Efeitos visuais avançados (Experimental)`**, **Indicador de Volume Retrô (OSD Verde)** estilo TV de tubo anos 90 e **Relógio no Banner OSD do Player**.
- **Aba Controle Remoto (`ARCHIVESTREAM IR`):** ative o controle pela rede Wi-Fi, escaneie o **QR Code** com a câmera do celular e controle a TV direto pelo navegador — sem instalar nada, com visual adaptado ao vivo aos **30 temas**, botões **`INÍCIO`**, **`BUSCA`** e **`OPÇÕES`** para enviar pesquisas, links do `archive.org`, feeds RSS, `@usuario` e fazer backup/restauração (`.json`).
- **Aba Sobre:** exibe a versão instalada (`v6.0.0`), permite verificar atualizações no **GitHub Releases** sob demanda, traz **QR Codes** para o repositório do projeto no GitHub (`github.com/joao-name/ArchiveStream`) e para doações diretas ao **Internet Archive** (`archive.org/donate`), além dos avisos legais (não posse de arquivos, sem monetização nem doações), transparência sobre o uso de IA e créditos de bibliotecas, fontes e ferramentas.

---

## 6. Diferenciais

| Diferencial | Por que importa na TV |
| :--- | :--- |
| **100% Controle Remoto (Feito para ver do sofá a 3m)** | Construído nativamente para Android TV, com texto legível à distância, margens de segurança preservadas e foco previsível em todas as telas. |
| **Play imediato sem dor de cabeça** | Escolhe automaticamente o melhor arquivo `MP4` ou compatível e organiza as legendas pelo idioma do sistema no botão **`CC`**, sem o usuário precisar entender formatos técnicos. |
| **Filtros retrô e CRT sem perda de fluidez** | Efeitos visuais de TV de tubo, VHS e scanlines pixel-perfect aplicados com leveza sobre o vídeo, mantendo reprodução estável mesmo em TV Boxes de entrada. |
| **Identidade visual autoral (30 temas)** | Vai muito além de um "tema escuro genérico": cada tema muda paleta de cores, bordas em relevo, cantos, etiqueta retrô do tema e tipografia. |
| **Sem servidor próprio e Privacidade Total** | Conecta direto ao acervo público do Internet Archive, sem login com senha, sem anúncios e sem rastreamento. |
| **Idiomas EN (padrão) e PT-BR / PT-PT** | Interface, controle remoto web e mensagens nostálgicas em Inglês por padrão, alternando automaticamente para Português em sistemas `pt-BR`/`pt-PT` — com seletor manual em **Configurações → Geral**. |

---

## 7. Arquitetura & Stack Técnica

- **Linguagem & Concorrência:** Kotlin, Coroutines, `StateFlow`
- **UI para TV:** Jetpack Compose for TV (`androidx.tv.material3`) + Coil (`RGB_565` com teto de memória)
- **Reprodução:** AndroidX Media3 (`ExoPlayer` com `DefaultLoadControl` de `16 MB` + `MediaSession`) e `StreamSelector` no domínio
- **Arquitetura:** MVVM + Clean Architecture enxuta (`UI → ViewModel → Domain → Repository → DataSources`) com Hilt DI e arquitetura 100% *client-only*
- **Rede & Dados:** Retrofit + Kotlinx Serialization, `XmlPullParser` (Media RSS), Room SQLite e Jetpack DataStore
- **Qualidade & Efeitos:** Overlay CRT estático via `BitmapShader` sobre `SurfaceView`, boot em 2 camadas com `androidx.core:core-splashscreen` e conformidade SonarQube (`CC <= 15`, aninhamento `<= 2`)

---

## 8. Documentos Relacionados

- [`CHANGELOG.md`](CHANGELOG.md) — Histórico completo de releases e mudanças versão a versão.
- [`DESIGN.md`](DESIGN.md) — Especificação do Design System v5.0 e tabela dos 30 temas.
- [`README.md`](README.md) *(🇺🇸)* / [`README.pt-BR.md`](README.pt-BR.md) *(🇧🇷)* — Guia técnico de compilação, testes e execução.
- [`AGENTS.md`](AGENTS.md) — Diretrizes obrigatórias de engenharia, UX de TV e processo de release.
