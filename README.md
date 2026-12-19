<div align="center">

<img src="docs/brand/ironkey-wordmark.svg" alt="Iron Key by Quanta Lab" width="380" />

**A 100% offline, open-source TOTP & HOTP authenticator by [Quanta Lab](https://pyrexus.github.io/ironkey/), built with Kotlin, Jetpack Compose, Material 3 Expressive & MV3 Browser Extension.**

[![Website](https://img.shields.io/badge/Website-pyrexus.github.io%2Fironkey-1a56db)](https://pyrexus.github.io/ironkey/)
[![CI](https://github.com/Pyrexus/ironkey/actions/workflows/ci.yml/badge.svg)](https://github.com/Pyrexus/ironkey/actions/workflows/ci.yml)
[![Extension CI](https://github.com/Pyrexus/ironkey/actions/workflows/extension.yml/badge.svg)](https://github.com/Pyrexus/ironkey/actions/workflows/extension.yml)
[![Pages](https://github.com/Pyrexus/ironkey/actions/workflows/pages.yml/badge.svg)](https://github.com/Pyrexus/ironkey/actions/workflows/pages.yml)
[![CodeQL](https://github.com/Pyrexus/ironkey/actions/workflows/codeql.yml/badge.svg)](https://github.com/Pyrexus/ironkey/actions/workflows/codeql.yml)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![No Internet Permission](https://img.shields.io/badge/INTERNET%20permission-NONE-brightgreen.svg)](#security--privacy-model)
[![APK Size](https://img.shields.io/badge/Release%20APK-%3C%205%20MB-blueviolet.svg)](#architecture)

</div>

---

## Why IronKey?

- **Zero Network Access**: IronKey does **not** declare `android.permission.INTERNET`. Enforced automatically on every GitHub Actions build.
- **Material 3 Expressive**: Built with `MaterialExpressiveTheme`, `MotionScheme.expressive()`, dynamic color (Material You), Roboto Flex typography, morphing `LoadingIndicator`, wavy countdown indicators, floating toolbar, and spring physics.
- **Built for Scale**: Indexed Room/SQLite storage with stable-key `LazyColumn` and debounced search — stays smooth even with **100,000+ accounts**.
- **Tiny Footprint**: R8 full mode, resource shrinking, CameraX + ZXing-core (no heavy bundled ML Kit) — release APK strictly **under 5 MB**.
- **Open Source Forever**: Licensed under [GPL-3.0](LICENSE).

---

## Features (Phase 1 — Android)

- **Add Accounts**: CameraX + ZXing QR scanner, scan QR from gallery image, manual entry, or `otpauth://` URI paste.
- **Google Authenticator Migration**: Import directly from `otpauth-migration://` QR codes (protobuf).
- **Standards Compliant**: TOTP (RFC 6238) and HOTP (RFC 4226) with SHA-1 / SHA-256 / SHA-512, 6 / 7 / 8 digits, and custom periods.
- **Expressive Live Cards**: Grouped code display (`123 456`), wavy countdown indicator, next-code preview, tap-to-copy with haptic feedback, and optional tap-to-reveal.
- **Organization**: Pin/favorite accounts, custom tags/groups, debounced instant search, long-press to edit, reorder, or delete.
- **Security**:
  - Secrets encrypted with **AES-256-GCM** using **Android Keystore** (StrongBox when available).
  - Biometric / device-credential app lock with configurable auto-lock timeout.
  - `FLAG_SECURE` on code screens, sensitive clipboard flagging (`EXTRA_IS_SENSITIVE`), and clipboard auto-clear.
  - `android:allowBackup="false"` — encrypted password-protected export/import is the only backup path.
- **Adaptive & Accessible**: Edge-to-edge on phones, foldables, and tablets (`WindowSizeClass` + `NavigationSuiteScaffold`), TalkBack labels, `48.dp` minimum touch targets, large font scale support, and reduce-motion respect.

---

## Security & Privacy Model

1. **No Server, No Backend, No Telemetry**: Zero analytics, zero crash reporters, zero ads.
2. **CI-Enforced `INTERNET` Permission Gate**: Every push and PR inspects the merged `AndroidManifest.xml` / built APK and fails if `android.permission.INTERNET` appears anywhere.
3. **CI-Enforced Size Gate**: Release APK must stay strictly under **5 MB** (`5,242,880` bytes).
4. See [SECURITY.md](SECURITY.md) for the full threat model and vulnerability disclosure process.

---

## Screenshots (Real Android Emulator — Demo Data)

| Accounts Vault | Add Menu | Settings |
| :---: | :---: | :---: |
| <img src="docs/screenshots/03-accounts-list.webp" width="220" alt="Iron Key Accounts List" /> | <img src="docs/screenshots/05-add-menu.webp" width="220" alt="Iron Key Add Account Menu" /> | <img src="docs/screenshots/04-settings.webp" width="220" alt="Iron Key Settings" /> |

---

## Architecture

```text
IronKey/
├── core/          # Kotlin Multiplatform pure logic (RFC 6238, RFC 4226, Base32,
│                  # otpauth://, otpauth-migration:// protobuf, encrypted backup)
├── androidApp/    # Phase 1: Android Jetpack Compose + Material 3 Expressive
├── desktopApp/    # Phase 2: Compose Multiplatform for Windows, Linux, macOS (planned)
└── extension/     # Phase 3: MV3 Browser Extension in TypeScript + Material Web (planned)
```

---

## Build from Source (via GitHub Actions)

All builds, lint checks, RFC test vectors, permission gates, and APK size checks run reproducibly on **GitHub Actions**:

1. Fork this repository.
2. Push to a branch or open a Pull Request.
3. Download the built APK artifact from the **Actions** tab (`ci.yml`).

---

## Roadmap

- [x] **Phase 0**: Repository, security policies, GPL-3.0 license, CI/CD pipelines
- [ ] **Phase 1**: `core` KMP module + `androidApp` (Material 3 Expressive, < 5 MB APK)
- [ ] **Phase 2**: `desktopApp` (Windows, Linux, macOS via Compose Multiplatform)
- [ ] **Phase 3**: `extension/` (Chrome, Edge, Firefox MV3 with `@material/web`)

---

## License

IronKey is a project by **Quanta Lab**, released under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).
