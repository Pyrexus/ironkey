import {
  decodeBase32,
  normalizeBase32,
  parseOtpAuthUri,
  type OtpAccount,
  type OtpAlgorithm,
} from './otp';

const STORAGE_KEY_ENCRYPTED = 'ironkey_vault_v1';
const STORAGE_KEY_PLAIN = 'ironkey_accounts_plain_v1';
const SETTINGS_KEY = 'ironkey_settings_v1';
const PBKDF2_ITERATIONS = 210_000;
const BACKUP_MAGIC = 'IRONKEY1';
const SALT_BYTES = 16;
const IV_BYTES = 12;

export type ThemeMode = 'system' | 'light' | 'dark' | 'amoled';
export type SortMode = 'custom' | 'issuer';

export type ThemeSeed =
  | 'blue'
  | 'indigo'
  | 'violet'
  | 'plum'
  | 'rose'
  | 'coral'
  | 'amber'
  | 'olive'
  | 'jade'
  | 'teal'
  | 'cyan'
  | 'slate';

export interface ExtensionSettings {
  theme: ThemeMode;
  themeSeed: ThemeSeed;
  sortMode: SortMode;
  appLockEnabled: boolean;
  hideCodesUntilTapped: boolean;
  showNextCode: boolean;
  clipboardTimeoutSeconds: number;
}

export const DEFAULT_SETTINGS: ExtensionSettings = {
  theme: 'system',
  themeSeed: 'blue',
  sortMode: 'custom',
  appLockEnabled: false,
  hideCodesUntilTapped: false,
  showNextCode: true,
  clipboardTimeoutSeconds: 30,
};

interface EncryptedVaultBlob {
  v: 1;
  salt: string;
  iv: string;
  data: string;
}

function toBase64(bytes: Uint8Array): string {
  let binary = '';
  for (const b of bytes) binary += String.fromCharCode(b);
  return btoa(binary);
}

function fromBase64(b64: string): Uint8Array {
  const binary = atob(b64);
  const out = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) out[i] = binary.charCodeAt(i);
  return out;
}

async function deriveKey(password: string, salt: Uint8Array, iterations = PBKDF2_ITERATIONS): Promise<CryptoKey> {
  const baseKey = await globalThis.crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(password),
    'PBKDF2',
    false,
    ['deriveKey'],
  );
  return globalThis.crypto.subtle.deriveKey(
    {
      name: 'PBKDF2',
      salt: salt as BufferSource,
      iterations,
      hash: 'SHA-256',
    },
    baseKey,
    { name: 'AES-GCM', length: 256 },
    false,
    ['encrypt', 'decrypt'],
  );
}

function getStorageArea(): chrome.storage.LocalStorageArea {
  return chrome.storage.local;
}

export async function hasVault(): Promise<boolean> {
  const res = await getStorageArea().get(STORAGE_KEY_ENCRYPTED);
  return Boolean(res[STORAGE_KEY_ENCRYPTED]);
}

export async function saveVault(accounts: OtpAccount[], password: string): Promise<void> {
  const salt = globalThis.crypto.getRandomValues(new Uint8Array(SALT_BYTES));
  const iv = globalThis.crypto.getRandomValues(new Uint8Array(IV_BYTES));
  const key = await deriveKey(password, salt);
  const plaintext = new TextEncoder().encode(JSON.stringify(accounts));
  const ciphertext = new Uint8Array(
    await globalThis.crypto.subtle.encrypt(
      { name: 'AES-GCM', iv: iv as BufferSource },
      key,
      plaintext as BufferSource,
    ),
  );
  const blob: EncryptedVaultBlob = {
    v: 1,
    salt: toBase64(salt),
    iv: toBase64(iv),
    data: toBase64(ciphertext),
  };
  await getStorageArea().set({ [STORAGE_KEY_ENCRYPTED]: blob });
}

export async function loadVault(password: string): Promise<OtpAccount[]> {
  const res = await getStorageArea().get(STORAGE_KEY_ENCRYPTED);
  const blob = res[STORAGE_KEY_ENCRYPTED] as EncryptedVaultBlob | undefined;
  if (!blob) return [];

  const salt = fromBase64(blob.salt);
  const iv = fromBase64(blob.iv);
  const data = fromBase64(blob.data);
  const key = await deriveKey(password, salt);
  const plaintext = await globalThis.crypto.subtle.decrypt(
    { name: 'AES-GCM', iv: iv as BufferSource },
    key,
    data as BufferSource,
  );
  return JSON.parse(new TextDecoder().decode(plaintext)) as OtpAccount[];
}

export async function loadPlainAccounts(): Promise<OtpAccount[]> {
  const res = await getStorageArea().get(STORAGE_KEY_PLAIN);
  const list = res[STORAGE_KEY_PLAIN] as OtpAccount[] | undefined;
  return Array.isArray(list) ? list : [];
}

export async function savePlainAccounts(accounts: OtpAccount[]): Promise<void> {
  await getStorageArea().set({ [STORAGE_KEY_PLAIN]: accounts });
}

/** Enable app lock: encrypts existing plain accounts and switches setting on. */
export async function enableAppLock(password: string): Promise<void> {
  const existing = await loadPlainAccounts();
  await saveVault(existing, password);
  await getStorageArea().remove(STORAGE_KEY_PLAIN);
  const settings = await loadSettings();
  await saveSettings({ ...settings, appLockEnabled: true });
}

/** Disable app lock after verifying password: restores accounts to local storage. */
export async function disableAppLock(password: string): Promise<void> {
  const accounts = await loadVault(password);
  await savePlainAccounts(accounts);
  await getStorageArea().remove(STORAGE_KEY_ENCRYPTED);
  const settings = await loadSettings();
  await saveSettings({ ...settings, appLockEnabled: false });
}

/** Change app lock password after verifying current password. */
export async function changeAppLockPassword(currentPassword: string, newPassword: string): Promise<void> {
  const accounts = await loadVault(currentPassword);
  await saveVault(accounts, newPassword);
}

/** Load accounts for settings operations when unlocked (or throws if locked). */
export async function loadAccountsIfUnlocked(): Promise<OtpAccount[]> {
  const encrypted = await hasVault();
  if (encrypted) {
    throw new Error('LOCKED');
  }
  return loadPlainAccounts();
}

export async function mergeAccounts(incoming: OtpAccount[], existing?: OtpAccount[], password?: string): Promise<number> {
  const encrypted = await hasVault();
  const current = existing ?? (encrypted ? await loadVault(password ?? '') : await loadPlainAccounts());
  const seen = new Set(current.map((a) => `${a.issuer.toLowerCase()}|${a.label.toLowerCase()}|${a.secretBase32}`));
  const toAdd: OtpAccount[] = [];
  for (const acc of incoming) {
    const key = `${acc.issuer.toLowerCase()}|${acc.label.toLowerCase()}|${acc.secretBase32}`;
    if (!seen.has(key)) {
      seen.add(key);
      toAdd.push({ ...acc, id: acc.id || globalThis.crypto.randomUUID() });
    }
  }
  const merged = [...toAdd, ...current];
  if (encrypted && password) {
    await saveVault(merged, password);
  } else if (!encrypted) {
    await savePlainAccounts(merged);
  }
  return toAdd.length;
}

export async function loadSettings(): Promise<ExtensionSettings> {
  const res = await getStorageArea().get(SETTINGS_KEY);
  return { ...DEFAULT_SETTINGS, ...(res[SETTINGS_KEY] as Partial<ExtensionSettings> | undefined) };
}

export async function saveSettings(settings: ExtensionSettings): Promise<void> {
  await getStorageArea().set({ [SETTINGS_KEY]: settings });
}

// ============================================================================
// IronKey Android Compatible `.ik` Backup Codec (`IRONKEY1` format)
// Header: "IRONKEY1" (8B) + iterations (4B BE) + salt (16B) + iv (12B)
// Payload: AES-256-GCM(key, iv, utf8(lines), aad=header)
// Line: otpauth://...\tgroup\tpinned\tsortOrder
// ============================================================================

export function toOtpAuthUri(acc: OtpAccount): string {
  const typePath = acc.type === 'HOTP' ? 'hotp' : 'totp';
  const label = acc.issuer ? `${acc.issuer}:${acc.label}` : acc.label;
  const params = new URLSearchParams();
  params.set('secret', acc.secretBase32);
  if (acc.issuer) params.set('issuer', acc.issuer);
  params.set('algorithm', acc.algorithm);
  params.set('digits', String(acc.digits));
  if (acc.type === 'HOTP') {
    params.set('counter', String(acc.counter));
  } else {
    params.set('period', String(acc.periodSeconds));
  }
  return `otpauth://${typePath}/${encodeURIComponent(label)}?${params.toString()}`;
}

export async function exportEncryptedBackup(
  accounts: OtpAccount[],
  password: string,
  iterations = PBKDF2_ITERATIONS,
): Promise<Uint8Array> {
  if (!password) throw new Error('Backup password must not be empty');
  const lines = accounts
    .map((acc) => [
      toOtpAuthUri(acc),
      (acc.group || '').replace(/\t/g, ' '),
      String(Boolean(acc.pinned)),
      String(acc.sortOrder ?? 0),
    ].join('\t'))
    .join('\n');

  const plaintext = new TextEncoder().encode(lines);
  const magic = new TextEncoder().encode(BACKUP_MAGIC);
  const salt = globalThis.crypto.getRandomValues(new Uint8Array(SALT_BYTES));
  const iv = globalThis.crypto.getRandomValues(new Uint8Array(IV_BYTES));

  const header = new Uint8Array(magic.length + 4 + SALT_BYTES + IV_BYTES);
  header.set(magic, 0);
  const off = magic.length;
  header[off] = (iterations >>> 24) & 0xff;
  header[off + 1] = (iterations >>> 16) & 0xff;
  header[off + 2] = (iterations >>> 8) & 0xff;
  header[off + 3] = iterations & 0xff;
  header.set(salt, off + 4);
  header.set(iv, off + 4 + SALT_BYTES);

  const key = await deriveKey(password, salt, iterations);
  const ciphertext = new Uint8Array(
    await globalThis.crypto.subtle.encrypt(
      { name: 'AES-GCM', iv: iv as BufferSource, additionalData: header as BufferSource },
      key,
      plaintext as BufferSource,
    ),
  );

  const out = new Uint8Array(header.length + ciphertext.length);
  out.set(header, 0);
  out.set(ciphertext, header.length);
  return out;
}

export async function importEncryptedBackup(blob: Uint8Array, password: string): Promise<OtpAccount[]> {
  const magic = new TextEncoder().encode(BACKUP_MAGIC);
  const headerSize = magic.length + 4 + SALT_BYTES + IV_BYTES;
  if (blob.length <= headerSize) {
    throw new Error('Invalid or truncated IronKey backup');
  }
  for (let i = 0; i < magic.length; i++) {
    if (blob[i] !== magic[i]) {
      throw new Error('Not a valid IronKey (.ik) backup file');
    }
  }
  const iterOffset = magic.length;
  const iterations =
    ((blob[iterOffset] & 0xff) << 24) |
    ((blob[iterOffset + 1] & 0xff) << 16) |
    ((blob[iterOffset + 2] & 0xff) << 8) |
    (blob[iterOffset + 3] & 0xff);
  if (iterations < 10_000 || iterations > 2_000_000) {
    throw new Error(`Unsupported KDF iteration count: ${iterations}`);
  }

  const saltStart = iterOffset + 4;
  const ivStart = saltStart + SALT_BYTES;
  const salt = blob.slice(saltStart, ivStart);
  const iv = blob.slice(ivStart, headerSize);
  const header = blob.slice(0, headerSize);
  const ciphertext = blob.slice(headerSize);

  const key = await deriveKey(password, salt, iterations);
  const plaintext = await globalThis.crypto.subtle.decrypt(
    { name: 'AES-GCM', iv: iv as BufferSource, additionalData: header as BufferSource },
    key,
    ciphertext as BufferSource,
  );
  const content = new TextDecoder().decode(plaintext);
  return parseTabSeparatedOrUriList(content);
}

function parseTabSeparatedOrUriList(content: string): OtpAccount[] {
  const results: OtpAccount[] = [];
  for (const rawLine of content.split(/\r?\n/)) {
    const line = rawLine.trim();
    if (!line) continue;
    const parts = line.split('\t');
    const uri = parts[0].trim();
    if (!uri.toLowerCase().startsWith('otpauth://')) continue;
    try {
      const base = parseOtpAuthUri(uri);
      results.push({
        ...base,
        group: parts[1] ?? '',
        pinned: (parts[2] ?? '').toLowerCase() === 'true',
        sortOrder: Number.parseInt(parts[3] ?? '0', 10) || 0,
      });
    } catch {
      // Skip malformed line
    }
  }
  return results;
}

function normalizeAlg(raw?: string): OtpAlgorithm {
  const u = (raw ?? 'SHA1').toUpperCase();
  if (u === 'SHA256' || u === 'SHA-256') return 'SHA256';
  if (u === 'SHA512' || u === 'SHA-512') return 'SHA512';
  return 'SHA1';
}

/**
 * Parses otpauth:// URI lists, IronKey tab-separated text, Aegis JSON,
 * 2FAS JSON, or andOTP JSON exports.
 */
export function parseImportText(content: string): OtpAccount[] {
  const trimmed = content.trim();
  if (!trimmed) return [];

  if (trimmed.startsWith('{') || trimmed.startsWith('[')) {
    try {
      const parsed: unknown = JSON.parse(trimmed);
      const out: OtpAccount[] = [];

      // Aegis format: { db: { entries: [...] } }
      if (
        typeof parsed === 'object' &&
        parsed !== null &&
        'db' in parsed &&
        typeof (parsed as { db?: { entries?: unknown[] } }).db?.entries === 'object'
      ) {
        const entries = (parsed as { db: { entries: Array<Record<string, unknown>> } }).db.entries;
        for (const e of entries) {
          const info = (e.info ?? {}) as Record<string, unknown>;
          const secret = normalizeBase32(String(info.secret ?? ''));
          if (!secret || decodeBase32(secret).length === 0) continue;
          const type = String(e.type ?? 'totp').toUpperCase() === 'HOTP' ? 'HOTP' : 'TOTP';
          out.push({
            id: globalThis.crypto.randomUUID(),
            issuer: String(e.issuer ?? ''),
            label: String(e.name ?? e.issuer ?? 'Account'),
            secretBase32: secret,
            type,
            algorithm: normalizeAlg(String(info.algo ?? 'SHA1')),
            digits: Number(info.digits ?? 6) || 6,
            periodSeconds: Number(info.period ?? 30) || 30,
            counter: Number(info.counter ?? 0) || 0,
            group: '',
            pinned: false,
          });
        }
        if (out.length > 0) return out;
      }

      // 2FAS format: { services: [...] }
      if (
        typeof parsed === 'object' &&
        parsed !== null &&
        'services' in parsed &&
        Array.isArray((parsed as { services?: unknown[] }).services)
      ) {
        const services = (parsed as { services: Array<Record<string, unknown>> }).services;
        for (const s of services) {
          const otp = (s.otp ?? {}) as Record<string, unknown>;
          const secret = normalizeBase32(String(s.secret ?? otp.secret ?? ''));
          if (!secret || decodeBase32(secret).length === 0) continue;
          const type = String(otp.tokenType ?? 'TOTP').toUpperCase() === 'HOTP' ? 'HOTP' : 'TOTP';
          out.push({
            id: globalThis.crypto.randomUUID(),
            issuer: String(s.name ?? otp.issuer ?? ''),
            label: String(otp.account ?? s.name ?? 'Account'),
            secretBase32: secret,
            type,
            algorithm: normalizeAlg(String(otp.algorithm ?? 'SHA1')),
            digits: Number(otp.digits ?? 6) || 6,
            periodSeconds: Number(otp.period ?? 30) || 30,
            counter: Number(otp.counter ?? 0) || 0,
            group: '',
            pinned: false,
          });
        }
        if (out.length > 0) return out;
      }

      // andOTP / generic array format
      if (Array.isArray(parsed)) {
        for (const item of parsed as Array<Record<string, unknown>>) {
          const secret = normalizeBase32(String(item.secret ?? item.secretBase32 ?? ''));
          if (!secret || decodeBase32(secret).length === 0) continue;
          const type = String(item.type ?? 'TOTP').toUpperCase() === 'HOTP' ? 'HOTP' : 'TOTP';
          out.push({
            id: globalThis.crypto.randomUUID(),
            issuer: String(item.issuer ?? ''),
            label: String(item.label ?? item.issuer ?? 'Account'),
            secretBase32: secret,
            type,
            algorithm: normalizeAlg(String(item.algorithm ?? 'SHA1')),
            digits: Number(item.digits ?? 6) || 6,
            periodSeconds: Number(item.period ?? item.periodSeconds ?? 30) || 30,
            counter: Number(item.counter ?? 0) || 0,
            group: Array.isArray(item.tags) ? String(item.tags[0] ?? '') : String(item.group ?? ''),
            pinned: Boolean(item.pinned),
          });
        }
        if (out.length > 0) return out;
      }
    } catch {
      // Fall through to URI line parser
    }
  }

  return parseTabSeparatedOrUriList(trimmed);
}
