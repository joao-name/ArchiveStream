(function (global) {
  "use strict";

  const {
    RELEASE_CONFIG,
    PAGE_THEMES,
    THEMES,
    CURATED_CHANNELS,
    I18N
  } = global.ArchiveStreamLanding.Data;

  const {
    HeroStageController,
    JourneyGridController,
    CrtPlayerController,
    AudioCanvasController,
    ThemeSplashStudioController
  } = global.ArchiveStreamLanding.Stages;

  const DYNAMIC_THEME_PROPS = [
    "--font-ui",
    "--bg",
    "--bg-deep",
    "--surface",
    "--surface-card",
    "--surface-raised",
    "--surface-header",
    "--hairline",
    "--rim",
    "--bevel-light",
    "--bevel-dark",
    "--bevel-inset-light",
    "--bevel-inset-dark",
    "--bevel-shadow",
    "--fg-primary",
    "--fg-secondary",
    "--fg-muted",
    "--accent",
    "--accent-ink",
    "--osd-green",
    "--osd-green-bg",
    "--r-control",
    "--r-card",
    "--r-panel",
    "--shadow-soft"
  ];

  function escapeHtml(str) {
    return String(str)
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;");
  }

  class LandingApp {
    constructor() {
      this.lang = "pt";
      this.pageTheme = "sky-brasil-2000";
      this.toastTimer = null;

      this.toastEl = document.getElementById("osdToast");

      this.hero = new HeroStageController();
      this.journeys = new JourneyGridController();
      this.crtPlayer = new CrtPlayerController({
        onToast: (msg) => this.showToast(msg)
      });
      this.audioCanvas = new AudioCanvasController();
      this.themeStudio = new ThemeSplashStudioController({
        onApplyPageTheme: (themeKey) => this.setPageTheme(themeKey)
      });

      this.renderCuratedTable();
      this.bindGlobalControls();
      this.applyReleaseConfig();
      this.setLanguage("pt", false);
      this.setPageTheme("sky-brasil-2000");
    }

    showToast(message) {
      if (!this.toastEl || !message) return;
      this.toastEl.textContent = message;
      this.toastEl.classList.add("is-visible");
      if (this.toastTimer) window.clearTimeout(this.toastTimer);
      this.toastTimer = window.setTimeout(() => {
        this.toastEl.classList.remove("is-visible");
      }, 2200);
    }

    bindGlobalControls() {
      document.querySelectorAll("[data-lang]").forEach((btn) => {
        btn.addEventListener("click", () => {
          this.setLanguage(btn.dataset.lang, true);
        });
      });

      const copyBtn = document.getElementById("copyAftvBtn");
      copyBtn?.addEventListener("click", async () => {
        const code = RELEASE_CONFIG.aftvCode.trim();
        if (!code) return;
        try {
          await navigator.clipboard.writeText(code);
          copyBtn.textContent = I18N[this.lang].install_aftv_copied;
          this.showToast(I18N[this.lang].install_aftv_copied);
          window.setTimeout(() => {
            copyBtn.textContent = I18N[this.lang].install_aftv_copy;
          }, 1800);
        } catch (_) {}
      });
    }

    setPageTheme(themeKey) {
      const theme = THEMES.find((t) => t.key === themeKey) || THEMES[0];
      this.pageTheme = theme.key;

      const rootEl = document.documentElement;
      rootEl.setAttribute("data-page-theme", theme.key);

      if (PAGE_THEMES.some((p) => p.key === theme.key)) {
        DYNAMIC_THEME_PROPS.forEach((prop) => rootEl.style.removeProperty(prop));
      } else {
        const pageBg = theme.isLight ? theme.epgBg : theme.bg;
        const pageDeep = theme.isLight ? theme.panelBottom : theme.inset;
        const headerBg = theme.isLight ? theme.panelTop : theme.epgHeader;
        const surfaceCard = theme.isLight ? theme.panelTop : theme.surface;
        const surfaceRaised = theme.isLight ? theme.panelBottom : theme.panelTop;
        const radiusCtrl = `${Math.min(8, theme.radiusPx)}px`;
        const radiusCard = `${Math.min(10, theme.radiusPx)}px`;
        const radiusPanel = `${Math.min(12, theme.radiusPx)}px`;
        const shadowNone = theme.radiusPx === 0;

        const dynamicVars = {
          "--font-ui": theme.isMonospace
            ? '"Share Tech Mono", ui-monospace, monospace'
            : '"Chakra Petch", system-ui, -apple-system, sans-serif',
          "--bg": pageBg,
          "--bg-deep": pageDeep,
          "--surface": theme.epgBg,
          "--surface-card": surfaceCard,
          "--surface-raised": surfaceRaised,
          "--surface-header": headerBg,
          "--hairline": theme.isLight ? "rgba(9, 27, 58, 0.14)" : "rgba(255, 255, 255, 0.12)",
          "--rim": theme.outline,
          "--bevel-light": theme.isLight ? "#FFFFFF" : theme.outline,
          "--bevel-dark": theme.isLight ? theme.outline : theme.inset,
          "--bevel-inset-light": theme.isLight ? "#FFFFFF" : theme.outline,
          "--bevel-inset-dark": theme.isLight ? theme.outline : theme.inset,
          "--bevel-shadow": shadowNone
            ? "none"
            : theme.isLight
              ? "0 6px 18px rgba(9, 27, 58, 0.08)"
              : "0 8px 20px rgba(0, 0, 0, 0.42)",
          "--fg-primary": theme.fg,
          "--fg-secondary": theme.fgSecondary,
          "--fg-muted": theme.fgSecondary,
          "--accent": theme.accent,
          "--accent-ink": theme.fgInk,
          "--osd-green": theme.osdGreen,
          "--osd-green-bg": theme.isLight ? "rgba(22, 163, 74, 0.12)" : "rgba(74, 222, 128, 0.14)",
          "--r-control": radiusCtrl,
          "--r-card": radiusCard,
          "--r-panel": radiusPanel,
          "--shadow-soft": shadowNone
            ? "none"
            : theme.isLight
              ? "0 8px 24px rgba(9, 27, 58, 0.08)"
              : "0 12px 32px rgba(0, 0, 0, 0.36)"
        };
        Object.entries(dynamicVars).forEach(([k, v]) => rootEl.style.setProperty(k, v));
      }

      const metaTheme = document.querySelector('meta[name="theme-color"]');
      if (metaTheme) {
        metaTheme.setAttribute("content", theme.isLight ? theme.epgBg : theme.bg);
      }

      this.hero.applyTheme(theme.key);
      this.journeys.applyTheme(theme.key);
    }

    setLanguage(lang, notify = false) {
      this.lang = lang === "en" ? "en" : "pt";
      document.documentElement.lang = this.lang === "en" ? "en" : "pt-BR";

      const dict = I18N[this.lang];
      document.querySelectorAll("[data-i18n]").forEach((el) => {
        const key = el.dataset.i18n;
        if (dict[key] !== undefined) {
          el.textContent = dict[key];
        }
      });

      document.querySelectorAll("[data-i18n-aria]").forEach((el) => {
        const key = el.dataset.i18nAria;
        if (dict[key] !== undefined) {
          el.setAttribute("aria-label", dict[key]);
        }
      });

      document.querySelectorAll("[data-lang]").forEach((btn) => {
        const isActive = btn.dataset.lang === this.lang;
        btn.classList.toggle("is-active", isActive);
        btn.setAttribute("aria-pressed", String(isActive));
      });

      const resumeMeta = document.getElementById("resumeMetaLabel");
      if (resumeMeta) {
        resumeMeta.textContent = this.lang === "en" ? "Continue from 14:22" : "Retomar de 14:22";
      }

      this.renderCuratedTable();
      this.applyReleaseConfig();

      this.hero.setLang(this.lang);
      this.journeys.setLang(this.lang);
      this.crtPlayer.setLang(this.lang);
      this.themeStudio.setLang(this.lang);

      if (notify) {
        this.showToast(dict.toast_lang);
      }
    }

    renderCuratedTable() {
      const tbody = document.getElementById("epgTableBody");
      if (!tbody) return;
      const dict = I18N[this.lang];
      tbody.innerHTML = CURATED_CHANNELS.map((c) => {
        const title = this.lang === "en" ? c.titleEn : c.titlePt;
        const kind = c.kind === "audio" ? dict.catalog_kind_audio : dict.catalog_kind_video;
        return `
          <tr>
            <td class="epg-ch">${escapeHtml(c.ch)}</td>
            <td><strong>${escapeHtml(title)}</strong></td>
            <td class="epg-id">${escapeHtml(c.id)}</td>
            <td class="epg-kind">${escapeHtml(kind)}</td>
          </tr>
        `;
      }).join("");
    }

    applyReleaseConfig() {
      const dict = I18N[this.lang];
      const githubBtn = document.getElementById("githubDownloadBtn");
      const githubHint = document.getElementById("githubDownloadHint");
      const headerCta = document.getElementById("headerCta");
      const heroPrimaryCta = document.getElementById("heroPrimaryCta");

      const releaseUrl = RELEASE_CONFIG.githubReleaseUrl.trim();
      if (githubBtn) {
        if (releaseUrl) {
          githubBtn.href = releaseUrl;
          githubBtn.setAttribute("target", "_blank");
          githubBtn.setAttribute("rel", "noopener noreferrer");
          githubBtn.removeAttribute("aria-disabled");
          githubBtn.textContent = dict.install_github_btn_ready;
          if (githubHint) githubHint.style.display = "none";
        } else {
          githubBtn.href = "#instalar";
          githubBtn.removeAttribute("target");
          githubBtn.setAttribute("aria-disabled", "true");
          githubBtn.textContent = dict.install_github_btn_soon;
          if (githubHint) {
            githubHint.style.display = "";
            githubHint.textContent = dict.install_github_hint_soon;
          }
        }
      }

      if (headerCta) headerCta.href = releaseUrl || "#instalar";
      if (heroPrimaryCta) heroPrimaryCta.href = releaseUrl || "#instalar";

      const aftvVal = document.getElementById("aftvCodeValue");
      const copyAftvBtn = document.getElementById("copyAftvBtn");
      const code = RELEASE_CONFIG.aftvCode.trim();
      if (aftvVal) {
        if (code) {
          aftvVal.textContent = code;
          aftvVal.classList.remove("is-placeholder");
          if (copyAftvBtn) {
            copyAftvBtn.disabled = false;
            copyAftvBtn.textContent = dict.install_aftv_copy;
          }
        } else {
          aftvVal.textContent = dict.install_aftv_code_soon;
          aftvVal.classList.add("is-placeholder");
          if (copyAftvBtn) {
            copyAftvBtn.disabled = true;
            copyAftvBtn.textContent = dict.install_aftv_copy;
          }
        }
      }
    }
  }

  global.ArchiveStreamLanding.App = LandingApp;

  document.addEventListener("DOMContentLoaded", () => {
    new LandingApp();
  });
})(window);
