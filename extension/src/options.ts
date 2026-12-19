import '@material/web/chips/filter-chip.js';

import { loadSettings, saveSettings, type ExtensionSettings } from './core/vault';

const toastEl = document.getElementById('toast')!;
let current: ExtensionSettings = { theme: 'system', clipboardTimeoutSeconds: 30 };

function showToast(msg: string): void {
  toastEl.textContent = msg;
  toastEl.classList.add('visible');
  window.setTimeout(() => toastEl.classList.remove('visible'), 2000);
}

function syncUi(): void {
  if (current.theme !== 'system') {
    document.documentElement.setAttribute('data-theme', current.theme);
  } else {
    document.documentElement.removeAttribute('data-theme');
  }

  for (const mode of ['system', 'light', 'dark', 'amoled'] as const) {
    const chip = document.getElementById(`theme-${mode}`) as HTMLElement & { selected: boolean };
    chip.selected = current.theme === mode;
  }
  for (const sec of [15, 30, 60, 0]) {
    const chip = document.getElementById(`clip-${sec}`) as HTMLElement & { selected: boolean };
    chip.selected = current.clipboardTimeoutSeconds === sec;
  }
}

async function init(): Promise<void> {
  current = await loadSettings();
  syncUi();

  for (const mode of ['system', 'light', 'dark', 'amoled'] as const) {
    document.getElementById(`theme-${mode}`)?.addEventListener('click', async () => {
      current = { ...current, theme: mode };
      await saveSettings(current);
      syncUi();
      showToast(`Theme: ${mode}`);
    });
  }

  for (const sec of [15, 30, 60, 0]) {
    document.getElementById(`clip-${sec}`)?.addEventListener('click', async () => {
      current = { ...current, clipboardTimeoutSeconds: sec };
      await saveSettings(current);
      syncUi();
      showToast(sec > 0 ? `Clipboard auto-clear: ${sec}s` : 'Clipboard auto-clear: Off');
    });
  }
}

void init();
