import type { OtpAccount } from './otp';

const STORAGE_KEY = 'ironkey_vault_v1';
const SETTINGS_KEY = 'ironkey_settings_v1';
const PBKDF2_ITERATIONS = 210_000;

export type ThemeMode = 'system' | 'light' | 'dark' | 'amoled';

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
  clipboardTimeoutSeconds: number;
}

export const DEFAULT_SETTINGS: ExtensionSettings = {
  theme: 'system',
  themeSeed: 'blue',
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

async function deriveKey(password: string, salt: Uint8Array): Promise<CryptoKey> {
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
      iterations: PBKDF2_ITERATIONS,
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
  const res = await getStorageArea().get(STORAGE_KEY);
  return Boolean(res[STORAGE_KEY]);
}

export async function saveVault(accounts: OtpAccount[], password: string): Promise<void> {
  const salt = globalThis.crypto.getRandomValues(new Uint8Array(16));
  const iv = globalThis.crypto.getRandomValues(new Uint8Array(12));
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
  await getStorageArea().set({ [STORAGE_KEY]: blob });
}

export async function loadVault(password: string): Promise<OtpAccount[]> {
  const res = await getStorageArea().get(STORAGE_KEY);
  const blob = res[STORAGE_KEY] as EncryptedVaultBlob | undefined;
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

export async function loadSettings(): Promise<ExtensionSettings> {
  const res = await getStorageArea().get(SETTINGS_KEY);
  return { ...DEFAULT_SETTINGS, ...(res[SETTINGS_KEY] as Partial<ExtensionSettings> | undefined) };
}

export async function saveSettings(settings: ExtensionSettings): Promise<void> {
  await getStorageArea().set({ [SETTINGS_KEY]: settings });
}
