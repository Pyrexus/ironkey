export type OtpAlgorithm = 'SHA1' | 'SHA256' | 'SHA512';
export type OtpType = 'TOTP' | 'HOTP';

export interface OtpAccount {
  id: string;
  issuer: string;
  label: string;
  secretBase32: string;
  type: OtpType;
  algorithm: OtpAlgorithm;
  digits: number;
  periodSeconds: number;
  counter: number;
  group: string;
  pinned: boolean;
  sortOrder?: number;
}

const BASE32_ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';

export function normalizeBase32(input: string): string {
  return input.replace(/[\s\-=]/g, '').toUpperCase();
}

export function decodeBase32(input: string): Uint8Array {
  const clean = normalizeBase32(input);
  if (clean.length === 0) return new Uint8Array(0);

  const output = new Uint8Array(Math.floor((clean.length * 5) / 8));
  let buffer = 0;
  let bitsLeft = 0;
  let outIndex = 0;

  for (const ch of clean) {
    const val = BASE32_ALPHABET.indexOf(ch);
    if (val < 0) {
      throw new Error(`Invalid Base32 character: ${ch}`);
    }
    buffer = (buffer << 5) | val;
    bitsLeft += 5;
    if (bitsLeft >= 8) {
      bitsLeft -= 8;
      output[outIndex++] = (buffer >>> bitsLeft) & 0xff;
    }
  }
  return output.subarray(0, outIndex);
}

function webCryptoHashName(alg: OtpAlgorithm): string {
  switch (alg) {
    case 'SHA1':
      return 'SHA-1';
    case 'SHA256':
      return 'SHA-256';
    case 'SHA512':
      return 'SHA-512';
  }
}

export async function generateHotp(
  secret: Uint8Array,
  counter: number,
  digits = 6,
  algorithm: OtpAlgorithm = 'SHA1',
): Promise<string> {
  if (digits < 6 || digits > 8) {
    throw new Error(`Digits must be 6..8, got ${digits}`);
  }
  const counterBytes = new Uint8Array(8);
  let c = BigInt(counter);
  for (let i = 7; i >= 0; i--) {
    counterBytes[i] = Number(c & 0xffn);
    c >>= 8n;
  }

  const key = await globalThis.crypto.subtle.importKey(
    'raw',
    secret as BufferSource,
    { name: 'HMAC', hash: webCryptoHashName(algorithm) },
    false,
    ['sign'],
  );
  const sig = new Uint8Array(await globalThis.crypto.subtle.sign('HMAC', key, counterBytes));
  const offset = sig[sig.length - 1] & 0x0f;
  const binary =
    ((sig[offset] & 0x7f) << 24) |
    ((sig[offset + 1] & 0xff) << 16) |
    ((sig[offset + 2] & 0xff) << 8) |
    (sig[offset + 3] & 0xff);

  const mod = 10 ** digits;
  return String(binary % mod).padStart(digits, '0');
}

export async function generateTotp(
  secret: Uint8Array,
  epochSeconds: number,
  periodSeconds = 30,
  digits = 6,
  algorithm: OtpAlgorithm = 'SHA1',
): Promise<string> {
  const step = Math.floor(epochSeconds / periodSeconds);
  return generateHotp(secret, step, digits, algorithm);
}

export function formatOtpCode(code: string): string {
  if (code.length === 6) return `${code.slice(0, 3)} ${code.slice(3)}`;
  if (code.length === 7) return `${code.slice(0, 3)} ${code.slice(3)}`;
  if (code.length === 8) return `${code.slice(0, 4)} ${code.slice(4)}`;
  return code;
}

export function parseOtpAuthUri(rawUri: string): OtpAccount {
  const trimmed = rawUri.trim();
  if (!trimmed.toLowerCase().startsWith('otpauth://')) {
    throw new Error('URI must start with otpauth://');
  }
  const url = new URL(trimmed);
  const type = url.hostname.toLowerCase() === 'hotp' ? 'HOTP' : 'TOTP';
  const rawLabel = decodeURIComponent(url.pathname.replace(/^\/+/, ''));
  const colonIdx = rawLabel.indexOf(':');
  const labelIssuer = colonIdx >= 0 ? rawLabel.slice(0, colonIdx).trim() : '';
  const accountLabel = colonIdx >= 0 ? rawLabel.slice(colonIdx + 1).trim() : rawLabel.trim();

  const secretRaw = url.searchParams.get('secret') ?? '';
  const normalizedSecret = normalizeBase32(secretRaw);
  if (decodeBase32(normalizedSecret).length === 0) {
    throw new Error('Missing or invalid secret parameter');
  }

  const issuer = (url.searchParams.get('issuer') ?? labelIssuer).trim();
  const algRaw = (url.searchParams.get('algorithm') ?? 'SHA1').toUpperCase();
  const algorithm: OtpAlgorithm =
    algRaw === 'SHA256' || algRaw === 'SHA-256'
      ? 'SHA256'
      : algRaw === 'SHA512' || algRaw === 'SHA-512'
        ? 'SHA512'
        : 'SHA1';
  const digits = Number(url.searchParams.get('digits') ?? '6');
  const periodSeconds = Number(url.searchParams.get('period') ?? '30');
  const counter = Number(url.searchParams.get('counter') ?? '0');

  return {
    id: globalThis.crypto.randomUUID(),
    issuer,
    label: accountLabel || issuer || 'Account',
    secretBase32: normalizedSecret,
    type,
    algorithm,
    digits: digits >= 6 && digits <= 8 ? digits : 6,
    periodSeconds: periodSeconds > 0 ? periodSeconds : 30,
    counter: counter >= 0 ? counter : 0,
    group: '',
    pinned: false,
  };
}
