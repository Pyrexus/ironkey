import '@material/web/button/filled-button.js';
import '@material/web/button/text-button.js';
import '@material/web/fab/fab.js';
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
import { hasVault, loadSettings, loadVault, saveVault } from './core/vault';

let accounts: OtpAccount[] = [];
let sessionPassword = '';
let searchQuery = '';
let clipboardTimeoutSeconds = 30;
let tickerId: number | undefined;

const unlockView = document.getElementById('unlock-view')!;
const vaultView = document.getElementById('vault-view')!;
const fabWrap = document.getElementById('fab-wrap')!;
const unlockTitle = document.getElementById('unlock-title')!;
const passwordInput = document.getElementById('master-password') as HTMLInputElement;
const unlockBtn = document.getElementById('unlock-btn')!;
const searchInput = document.getElementById('search-input') as HTMLInputElement;
const accountsList = document.getElementById('accounts-list')!;
const addFab = document.getElementById('add-fab')!;
const addPanel = document.getElementById('add-panel')!;
const uriInput = document.getElementById('uri-input') as HTMLInputElement;
const issuerInput = document.getElementById('issuer-input') as HTMLInputElement;
const labelInput = document.getElementById('label-input') as HTMLInputElement;
const cancelAddBtn = document.getElementById('cancel-add-btn')!;
const saveAddBtn = document.getElementById('save-add-btn')!;
const openOptionsBtn = document.getElementById('open-options')!;
const toastEl = document.getElementById('toast')!;

function showToast(message: string): void {
  toastEl.textContent = message;
  toastEl.classList.add('visible');
  window.setTimeout(() => toastEl.classList.remove('visible'), 2200);
}

async function init(): Promise<void> {
  const settings = await loadSettings();
  clipboardTimeoutSeconds = settings.clipboardTimeoutSeconds;
  if (settings.theme !== 'system') {
    document.documentElement.setAttribute('data-theme', settings.theme);
  }

  const exists = await hasVault();
  unlockTitle.textContent = exists ? 'Unlock IronKey Vault' : 'Create Master Password';
  unlockView.classList.remove('hidden');
}

unlockBtn.addEventListener('click', async () => {
  const pwd = passwordInput.value;
  if (pwd.length < 4) {
    showToast('Password must be at least 4 characters');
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
    unlockView.classList.add('hidden');
    vaultView.classList.remove('hidden');
    fabWrap.classList.remove('hidden');
    await renderAccounts();
    startTicker();
  } catch {
    showToast('Incorrect master password');
  }
});

searchInput.addEventListener('input', () => {
  searchQuery = searchInput.value.trim().toLowerCase();
  void renderAccounts();
});

addFab.addEventListener('click', () => {
  addPanel.classList.toggle('hidden');
});

cancelAddBtn.addEventListener('click', () => {
  addPanel.classList.add('hidden');
});

saveAddBtn.addEventListener('click', async () => {
  const raw = uriInput.value.trim();
  if (!raw) return;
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
    addPanel.classList.add('hidden');
    showToast(`Added ${account.issuer || account.label}`);
    await renderAccounts();
  } catch (err) {
    showToast(err instanceof Error ? err.message : 'Failed to add account');
  }
});

openOptionsBtn.addEventListener('click', () => {
  void chrome.runtime.openOptionsPage();
});

async function renderAccounts(): Promise<void> {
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
    accountsList.innerHTML = `
      <div class="card" style="text-align:center; cursor:default">
        <div class="issuer">No accounts yet</div>
        <div class="label" style="margin-top:6px">Tap + to add an otpauth:// link or Base32 secret.</div>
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
      const periodMs = acc.periodSeconds * 1000;
      const elapsedMs = nowMs % periodMs;
      const remaining = Math.max(1, Math.ceil((periodMs - elapsedMs) / 1000));
      const pct = Math.max(0, Math.min(100, (1 - elapsedMs / periodMs) * 100));
      const expiring = acc.type === 'TOTP' && remaining <= 5;
      const title = acc.issuer || acc.label;
      const initial = title.charAt(0).toUpperCase() || 'I';

      return `
        <div class="card" data-code="${rawCode}" data-title="${escapeHtml(title)}">
          <div class="card-header">
            <div class="avatar">${escapeHtml(initial)}</div>
            <div class="account-meta">
              <div class="issuer">${escapeHtml(title)}</div>
              ${acc.issuer && acc.label ? `<div class="label">${escapeHtml(acc.label)}</div>` : ''}
            </div>
          </div>
          <div class="code-row">
            <div class="otp-code ${expiring ? 'expiring' : ''}">${formatted}</div>
            <div class="countdown ${expiring ? 'expiring' : ''}">${acc.type === 'TOTP' ? `${remaining}s` : 'HOTP'}</div>
          </div>
          ${
            acc.type === 'TOTP'
              ? `<div class="wavy-track"><div class="wavy-fill ${expiring ? 'expiring' : ''}" style="width:${pct.toFixed(1)}%"></div></div>`
              : ''
          }
        </div>`;
    }),
  );

  accountsList.innerHTML = cards.join('');
  accountsList.querySelectorAll<HTMLElement>('.card[data-code]').forEach((el) => {
    el.addEventListener('click', async () => {
      const code = el.dataset.code ?? '';
      await navigator.clipboard.writeText(code);
      showToast(
        clipboardTimeoutSeconds > 0
          ? `Copied (clears in ${clipboardTimeoutSeconds}s)`
          : 'Copied to clipboard',
      );
      if (clipboardTimeoutSeconds > 0) {
        window.setTimeout(() => {
          void navigator.clipboard.writeText('');
        }, clipboardTimeoutSeconds * 1000);
      }
    });
  });
}

function startTicker(): void {
  if (tickerId !== undefined) window.clearInterval(tickerId);
  tickerId = window.setInterval(() => {
    void renderAccounts();
  }, 1000);
}

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

void init();
