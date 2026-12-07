(function (global) {
  "use strict";

  const {
    THEMES,
    PAGE_THEMES,
    CRT_MODES,
    CRT_INTENSITIES,
    JOURNEYS,
    SPLASH_MESSAGES,
    PLAYER_DEMO_CHANNELS,
    RELEASE_CONFIG,
    I18N
  } = global.ArchiveStreamLanding.Data;

  const REDUCED_MOTION =
    typeof window.matchMedia === "function" &&
    window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function escapeHtml(str) {
    return String(str)
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;");
  }

  function getThemeByKey(key) {
    return THEMES.find((t) => t.key === key) || THEMES[0];
  }

  function applyStageCssVars(el, theme, prefix) {
    if (!el || !theme) return;
    el.style.setProperty(`${prefix}-bg`, theme.bg);
    el.style.setProperty(`${prefix}-rail`, theme.inset);
    el.style.setProperty(`${prefix}-surface`, theme.surface);
    el.style.setProperty(`${prefix}-panel-top`, theme.panelTop);
    el.style.setProperty(`${prefix}-panel-bottom`, theme.panelBottom);
    el.style.setProperty(`${prefix}-epg-bg`, theme.epgBg);
    el.style.setProperty(`${prefix}-epg-header`, theme.epgHeader);
    el.style.setProperty(`${prefix}-outline`, theme.outline);
    el.style.setProperty(`${prefix}-accent`, theme.accent);
    el.style.setProperty(`${prefix}-accent-bright`, theme.accentBright);
    el.style.setProperty(`${prefix}-fg`, theme.fg);
    el.style.setProperty(`${prefix}-ink`, theme.fgInk);
    el.style.setProperty(`${prefix}-fg-sec`, theme.fgSecondary);
    el.style.setProperty(`${prefix}-osd-green`, theme.osdGreen);
    el.style.setProperty(`${prefix}-radius`, `${theme.radiusPx}px`);
    el.style.setProperty(
      `${prefix}-btn-radius`,
      theme.buttonShape === "pill" ? "999px" : theme.buttonShape === "sharp" ? "0px" : "6px"
    );
    el.style.setProperty(`${prefix}-font`, theme.isMonospace ? "var(--font-mono)" : "var(--font-ui)");
  }

  function isElementNearViewport(el) {
    if (!el) return true;
    const rect = el.getBoundingClientRect();
    const vh = window.innerHeight || 900;
    return rect.bottom > -80 && rect.top < vh + 80;
  }

  function fireStaticBurst(burstEl) {
    if (!burstEl || REDUCED_MOTION) return;
    burstEl.classList.remove("is-firing");
    void burstEl.offsetWidth;
    burstEl.classList.add("is-firing");
  }

  function restartProgressBar(fillEl, durationMs, isPaused) {
    if (!fillEl) return;
    fillEl.style.setProperty("--phase-dur", `${durationMs}ms`);
    fillEl.classList.remove("is-running", "is-paused");
    void fillEl.offsetWidth;
    fillEl.classList.add("is-running");
    if (isPaused) fillEl.classList.add("is-paused");
  }

  function formatHms(totalSec) {
    const s = Math.max(0, Math.floor(totalSec));
    const hrs = Math.floor(s / 3600);
    const mins = Math.floor((s % 3600) / 60);
    const secs = s % 60;
    return [hrs, mins, secs].map((v) => String(v).padStart(2, "0")).join(":");
  }

  /* ==========================================================================
     Shared Canvas Retro Broadcast Visual Engine (adapted from reference)
     ========================================================================== */

  function drawRetroVisual(canvas, visualTheme, palette, channelTag, tick) {
    if (!canvas) return;
    const rect = canvas.getBoundingClientRect();
    if (rect.width > 0 && rect.height > 0) {
      const targetW = Math.floor(rect.width);
      const targetH = Math.floor(rect.height);
      if (canvas.width !== targetW || canvas.height !== targetH) {
        canvas.width = targetW;
        canvas.height = targetH;
      }
    }
    const w = canvas.width;
    const h = canvas.height;
    if (!w || !h) return;

    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    const c1 = palette[0] || "#04122E";
    const c2 = palette[1] || "#1D4E9E";
    const c3 = palette[2] || "#60A5FA";

    const grad = ctx.createLinearGradient(0, 0, w, h);
    grad.addColorStop(0, c1);
    grad.addColorStop(0.6, c2);
    grad.addColorStop(1, "#020617");
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    ctx.save();
    if (visualTheme === "grid") {
      ctx.strokeStyle = c3;
      ctx.globalAlpha = 0.45;
      ctx.lineWidth = 1;
      const horizon = h * 0.46;
      for (let i = 0; i < 9; i++) {
        const offset = ((tick * 24 + i * 28) % 250) / 250;
        const y = horizon + offset * offset * (h - horizon);
        ctx.beginPath();
        ctx.moveTo(0, y);
        ctx.lineTo(w, y);
        ctx.stroke();
      }
      for (let i = -6; i <= 6; i++) {
        ctx.beginPath();
        ctx.moveTo(w / 2 + i * 16, horizon);
        ctx.lineTo(w / 2 + i * 95, h);
        ctx.stroke();
      }
    } else if (visualTheme === "radar") {
      const cx = w / 2;
      const cy = h * 0.45;
      const maxR = Math.min(w, h) * 0.34;
      ctx.strokeStyle = c3;
      ctx.globalAlpha = 0.35;
      for (let r = 1; r <= 3; r++) {
        ctx.beginPath();
        ctx.arc(cx, cy, (maxR / 3) * r, 0, Math.PI * 2);
        ctx.stroke();
      }
      const angle = tick * 1.4;
      ctx.globalAlpha = 0.85;
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(cx, cy);
      ctx.lineTo(cx + Math.cos(angle) * maxR, cy + Math.sin(angle) * maxR);
      ctx.stroke();
    } else if (visualTheme === "bars") {
      const count = 18;
      const barW = w / count;
      for (let i = 0; i < count; i++) {
        const amp = (Math.sin(tick * 3.2 + i * 0.65) * 0.5 + 0.5) * (h * 0.46) + 14;
        ctx.fillStyle = i % 2 === 0 ? c3 : c2;
        ctx.globalAlpha = 0.62;
        ctx.fillRect(i * barW + 2, h - amp - h * 0.16, barW - 4, amp);
      }
    } else {
      ctx.strokeStyle = c3;
      ctx.lineWidth = 2.5;
      ctx.globalAlpha = 0.85;
      ctx.beginPath();
      for (let x = 0; x <= w; x += 6) {
        const y =
          h * 0.44 +
          Math.sin(x * 0.03 + tick * 2.8) * (h * 0.14) +
          Math.cos(x * 0.015 - tick * 1.9) * (h * 0.06);
        if (x === 0) ctx.moveTo(x, y);
        else ctx.lineTo(x, y);
      }
      ctx.stroke();
    }
    ctx.restore();

    if (channelTag) {
      ctx.save();
      ctx.fillStyle = "rgba(255, 255, 255, 0.42)";
      ctx.font = `400 ${Math.max(10, Math.floor(w / 44))}px "Share Tech Mono", monospace`;
      ctx.textAlign = "right";
      ctx.fillText(`ARCHIVESTREAM [${channelTag}]`, w - 12, 22);
      ctx.restore();
    }
  }

  /* ==========================================================================
     1. Hero Stage Controller (4 Complete Acts: Boot -> Catalog -> Collection -> Play)
     ========================================================================== */

  const HERO_PHASE_DURATIONS = [3600, 4800, 4600, 5200];
  const JOURNEY_STEP_MS = 4800;

  const HERO_CATALOG_SPOTS = [
    {
      metaPt: "CH 01 · Coleção Curada · 142 títulos",
      metaEn: "CH 01 · Curated Shelf · 142 titles",
      titlePt: "The VHS Vault",
      titleEn: "The VHS Vault",
      synPt: "Filmes cult, terror clássico e gravações raras preservadas em fita. Pressione OK para abrir a coleção.",
      synEn: "Cult films, classic horror, and rare VHS transfers preserved on archive.org. Press OK to open collection.",
      year: "CH 01",
      coverArt: "THE VHS VAULT",
      keyLabel: "D-Pad: OK"
    },
    {
      metaPt: "CH 03 · Desenhos & Curtas · 98 títulos",
      metaEn: "CH 03 · Vintage Cartoons · 98 titles",
      titlePt: "Animações Clássicas",
      titleEn: "Classic Cartoons",
      synPt: "Curtas dos estúdios Fleischer e animações dos anos 30 e 40 em domínio público prontas para a TV.",
      synEn: "1930s and 1940s public-domain animated shorts ready for instant living-room playback.",
      year: "CH 03",
      coverArt: "CLASSIC CARTOONS",
      keyLabel: "D-Pad: ←"
    }
  ];

  const HERO_COL_ITEMS = [
    {
      metaPt: "1962 · Herk Harvey · 1h 18m · MP4 720p",
      metaEn: "1962 · Herk Harvey · 1h 18m · MP4 720p",
      title: "Carnival of Souls",
      synPt: "Clássico independente em domínio público com faixa MP4 e legendas selecionáveis.",
      synEn: "Independent public-domain classic with direct MP4 stream and selectable subtitles.",
      keyLabel: "D-Pad: →"
    },
    {
      metaPt: "1968 · George A. Romero · 1h 36m · MP4 720p",
      metaEn: "1968 · George A. Romero · 1h 36m · MP4 720p",
      title: "Night of the Living Dead",
      synPt: "Faixa H.264 pronta e legendas CC selecionadas automaticamente. Pressione OK para assistir agora.",
      synEn: "H.264 stream ready and CC subtitles selected automatically. Press OK to watch now.",
      keyLabel: "D-Pad: OK"
    }
  ];

  class HeroStageController {
    constructor() {
      this.root = document.getElementById("heroTvRoot");
      this.layers = [
        document.getElementById("heroLayerSplash"),
        document.getElementById("heroLayerCatalog"),
        document.getElementById("heroLayerCollection"),
        document.getElementById("heroLayerPlayer")
      ];
      this.segmentsEl = document.getElementById("heroTunerSegments");
      this.splashMsgEl = document.getElementById("heroSplashMsg");
      this.spotMetaEl = document.getElementById("heroSpotMeta");
      this.spotTitleEl = document.getElementById("heroSpotTitle");
      this.spotSynEl = document.getElementById("heroSpotSynopsis");
      this.spotActionEl = document.getElementById("heroSpotAction");
      this.spotYearEl = document.getElementById("heroSpotYear");
      this.spotArtEl = document.getElementById("heroSpotCoverArt");
      this.shelfTitleEl = document.getElementById("heroShelfTitle");
      this.shelfBadgeEl = document.getElementById("heroShelfBadge");
      this.keyPillEl = document.getElementById("heroKeyPill");
      this.cardsRowEl = document.getElementById("heroCardsRow");
      this.colBackLabelEl = document.getElementById("heroColBackLabel");
      this.colCountEl = document.getElementById("heroColCount");
      this.colKeyPillEl = document.getElementById("heroColKeyPill");
      this.colSpotMetaEl = document.getElementById("heroColSpotMeta");
      this.colSpotTitleEl = document.getElementById("heroColSpotTitle");
      this.colSpotSynEl = document.getElementById("heroColSpotSyn");
      this.colWatchBtnEl = document.getElementById("heroColWatchBtn");
      this.colGridEl = document.getElementById("heroColGrid");
      this.playerCanvas = document.getElementById("heroPlayerCanvas");
      this.playerCcEl = document.getElementById("heroPlayerCc");
      this.osdCcPillEl = document.getElementById("heroOsdCcPill");
      this.osdSynPillEl = document.getElementById("heroOsdSynPill");
      this.osdSeekEl = document.getElementById("heroOsdSeek");
      this.staticBurstEl = document.getElementById("heroStaticBurst");

      this.lang = "pt";
      this.themeKey = "sky-brasil-2000";
      this.isPlaying = !REDUCED_MOTION;
      this.isVisible = isElementNearViewport(this.root);
      this.phaseIdx = REDUCED_MOTION ? 1 : 0;
      this.timer = null;
      this.subTimer = null;
      this.rafId = null;
      this.canvasTick = 0;

      this.initSegments();
      this.bindEvents();
      this.applyTheme(this.themeKey);
      this.renderPhase(false);
      if (this.isPlaying && this.isVisible) this.scheduleNext();
    }

    initSegments() {
      if (!this.segmentsEl) return;
      this.segmentsEl.innerHTML = Array.from(
        { length: 12 },
        (_, i) => `<span style="animation-delay:${i * 110}ms"></span>`
      ).join("");
    }

    bindEvents() {
      this.cardsRowEl?.addEventListener("click", (e) => {
        const card = e.target.closest("[data-card]");
        if (!card) return;
        this.jumpToPhase(2, true);
      });

      this.colGridEl?.addEventListener("click", (e) => {
        const card = e.target.closest("[data-col-card]");
        if (!card) return;
        this.jumpToPhase(3, true);
      });

      if ("IntersectionObserver" in window && this.root) {
        const io = new IntersectionObserver(
          (entries) => {
            this.isVisible = entries[0]?.isIntersecting ?? true;
            if (!this.isVisible) {
              this.clearTimers();
              this.stopCanvasLoop();
            } else if (this.isPlaying) {
              this.scheduleNext();
              if (this.phaseIdx === 3) this.startCanvasLoop();
            }
          },
          { threshold: 0.05 }
        );
        io.observe(this.root);
      }
    }

    setLang(lang) {
      this.lang = lang;
      this.renderPhase(false, true);
    }

    applyTheme(themeKey) {
      this.themeKey = themeKey;
      const theme = getThemeByKey(themeKey);
      applyStageCssVars(this.root, theme, "--stage");
      this.renderPhase(false, true);
      if (this.phaseIdx === 3) this.drawHeroPlayerFrame();
    }

    clearTimers() {
      if (this.timer) {
        window.clearTimeout(this.timer);
        this.timer = null;
      }
      if (this.subTimer) {
        window.clearTimeout(this.subTimer);
        this.subTimer = null;
      }
    }

    scheduleNext() {
      this.clearTimers();
      if (!this.isVisible || !this.isPlaying) return;
      const dur = HERO_PHASE_DURATIONS[this.phaseIdx] || 2800;

      if (this.phaseIdx === 1) {
        this.subTimer = window.setTimeout(() => {
          this.setCatalogCardFocus(0, true);
        }, 2100);
      } else if (this.phaseIdx === 2) {
        this.subTimer = window.setTimeout(() => {
          this.setCollectionCardFocus(1, true);
        }, 2000);
      }

      this.timer = window.setTimeout(() => {
        this.phaseIdx = (this.phaseIdx + 1) % 4;
        this.renderPhase(true);
        this.scheduleNext();
      }, dur);
    }

    jumpToPhase(nextIdx, withBurst = false) {
      this.phaseIdx = Math.max(0, Math.min(3, nextIdx));
      this.renderPhase(withBurst);
      if (this.isPlaying && this.isVisible) {
        this.scheduleNext();
      }
    }

    setCatalogCardFocus(cardIdx, pressAction = false) {
      const pt = this.lang !== "en";
      const spot = HERO_CATALOG_SPOTS[cardIdx] || HERO_CATALOG_SPOTS[0];
      if (this.spotMetaEl) this.spotMetaEl.textContent = pt ? spot.metaPt : spot.metaEn;
      if (this.spotTitleEl) this.spotTitleEl.textContent = pt ? spot.titlePt : spot.titleEn;
      if (this.spotSynEl) this.spotSynEl.textContent = pt ? spot.synPt : spot.synEn;
      if (this.spotActionEl) {
        this.spotActionEl.textContent = pt ? "OK · Abrir coleção" : "OK · Open collection";
        this.spotActionEl.classList.toggle("j-btn-press", pressAction);
      }
      if (this.spotYearEl) this.spotYearEl.textContent = spot.year;
      if (this.spotArtEl) this.spotArtEl.textContent = spot.coverArt;
      if (this.keyPillEl) this.keyPillEl.textContent = pressAction ? "D-Pad: OK" : spot.keyLabel;

      this.cardsRowEl?.querySelectorAll("[data-card]").forEach((card, idx) => {
        card.classList.toggle("is-focused", idx === cardIdx);
      });
    }

    setCollectionCardFocus(cardIdx, pressAction = false) {
      const pt = this.lang !== "en";
      const item = HERO_COL_ITEMS[cardIdx] || HERO_COL_ITEMS[1];
      if (this.colSpotMetaEl) this.colSpotMetaEl.textContent = pt ? item.metaPt : item.metaEn;
      if (this.colSpotTitleEl) this.colSpotTitleEl.textContent = item.title;
      if (this.colSpotSynEl) this.colSpotSynEl.textContent = pt ? item.synPt : item.synEn;
      if (this.colWatchBtnEl) {
        this.colWatchBtnEl.textContent = pt ? "OK · Assistir agora" : "OK · Watch now";
        this.colWatchBtnEl.classList.toggle("j-btn-press", pressAction);
      }
      if (this.colKeyPillEl) this.colKeyPillEl.textContent = pressAction ? "D-Pad: OK" : item.keyLabel;

      this.colGridEl?.querySelectorAll("[data-col-card]").forEach((card, idx) => {
        card.classList.toggle("is-focused", idx === cardIdx);
      });
    }

    drawHeroPlayerFrame() {
      if (!this.playerCanvas) return;
      const t = getThemeByKey(this.themeKey);
      const palette = [t.bg, t.panelTop, t.accent];
      drawRetroVisual(this.playerCanvas, "grid", palette, "CH 01", this.canvasTick);
    }

    startCanvasLoop() {
      if (REDUCED_MOTION || this.rafId || !this.playerCanvas) {
        this.drawHeroPlayerFrame();
        return;
      }
      const step = () => {
        if (!this.isVisible || !this.isPlaying || this.phaseIdx !== 3) {
          this.rafId = null;
          return;
        }
        this.canvasTick += 0.035;
        this.drawHeroPlayerFrame();
        this.rafId = window.requestAnimationFrame(step);
      };
      this.rafId = window.requestAnimationFrame(step);
    }

    stopCanvasLoop() {
      if (this.rafId) {
        window.cancelAnimationFrame(this.rafId);
        this.rafId = null;
      }
    }

    renderPhase(withBurst = false, softRefresh = false) {
      const pt = this.lang !== "en";

      if (withBurst) fireStaticBurst(this.staticBurstEl);

      this.layers.forEach((layer, idx) => {
        layer?.classList.toggle("is-visible", idx === this.phaseIdx);
      });

      if (this.phaseIdx === 0) {
        if (!softRefresh && this.segmentsEl) {
          this.segmentsEl.classList.remove("tuner-segments--cascade");
          void this.segmentsEl.offsetWidth;
          this.segmentsEl.classList.add("tuner-segments--cascade");
        }
        if (this.splashMsgEl) {
          const msgKey = this.themeKey === "teletext-green"
            ? "TELETEXT_GREEN"
            : this.themeKey === "amber-studio"
              ? "AMBER_STUDIO"
              : this.themeKey === "vhs-blue"
                ? "VHS_BLUE"
                : "DECODER_EPG";
          this.splashMsgEl.textContent = SPLASH_MESSAGES[msgKey][this.lang];
        }
        this.stopCanvasLoop();
        return;
      }

      if (this.phaseIdx === 1) {
        if (this.shelfTitleEl) this.shelfTitleEl.textContent = pt ? "Coleções Curadas do Acervo" : "Curated Archive Collections";
        if (this.shelfBadgeEl) this.shelfBadgeEl.textContent = pt ? "9 CANAIS" : "9 CHANNELS";
        this.setCatalogCardFocus(softRefresh ? 0 : 1, softRefresh);
        this.stopCanvasLoop();
        return;
      }

      if (this.phaseIdx === 2) {
        if (this.colBackLabelEl) this.colBackLabelEl.textContent = pt ? "← Início" : "← Home";
        if (this.colCountEl) this.colCountEl.textContent = pt ? "142 TÍTULOS" : "142 TITLES";
        this.setCollectionCardFocus(softRefresh ? 1 : 0, softRefresh);
        this.stopCanvasLoop();
        return;
      }

      // Act 3: Playing Media
      if (this.playerCcEl) {
        this.playerCcEl.textContent = pt
          ? "Eles estão vindo pegar você, Barbara."
          : "They're coming to get you, Barbara.";
      }
      if (this.osdCcPillEl) this.osdCcPillEl.textContent = pt ? "CC: PT" : "CC: EN";
      if (this.osdSynPillEl) this.osdSynPillEl.textContent = pt ? "+ Sinopse" : "+ Synopsis";

      if (!softRefresh && this.osdSeekEl) {
        this.osdSeekEl.classList.remove("j-seek-sweep");
        void this.osdSeekEl.offsetWidth;
        this.osdSeekEl.classList.add("j-seek-sweep");
      }

      this.drawHeroPlayerFrame();
      if (this.isPlaying && this.isVisible) {
        this.startCanvasLoop();
      }
    }
  }

  /* ==========================================================================
     2. Choreographed 2x2 Journey Grid + Native Theater <dialog>
     ========================================================================== */

  function buildJourneyScenesHtml(journeyId, pt) {
    if (journeyId === "j1") {
      return `
        <div class="j-scene" data-phase="0">
          <div class="j-topbar">
            <div class="j-topbar-left">
              <span class="j-back-btn">AS</span>
              <span class="j-topbar-title">${pt ? "Tela Inicial · Destaque Superior" : "Home Screen · Top Spotlight"}</span>
            </div>
            <span class="j-topbar-meta">D-Pad →</span>
          </div>
          <div class="tv-spotlight j-rise-1" style="min-height:auto">
            <div>
              <div class="spot-meta">1959 · The VHS Vault · 1h 15m</div>
              <div class="spot-title">House on Haunted Hill</div>
              <p class="spot-synopsis">${pt ? "Um excêntrico milionário oferece dez mil dólares a quem passar a noite inteira em uma mansão isolada." : "An eccentric millionaire offers ten thousand dollars to anyone who stays all night in a secluded mansion."}</p>
              <span class="spot-action">OK · ${pt ? "Abrir detalhes" : "Open details"}</span>
            </div>
            <div class="spot-cover"><span class="spot-cover-tag">1959</span><span class="spot-cover-art">THE VHS VAULT</span></div>
          </div>
          <div class="tv-cards-row j-rise-2">
            <div class="tv-card j-card-a"><div class="tv-card-thumb"><span class="tv-card-year">1968</span><span class="tv-card-vt">LIVING DEAD</span></div><div class="tv-card-footer">Night of the Living Dead</div></div>
            <div class="tv-card j-card-b"><div class="tv-card-thumb"><span class="tv-card-year">1959</span><span class="tv-card-vt">HAUNTED HILL</span></div><div class="tv-card-footer">House on Haunted Hill</div></div>
            <div class="tv-card"><div class="tv-card-thumb"><span class="tv-card-year">1945</span><span class="tv-card-vt">DETOUR</span></div><div class="tv-card-footer">Detour</div></div>
          </div>
        </div>
        <div class="j-scene" data-phase="1">
          <div class="j-topbar">
            <div class="j-topbar-left">
              <span class="j-back-btn">← ${pt ? "Voltar" : "Back"}</span>
              <span class="j-topbar-title">The Lone Ranger · Classic TV</span>
            </div>
            <span class="j-topbar-meta">1949 · 6 ${pt ? "episódios" : "episodes"}</span>
          </div>
          <div class="j-details-grid j-rise-1">
            <div class="j-poster"><span class="tv-card-year">1949</span><span class="j-poster-vt">THE LONE RANGER</span></div>
            <div>
              <div class="spot-meta">${pt ? "Continuar · Ep. 02 (14:22)" : "Resume · Ep. 02 (14:22)"}</div>
              <div class="j-btn-row">
                <span class="j-tv-btn is-focus j-btn-press">${pt ? "Assistir agora" : "Watch now"}</span>
                <span class="j-tv-btn">${pt ? "Salvar nos Favoritos" : "Save to Favorites"}</span>
              </div>
              <div class="j-ep-list j-rise-2">
                <div class="j-ep-row"><span>01 · Enter the Lone Ranger</span><span class="mono-num">24m</span></div>
                <div class="j-ep-row is-progress"><span>02 · The Lone Ranger Fights On</span><span class="j-badge-progress">${pt ? "EM ANDAMENTO" : "IN PROGRESS"}</span></div>
                <div class="j-ep-row"><span>03 · The Lone Ranger's Triumph</span><span class="mono-num">24m</span></div>
              </div>
            </div>
          </div>
          <div class="j-topbar-meta">${pt ? "Topo sempre visível · Navegação direta por episódio" : "Sticky single-line header · Direct episode navigation"}</div>
        </div>
        <div class="j-scene" data-phase="2">
          <div class="j-topbar">
            <div class="j-topbar-left">
              <span class="j-back-btn">CH 04</span>
              <span class="j-topbar-title">${pt ? "Preparando sessão na TV" : "Preparing TV playback"}</span>
            </div>
            <span class="j-topbar-meta">MP4 · H.264 · CC</span>
          </div>
          <div class="hero-splash-center j-rise-1" style="margin:auto;text-align:center">
            <div class="wordmark-box" style="font-size:24px">HOUSE ON HAUNTED HILL</div>
            <div class="tuner-segments tuner-segments--cascade" aria-hidden="true">${Array.from({ length: 12 }, (_, i) => `<span style="animation-delay:${i * 110}ms"></span>`).join("")}</div>
            <div class="j-topbar-meta">${pt ? "Ajustando o tracking para limpar a imagem…" : "Adjusting tracking to clear the picture…"}</div>
          </div>
          <div class="j-chip-row j-rise-2">
            <span class="j-chip is-selected">MP4 / H.264 · 720p</span>
            <span class="j-chip">${pt ? "Legendas CC: PT / EN" : "CC Subtitles: EN / PT"}</span>
          </div>
        </div>
        <div class="j-scene" data-phase="3">
          <div style="position:absolute;inset:0;background:linear-gradient(180deg,#101B33 0%,#1F2E4D 65%,#0B1221 100%)"></div>
          <div class="crt-layer" data-crt="crt-480i"></div>
          <div class="player-cc-line is-visible j-rise-2">${pt ? "Não temos muito tempo antes da meia-noite." : "We don't have much time before midnight."}</div>
          <div class="osd-banner j-rise-1">
            <div class="osd-top-strip">
              <div class="osd-program-info"><span class="osd-ch-tag">CH 04</span><span class="osd-title">House on Haunted Hill (1959)</span></div>
              <div class="osd-clock-tab">21:44</div>
            </div>
            <div class="osd-seek-wrap"><span class="osd-time">14:22</span><div class="osd-seek-track"><div class="osd-seek-fill j-seek-sweep"></div></div><span class="osd-time">01:15:00</span></div>
            <div class="osd-bottom-row">
              <div class="osd-ghost-group"><span class="osd-ghost-pill is-on">PLAY</span><span class="osd-ghost-pill is-on">CC: ${pt ? "PT" : "EN"}</span><span class="osd-ghost-pill">+ ${pt ? "Sinopse" : "Synopsis"}</span></div>
              <div class="osd-ghost-group"><span class="osd-ghost-pill">Playlist 01/08</span><span class="osd-ghost-pill is-on">CRT: 480i</span></div>
            </div>
          </div>
        </div>`;
    }

    if (journeyId === "j2") {
      return `
        <div class="j-scene" data-phase="0">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">AS</span><span class="j-topbar-title">${pt ? "Explorar Acervo" : "Explore the Archive"}</span></div>
            <span class="j-topbar-meta">${pt ? "Explorar em 1 clique" : "Quick explore"}</span>
          </div>
          <div class="j-rise-1">
            <div class="j-ep-row" style="margin-bottom:8px"><span>${pt ? "Buscar título, diretor, ano ou link / @username" : "Search title, director, year, link, or @username"}</span><span class="j-tv-btn">${pt ? "Limpar" : "Clear"}</span></div>
            <div class="j-filter-col-title">${pt ? "Atalhos para começar a garimpar" : "One-click discovery shortcuts"}</div>
            <div class="j-chip-row j-rise-2">
              <span class="j-chip is-selected j-btn-press">${pt ? "Shows em VHS" : "VHS Concerts"}</span>
              <span class="j-chip">${pt ? "Animações Clássicas" : "Classic Cartoons"}</span>
              <span class="j-chip">${pt ? "Anos 80" : "80s"}</span>
              <span class="j-chip">${pt ? "Anos 90" : "90s"}</span>
              <span class="j-chip">${pt ? "Sci-Fi & Terror" : "Sci-Fi & Horror"}</span>
              <span class="j-chip">${pt ? "Comerciais Retrô" : "Retro Commercials"}</span>
            </div>
          </div>
          <div class="j-topbar-meta">${pt ? "Pressione OK em qualquer atalho para abrir resultados" : "Press OK on any shortcut to load results"}</div>
        </div>
        <div class="j-scene" data-phase="1">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">${pt ? "Filtros (3)" : "Filters (3)"}</span><span class="j-topbar-title">${pt ? "Filtros agrupados e abas" : "Grouped filters & facet tabs"}</span></div>
            <span class="j-tv-btn is-focus j-btn-press">${pt ? "Concluir" : "Done"}</span>
          </div>
          <div class="j-filter-panel j-rise-1">
            <div>
              <div class="j-filter-col-title">${pt ? "Tipo" : "Type"}</div>
              <div class="j-chip-row"><span class="j-chip is-selected">${pt ? "Vídeos" : "Video"}</span><span class="j-chip">${pt ? "Áudio" : "Audio"}</span></div>
            </div>
            <div>
              <div class="j-filter-col-title">${pt ? "Idioma" : "Language"}</div>
              <div class="j-chip-row"><span class="j-chip is-selected">EN</span><span class="j-chip">PT</span><span class="j-chip">ES</span></div>
            </div>
            <div>
              <div class="j-filter-col-title">${pt ? "Período" : "Period"}</div>
              <div class="j-chip-row"><span class="j-chip">${pt ? "Anos 80" : "80s"}</span><span class="j-chip is-selected">${pt ? "Anos 90" : "90s"}</span></div>
            </div>
          </div>
          <div class="j-rise-2">
            <div class="j-chip-row" style="margin-bottom:5px">
              <span class="j-chip is-selected">${pt ? "Assuntos (8)" : "Subjects (8)"}</span>
              <span class="j-chip">${pt ? "Criadores (6)" : "Creators (6)"}</span>
              <span class="j-chip">${pt ? "Coleções (5)" : "Collections (5)"}</span>
            </div>
            <div class="j-chip-row"><span class="j-chip">live concert</span><span class="j-chip">vhs rip</span><span class="j-chip">broadcast</span></div>
          </div>
        </div>
        <div class="j-scene" data-phase="2">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">${pt ? "Filtros (3)" : "Filters (3)"}</span><span class="j-topbar-title">48 ${pt ? "resultados" : "results"}</span></div>
            <span class="j-tv-btn">${pt ? "Limpar tudo" : "Clear all"}</span>
          </div>
          <div>
            <div class="j-filter-col-title j-collapse-banner">${pt ? "Painel recolhido · remova filtros em 1 clique" : "Panel auto-collapsed · remove any tag in 1 click"}</div>
            <div class="j-chip-row j-rise-1" style="margin-bottom:8px">
              <span class="j-chip is-removable">${pt ? "Vídeo" : "Video"} ×</span>
              <span class="j-chip is-removable">${pt ? "Anos 90" : "90s"} ×</span>
              <span class="j-chip is-removable">${pt ? "Assunto: live concert" : "Subject: live concert"} ×</span>
            </div>
            <div class="tv-cards-row j-rise-2">
              <div class="tv-card is-focused"><div class="tv-card-thumb"><span class="tv-card-year">1993</span><span class="tv-card-vt">UNPLUGGED VHS</span></div><div class="tv-card-footer">Acoustic Session 1993</div></div>
              <div class="tv-card"><div class="tv-card-thumb"><span class="tv-card-year">1995</span><span class="tv-card-vt">CLUB LIVE</span></div><div class="tv-card-footer">Late Night Cable Live</div></div>
              <div class="tv-card"><div class="tv-card-thumb"><span class="tv-card-year">1991</span><span class="tv-card-vt">FESTIVAL TAPE</span></div><div class="tv-card-footer">Summer Tour Tape</div></div>
            </div>
          </div>
          <div class="j-topbar-meta">${pt ? "Foco retorna ao botão Filtros automaticamente" : "Focus returns cleanly to the Filters button"}</div>
        </div>
        <div class="j-scene" data-phase="3">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">← ${pt ? "Voltar" : "Back"}</span><span class="j-topbar-title">@retro_tape_curator</span></div>
            <span class="j-topbar-meta">${pt ? "Visão Lista" : "List View"}</span>
          </div>
          <div class="j-chip-row j-rise-1">
            <span class="j-chip">Uploads</span>
            <span class="j-chip">${pt ? "Coleções" : "Collections"}</span>
            <span class="j-chip is-selected">${pt ? "Favoritos Públicos" : "Public Favorites"}</span>
          </div>
          <div class="j-list-view j-rise-2">
            <div class="j-ep-list" style="margin-top:0">
              <div class="j-ep-row is-progress"><span>01 · MTV 1994 Broadcast</span><span class="mono-num">1994</span></div>
              <div class="j-ep-row"><span>02 · Saturday Cartoons Block</span><span class="mono-num">1989</span></div>
              <div class="j-ep-row"><span>03 · Night Flight Special</span><span class="mono-num">1987</span></div>
            </div>
            <div class="j-filter-panel" style="grid-template-columns:1fr;gap:6px">
              <div class="spot-title" style="font-size:13px">MTV 1994 Broadcast</div>
              <div class="j-topbar-meta">${pt ? "Início rápido sem abrir detalhes" : "Quick play straight from List View"}</div>
              <span class="j-tv-btn is-focus j-btn-press" style="width:fit-content">PLAY · ${pt ? "Assistir" : "Watch"}</span>
            </div>
          </div>
        </div>`;
    }

    if (journeyId === "j3") {
      return `
        <div class="j-scene" data-phase="0">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">★</span><span class="j-topbar-title">${pt ? "Meus Favoritos" : "My Favorites"}</span></div>
            <span class="j-topbar-meta">${pt ? "Local + Público sem senha" : "Local + Passwordless Public"}</span>
          </div>
          <div class="j-rise-1">
            <div class="j-filter-col-title">${pt ? "Salvos nesta TV" : "Saved on this TV"}</div>
            <div class="tv-cards-row" style="margin-bottom:8px">
              <div class="tv-card is-focused"><div class="tv-card-thumb"><span class="tv-card-year">1963</span><span class="tv-card-vt">CHARADE</span></div><div class="tv-card-footer">Charade</div></div>
              <div class="tv-card"><div class="tv-card-thumb"><span class="tv-card-year">1940</span><span class="tv-card-vt">HIS GIRL FRIDAY</span></div><div class="tv-card-footer">His Girl Friday</div></div>
              <div class="tv-card"><div class="tv-card-thumb"><span class="tv-card-year">1968</span><span class="tv-card-vt">LIVING DEAD</span></div><div class="tv-card-footer">Night of the Living Dead</div></div>
            </div>
            <div class="j-ep-row is-progress j-rise-2"><span>${pt ? "Favoritos Públicos de @meu_usuario" : "Public Favorites of @my_username"}</span><span class="j-badge-progress">fav-user</span></div>
          </div>
        </div>
        <div class="j-scene" data-phase="1">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">← ${pt ? "Voltar" : "Back"}</span><span class="j-topbar-title">Film Noir · ${pt ? "Coleção" : "Collection"}</span></div>
            <span class="j-tv-btn is-focus j-pin-pop">${pt ? "Fixada no Início" : "Pinned to Home"}</span>
          </div>
          <div class="j-filter-panel j-rise-1" style="grid-template-columns:1fr">
            <div class="spot-title" style="font-size:13px">${pt ? "Coleção adicionada como seção no Início" : "Collection pinned as a Home Screen row"}</div>
            <div class="j-ep-list j-rise-2">
              <div class="j-ep-row is-progress"><span>Film Noir Classics (film_noir)</span><span class="j-badge-progress">${pt ? "FIXADA" : "PINNED"}</span></div>
              <div class="j-ep-row"><span>Prelinger Archives (prelinger)</span><span class="mono-num">${pt ? "Fixar no Início" : "Pin to Home"}</span></div>
            </div>
          </div>
          <div class="j-topbar-meta">${pt ? "Coleções favoritas viram prateleiras automáticas na Tela Inicial" : "Pinned favorite collections become automatic shelves on Home"}</div>
        </div>
        <div class="j-scene" data-phase="2">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">RSS</span><span class="j-topbar-title">${pt ? "Canais Media RSS" : "Media RSS Channels"}</span></div>
            <span class="j-topbar-meta">collection-rss.php</span>
          </div>
          <div class="j-rise-1">
            <div class="j-filter-col-title">${pt ? "Canais sugeridos em 1 clique" : "One-click suggested channels"}</div>
            <div class="j-chip-row" style="margin-bottom:8px">
              <span class="j-chip is-selected j-btn-press">${pt ? "Film Noir Clássico" : "Classic Film Noir"} +</span>
              <span class="j-chip">Sci-Fi &amp; Horror +</span>
              <span class="j-chip">Prelinger Archives +</span>
            </div>
            <div class="j-ep-row is-progress j-rise-2"><span>collection=Film_Noir&amp;mediatype=movies</span><span class="j-badge-progress">${pt ? "ATIVO NO INÍCIO" : "ON HOME"}</span></div>
          </div>
          <div class="j-topbar-meta">${pt ? "Ou cole qualquer URL RSS / @username personalizado" : "Or paste any custom archive.org RSS URL or @username"}</div>
        </div>
        <div class="j-scene" data-phase="3">
          <div class="j-topbar">
            <div class="j-topbar-left"><span class="j-back-btn">CFG</span><span class="j-topbar-title">${pt ? "Configurações → Tela Inicial" : "Settings → Home Screen"}</span></div>
            <span class="j-topbar-meta">${pt ? "Ordem das seções" : "Section order"}</span>
          </div>
          <div class="j-ep-list j-rise-1" style="margin-top:0">
            <div class="j-ep-row is-progress j-row-slide-up"><span>01 · Film Noir Clássico (RSS)</span><span class="j-tv-btn is-focus">↑ ${pt ? "Subir" : "Up"} · ↓ ${pt ? "Descer" : "Down"}</span></div>
            <div class="j-ep-row"><span>02 · ${pt ? "Meus Favoritos (Salvos nesta TV)" : "My Favorites (Saved on this TV)"}</span><span class="mono-num">${pt ? "Visível no Início" : "Visible on Home"}</span></div>
            <div class="j-ep-row"><span>03 · The VHS Vault</span><span class="mono-num">${pt ? "Visível no Início" : "Visible on Home"}</span></div>
            <div class="j-ep-row"><span>04 · Live Music Archive</span><span class="mono-num">${pt ? "Oculto no Início" : "Hidden from Home"}</span></div>
          </div>
          <div class="j-topbar-meta">${pt ? "Organize sua grade exatamente na ordem que prefere assistir" : "Arrange your lineup in the exact order you want to browse"}</div>
        </div>`;
    }

    // j4: QR Code + ARCHIVESTREAM IR + Packet Send + .json Backup
    const qrSvg = `<svg class="j-qr-svg" viewBox="0 0 21 21" aria-hidden="true">
      <rect width="21" height="21" fill="#fff"/>
      <path d="M1 1h7v7H1zm1 1v5h5V2zm1 1h3v3H3zm10-2h7v7h-7zm1 1v5h5V2zm1 1h3v3h-3zM1 13h7v7H1zm1 1v5h5v-5zm1 1h3v3H3zm7-13h2v2h-2zm0 4h2v2h-2zm0 4h3v2h-3zm-5 1h2v2H5zm6 3h2v2h-2zm3-3h2v3h-2zm2 3h4v2h-4zm-4 3h3v3h-3zm4 2h3v2h-3z" fill="#000"/>
    </svg>`;

    const phoneMarkup = (litKey, pulseLed) => `
      <div class="phone-chassis" aria-hidden="true">
        <div class="phone-ir-head">
          <span>ARCHIVESTREAM IR</span>
          <span class="phone-ir-led ${pulseLed ? "j-ir-led-pulse" : ""}"></span>
        </div>
        <div class="phone-btn-row">
          <span class="phone-key ${litKey === "home" ? "is-lit" : ""}">${pt ? "INÍCIO" : "HOME"}</span>
          <span class="phone-key">${pt ? "BUSCA" : "SEARCH"}</span>
          <span class="phone-key ${litKey === "opt" ? "is-lit" : ""}">${pt ? "OPÇÕES" : "OPTIONS"}</span>
        </div>
        <div class="phone-btn-row">
          <span class="phone-key"></span><span class="phone-key">▲</span><span class="phone-key"></span>
          <span class="phone-key">◀</span><span class="phone-key ${litKey === "ok" ? "is-lit" : ""}">OK</span><span class="phone-key">▶</span>
          <span class="phone-key">${pt ? "VOLTAR" : "BACK"}</span><span class="phone-key">▼</span><span class="phone-key">CC</span>
        </div>
      </div>`;

    return `
      <div class="j-scene" data-phase="0">
        <div class="j-topbar">
          <div class="j-topbar-left"><span class="j-back-btn">IR</span><span class="j-topbar-title">ARCHIVESTREAM IR · Wi-Fi</span></div>
          <span class="j-topbar-meta" style="color:#4ADE80">${pt ? "SERVIDOR ATIVO" : "SERVER ACTIVE"}</span>
        </div>
        <div class="j-remote-split j-rise-1">
          <div style="display:flex;flex-direction:column;gap:8px">
            <div style="display:flex;gap:10px;align-items:center">
              <div class="j-qr-wrap">${qrSvg}<div class="j-qr-scanline"></div></div>
              <div>
                <div class="spot-title" style="font-size:13px">${pt ? "Pareamento Wi-Fi" : "Wi-Fi pairing"}</div>
                <div class="step-caption" style="font-size:11px;color:#93C5FD">${pt ? "Escaneie o QR Code na mesma rede" : "Scan the QR Code on the same network"}</div>
              </div>
            </div>
            <div class="j-ep-row"><span>http://192.168.1.42:8787</span><span class="j-badge-progress">QR</span></div>
          </div>
          ${phoneMarkup("", false)}
        </div>
      </div>
      <div class="j-scene" data-phase="1">
        <div class="j-topbar">
          <div class="j-topbar-left"><span class="j-back-btn">IR</span><span class="j-topbar-title">ARCHIVESTREAM IR · Wi-Fi</span></div>
          <span class="j-topbar-meta" style="color:#4ADE80">${pt ? "SINCRONIZADO" : "SYNCED"}</span>
        </div>
        <div class="j-remote-split j-rise-1">
          <div style="display:flex;flex-direction:column;gap:8px">
            <div class="spot-title" style="font-size:13px">${pt ? "Tema e idioma da TV no navegador" : "TV theme & language in browser"}</div>
            <div class="j-ep-row is-progress"><span>${pt ? "Tema sincronizado · Cabo Anos 90 · PT" : "Synced theme · 90s Cable · EN"}</span><span class="j-badge-progress">OK</span></div>
            <div class="j-topbar-meta">${pt ? "Zero aplicativo extra no celular" : "No phone app install required"}</div>
          </div>
          ${phoneMarkup("ok", true)}
        </div>
      </div>
      <div class="j-scene" data-phase="2">
        <div class="j-topbar">
          <div class="j-topbar-left"><span class="j-back-btn">IR</span><span class="j-topbar-title">ARCHIVESTREAM IR · ${pt ? "OPÇÕES" : "OPTIONS"}</span></div>
          <span class="j-topbar-meta" style="color:#FACC15">${pt ? "Envio direto" : "Direct send"}</span>
        </div>
        <div class="j-remote-split j-rise-1">
          <div style="display:flex;flex-direction:column;gap:7px">
            <div class="j-ep-row is-progress"><span>“Sci-Fi 1950s” → TV</span><span class="j-badge-progress">SEND</span></div>
            <div class="j-packet-track"><div class="j-packet-dot"></div></div>
            <div class="j-topbar-meta">${pt ? "Envia buscas, links archive.org, RSS e @username" : "Sends searches, archive.org links, RSS, and @username"}</div>
          </div>
          ${phoneMarkup("opt", true)}
        </div>
      </div>
      <div class="j-scene" data-phase="3">
        <div class="j-topbar">
          <div class="j-topbar-left"><span class="j-back-btn">JSON</span><span class="j-topbar-title">${pt ? "Backup & Restauração" : "Backup & Restore"}</span></div>
          <span class="j-topbar-meta" style="color:#4ADE80">${pt ? "Backup pronto" : "Backup ready"}</span>
        </div>
        <div class="j-remote-split j-rise-1">
          <div style="display:flex;flex-direction:column;gap:8px">
            <div class="j-ep-row is-progress"><span>archivestream-backup-2026-12-06.json</span><span class="j-badge-progress">JSON</span></div>
            <div class="osd-seek-track" style="height:8px"><div class="j-backup-fill"></div></div>
            <div class="j-topbar-meta">${pt ? "Exportar · Mesclar · Substituir tudo" : "Export · Merge · Replace all"}</div>
          </div>
          ${phoneMarkup("opt", false)}
        </div>
      </div>`;
  }

  class JourneyGridController {
    constructor() {
      this.gridEl = document.getElementById("journeyGrid");
      this.modalEl = document.getElementById("journeyModal");
      this.modalKickerEl = document.getElementById("modalJourneyKicker");
      this.modalTitleEl = document.getElementById("modalJourneyTitle");
      this.modalDescEl = document.getElementById("modalJourneyDesc");
      this.modalStageEl = document.getElementById("modalJourneyStage");
      this.modalStaticEl = document.getElementById("modalStaticBurst");
      this.modalFillEl = document.getElementById("modalPhaseFill");
      this.modalPillsEl = document.getElementById("modalStepPills");
      this.modalCaptionEl = document.getElementById("modalStepCaption");
      this.modalKeyEl = document.getElementById("modalStepKey");
      this.modalActiveKeyLabel = document.getElementById("modalActiveKeyLabel");
      this.modalPlayPauseBtn = document.getElementById("modalPlayPauseBtn");
      this.modalReplayBtn = document.getElementById("modalReplayBtn");
      this.closeModalBtn = document.getElementById("closeJourneyModalBtn");

      this.lang = "pt";
      this.themeKey = "sky-brasil-2000";
      this.openModalIdx = null;
      this.cards = JOURNEYS.map((j, idx) => ({
        idx,
        journey: j,
        stepIdx: 0,
        isPlaying: !REDUCED_MOTION,
        isVisible: false,
        timer: null,
        els: {}
      }));

      this.renderGrid();
      this.bindModalEvents();
      this.applyTheme(this.themeKey);
      this.startAllTimers();
    }

    renderGrid() {
      if (!this.gridEl) return;
      const pt = this.lang !== "en";
      const d = I18N[this.lang];

      this.gridEl.innerHTML = this.cards
        .map((c) => {
          const j = c.journey;
          const tabRaw = pt ? j.tabPt : j.tabEn;
          const title = pt ? j.titlePt : j.titleEn;
          const desc = pt ? j.descPt : j.descEn;

          return `
            <article class="journey-card bevel-panel" data-journey-card="${c.idx}">
              <div class="journey-card-info">
                <div>
                  <span class="journey-card-kicker">${escapeHtml(tabRaw)}</span>
                  <h3 class="journey-card-title">${escapeHtml(title)}</h3>
                  <p class="journey-card-desc">${escapeHtml(desc)}</p>
                </div>

                <div class="journey-card-foot">
                  <div class="journey-pill-caption">
                    <span data-j-caption="${c.idx}"></span>
                    <span class="keycap" data-j-key="${c.idx}">→</span>
                  </div>
                  <div class="journey-card-actions">
                    <button type="button" class="btn btn-quiet" data-j-expand="${c.idx}">${escapeHtml(d.journeys_expand)}</button>
                  </div>
                </div>
              </div>

              <div class="journey-card-stage">
                <div class="tv-screen bevel-inset">
                  <div class="journey-tv-root" data-j-root="${c.idx}">
                    ${buildJourneyScenesHtml(j.id, pt)}
                  </div>
                  <div class="tv-static-burst" data-j-burst="${c.idx}" aria-hidden="true"></div>
                </div>
              </div>
            </article>`;
        })
        .join("");

      const theme = getThemeByKey(this.themeKey);
      this.cards.forEach((c) => {
        const cardEl = this.gridEl.querySelector(`[data-journey-card="${c.idx}"]`);
        c.els = {
          card: cardEl,
          root: cardEl.querySelector(`[data-j-root="${c.idx}"]`),
          burst: cardEl.querySelector(`[data-j-burst="${c.idx}"]`),
          caption: cardEl.querySelector(`[data-j-caption="${c.idx}"]`),
          keycap: cardEl.querySelector(`[data-j-key="${c.idx}"]`),
          expandBtn: cardEl.querySelector(`[data-j-expand="${c.idx}"]`)
        };
        applyStageCssVars(c.els.root, theme, "--stage");
        c.isVisible = isElementNearViewport(c.els.root);
        this.bindCardEvents(c);
        this.syncCardPhase(c, false);
      });
    }

    bindCardEvents(c) {
      c.els.expandBtn?.addEventListener("click", () => {
        this.openTheaterModal(c.idx);
      });

      if ("IntersectionObserver" in window && c.els.root) {
        const io = new IntersectionObserver(
          (entries) => {
            c.isVisible = entries[0]?.isIntersecting ?? true;
            if (!c.isVisible && this.openModalIdx !== c.idx) {
              this.stopCardTimer(c);
            } else if (c.isPlaying) {
              this.startCardTimer(c);
            }
          },
          { threshold: 0.05 }
        );
        io.observe(c.els.root);
      }
    }

    bindModalEvents() {
      this.closeModalBtn?.addEventListener("click", () => this.closeTheaterModal());

      this.modalEl?.addEventListener("click", (e) => {
        if (e.target === this.modalEl) this.closeTheaterModal();
      });

      this.modalEl?.addEventListener("close", () => {
        this.openModalIdx = null;
      });

      this.modalPillsEl?.addEventListener("click", (e) => {
        if (this.openModalIdx === null) return;
        const btn = e.target.closest("[data-m-step]");
        if (!btn) return;
        const c = this.cards[this.openModalIdx];
        c.stepIdx = Number(btn.dataset.mStep);
        this.syncCardPhase(c, true);
        this.syncModalPhase(true);
      });

      this.modalPlayPauseBtn?.addEventListener("click", () => {
        if (this.openModalIdx === null) return;
        const c = this.cards[this.openModalIdx];
        c.isPlaying = !c.isPlaying;
        this.syncModalPlayButton();
        if (c.isPlaying) {
          this.modalFillEl?.classList.remove("is-paused");
          this.startCardTimer(c);
        } else {
          this.modalFillEl?.classList.add("is-paused");
          this.stopCardTimer(c);
        }
      });

      this.modalReplayBtn?.addEventListener("click", () => {
        if (this.openModalIdx === null) return;
        const c = this.cards[this.openModalIdx];
        c.stepIdx = 0;
        c.isPlaying = true;
        this.syncModalPlayButton();
        this.syncCardPhase(c, true);
        this.syncModalPhase(true);
        this.startCardTimer(c);
      });
    }

    openTheaterModal(idx) {
      if (!this.modalEl) return;
      this.openModalIdx = idx;
      const c = this.cards[idx];
      const j = c.journey;
      const pt = this.lang !== "en";

      if (this.modalKickerEl) this.modalKickerEl.textContent = pt ? j.tabPt : j.tabEn;
      if (this.modalTitleEl) this.modalTitleEl.textContent = pt ? j.titlePt : j.titleEn;
      if (this.modalDescEl) this.modalDescEl.textContent = pt ? j.descPt : j.descEn;

      if (this.modalStageEl) {
        this.modalStageEl.innerHTML = buildJourneyScenesHtml(j.id, pt);
        applyStageCssVars(this.modalStageEl, getThemeByKey(this.themeKey), "--stage");
      }

      if (this.modalPillsEl) {
        this.modalPillsEl.innerHTML = j.steps
          .map(
            (s, sIdx) => `
            <button type="button" class="journey-pill-btn ${sIdx === c.stepIdx ? "is-active" : ""}" data-m-step="${sIdx}">
              <span>${escapeHtml(s.num)}</span>
              <span>${escapeHtml(pt ? s.labelPt : s.labelEn)}</span>
            </button>`
          )
          .join("");
      }

      this.syncModalPlayButton();
      this.syncModalPhase(true);
      if (typeof this.modalEl.showModal === "function") {
        this.modalEl.showModal();
      } else {
        this.modalEl.setAttribute("open", "");
      }
      if (c.isPlaying) this.startCardTimer(c);
    }

    closeTheaterModal() {
      if (!this.modalEl) return;
      if (typeof this.modalEl.close === "function") {
        this.modalEl.close();
      } else {
        this.modalEl.removeAttribute("open");
      }
      this.openModalIdx = null;
    }

    startAllTimers() {
      this.cards.forEach((c) => {
        if (c.isPlaying) this.startCardTimer(c);
      });
    }

    startCardTimer(c) {
      this.stopCardTimer(c);
      c.timer = window.setInterval(() => {
        const activeOnScreen = c.isVisible || this.openModalIdx === c.idx;
        if (!activeOnScreen || !c.isPlaying) return;
        c.stepIdx = (c.stepIdx + 1) % 4;
        this.syncCardPhase(c, true);
        if (this.openModalIdx === c.idx) this.syncModalPhase(true);
      }, JOURNEY_STEP_MS);
    }

    stopCardTimer(c) {
      if (c.timer) {
        window.clearInterval(c.timer);
        c.timer = null;
      }
    }

    syncModalPlayButton() {
      if (this.openModalIdx === null || !this.modalPlayPauseBtn) return;
      const c = this.cards[this.openModalIdx];
      const d = I18N[this.lang];
      this.modalPlayPauseBtn.textContent = c.isPlaying ? d.hero_btn_pause : d.hero_btn_play;
    }

    syncCardPhase(c, withBurst) {
      const pt = this.lang !== "en";
      const step = c.journey.steps[c.stepIdx];

      if (withBurst) fireStaticBurst(c.els.burst);

      c.els.root?.querySelectorAll(".j-scene").forEach((scene, idx) => {
        scene.classList.toggle("is-active", idx === c.stepIdx);
      });

      if (c.els.caption && step) {
        c.els.caption.textContent = pt ? step.captionPt : step.captionEn;
      }
      if (c.els.keycap && step) c.els.keycap.textContent = step.key;
    }

    syncModalPhase(withBurst) {
      if (this.openModalIdx === null) return;
      const c = this.cards[this.openModalIdx];
      const pt = this.lang !== "en";
      const step = c.journey.steps[c.stepIdx];

      if (withBurst) fireStaticBurst(this.modalStaticEl);
      restartProgressBar(this.modalFillEl, JOURNEY_STEP_MS, !c.isPlaying);

      this.modalStageEl?.querySelectorAll(".j-scene").forEach((scene, idx) => {
        scene.classList.toggle("is-active", idx === c.stepIdx);
      });

      this.modalPillsEl?.querySelectorAll("[data-m-step]").forEach((btn, idx) => {
        btn.classList.toggle("is-active", idx === c.stepIdx);
      });

      if (this.modalCaptionEl && step) {
        this.modalCaptionEl.textContent = pt ? step.captionPt : step.captionEn;
      }
      if (this.modalKeyEl && step) this.modalKeyEl.textContent = step.key;
    }

    applyTheme(themeKey) {
      this.themeKey = themeKey;
      const theme = getThemeByKey(themeKey);
      this.cards.forEach((c) => applyStageCssVars(c.els.root, theme, "--stage"));
      if (this.openModalIdx !== null) {
        applyStageCssVars(this.modalStageEl, theme, "--stage");
      }
    }

    setLang(lang) {
      this.lang = lang;
      this.renderGrid();
      if (this.openModalIdx !== null) {
        this.openTheaterModal(this.openModalIdx);
      }
    }
  }

  /* ==========================================================================
     3. Retro Player Simulator (Canvas + 4 Channels + 13 Filters + 3 Intensities)
     ========================================================================== */

  class CrtPlayerController {
    constructor({ onToast }) {
      this.onToast = onToast;
      this.stageEl = document.getElementById("playerStage");
      this.canvasEl = document.getElementById("playerCanvas");
      this.crtLayer = document.getElementById("crtLayer");
      this.staticBurstEl = document.getElementById("playerStaticBurst");
      this.chPillsEl = document.getElementById("crtChannelPills");
      this.modeGridEl = document.getElementById("crtModeGrid");
      this.modeDescEl = document.getElementById("crtModeDesc");
      this.intensityRowEl = document.getElementById("crtIntensityRow");

      this.osdChTag = document.getElementById("osdChTag");
      this.osdTitle = document.getElementById("osdTitle");
      this.timeCurrEl = document.getElementById("playerTimeCurrent");
      this.timeTotEl = document.getElementById("playerTimeTotal");
      this.seekFillEl = document.getElementById("playerSeekFill");

      this.osdPillCrt = document.getElementById("osdPillCrt");
      this.osdPillCc = document.getElementById("osdPillCc");
      this.osdPillSyn = document.getElementById("osdPillSyn");
      this.osdPillPl = document.getElementById("osdPillPl");
      this.osdPillPlay = document.getElementById("osdPillPlay");

      this.ccLineEl = document.getElementById("playerCcLine");
      this.synCardEl = document.getElementById("playerSynopsisCard");
      this.synTitleEl = document.getElementById("playerSynopsisTitle");
      this.synTextEl = document.getElementById("playerSynopsisText");
      this.plDrawerEl = document.getElementById("playerPlaylistDrawer");
      this.plAutoplayBadgeEl = document.getElementById("playlistAutoplayBadge");
      this.clockTabEl = document.getElementById("playerClockTab");
      this.pauseStampEl = document.getElementById("playerPauseStamp");
      this.volOsdEl = document.getElementById("retroVolOsd");
      this.volLabelEl = document.getElementById("retroVolLabel");
      this.volBarsEl = document.getElementById("retroVolBars");

      this.btnPlayPause = document.getElementById("btnPlayerPlayPause");
      this.btnRew = document.getElementById("btnPlayerRew");
      this.btnFf = document.getElementById("btnPlayerFf");
      this.btnVolDown = document.getElementById("btnVolDown");
      this.btnVolUp = document.getElementById("btnVolUp");

      this.btnOsd = document.getElementById("btnToggleOsd");
      this.btnCc = document.getElementById("btnToggleCc");
      this.btnSyn = document.getElementById("btnToggleSynopsis");
      this.btnPl = document.getElementById("btnTogglePlaylist");
      this.btnClock = document.getElementById("btnToggleClock");
      this.btnVol = document.getElementById("btnTriggerVol");

      this.lang = "pt";
      this.channelIdx = 0;
      this.crtKey = "crt-480i";
      this.crtIntensity = "medium";
      this.isPlaying = !REDUCED_MOTION;
      this.isVisible = isElementNearViewport(this.stageEl);
      this.osdVisible = true;
      this.ccVisible = true;
      this.synVisible = false;
      this.plVisible = false;
      this.clockVisible = true;
      this.progressRatio = 0.42;
      this.volumeLevel = 9; // out of 12 bars
      this.animTick = 0;
      this.volTimer = null;
      this.rafId = null;

      this.renderChannelPills();
      this.renderCrtModes();
      this.renderIntensityControls();
      this.renderVolumeBars();
      this.bindEvents();
      this.syncState();
      this.startCanvasLoop();
    }

    bindEvents() {
      this.chPillsEl?.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-demo-ch]");
        if (!btn) return;
        this.channelIdx = Number(btn.dataset.demoCh);
        this.progressRatio = 0.25 + this.channelIdx * 0.14;
        fireStaticBurst(this.staticBurstEl);
        this.renderChannelPills();
        this.syncState();
        const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
        this.onToast?.(`${I18N[this.lang].toast_channel}: ${ch.ch} · ${ch.title}`);
      });

      this.modeGridEl?.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-crt-key]");
        if (!btn) return;
        this.crtKey = btn.dataset.crtKey;
        fireStaticBurst(this.staticBurstEl);
        this.renderCrtModes();
        this.renderIntensityControls();
        this.syncState();
        const m = CRT_MODES.find((item) => item.key === this.crtKey);
        if (m) {
          this.onToast?.(`${I18N[this.lang].toast_crt}: ${this.lang === "en" ? m.nameEn : m.namePt}`);
        }
      });

      this.intensityRowEl?.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-crt-intensity]");
        if (!btn || btn.disabled || this.crtKey === "off") return;
        this.crtIntensity = btn.dataset.crtIntensity;
        this.renderIntensityControls();
        this.syncState();
        const item = CRT_INTENSITIES.find((it) => it.key === this.crtIntensity);
        if (item) {
          this.onToast?.(`${I18N[this.lang].toast_intensity}: ${this.lang === "en" ? item.labelEn : item.labelPt}`);
        }
      });

      this.btnPlayPause?.addEventListener("click", () => {
        this.isPlaying = !this.isPlaying;
        this.syncState();
      });

      this.btnRew?.addEventListener("click", () => {
        this.progressRatio = Math.max(0.02, this.progressRatio - 0.08);
        this.syncTimeReadout();
      });

      this.btnFf?.addEventListener("click", () => {
        this.progressRatio = Math.min(0.98, this.progressRatio + 0.08);
        this.syncTimeReadout();
      });

      this.btnVolDown?.addEventListener("click", () => this.bumpVolume(-1));
      this.btnVolUp?.addEventListener("click", () => this.bumpVolume(1));
      this.btnVol?.addEventListener("click", () => this.bumpVolume(0));

      this.btnOsd?.addEventListener("click", () => {
        this.osdVisible = !this.osdVisible;
        if (!this.osdVisible) {
          this.synVisible = false;
          this.plVisible = false;
        }
        this.syncState();
      });

      this.btnCc?.addEventListener("click", () => {
        this.ccVisible = !this.ccVisible;
        this.syncState();
      });

      this.btnSyn?.addEventListener("click", () => {
        this.synVisible = !this.synVisible;
        if (this.synVisible) {
          this.osdVisible = true;
          this.plVisible = false;
        }
        this.syncState();
      });

      this.btnPl?.addEventListener("click", () => {
        this.plVisible = !this.plVisible;
        if (this.plVisible) {
          this.osdVisible = true;
          this.synVisible = false;
        }
        this.syncState();
      });

      this.btnClock?.addEventListener("click", () => {
        this.clockVisible = !this.clockVisible;
        this.syncState();
      });

      if ("IntersectionObserver" in window && this.stageEl) {
        const io = new IntersectionObserver(
          (entries) => {
            this.isVisible = entries[0]?.isIntersecting ?? true;
          },
          { threshold: 0.05 }
        );
        io.observe(this.stageEl);
      }
    }

    bumpVolume(delta) {
      this.volumeLevel = Math.max(1, Math.min(12, this.volumeLevel + delta));
      this.renderVolumeBars();
      this.volOsdEl?.classList.add("is-visible");
      if (this.volTimer) window.clearTimeout(this.volTimer);
      this.volTimer = window.setTimeout(() => {
        this.volOsdEl?.classList.remove("is-visible");
      }, 2200);
    }

    renderVolumeBars() {
      if (this.volLabelEl) {
        this.volLabelEl.textContent = `VOLUME  ${String(this.volumeLevel * 2).padStart(2, "0")}`;
      }
      if (this.volBarsEl) {
        this.volBarsEl.innerHTML = Array.from({ length: 12 }, (_, idx) => {
          return `<span class="${idx < this.volumeLevel ? "" : "is-off"}"></span>`;
        }).join("");
      }
    }

    setLang(lang) {
      this.lang = lang;
      this.renderCrtModes();
      this.renderIntensityControls();
      this.syncState();
    }

    renderChannelPills() {
      if (!this.chPillsEl) return;
      this.chPillsEl.innerHTML = PLAYER_DEMO_CHANNELS.map((c, idx) => {
        return `
          <button type="button" class="crt-mode-btn ${idx === this.channelIdx ? "is-active" : ""}" data-demo-ch="${idx}">
            <span>${escapeHtml(c.title.split(" (")[0])}</span>
            <span class="crt-mode-badge">${escapeHtml(c.ch)}</span>
          </button>`;
      }).join("");
    }

    renderCrtModes() {
      if (!this.modeGridEl) return;
      this.modeGridEl.innerHTML = CRT_MODES.map((m) => {
        const name = this.lang === "en" ? m.nameEn : m.namePt;
        const active = m.key === this.crtKey;
        return `
          <button type="button" class="crt-mode-btn ${active ? "is-active" : ""}" data-crt-key="${m.key}">
            <span>${escapeHtml(name)}</span>
            <span class="crt-mode-badge">${escapeHtml(m.badge)}</span>
          </button>`;
      }).join("");
    }

    renderIntensityControls() {
      if (!this.intensityRowEl) return;
      const isOff = this.crtKey === "off";
      this.intensityRowEl.innerHTML = CRT_INTENSITIES.map((item) => {
        const label = this.lang === "en" ? item.labelEn : item.labelPt;
        const active = item.key === this.crtIntensity;
        return `
          <button type="button" class="btn btn-quiet ${active ? "is-active" : ""}" data-crt-intensity="${item.key}" ${isOff ? "disabled" : ""} aria-pressed="${active}">
            ${escapeHtml(label)}
          </button>`;
      }).join("");
    }

    syncTimeReadout() {
      const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
      if (this.timeCurrEl) this.timeCurrEl.textContent = formatHms(ch.durationSec * this.progressRatio);
      if (this.timeTotEl) this.timeTotEl.textContent = formatHms(ch.durationSec);
      if (this.seekFillEl) this.seekFillEl.style.width = `${(this.progressRatio * 100).toFixed(1)}%`;
    }

    syncState() {
      const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
      const mode = CRT_MODES.find((m) => m.key === this.crtKey) || CRT_MODES[0];
      const d = I18N[this.lang];

      if (this.crtLayer) {
        this.crtLayer.dataset.crt = mode.key;
        this.crtLayer.dataset.crtIntensity = this.crtIntensity;
      }
      if (this.modeDescEl) {
        this.modeDescEl.textContent = this.lang === "en" ? mode.descEn : mode.descPt;
      }

      if (this.osdChTag) this.osdChTag.textContent = `${ch.ch} · ${ch.collection}`;
      if (this.osdTitle) this.osdTitle.textContent = `${ch.title} · ${ch.format}`;
      this.syncTimeReadout();

      this.stageEl?.classList.toggle("is-osd-hidden", !this.osdVisible);
      this.pauseStampEl?.classList.toggle("is-visible", !this.isPlaying || !this.osdVisible);
      this.ccLineEl?.classList.toggle("is-visible", this.ccVisible);
      this.synCardEl?.classList.toggle("is-visible", this.synVisible);
      this.plDrawerEl?.classList.toggle("is-visible", this.plVisible);
      this.clockTabEl?.classList.toggle("is-hidden", !this.clockVisible);

      this.btnOsd?.classList.toggle("is-active", this.osdVisible);
      this.btnCc?.classList.toggle("is-active", this.ccVisible);
      this.btnSyn?.classList.toggle("is-active", this.synVisible);
      this.btnPl?.classList.toggle("is-active", this.plVisible);
      this.btnClock?.classList.toggle("is-active", this.clockVisible);
      if (this.btnPlayPause) {
        this.btnPlayPause.textContent = this.isPlaying ? d.hero_btn_pause : d.hero_btn_play;
        this.btnPlayPause.classList.toggle("is-active", this.isPlaying);
      }

      if (this.ccLineEl) {
        this.ccLineEl.textContent = this.lang === "en" ? ch.ccEn : ch.ccPt;
      }
      if (this.synTitleEl) this.synTitleEl.textContent = ch.title;
      if (this.synTextEl) {
        this.synTextEl.textContent = this.lang === "en" ? ch.synEn : ch.synPt;
      }
      if (this.plAutoplayBadgeEl) {
        this.plAutoplayBadgeEl.textContent = this.lang === "en" ? "UP NEXT: ON" : "A SEGUIR: ON";
      }
      if (this.osdPillPlay) {
        this.osdPillPlay.textContent = this.isPlaying ? "PLAY" : "PAUSE";
        this.osdPillPlay.classList.toggle("is-on", this.isPlaying);
      }
      if (this.osdPillCc) {
        this.osdPillCc.textContent = this.ccVisible ? (this.lang === "en" ? "CC: EN" : "CC: PT") : "CC: OFF";
        this.osdPillCc.classList.toggle("is-on", this.ccVisible);
      }
      if (this.osdPillSyn) {
        this.osdPillSyn.textContent = this.lang === "en" ? "+ Synopsis" : "+ Sinopse";
        this.osdPillSyn.classList.toggle("is-on", this.synVisible);
      }
      if (this.osdPillPl) {
        this.osdPillPl.classList.toggle("is-on", this.plVisible);
      }
      if (this.osdPillCrt) {
        const prefix = this.lang === "en" ? "Filter" : "Filtro";
        this.osdPillCrt.textContent = `${prefix}: ${mode.badge}`;
        this.osdPillCrt.classList.toggle("is-on", mode.key !== "off");
      }

      if (!this.isPlaying) {
        drawRetroVisual(this.canvasEl, ch.visualTheme, ch.palette, ch.ch, this.animTick);
      }
    }

    startCanvasLoop() {
      const frame = () => {
        if (this.isVisible && this.isPlaying) {
          this.animTick += 0.032;
          this.progressRatio = (this.progressRatio + 0.00018) % 0.99;
          if (Math.floor(this.animTick * 10) % 10 === 0) {
            this.syncTimeReadout();
          }
          const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
          drawRetroVisual(this.canvasEl, ch.visualTheme, ch.palette, ch.ch, this.animTick);
        } else if (this.isVisible && this.animTick === 0) {
          const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
          drawRetroVisual(this.canvasEl, ch.visualTheme, ch.palette, ch.ch, 1.2);
        }
        this.rafId = window.requestAnimationFrame(frame);
      };
      const ch = PLAYER_DEMO_CHANNELS[this.channelIdx];
      drawRetroVisual(this.canvasEl, ch.visualTheme, ch.palette, ch.ch, 1.2);
      if (!REDUCED_MOTION) {
        this.rafId = window.requestAnimationFrame(frame);
      }
    }
  }

  /* ==========================================================================
     4. Audio Canvas Controller (Live Spectrum inside #catalogo)
     ========================================================================== */

  class AudioCanvasController {
    constructor() {
      this.canvas = document.getElementById("audioCanvas");
      this.isVisible = isElementNearViewport(this.canvas);
      this.tick = 1.4;

      if ("IntersectionObserver" in window && this.canvas) {
        const io = new IntersectionObserver(
          (entries) => {
            this.isVisible = entries[0]?.isIntersecting ?? true;
          },
          { threshold: 0.05 }
        );
        io.observe(this.canvas);
      }

      this.drawFrame();
      if (!REDUCED_MOTION) {
        const loop = () => {
          if (this.isVisible) {
            this.tick += 0.04;
            this.drawFrame();
          }
          window.requestAnimationFrame(loop);
        };
        window.requestAnimationFrame(loop);
      }
    }

    drawFrame() {
      if (!this.canvas) return;
      const rect = this.canvas.getBoundingClientRect();
      if (rect.width > 0 && rect.height > 0) {
        const w = Math.floor(rect.width);
        const h = Math.floor(rect.height);
        if (this.canvas.width !== w || this.canvas.height !== h) {
          this.canvas.width = w;
          this.canvas.height = h;
        }
      }
      const w = this.canvas.width;
      const h = this.canvas.height;
      if (!w || !h) return;
      const ctx = this.canvas.getContext("2d");
      if (!ctx) return;

      ctx.clearRect(0, 0, w, h);
      const count = 28;
      const barW = w / count;
      for (let i = 0; i < count; i++) {
        const amp = (Math.sin(this.tick * 3.1 + i * 0.55) * 0.5 + 0.5) * (h * 0.72) + 4;
        ctx.fillStyle = i < 18 ? "#4ADE80" : "#FACC15";
        ctx.fillRect(i * barW + 1, h - amp, Math.max(2, barW - 3), amp);
      }
    }
  }

  /* ==========================================================================
     5. Theme & Splash Studio Controller (30 Themes + 6 Archetypes + SMPTE)
     ========================================================================== */

  class ThemeSplashStudioController {
    constructor({ onApplyPageTheme }) {
      this.onApplyPageTheme = onApplyPageTheme;
      this.filtersEl = document.getElementById("themeFamilyFilters");
      this.listEl = document.getElementById("themeListBox");
      this.stageEl = document.getElementById("studioStage");
      this.uiLayerEl = document.getElementById("studioUiLayer");
      this.splashLayerEl = document.getElementById("studioSplashLayer");
      this.selectedNameEl = document.getElementById("studioSelectedName");
      this.selectedFwEl = document.getElementById("studioSelectedFw");
      this.paletteBarEl = document.getElementById("studioPaletteBar");
      this.selectedSpecsEl = document.getElementById("studioSelectedSpecs");
      this.resetDefaultBtn = document.getElementById("resetDefaultThemeBtn");
      this.replaySplashBtn = document.getElementById("replaySplashBtn");
      this.modeTabBtns = document.querySelectorAll("[data-studio-tab]");

      this.lang = "pt";
      this.filterGroup = "ALL";
      this.selectedKey = "sky-brasil-2000";
      this.studioMode = "ui";

      this.bindEvents();
      this.renderFilters();
      this.renderList();
      this.renderStudio();
    }

    bindEvents() {
      this.filtersEl?.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-theme-filter]");
        if (!btn) return;
        this.filterGroup = btn.dataset.themeFilter;
        this.renderFilters();
        this.renderList();
      });

      this.listEl?.addEventListener("click", (e) => {
        const btn = e.target.closest("[data-theme-key]");
        if (!btn) return;
        this.selectedKey = btn.dataset.themeKey;
        this.renderList();
        this.renderStudio(true);
        this.onApplyPageTheme?.(this.selectedKey);
      });

      this.modeTabBtns.forEach((btn) => {
        btn.addEventListener("click", () => {
          this.studioMode = btn.dataset.studioTab;
          this.modeTabBtns.forEach((b) => b.classList.toggle("is-active", b === btn));
          this.renderStudio(true);
        });
      });

      this.replaySplashBtn?.addEventListener("click", () => {
        this.renderStudio(true);
      });

      this.resetDefaultBtn?.addEventListener("click", () => {
        this.selectedKey = "sky-brasil-2000";
        this.renderList();
        this.renderStudio(true);
        this.onApplyPageTheme?.("sky-brasil-2000");
      });
    }

    setLang(lang) {
      this.lang = lang;
      this.renderFilters();
      this.renderList();
      this.renderStudio();
    }

    renderFilters() {
      if (!this.filtersEl) return;
      const d = I18N[this.lang];
      const filters = [
        { key: "ALL", label: d.themes_filter_all },
        { key: "CABLE_SATELLITE", label: d.themes_filter_cable },
        { key: "DVR_PPV", label: d.themes_filter_dvr },
        { key: "CRT_BROADCAST", label: d.themes_filter_crt },
        { key: "OS_RETRO_DIGITAL", label: d.themes_filter_os },
        { key: "LIGHT", label: d.themes_filter_light }
      ];
      this.filtersEl.innerHTML = filters
        .map(
          (f) => `
          <button type="button" class="btn btn-quiet ${this.filterGroup === f.key ? "is-active" : ""}" role="tab" aria-selected="${this.filterGroup === f.key}" data-theme-filter="${f.key}">${escapeHtml(f.label)}</button>`
        )
        .join("");
    }

    renderList() {
      if (!this.listEl) return;
      const d = I18N[this.lang];
      const items = THEMES.filter((t) => {
        if (this.filterGroup === "ALL") return true;
        if (this.filterGroup === "LIGHT") return t.isLight;
        return t.group === this.filterGroup;
      });

      this.listEl.innerHTML = items
        .map((t) => {
          const name = this.lang === "en" ? t.nameEn : t.namePt;
          const polar = t.isLight ? d.themes_light_tag : d.themes_dark_tag;
          return `
            <button type="button" class="theme-card-btn ${t.key === this.selectedKey ? "is-active" : ""}" data-theme-key="${t.key}">
              <div class="theme-card-top">
                <span class="theme-swatches">
                  <span class="theme-swatch" style="background:${t.bg}"></span>
                  <span class="theme-swatch" style="background:${t.panelTop}"></span>
                  <span class="theme-swatch" style="background:${t.accent}"></span>
                </span>
                <span class="theme-polar-tag">${escapeHtml(polar)}</span>
              </div>
              <span class="theme-card-name">${escapeHtml(name)}</span>
              <span class="theme-card-fw">${escapeHtml(t.firmwareBadge)}</span>
            </button>`;
        })
        .join("");
    }

    renderStudio(retriggerSplash = false) {
      const theme = getThemeByKey(this.selectedKey);
      const d = I18N[this.lang];
      const pt = this.lang !== "en";

      if (this.stageEl) {
        this.stageEl.dataset.studioMode = this.studioMode;
        applyStageCssVars(this.stageEl, theme, "--st");
      }

      if (this.replaySplashBtn) {
        this.replaySplashBtn.style.display =
          this.studioMode === "splash" || this.studioMode === "smpte" ? "" : "none";
      }

      if (this.selectedNameEl) {
        this.selectedNameEl.textContent = pt ? theme.namePt : theme.nameEn;
      }

      if (this.selectedFwEl) {
        this.selectedFwEl.textContent = theme.firmwareBadge;
      }

      if (this.paletteBarEl) {
        const swatches = [
          { hex: theme.bg, label: "BG" },
          { hex: theme.surface, label: "CARD" },
          { hex: theme.accent, label: "ACCENT" },
          { hex: theme.fg, label: "TEXT" }
        ];
        this.paletteBarEl.innerHTML = swatches
          .map(
            (s) => `
            <div class="studio-palette-chip">
              <span class="studio-palette-color" style="background:${s.hex}"></span>
              <span class="studio-palette-hex">${escapeHtml(s.hex)}</span>
            </div>`
          )
          .join("");
      }

      if (this.selectedSpecsEl) {
        const shapeLabel =
          theme.buttonShape === "sharp"
            ? d.themes_shape_sharp
            : theme.buttonShape === "pill"
              ? d.themes_shape_pill
              : d.themes_shape_soft;
        this.selectedSpecsEl.innerHTML = `
          <span class="studio-spec-tag">${escapeHtml(theme.isLight ? d.themes_light_tag : d.themes_dark_tag)}</span>
          <span class="studio-spec-tag">${escapeHtml(shapeLabel)}</span>
          <span class="studio-spec-tag">Splash: ${escapeHtml(theme.splashArchetype)}</span>
        `;
      }

      if (this.resetDefaultBtn) {
        this.resetDefaultBtn.disabled = this.selectedKey === "sky-brasil-2000";
      }

      if (this.uiLayerEl && this.studioMode === "ui") {
        this.uiLayerEl.innerHTML = this.buildUiPreviewHtml(theme, pt);
      }

      if (this.splashLayerEl && (this.studioMode === "splash" || this.studioMode === "smpte")) {
        if (retriggerSplash) {
          this.splashLayerEl.innerHTML = "";
          void this.splashLayerEl.offsetWidth;
        }
        this.splashLayerEl.innerHTML =
          this.studioMode === "smpte" ? this.buildSmpteSplashHtml(pt) : this.buildThemeSplashHtml(theme, pt);
      }
    }

    buildUiPreviewHtml(t, pt) {
      const btnRad =
        t.buttonShape === "pill"
          ? "999px"
          : t.buttonShape === "sharp"
            ? "0px"
            : `${Math.min(8, Math.max(4, t.radiusPx))}px`;
      const boxRad = `${t.radiusPx}px`;
      const font = t.isMonospace ? "var(--font-mono)" : "var(--font-ui)";
      return `
        <div style="width:100%;height:100%;background:${t.bg};color:${t.fg};font-family:${font};display:grid;grid-template-columns:42px 1fr;">
          <div style="background:${t.inset};border-right:1px solid ${t.outline};display:flex;flex-direction:column;align-items:center;padding:10px 4px;gap:8px;">
            <span style="border:1.5px solid ${t.accent};color:${t.accent};font-family:var(--font-vt);font-size:13px;padding:1px 4px;">AS</span>
            <span style="width:26px;height:22px;border-radius:${btnRad};background:${t.accent};color:${t.fgInk};display:grid;place-items:center;font-size:9px;font-weight:700">1</span>
            <span style="width:26px;height:22px;border-radius:${btnRad};border:1px solid ${t.outline};display:grid;place-items:center;font-size:9px;color:${t.fgSecondary}">2</span>
            <span style="width:26px;height:22px;border-radius:${btnRad};border:1px solid ${t.outline};display:grid;place-items:center;font-size:9px;color:${t.fgSecondary}">3</span>
          </div>
          <div style="padding:12px 14px;display:flex;flex-direction:column;justify-content:space-between;gap:10px;">
            <div style="display:flex;justify-content:space-between;align-items:center;font-family:var(--font-mono);font-size:10px;color:${t.fgSecondary}">
              <span>${escapeHtml(t.firmwareBadge)}</span>
              <span style="color:${t.osdGreen}">CH 04 · 16:9</span>
            </div>
            <div style="background:${t.panelBottom};border:1.5px solid ${t.outline};border-radius:${boxRad};padding:10px 12px;display:flex;justify-content:space-between;align-items:center;gap:12px;">
              <div>
                <div style="font-family:var(--font-mono);font-size:10px;color:${t.accent};margin-bottom:3px">1968 · THE VHS VAULT</div>
                <div style="font-size:15px;font-weight:600;margin-bottom:6px">Night of the Living Dead</div>
                <span style="display:inline-block;padding:4px 10px;background:${t.accent};color:${t.fgInk};border-radius:${btnRad};font-size:10px;font-weight:600">${pt ? "Assistir agora" : "Watch now"}</span>
              </div>
              <div style="padding:10px 12px;background:${t.epgBg};border:1.5px solid ${t.outline};border-radius:${boxRad};font-family:var(--font-vt);font-size:16px;color:${t.accent}">${escapeHtml(pt ? t.namePt : t.nameEn)}</div>
            </div>
            <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;">
              ${[
                { title: "Night of the Living Dead", focus: true },
                { title: "Charade (1963)", focus: false },
                { title: "Detour (1945)", focus: false }
              ]
                .map(
                  (c) => `
                  <div style="border:1.5px solid ${c.focus ? t.accent : t.outline};border-radius:${boxRad};overflow:hidden;background:${t.surface};">
                    <div style="height:34px;background:${t.epgBg};padding:4px 6px;font-family:var(--font-vt);font-size:12px;color:${t.fgSecondary}">ARCHIVE</div>
                    <div style="padding:4px 7px;background:${c.focus ? t.accent : t.epgHeader};color:${c.focus ? t.fgInk : t.fg};font-size:10px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${c.title}</div>
                  </div>`
                )
                .join("")}
            </div>
          </div>
        </div>`;
    }

    buildSmpteSplashHtml(pt) {
      const msg = SPLASH_MESSAGES.BRAND_SMPTE[pt ? "pt" : "en"];
      return `
        <div class="sp-wrap sp-wrap--smpte">
          <div></div>
          <div class="sp-smpte-center">
            <div class="sp-smpte-box">ARCHIVESTREAM</div>
            <div class="sp-smpte-bar"><span></span><span></span><span></span><span></span><span></span><span></span><span></span></div>
          </div>
          <div class="sp-footer-meta">
            <span>${escapeHtml(msg)}</span>
            <span>16:9 · v${RELEASE_CONFIG.version}</span>
          </div>
        </div>`;
    }

    buildThemeSplashHtml(t, pt) {
      const lang = pt ? "pt" : "en";
      const arch = t.splashArchetype;

      if (arch === "PHOSPHOR_VCR") {
        if (t.key === "teletext-green") {
          return `
            <div class="sp-wrap" style="background:#000000;color:#00FF66">
              <div class="sp-teletext-strip"><span>CH 01 · 16:9</span><span>v${RELEASE_CONFIG.version}</span></div>
              <div style="margin:auto;display:flex;flex-direction:column;align-items:center;gap:12px;text-align:center">
                <div style="border:2px solid #00FF66;background:#000;padding:10px 24px;font-family:var(--font-vt);font-size:32px;line-height:1;letter-spacing:0.1em;color:#00FF66">ARCHIVESTREAM</div>
                <div style="font-family:var(--font-mono);font-size:11px;color:#00FFFF">${escapeHtml(SPLASH_MESSAGES.TELETEXT_GREEN[lang])}</div>
              </div>
              <div class="sp-fastext-bars"><span></span><span></span><span></span><span></span></div>
            </div>`;
        }
        if (t.key === "vhs-blue") {
          return `
            <div class="sp-wrap" style="background:#001494;color:#FFFFFF">
              <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:12px"><span>PLAY ▶ SP</span><span>0:00:00</span></div>
              <div style="margin:auto;display:flex;flex-direction:column;align-items:center;gap:10px;text-align:center">
                <div style="font-family:var(--font-vt);font-size:38px;line-height:1;letter-spacing:0.12em">ARCHIVESTREAM</div>
                <div style="font-family:var(--font-mono);font-size:11px;color:#FFE600">${escapeHtml(SPLASH_MESSAGES.VHS_BLUE[lang])}</div>
              </div>
              <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:11px;color:#BFDBFE"><span>HI-FI STEREO</span><span>v${RELEASE_CONFIG.version}</span></div>
            </div>`;
        }
        return `
          <div class="sp-wrap" style="background:#0A0600;color:#FCD34D">
            <div class="crt-layer" data-crt="phosphor-amber"></div>
            <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:11px;color:#F59E0B"><span>CH 01 · 525/60</span><span>SYNC LOCK</span></div>
            <div style="margin:auto;display:flex;flex-direction:column;align-items:center;gap:12px">
              <div style="border:2px solid #FFB000;padding:10px 24px;font-family:var(--font-vt);font-size:32px;line-height:1;letter-spacing:0.1em;color:#FFB000">ARCHIVESTREAM</div>
              <div class="sp-curtain-line" style="width:200px;background:#FFB000"></div>
            </div>
            <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:11px;color:#F59E0B"><span>${escapeHtml(SPLASH_MESSAGES.AMBER_STUDIO[lang])}</span><span>v${RELEASE_CONFIG.version}</span></div>
          </div>`;
      }

      if (arch === "CLASSIC_WIN32") {
        const blocks = Array.from({ length: 14 }, (_, i) => `<span style="animation-delay:${i * 65}ms"></span>`).join("");
        return `
          <div class="sp-wrap" style="background:${t.bg}">
            <div class="sp-win32-dialog">
              <div class="sp-win32-title"><span>ArchiveStream</span><span class="sp-win32-x">×</span></div>
              <div class="sp-win32-body">
                <div class="sp-win32-wordmark">ARCHIVESTREAM</div>
                <div style="width:100%">
                  <div class="sp-win32-trough">${blocks}</div>
                  <div style="display:flex;justify-content:space-between;margin-top:6px;font-family:var(--font-mono);font-size:10px;color:${t.fgSecondary}">
                    <span>${escapeHtml(SPLASH_MESSAGES.CLASSIC_WIN32[lang])}</span>
                    <span>v${RELEASE_CONFIG.version}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>`;
      }

      if (arch === "AERO_AQUA") {
        const isAqua = t.key === "macos-aqua";
        const topLeft = isAqua
          ? `<div class="sp-aqua-dots"><span></span><span></span><span></span></div>`
          : `<span class="as-badge-mini" style="border-color:${t.accent};color:${t.accent}">A S</span>`;
        const msg = isAqua ? SPLASH_MESSAGES.MACOS_AQUA[lang] : SPLASH_MESSAGES.AERO_AQUA[lang];
        return `
          <div class="sp-wrap" style="background:${t.bg}">
            <div class="sp-aero-sheet">
              <div style="display:flex;justify-content:space-between;align-items:center">
                ${topLeft}
                <span style="font-family:var(--font-mono);font-size:11px;color:${t.fgSecondary}">v${RELEASE_CONFIG.version}</span>
              </div>
              <div style="text-align:center">
                <div style="font-family:var(--font-vt);font-size:32px;line-height:1;letter-spacing:0.1em;color:${t.fg}">ARCHIVESTREAM</div>
                <div style="font-size:11px;color:${t.fgSecondary};margin-top:6px">${escapeHtml(msg)}</div>
              </div>
              <div class="sp-aero-bar"><div class="sp-aero-bar-fill"></div></div>
            </div>
          </div>`;
      }

      if (arch === "DVR_CINEMA") {
        return `
          <div class="sp-wrap" style="background:${t.bg}">
            <div></div>
            <div class="sp-dvr-plaque">
              <div style="font-family:var(--font-vt);font-size:34px;line-height:1;letter-spacing:0.1em;color:${t.fg}">ARCHIVESTREAM</div>
              <div class="sp-curtain-line"></div>
              <div style="font-size:11px;color:${t.fgSecondary}">${escapeHtml(SPLASH_MESSAGES.DVR_CINEMA[lang])}</div>
            </div>
            <div style="text-align:right;font-family:var(--font-mono);font-size:11px;color:${t.fgSecondary}">v${RELEASE_CONFIG.version}</div>
          </div>`;
      }

      if (arch === "Y2K_SOFTCLUB") {
        return `
          <div class="sp-wrap" style="background:${t.bg}">
            <div class="sp-y2k-frame">
              <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:11px;color:${t.fgSecondary}"><span>CH 01</span><span>16:9</span></div>
              <div style="margin:auto;display:flex;flex-direction:column;align-items:center;gap:12px">
                <div style="font-family:var(--font-vt);font-size:34px;line-height:1;letter-spacing:0.1em;color:${t.fg}">ARCHIVESTREAM</div>
                <div class="sp-y2k-track"><div class="sp-y2k-fill"></div></div>
              </div>
              <div style="display:flex;justify-content:space-between;font-family:var(--font-mono);font-size:10px;color:${t.fgSecondary}"><span>${escapeHtml(SPLASH_MESSAGES.Y2K_SOFTCLUB[lang])}</span><span>v${RELEASE_CONFIG.version}</span></div>
            </div>
          </div>`;
      }

      // DECODER_EPG — animated 12-segment cascade
      const segs = Array.from(
        { length: 12 },
        (_, i) => `<span style="background:${t.accent};animation-delay:${i * 70}ms"></span>`
      ).join("");
      return `
        <div class="sp-wrap" style="background:${t.bg};color:${t.fg}">
          <div class="hero-splash-top" style="color:${t.fgSecondary}">
            <span class="as-badge-mini" style="border-color:${t.accent};color:${t.accent}">A S</span>
            <span class="mono-num">v${RELEASE_CONFIG.version}</span>
          </div>
          <div class="hero-splash-center">
            <div class="wordmark-box" style="background:${t.panelTop};border-color:${t.outline};color:${t.fg};border-radius:${Math.min(8, t.radiusPx)}px">ARCHIVESTREAM</div>
            <div class="tuner-segments tuner-segments--cascade">${segs}</div>
          </div>
          <div class="hero-splash-bottom" style="color:${t.fgSecondary}">
            <span>${escapeHtml(SPLASH_MESSAGES.DECODER_EPG[lang])}</span>
            <span class="mono-num">CH 01 · 16:9</span>
          </div>
        </div>`;
    }
  }

  global.ArchiveStreamLanding = global.ArchiveStreamLanding || {};
  global.ArchiveStreamLanding.Stages = {
    HeroStageController,
    JourneyGridController,
    CrtPlayerController,
    AudioCanvasController,
    ThemeSplashStudioController
  };
})(window);
