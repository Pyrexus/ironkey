import '@material/web/button/filled-button.js';
import '@material/web/button/text-button.js';
import '@material/web/textfield/outlined-text-field.js';

import {
  decodeBase32,
  formatOtpCode,
  generateHotp,
  generateTotp,
  normalizeBase32,
  parseOtpAuthUri,
  type OtpAccount,
} from './core/otp';
import { hasVault, loadSettings, loadVault, saveVault, type ExtensionSettings } from './core/vault';
import { avatarShapeAndTone, iconSvg, shapedBadgeHtml } from './ui/icons';

let accounts: OtpAccount[] = [];
let sessionPassword = '';
let searchQuery = '';
let clipboardTimeoutSeconds = 30;
let rafId: number | undefined;
let lastEpochSec = -1;
let toastTimer: number | undefined;
let copiedAccountId: string | null = null;
let copiedTimer: number | undefined;
const previousCodes = new Map<string, string>();
const criticalShakenSec = new Map<string, number>();

const unlockView = document.getElementById('unlock-view')!;
const unlockHero = document.getElementById('unlock-hero')!;
const unlockBadge = document.getElementById('unlock-badge')!;
const unlockTitle = document.getElementById('unlock-title')!;
const unlockSubtitle = document.getElementById('unlock-subtitle')!;
const passwordInput = document.getElementById('master-password') as HTMLInputElement & { type: string };
const togglePasswordBtn = document.getElementById('toggle-password-btn')!;
const unlockBtn = document.getElementById('unlock-btn')!;
const offlinePill = document.getElementById('offline-pill')!;

const vaultView = document.getElementById('vault-view')!;
const lockBtn = document.getElementById('lock-btn')!;
const openOptionsBtn = document.getElementById('open-options')!;
const searchIcon = document.getElementById('search-icon')!;
const searchInput = document.getElementById('search-input') as HTMLInputElement;
const searchClearBtn = document.getElementById('search-clear-btn')!;

const addPanel = document.getElementById('add-panel')!;
const addSheetBadge = document.getElementById('add-sheet-badge')!;
const closeAddBtn = document.getElementById('close-add-btn')!;
const uriInput = document.getElementById('uri-input') as HTMLInputElement;
const issuerInput = document.getElementById('issuer-input') as HTMLInputElement;
const labelInput = document.getElementById('label-input') as HTMLInputElement;
const cancelAddBtn = document.getElementById('cancel-add-btn')!;
const saveAddBtn = document.getElementById('save-add-btn')!;

const accountsList = document.getElementById('accounts-list')!;
const fabWrap = document.getElementById('fab-wrap')!;
const addFab = document.getElementById('add-fab')!;
const fabIcon = document.getElementById('fab-icon')!;
const fabLabel = document.getElementById('fab-label')!;
const toastEl = document.getElementById('toast')!;

/** Populate authentic Material Symbols SVGs on static chrome. */
function hydrateChromeIcons(): void {
  openOptionsBtn.innerHTML = iconSvg('settings', 20);
  lockBtn.innerHTML = iconSvg('lock', 19);
  togglePasswordBtn.innerHTML = iconSvg('visibility', 19);
  offlinePill.innerHTML = `${iconSvg('wifiOff', 15)}<span>100% offline · Zero network permissions</span>`;
  searchIcon.innerHTML = iconSvg('search', 19);
  searchClearBtn.innerHTML = iconSvg('close', 17);
  addSheetBadge.innerHTML = shapedBadgeHtml(iconSvg('key', 18), 'cookie4', 'primary', 34);
  closeAddBtn.innerHTML = iconSvg('close', 18);
  fabIcon.innerHTML = iconSvg('add', 22);
}

function applySettings(settings: ExtensionSettings): void {
  clipboardTimeoutSeconds = settings.clipboardTimeoutSeconds;
  if (settings.theme !== 'system') {
    document.documentElement.setAttribute('data-theme', settings.theme);
  } else {
    document.documentElement.removeAttribute('data-theme');
  }
  document.documentElement.setAttribute('data-seed', settings.themeSeed || 'blue');
}

function showToast(message: string, icon: 'check' | 'info' | 'lock' = 'check'): void {
  toastEl.innerHTML = `${iconSvg(icon, 16)}<span>${escapeHtml(message)}</span>`;
  toastEl.classList.add('visible');
  if (toastTimer !== undefined) window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => toastEl.classList.remove('visible'), 2200);
}

function setAddPanelOpen(open: boolean): void {
  addPanel.classList.toggle('hidden', !open);
  addFab.classList.toggle('open', open);
  addFab.setAttribute('aria-expanded', String(open));
  fabLabel.textContent = open ? 'Close' : 'Add';
  if (open) {
    window.setTimeout(() => uriInput.focus(), 60);
  }
}

async function init(): Promise<void> {
  hydrateChromeIcons();
  const settings = await loadSettings();
  applySettings(settings);

  const exists = await hasVault();
  unlockTitle.textContent = exists ? 'Unlock IronKey Vault' : 'Create Master Password';
  unlockSubtitle.textContent = exists
    ? 'Enter your master password to decrypt your local vault.'
    : 'Set a local master password. Everything is encrypted with AES-256-GCM.';
  unlockBtn.textContent = exists ? 'Unlock' : 'Create vault';
  unlockBadge.innerHTML = shapedBadgeHtml(
    iconSvg(exists ? 'lock' : 'shield', 28),
    'cookie9',
    'primary',
    64,
  );
  unlockView.classList.remove('hidden');

  if (typeof chrome !== 'undefined' && chrome.storage?.onChanged) {
    chrome.storage.onChanged.addListener((changes, area) => {
      if (area === 'local' && changes.ironkey_settings_v1) {
        void loadSettings().then(applySettings);
      }
    });
  }
}

let passwordVisible = false;
togglePasswordBtn.addEventListener('click', () => {
  passwordVisible = !passwordVisible;
  passwordInput.type = passwordVisible ? 'text' : 'password';
  togglePasswordBtn.innerHTML = iconSvg(passwordVisible ? 'visibilityOff' : 'visibility', 19);
  togglePasswordBtn.setAttribute('aria-label', passwordVisible ? 'Hide password' : 'Show password');
  togglePasswordBtn.setAttribute('title', passwordVisible ? 'Hide password' : 'Show password');
});

async function handleUnlock(): Promise<void> {
  const pwd = passwordInput.value;
  if (pwd.length < 4) {
    shakeUnlockHero();
    showToast('Password must be at least 4 characters', 'info');
    return;
  }
  try {
    const exists = await hasVault();
    if (exists) {
      accounts = await loadVault(pwd);
    } else {
      accounts = [];
      await saveVault(accounts, pwd);
    }
    sessionPassword = pwd;
    passwordInput.value = '';
    passwordVisible = false;
    passwordInput.type = 'password';
    togglePasswordBtn.innerHTML = iconSvg('visibility', 19);
    unlockView.classList.add('hidden');
    vaultView.classList.remove('hidden');
    fabWrap.classList.remove('hidden');
    lockBtn.classList.remove('hidden');
    lastEpochSec = -1;
    await renderAccounts(true);
    startLoop();
  } catch {
    shakeUnlockHero();
    showToast('Incorrect master password', 'info');
  }
}

function shakeUnlockHero(): void {
  unlockHero.classList.remove('shake');
  void unlockHero.offsetWidth;
  unlockHero.classList.add('shake');
}

unlockBtn.addEventListener('click', () => {
  void handleUnlock();
});

passwordInput.addEventListener('keydown', (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    void handleUnlock();
  }
});

lockBtn.addEventListener('click', () => {
  stopLoop();
  sessionPassword = '';
  accounts = [];
  previousCodes.clear();
  setAddPanelOpen(false);
  vaultView.classList.add('hidden');
  fabWrap.classList.add('hidden');
  lockBtn.classList.add('hidden');
  unlockView.classList.remove('hidden');
  showToast('Vault locked', 'lock');
});

searchInput.addEventListener('input', () => {
  searchQuery = searchInput.value.trim().toLowerCase();
  searchClearBtn.classList.toggle('hidden', searchInput.value.length === 0);
  void renderAccounts(false);
});

searchClearBtn.addEventListener('click', () => {
  searchInput.value = '';
  searchQuery = '';
  searchClearBtn.classList.add('hidden');
  searchInput.focus();
  void renderAccounts(false);
});

addFab.addEventListener('click', () => {
  setAddPanelOpen(addPanel.classList.contains('hidden'));
});

closeAddBtn.addEventListener('click', () => setAddPanelOpen(false));
cancelAddBtn.addEventListener('click', () => setAddPanelOpen(false));

saveAddBtn.addEventListener('click', async () => {
  const raw = uriInput.value.trim();
  if (!raw) {
    showToast('Enter an otpauth:// URI or Base32 secret', 'info');
    return;
  }
  try {
    let account: OtpAccount;
    if (raw.toLowerCase().startsWith('otpauth://')) {
      account = parseOtpAuthUri(raw);
    } else {
      const secret = normalizeBase32(raw);
      if (decodeBase32(secret).length === 0) {
        throw new Error('Invalid Base32 secret');
      }
      account = {
        id: crypto.randomUUID(),
        issuer: issuerInput.value.trim(),
        label: labelInput.value.trim() || issuerInput.value.trim() || 'Account',
        secretBase32: secret,
        type: 'TOTP',
        algorithm: 'SHA1',
        digits: 6,
        periodSeconds: 30,
        counter: 0,
        group: '',
        pinned: false,
      };
    }
    accounts = [account, ...accounts];
    await saveVault(accounts, sessionPassword);
    uriInput.value = '';
    issuerInput.value = '';
    labelInput.value = '';
    setAddPanelOpen(false);
    showToast(`Added ${account.issuer || account.label}`);
    await renderAccounts(true);
  } catch (err) {
    showToast(err instanceof Error ? err.message : 'Failed to add account', 'info');
  }
});

openOptionsBtn.addEventListener('click', () => {
  void chrome.runtime.openOptionsPage();
});

/** 0 at >= 10s, interpolates 0..1 across 10s -> 5s, 1 at <= 5s (matches AccountCard.kt). */
function timerUrgency(remainingSecFloat: number): number {
  if (remainingSecFloat >= 10) return 0;
  if (remainingSecFloat <= 5) return 1;
  return (10 - remainingSecFloat) / 5;
}

/** Builds an SVG sine wave path representing the remaining TOTP progress fraction. */
function buildWavyPath(width: number, fraction: number, phaseRad: number): string {
  const cy = 5;
  const amp = 2.6;
  const wavelength = 20;
  const clamped = Math.max(0, Math.min(1, fraction));
  const endX = Math.max(0, width * clamped);
  if (endX < 1.5) return '';

  const step = 3;
  let d = '';
  for (let x = 0; x <= endX; x += step) {
    const y = cy + Math.sin((x / wavelength) * Math.PI * 2 + phaseRad) * amp;
    d += x === 0 ? `M${x.toFixed(1)},${y.toFixed(2)}` : ` L${x.toFixed(1)},${y.toFixed(2)}`;
  }
  const lastY = cy + Math.sin((endX / wavelength) * Math.PI * 2 + phaseRad) * amp;
  d += ` L${endX.toFixed(1)},${lastY.toFixed(2)}`;
  return d;
}

function renderRollingDigits(formatted: string, prevFormatted: string | undefined, animate: boolean): string {
  let html = '';
  for (let i = 0; i < formatted.length; i++) {
    const ch = formatted[i];
    if (ch === ' ') {
      html += `<span class="otp-digit space">&nbsp;</span>`;
      continue;
    }
    const changed = animate && prevFormatted !== undefined && prevFormatted[i] !== ch;
    html += `<span class="otp-digit${changed ? ' roll' : ''}">${ch}</span>`;
  }
  return html;
}

async function renderAccounts(initialOrChanged: boolean): Promise<void> {
  const nowMs = Date.now();
  const epochSec = Math.floor(nowMs / 1000);
  const filtered = accounts.filter((a) => {
    if (!searchQuery) return true;
    return (
      a.issuer.toLowerCase().includes(searchQuery) ||
      a.label.toLowerCase().includes(searchQuery)
    );
  });

  if (filtered.length === 0) {
    const isFiltering = searchQuery.length > 0;
    accountsList.innerHTML = `
      <div class="empty-state">
        ${shapedBadgeHtml(
          iconSvg(isFiltering ? 'search' : 'key', 26),
          isFiltering ? 'cookie6' : 'clover4',
          isFiltering ? 'secondary' : 'primary',
          56,
        )}
        <h2 class="empty-title">${isFiltering ? 'No matching accounts' : 'No accounts yet'}</h2>
        <p class="empty-subtitle">
          ${
            isFiltering
              ? 'Try a different issuer name or account label.'
              : 'Tap Add to save an otpauth:// link or Base32 secret.'
          }
        </p>
      </div>`;
    return;
  }

  const cards = await Promise.all(
    filtered.map(async (acc) => {
      const secretBytes = decodeBase32(acc.secretBase32);
      const rawCode =
        acc.type === 'TOTP'
          ? await generateTotp(secretBytes, epochSec, acc.periodSeconds, acc.digits, acc.algorithm)
          : await generateHotp(secretBytes, acc.counter, acc.digits, acc.algorithm);
      const formatted = formatOtpCode(rawCode);
      const prevFormatted = previousCodes.get(acc.id);
      previousCodes.set(acc.id, formatted);

      const periodMs = acc.periodSeconds * 1000;
      const elapsedMs = nowMs % periodMs;
      const remainingFloat = (periodMs - elapsedMs) / 1000;
      const remaining = Math.max(1, Math.ceil(remainingFloat));
      const fraction = Math.max(0, Math.min(1, 1 - elapsedMs / periodMs));
      const urgency = acc.type === 'TOTP' ? timerUrgency(remainingFloat) : 0;
      const isCritical = acc.type === 'TOTP' && remaining <= 5;
      const shouldShake =
        isCritical && criticalShakenSec.get(acc.id) !== remaining && !initialOrChanged;
      if (isCritical) {
        criticalShakenSec.set(acc.id, remaining);
      } else {
        criticalShakenSec.delete(acc.id);
      }

      const title = acc.issuer || acc.label;
      const initial = title.charAt(0).toUpperCase() || 'I';
      const { shape, tone } = avatarShapeAndTone(title);
      const isCopied = copiedAccountId === acc.id;
      const wavePath = acc.type === 'TOTP' ? buildWavyPath(324, fraction, (nowMs / 420) % (Math.PI * 2)) : '';

      return `
        <article
          class="card${isCopied ? ' copied' : ''}${shouldShake ? ' expiring-shake' : ''}"
          data-id="${escapeHtml(acc.id)}"
          data-code="${rawCode}"
          data-period="${acc.periodSeconds}"
          data-type="${acc.type}"
          role="button"
          tabindex="0"
          aria-label="Copy code for ${escapeHtml(title)}"
          style="--code-color: color-mix(in srgb, var(--md-sys-color-error) ${(urgency * 100).toFixed(0)}%, var(--md-sys-color-primary))"
        >
          <div class="card-header">
            ${shapedBadgeHtml(escapeHtml(initial), shape, tone, 44)}
            <div class="account-meta">
              <div class="issuer-row">
                <span class="issuer">${escapeHtml(title)}</span>
                ${acc.pinned ? `<span class="pin-icon">${iconSvg('pushPin', 14)}</span>` : ''}
              </div>
              ${acc.issuer && acc.label ? `<div class="label">${escapeHtml(acc.label)}</div>` : ''}
            </div>
            <span class="copy-pill">
              ${iconSvg(isCopied ? 'check' : 'contentCopy', 13)}
              <span>${isCopied ? 'Copied' : 'Copy'}</span>
            </span>
          </div>

          <div class="code-row">
            <div class="otp-code" aria-label="${formatted}">
              ${renderRollingDigits(formatted, prevFormatted, !initialOrChanged)}
            </div>
            ${
              acc.type === 'TOTP'
                ? `<div class="countdown" data-countdown>${remaining}s</div>`
                : `<div class="hotp-controls">
                     <span class="hotp-badge">HOTP</span>
                     <button class="icon-btn icon-btn-sm icon-btn-tonal-primary hotp-refresh" type="button" data-hotp-next="${escapeHtml(acc.id)}" title="Next code" aria-label="Generate next HOTP code">
                       ${iconSvg('refresh', 17)}
                     </button>
                   </div>`
            }
          </div>

          ${
            acc.type === 'TOTP'
              ? `<div class="wavy-wrap">
                   <svg class="wavy-svg" viewBox="0 0 324 10" preserveAspectRatio="none" aria-hidden="true">
                     <line class="wavy-track-line" x1="0" y1="5" x2="324" y2="5" />
                     <path class="wavy-active-path" data-wave d="${wavePath}" />
                   </svg>
                 </div>`
              : ''
          }
        </article>`;
    }),
  );

  accountsList.innerHTML = cards.join('');

  accountsList.querySelectorAll<HTMLElement>('.card[data-code]').forEach((el) => {
    const copyHandler = async () => {
      const code = el.dataset.code ?? '';
      const id = el.dataset.id ?? '';
      await navigator.clipboard.writeText(code);
      copiedAccountId = id;
      el.classList.add('copied');
      const pill = el.querySelector('.copy-pill');
      if (pill) pill.innerHTML = `${iconSvg('check', 13)}<span>Copied</span>`;
      if (copiedTimer !== undefined) window.clearTimeout(copiedTimer);
      copiedTimer = window.setTimeout(() => {
        copiedAccountId = null;
        el.classList.remove('copied');
        const p = el.querySelector('.copy-pill');
        if (p) p.innerHTML = `${iconSvg('contentCopy', 13)}<span>Copy</span>`;
      }, 1400);

      showToast(
        clipboardTimeoutSeconds > 0
          ? `Copied · clears in ${clipboardTimeoutSeconds}s`
          : 'Copied to clipboard',
      );
      if (clipboardTimeoutSeconds > 0) {
        window.setTimeout(() => {
          void navigator.clipboard.writeText('');
        }, clipboardTimeoutSeconds * 1000);
      }
    };

    el.addEventListener('click', (e) => {
      if ((e.target as HTMLElement).closest('[data-hotp-next]')) return;
      void copyHandler();
    });
    el.addEventListener('keydown', (e) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        void copyHandler();
      }
    });
  });

  accountsList.querySelectorAll<HTMLButtonElement>('[data-hotp-next]').forEach((btn) => {
    btn.addEventListener('click', async (e) => {
      e.stopPropagation();
      const id = btn.dataset.hotpNext;
      if (!id) return;
      btn.classList.add('spinning');
      accounts = accounts.map((acc) =>
        acc.id === id ? { ...acc, counter: acc.counter + 1 } : acc,
      );
      await saveVault(accounts, sessionPassword);
      showToast('Generated next HOTP code');
      window.setTimeout(() => {
        void renderAccounts(false);
      }, 160);
    });
  });
}

/** Frame-synced loop for silky smooth wavy progress animation & rolling TOTP ticks. */
function startLoop(): void {
  stopLoop();
  const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  const tick = () => {
    const nowMs = Date.now();
    const epochSec = Math.floor(nowMs / 1000);

    if (epochSec !== lastEpochSec) {
      lastEpochSec = epochSec;
      void renderAccounts(false);
    } else {
      // Smoothly update wavy SVG paths & urgency color between second boundaries
      const phase = prefersReducedMotion ? 0 : (nowMs / 420) % (Math.PI * 2);
      accountsList.querySelectorAll<HTMLElement>('.card[data-type="TOTP"]').forEach((card) => {
        const periodSec = Number(card.dataset.period ?? '30');
        const periodMs = periodSec * 1000;
        const elapsedMs = nowMs % periodMs;
        const remainingFloat = (periodMs - elapsedMs) / 1000;
        const fraction = Math.max(0, Math.min(1, 1 - elapsedMs / periodMs));
        const urgency = timerUrgency(remainingFloat);
        card.style.setProperty(
          '--code-color',
          `color-mix(in srgb, var(--md-sys-color-error) ${(urgency * 100).toFixed(0)}%, var(--md-sys-color-primary))`,
        );
        const wave = card.querySelector<SVGPathElement>('[data-wave]');
        if (wave) {
          wave.setAttribute('d', buildWavyPath(324, fraction, phase));
        }
      });
    }

    rafId = window.requestAnimationFrame(tick);
  };

  rafId = window.requestAnimationFrame(tick);
}

function stopLoop(): void {
  if (rafId !== undefined) {
    window.cancelAnimationFrame(rafId);
    rafId = undefined;
  }
}

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

void init();
