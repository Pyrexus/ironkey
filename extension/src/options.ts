import {
  changeAppLockPassword,
  DEFAULT_SETTINGS,
  disableAppLock,
  enableAppLock,
  exportEncryptedBackup,
  hasVault,
  importEncryptedBackup,
  loadAccountsIfUnlocked,
  loadSettings,
  loadVault,
  mergeAccounts,
  parseImportText,
  saveSettings,
  type ExtensionSettings,
  type SortMode,
  type ThemeMode,
} from './core/vault';
import { iconSvg, ironKeyLogoSvg, shapedBadgeHtml, THEME_PALETTES } from './ui/icons';

const toastEl = document.getElementById('toast')!;
const modalRoot = document.getElementById('modal-root')!;
const importIkInput = document.getElementById('import-ik-input') as HTMLInputElement;
const importFileInput = document.getElementById('import-file-input') as HTMLInputElement;

const appLockSwitch = document.getElementById('app-lock-switch')!;
const lockSub = document.getElementById('lock-sub')!;
const lockExtraActions = document.getElementById('lock-extra-actions')!;
const changePasswordBtn = document.getElementById('change-password-btn')!;
const hideCodesSwitch = document.getElementById('hide-codes-switch')!;
const nextCodeSwitch = document.getElementById('next-code-switch')!;

const themeGroup = document.getElementById('theme-group')!;
const paletteGrid = document.getElementById('palette-grid')!;
const sortGroup = document.getElementById('sort-group')!;
const clipGroup = document.getElementById('clip-group')!;

let current: ExtensionSettings = { ...DEFAULT_SETTINGS };
let isEncrypted = false;
let toastTimer: number | undefined;

const THEME_MODES: ReadonlyArray<{ id: ThemeMode; label: string }> = [
  { id: 'system', label: 'System' },
  { id: 'light', label: 'Light' },
  { id: 'dark', label: 'Dark' },
  { id: 'amoled', label: 'AMOLED' },
];

const SORT_MODES: ReadonlyArray<{ id: SortMode; label: string }> = [
  { id: 'custom', label: 'Custom' },
  { id: 'issuer', label: 'Issuer A–Z' },
];

const CLIPBOARD_OPTIONS: ReadonlyArray<{ sec: number; label: string }> = [
  { sec: 15, label: '15s' },
  { sec: 30, label: '30s' },
  { sec: 60, label: '60s' },
  { sec: 0, label: 'Off' },
];

function hydrateBadges(): void {
  const version =
    typeof chrome !== 'undefined' && chrome.runtime?.getManifest
      ? chrome.runtime.getManifest().version
      : '0.1.0';
  document.getElementById('header-version')!.textContent = `v${version}`;
  document.getElementById('about-version-pill')!.textContent = `Version ${version}`;

  document.getElementById('brand-logo')!.innerHTML = ironKeyLogoSvg(32);
  document.getElementById('preview-logo')!.innerHTML = ironKeyLogoSvg(48);
  document.getElementById('about-hero-badge')!.innerHTML = shapedBadgeHtml(
    ironKeyLogoSvg(54),
    'cookie9',
    'primary',
    98,
  );

  document.getElementById('hero-badge')!.innerHTML = shapedBadgeHtml(iconSvg('wifiOff', 22), 'cookie9', 'secondary', 48);

  document.getElementById('export-ik-badge')!.innerHTML = shapedBadgeHtml(iconSvg('upload', 20), 'cookie4', 'primary', 42);
  document.getElementById('import-ik-badge')!.innerHTML = shapedBadgeHtml(iconSvg('download', 20), 'cookie6', 'secondary', 42);
  document.getElementById('import-file-badge')!.innerHTML = shapedBadgeHtml(iconSvg('importExport', 20), 'clover4', 'tertiary', 42);
  document.getElementById('import-paste-badge')!.innerHTML = shapedBadgeHtml(iconSvg('link', 20), 'cookie9', 'secondary', 42);
  const chevron = iconSvg('chevronRight', 20);
  document.getElementById('export-ik-chevron')!.innerHTML = chevron;
  document.getElementById('import-ik-chevron')!.innerHTML = chevron;
  document.getElementById('import-file-chevron')!.innerHTML = chevron;
  document.getElementById('import-paste-chevron')!.innerHTML = chevron;
  document.getElementById('support-chevron')!.innerHTML = chevron;

  document.getElementById('lock-badge')!.innerHTML = shapedBadgeHtml(iconSvg('lock', 20), 'cookie9', 'primary', 42);
  document.getElementById('hide-badge')!.innerHTML = shapedBadgeHtml(iconSvg('visibilityOff', 20), 'cookie4', 'secondary', 42);
  document.getElementById('next-badge')!.innerHTML = shapedBadgeHtml(iconSvg('update', 20), 'clover4', 'tertiary', 42);
  document.getElementById('clip-badge')!.innerHTML = shapedBadgeHtml(iconSvg('timer', 20), 'cookie6', 'tertiary', 42);

  document.getElementById('theme-badge')!.innerHTML = shapedBadgeHtml(iconSvg('contrast', 20), 'cookie4', 'primary', 42);
  document.getElementById('palette-badge')!.innerHTML = shapedBadgeHtml(iconSvg('palette', 20), 'clover4', 'tertiary', 42);
  document.getElementById('sort-badge')!.innerHTML = shapedBadgeHtml(iconSvg('sort', 20), 'cookie6', 'secondary', 42);

  document.getElementById('about-offline-badge')!.innerHTML = shapedBadgeHtml(iconSvg('wifiOff', 20), 'cookie9', 'primary', 42);
  document.getElementById('about-security-badge')!.innerHTML = shapedBadgeHtml(iconSvg('backup', 20), 'cookie4', 'secondary', 42);
  document.getElementById('about-license-badge')!.innerHTML = shapedBadgeHtml(iconSvg('license', 20), 'cookie6', 'secondary', 42);
  document.getElementById('about-support-badge')!.innerHTML = shapedBadgeHtml(iconSvg('supportAgent', 20), 'clover4', 'tertiary', 42);
}

function showToast(msg: string, icon: 'check' | 'info' | 'lock' = 'check'): void {
  toastEl.innerHTML = `${iconSvg(icon, 16)}<span>${msg}</span>`;
  toastEl.classList.add('visible');
  if (toastTimer !== undefined) window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => toastEl.classList.remove('visible'), 2400);
}

function closeModal(): void {
  modalRoot.innerHTML = '';
}

function promptPasswordModal(options: {
  title: string;
  body: string;
  placeholder?: string;
  confirmLabel: string;
  minLength?: number;
}): Promise<string | null> {
  return new Promise((resolve) => {
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="modal-bg">
        <div class="modal-card" role="dialog" aria-modal="true" aria-label="${options.title}">
          <h3 class="modal-title">${options.title}</h3>
          <p class="modal-body">${options.body}</p>
          <input type="password" class="modal-input" id="modal-pwd" placeholder="${options.placeholder ?? 'Enter password'}" autocomplete="new-password" />
          <div class="modal-actions">
            <button type="button" class="btn-pill btn-pill-text" id="modal-cancel">Cancel</button>
            <button type="button" class="btn-pill btn-pill-filled" id="modal-confirm">${options.confirmLabel}</button>
          </div>
        </div>
      </div>`;

    const input = document.getElementById('modal-pwd') as HTMLInputElement;
    const cancel = document.getElementById('modal-cancel')!;
    const confirm = document.getElementById('modal-confirm')!;
    const bg = document.getElementById('modal-bg')!;
    window.setTimeout(() => input.focus(), 40);

    const finish = (val: string | null) => {
      closeModal();
      resolve(val);
    };

    const submit = () => {
      const val = input.value;
      if (options.minLength && val.length < options.minLength) {
        showToast(`Password must be at least ${options.minLength} characters`, 'info');
        input.focus();
        return;
      }
      finish(val);
    };

    cancel.addEventListener('click', () => finish(null));
    bg.addEventListener('click', (e) => {
      if (e.target === bg) finish(null);
    });
    confirm.addEventListener('click', submit);
    input.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') submit();
      if (e.key === 'Escape') finish(null);
    });
  });
}

function promptTextModal(options: {
  title: string;
  body: string;
  placeholder: string;
  confirmLabel: string;
}): Promise<string | null> {
  return new Promise((resolve) => {
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="modal-bg">
        <div class="modal-card" role="dialog" aria-modal="true" aria-label="${options.title}">
          <h3 class="modal-title">${options.title}</h3>
          <p class="modal-body">${options.body}</p>
          <textarea class="modal-input modal-textarea" id="modal-text" placeholder="${options.placeholder}"></textarea>
          <div class="modal-actions">
            <button type="button" class="btn-pill btn-pill-text" id="modal-cancel">Cancel</button>
            <button type="button" class="btn-pill btn-pill-filled" id="modal-confirm">${options.confirmLabel}</button>
          </div>
        </div>
      </div>`;

    const input = document.getElementById('modal-text') as HTMLTextAreaElement;
    const cancel = document.getElementById('modal-cancel')!;
    const confirm = document.getElementById('modal-confirm')!;
    const bg = document.getElementById('modal-bg')!;
    window.setTimeout(() => input.focus(), 40);

    const finish = (val: string | null) => {
      closeModal();
      resolve(val);
    };
    cancel.addEventListener('click', () => finish(null));
    bg.addEventListener('click', (e) => {
      if (e.target === bg) finish(null);
    });
    confirm.addEventListener('click', () => finish(input.value));
  });
}

function applyThemeAttributes(): void {
  if (current.theme !== 'system') {
    document.documentElement.setAttribute('data-theme', current.theme);
  } else {
    document.documentElement.removeAttribute('data-theme');
  }
  document.documentElement.setAttribute('data-seed', current.themeSeed || 'blue');
}

function renderSwitches(): void {
  appLockSwitch.setAttribute('aria-checked', String(isEncrypted));
  lockSub.textContent = isEncrypted
    ? 'On · Vault is encrypted and requires your master password'
    : 'Off · Open directly into your vault without a password';
  lockExtraActions.classList.toggle('hidden', !isEncrypted);

  hideCodesSwitch.setAttribute('aria-checked', String(current.hideCodesUntilTapped));
  nextCodeSwitch.setAttribute('aria-checked', String(current.showNextCode));
}

function renderThemeModes(): void {
  themeGroup.innerHTML = THEME_MODES.map((m) => {
    const selected = current.theme === m.id;
    return `
      <button type="button" class="seg-choice${selected ? ' selected' : ''}" data-theme-mode="${m.id}" role="radio" aria-checked="${selected}">
        ${selected ? iconSvg('check', 16) : ''}<span>${m.label}</span>
      </button>`;
  }).join('');

  themeGroup.querySelectorAll<HTMLButtonElement>('[data-theme-mode]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const mode = btn.dataset.themeMode as ThemeMode;
      current = { ...current, theme: mode };
      await saveSettings(current);
      syncUi();
      showToast(`Theme: ${mode === 'amoled' ? 'AMOLED' : mode[0].toUpperCase() + mode.slice(1)}`);
    });
  });
}

function renderPaletteGrid(): void {
  paletteGrid.innerHTML = THEME_PALETTES.map((p) => {
    const selected = current.themeSeed === p.seed;
    return `
      <button type="button" class="palette-swatch${selected ? ' selected' : ''}" data-seed="${p.seed}" role="radio" aria-checked="${selected}">
        <span class="swatch-dot" style="background:${p.swatch}">${selected ? iconSvg('check', 16) : ''}</span>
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

function renderSortModes(): void {
  sortGroup.innerHTML = SORT_MODES.map((s) => {
    const selected = current.sortMode === s.id;
    return `
      <button type="button" class="seg-choice${selected ? ' selected' : ''}" data-sort-mode="${s.id}" role="radio" aria-checked="${selected}">
        ${selected ? iconSvg('check', 16) : ''}<span>${s.label}</span>
      </button>`;
  }).join('');

  sortGroup.querySelectorAll<HTMLButtonElement>('[data-sort-mode]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const sortMode = btn.dataset.sortMode as SortMode;
      current = { ...current, sortMode };
      await saveSettings(current);
      syncUi();
      showToast(`Sort: ${sortMode === 'issuer' ? 'Issuer A–Z' : 'Custom'}`);
    });
  });
}

function renderClipboardOptions(): void {
  clipGroup.innerHTML = CLIPBOARD_OPTIONS.map((o) => {
    const selected = current.clipboardTimeoutSeconds === o.sec;
    return `
      <button type="button" class="seg-choice${selected ? ' selected' : ''}" data-clip="${o.sec}" role="radio" aria-checked="${selected}">
        ${selected ? iconSvg('check', 16) : ''}<span>${o.label}</span>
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
  renderSwitches();
  renderThemeModes();
  renderPaletteGrid();
  renderSortModes();
  renderClipboardOptions();
}

function bindActions(): void {
  // App lock toggle
  appLockSwitch.addEventListener('click', async () => {
    if (!isEncrypted) {
      const pwd = await promptPasswordModal({
        title: 'Enable app lock',
        body: 'Set a master password to encrypt your vault locally with PBKDF2-HMAC-SHA256 + AES-256-GCM.',
        placeholder: 'New master password (min 4 chars)',
        confirmLabel: 'Enable lock',
        minLength: 4,
      });
      if (!pwd) return;
      await enableAppLock(pwd);
      isEncrypted = true;
      current = await loadSettings();
      syncUi();
      showToast('App lock enabled', 'lock');
    } else {
      const pwd = await promptPasswordModal({
        title: 'Disable app lock',
        body: 'Enter your current master password to decrypt and disable app lock.',
        placeholder: 'Current master password',
        confirmLabel: 'Disable lock',
      });
      if (!pwd) return;
      try {
        await disableAppLock(pwd);
        isEncrypted = false;
        current = await loadSettings();
        syncUi();
        showToast('App lock disabled');
      } catch {
        showToast('Incorrect master password', 'info');
      }
    }
  });

  changePasswordBtn.addEventListener('click', async () => {
    const oldPwd = await promptPasswordModal({
      title: 'Change master password',
      body: 'Enter your current master password first.',
      placeholder: 'Current master password',
      confirmLabel: 'Next',
    });
    if (!oldPwd) return;
    try {
      await loadVault(oldPwd);
    } catch {
      showToast('Incorrect current password', 'info');
      return;
    }
    const newPwd = await promptPasswordModal({
      title: 'New master password',
      body: 'Choose a new master password (at least 4 characters).',
      placeholder: 'New master password',
      confirmLabel: 'Save password',
      minLength: 4,
    });
    if (!newPwd) return;
    await changeAppLockPassword(oldPwd, newPwd);
    showToast('Master password updated', 'lock');
  });

  // Hide codes switch
  hideCodesSwitch.addEventListener('click', async () => {
    current = { ...current, hideCodesUntilTapped: !current.hideCodesUntilTapped };
    await saveSettings(current);
    syncUi();
    showToast(current.hideCodesUntilTapped ? 'Codes hidden until tapped' : 'Codes always visible');
  });

  // Show next code switch
  nextCodeSwitch.addEventListener('click', async () => {
    current = { ...current, showNextCode: !current.showNextCode };
    await saveSettings(current);
    syncUi();
    showToast(current.showNextCode ? 'Next code preview enabled' : 'Next code preview hidden');
  });

  // Export encrypted .ik backup (Android-compatible)
  document.getElementById('export-ik-row')!.addEventListener('click', async () => {
    let vaultPwd: string | undefined;
    let accounts;
    if (isEncrypted) {
      vaultPwd = (await promptPasswordModal({
        title: 'Unlock vault to export',
        body: 'Enter your master password to read your accounts for backup.',
        placeholder: 'Master password',
        confirmLabel: 'Unlock',
      })) ?? undefined;
      if (!vaultPwd) return;
      try {
        accounts = await loadVault(vaultPwd);
      } catch {
        showToast('Incorrect master password', 'info');
        return;
      }
    } else {
      accounts = await loadAccountsIfUnlocked();
    }

    if (accounts.length === 0) {
      showToast('No accounts to export yet', 'info');
      return;
    }

    const backupPwd = await promptPasswordModal({
      title: 'Backup password',
      body: `Encrypt ${accounts.length} account(s) into an IronKey .ik file compatible with the Android app.`,
      placeholder: 'Enter a strong backup password',
      confirmLabel: 'Export .ik',
      minLength: 4,
    });
    if (!backupPwd) return;

    const bytes = await exportEncryptedBackup(accounts, backupPwd);
    const blob = new Blob([bytes.buffer as ArrayBuffer], { type: 'application/octet-stream' });
    const url = URL.createObjectURL(blob);
    const stamp = new Date().toISOString().slice(0, 10);
    const a = document.createElement('a');
    a.href = url;
    a.download = `ironkey-backup-${stamp}.ik`;
    a.click();
    URL.revokeObjectURL(url);
    showToast(`Exported ${accounts.length} account(s) to .ik`);
  });

  // Import encrypted .ik backup
  document.getElementById('import-ik-row')!.addEventListener('click', () => {
    importIkInput.value = '';
    importIkInput.click();
  });

  importIkInput.addEventListener('change', async () => {
    const file = importIkInput.files?.[0];
    if (!file) return;
    const backupPwd = await promptPasswordModal({
      title: 'Decrypt .ik backup',
      body: `Enter the password used to encrypt "${file.name}".`,
      placeholder: 'Backup password',
      confirmLabel: 'Import',
    });
    if (!backupPwd) return;

    try {
      const bytes = new Uint8Array(await file.arrayBuffer());
      const incoming = await importEncryptedBackup(bytes, backupPwd);
      let vaultPwd: string | undefined;
      if (isEncrypted) {
        vaultPwd = (await promptPasswordModal({
          title: 'Save to locked vault',
          body: 'Enter your vault master password to merge these accounts.',
          placeholder: 'Master password',
          confirmLabel: 'Save',
        })) ?? undefined;
        if (!vaultPwd) return;
      }
      const added = await mergeAccounts(incoming, undefined, vaultPwd);
      showToast(`Imported ${added} new account(s) (${incoming.length - added} duplicates skipped)`);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to decrypt backup', 'info');
    }
  });

  // Import plain file (otpauth://, Aegis, 2FAS, andOTP)
  document.getElementById('import-file-row')!.addEventListener('click', () => {
    importFileInput.value = '';
    importFileInput.click();
  });

  importFileInput.addEventListener('change', async () => {
    const file = importFileInput.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const incoming = parseImportText(text);
      if (incoming.length === 0) {
        showToast('No valid accounts found in file', 'info');
        return;
      }
      let vaultPwd: string | undefined;
      if (isEncrypted) {
        vaultPwd = (await promptPasswordModal({
          title: 'Save to locked vault',
          body: `Found ${incoming.length} account(s). Enter your master password to save.`,
          placeholder: 'Master password',
          confirmLabel: 'Import',
        })) ?? undefined;
        if (!vaultPwd) return;
      }
      const added = await mergeAccounts(incoming, undefined, vaultPwd);
      showToast(`Imported ${added} new account(s) (${incoming.length - added} duplicates skipped)`);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Import failed', 'info');
    }
  });

  // Paste otpauth:// links
  document.getElementById('import-paste-row')!.addEventListener('click', async () => {
    const text = await promptTextModal({
      title: 'Paste otpauth links',
      body: 'Paste one or more otpauth:// URIs (one per line).',
      placeholder: 'otpauth://totp/GitHub:you@example.com?secret=...',
      confirmLabel: 'Import',
    });
    if (!text) return;
    const incoming = parseImportText(text);
    if (incoming.length === 0) {
      showToast('No valid otpauth:// URIs found', 'info');
      return;
    }
    let vaultPwd: string | undefined;
    if (isEncrypted) {
      vaultPwd = (await promptPasswordModal({
        title: 'Save to locked vault',
        body: `Found ${incoming.length} account(s). Enter your master password to save.`,
        placeholder: 'Master password',
        confirmLabel: 'Import',
      })) ?? undefined;
      if (!vaultPwd) return;
    }
    const added = await mergeAccounts(incoming, undefined, vaultPwd);
    showToast(`Imported ${added} new account(s)`);
  });

  // Telegram support link
  document.getElementById('support-row')!.addEventListener('click', () => {
    window.open('https://t.me/quanta_labs', '_blank', 'noopener,noreferrer');
  });
}

async function init(): Promise<void> {
  hydrateBadges();
  current = await loadSettings();
  isEncrypted = await hasVault();
  syncUi();
  bindActions();
}

void init();
