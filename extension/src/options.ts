import {
  loadSettings,
  saveSettings,
  type ExtensionSettings,
  type ThemeMode,
} from './core/vault';
import { iconSvg, shapedBadgeHtml, THEME_PALETTES } from './ui/icons';

const toastEl = document.getElementById('toast')!;
const heroBadge = document.getElementById('hero-badge')!;
const themeBadge = document.getElementById('theme-badge')!;
const paletteBadge = document.getElementById('palette-badge')!;
const clipBadge = document.getElementById('clip-badge')!;
const infoBadge = document.getElementById('info-badge')!;
const themeGroup = document.getElementById('theme-group')!;
const paletteGrid = document.getElementById('palette-grid')!;
const clipGroup = document.getElementById('clip-group')!;

let current: ExtensionSettings = {
  theme: 'system',
  themeSeed: 'blue',
  clipboardTimeoutSeconds: 30,
};
let toastTimer: number | undefined;

const THEME_MODES: ReadonlyArray<{ id: ThemeMode; label: string }> = [
  { id: 'system', label: 'System' },
  { id: 'light', label: 'Light' },
  { id: 'dark', label: 'Dark' },
  { id: 'amoled', label: 'AMOLED' },
];

const CLIPBOARD_OPTIONS: ReadonlyArray<{ sec: number; label: string }> = [
  { sec: 15, label: '15s' },
  { sec: 30, label: '30s' },
  { sec: 60, label: '60s' },
  { sec: 0, label: 'Off' },
];

function hydrateBadges(): void {
  heroBadge.innerHTML = shapedBadgeHtml(iconSvg('wifiOff', 22), 'cookie9', 'secondary', 48);
  themeBadge.innerHTML = shapedBadgeHtml(iconSvg('contrast', 20), 'cookie4', 'primary', 42);
  paletteBadge.innerHTML = shapedBadgeHtml(iconSvg('palette', 20), 'clover4', 'tertiary', 42);
  clipBadge.innerHTML = shapedBadgeHtml(iconSvg('timer', 20), 'cookie6', 'secondary', 42);
  infoBadge.innerHTML = shapedBadgeHtml(iconSvg('info', 20), 'cookie9', 'primary', 42);
}

function showToast(msg: string): void {
  toastEl.innerHTML = `${iconSvg('check', 16)}<span>${msg}</span>`;
  toastEl.classList.add('visible');
  if (toastTimer !== undefined) window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => toastEl.classList.remove('visible'), 2000);
}

function applyThemeAttributes(): void {
  if (current.theme !== 'system') {
    document.documentElement.setAttribute('data-theme', current.theme);
  } else {
    document.documentElement.removeAttribute('data-theme');
  }
  document.documentElement.setAttribute('data-seed', current.themeSeed || 'blue');
}

function renderThemeModes(): void {
  themeGroup.innerHTML = THEME_MODES.map((m) => {
    const selected = current.theme === m.id;
    return `
      <button
        type="button"
        class="seg-choice${selected ? ' selected' : ''}"
        data-theme-mode="${m.id}"
        role="radio"
        aria-checked="${selected}"
      >
        ${selected ? iconSvg('check', 16) : ''}
        <span>${m.label}</span>
      </button>`;
  }).join('');

  themeGroup.querySelectorAll<HTMLButtonElement>('[data-theme-mode]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const mode = btn.dataset.themeMode as ThemeMode;
      current = { ...current, theme: mode };
      await saveSettings(current);
      syncUi();
      showToast(`Theme: ${mode.toUpperCase() === 'AMOLED' ? 'AMOLED' : mode[0].toUpperCase() + mode.slice(1)}`);
    });
  });
}

function renderPaletteGrid(): void {
  paletteGrid.innerHTML = THEME_PALETTES.map((p) => {
    const selected = current.themeSeed === p.seed;
    return `
      <button
        type="button"
        class="palette-swatch${selected ? ' selected' : ''}"
        data-seed="${p.seed}"
        role="radio"
        aria-checked="${selected}"
      >
        <span class="swatch-dot" style="background:${p.swatch}">
          ${selected ? iconSvg('check', 16) : ''}
        </span>
        <span>${p.label}</span>
      </button>`;
  }).join('');

  paletteGrid.querySelectorAll<HTMLButtonElement>('[data-seed]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const seed = btn.dataset.seed as ExtensionSettings['themeSeed'];
      current = { ...current, themeSeed: seed };
      await saveSettings(current);
      syncUi();
      const label = THEME_PALETTES.find((p) => p.seed === seed)?.label ?? seed;
      showToast(`Palette: ${label}`);
    });
  });
}

function renderClipboardOptions(): void {
  clipGroup.innerHTML = CLIPBOARD_OPTIONS.map((o) => {
    const selected = current.clipboardTimeoutSeconds === o.sec;
    return `
      <button
        type="button"
        class="seg-choice${selected ? ' selected' : ''}"
        data-clip="${o.sec}"
        role="radio"
        aria-checked="${selected}"
      >
        ${selected ? iconSvg('check', 16) : ''}
        <span>${o.label}</span>
      </button>`;
  }).join('');

  clipGroup.querySelectorAll<HTMLButtonElement>('[data-clip]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const sec = Number(btn.dataset.clip);
      current = { ...current, clipboardTimeoutSeconds: sec };
      await saveSettings(current);
      syncUi();
      showToast(sec > 0 ? `Clipboard auto-clear: ${sec}s` : 'Clipboard auto-clear: Off');
    });
  });
}

function syncUi(): void {
  applyThemeAttributes();
  renderThemeModes();
  renderPaletteGrid();
  renderClipboardOptions();
}

async function init(): Promise<void> {
  hydrateBadges();
  current = await loadSettings();
  syncUi();
}

void init();
