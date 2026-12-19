# Security Policy

## Threat Model & Offline Guarantee

IronKey is a 100% offline, client-side TOTP/HOTP authenticator:

- **Zero network access**: The Android app does **not** declare `android.permission.INTERNET` (enforced on every CI build).
- **Zero telemetry**: No analytics, no crash reporters, no ads, no third-party SDKs that phone home.
- **Encrypted at rest**:
  - Account secrets are encrypted with **AES-256-GCM** using keys stored in the **Android Keystore** (hardware-backed / StrongBox when available).
  - `android:allowBackup="false"` is enforced in the manifest.
  - Encrypted export/import uses password-derived keys (PBKDF2/Argon2id + AES-256-GCM).
- **Screen & clipboard protection**:
  - `FLAG_SECURE` prevents screenshots and screen recording on code screens.
  - Copied OTP codes are flagged as sensitive (`ClipDescription.EXTRA_IS_SENSITIVE`) and auto-cleared after the configured timeout.
  - Secrets are never written to system logs.

## Supported Versions

| Version | Supported |
| ------- | --------- |
| `main` (pre-release) | Yes |

## Reporting a Vulnerability

If you discover a security vulnerability in IronKey, please **do not** open a public issue.

1. Use [GitHub Security Advisories](https://github.com/Pyrexus/ironkey/security/advisories/new) to report the issue privately.
2. Include steps to reproduce, affected module (`core`, `androidApp`, `desktopApp`, or `extension`), and potential impact.
3. We aim to acknowledge reports within 48 hours and provide a fix or mitigation plan promptly.
