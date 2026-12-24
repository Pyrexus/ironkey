<div align="center">

<img src="docs/brand/ironkey-mark.svg" width="96" alt="IronKey logo">

# IronKey

**A fast, private, open-source authenticator.**
No account. No cloud. No internet permission.

[Download](https://github.com/Pyrexus/ironkey/releases/latest) · [Website](https://pyrexus.github.io/ironkey/) · [Security](SECURITY.md)

[![Release](https://img.shields.io/github/v/release/Pyrexus/ironkey?style=flat-square)](https://github.com/Pyrexus/ironkey/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/Pyrexus/ironkey/ci.yml?style=flat-square&label=build)](https://github.com/Pyrexus/ironkey/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Stars](https://img.shields.io/github/stars/Pyrexus/ironkey?style=flat-square)](https://github.com/Pyrexus/ironkey/stargazers)

</div>

<br>

<p align="center">
  <img src="docs/screenshots/hero.webp" alt="IronKey — Material 3 Expressive Offline Authenticator" width="100%">
</p>

<br>

## Overview

IronKey generates two-factor authentication codes on your device and nowhere else. There is no server, no sync and no telemetry, so there is nothing to breach and nothing to trust except the code in this repository.

Scan a QR code, and your codes are ready.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/accounts-expressive.webp" width="220" alt="Accounts (Material 3 Expressive)"></td>
    <td align="center"><img src="docs/screenshots/settings-expressive.webp" width="220" alt="Settings (Dark · Rose)"></td>
    <td align="center"><img src="docs/screenshots/import-export-expressive.webp" width="220" alt="Import / Export"></td>
  </tr>
  <tr>
    <td align="center"><sub>Accounts · Expressive</sub></td>
    <td align="center"><sub>Settings · Rose</sub></td>
    <td align="center"><sub>Import / Export</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/03-accounts-list.webp" width="220" alt="Accounts (Light · Ocean)"></td>
    <td align="center"><img src="docs/screenshots/06-accounts-dark-violet.webp" width="220" alt="Accounts (Dark · Iris)"></td>
    <td align="center"><img src="docs/screenshots/08-accounts-amoled-jade.webp" width="220" alt="Accounts (AMOLED · Jade)"></td>
  </tr>
  <tr>
    <td align="center"><sub>Light · Ocean</sub></td>
    <td align="center"><sub>Dark · Iris</sub></td>
    <td align="center"><sub>AMOLED · Jade</sub></td>
  </tr>
</table>

## Features

- **Fast setup.** Scan a QR code, import from a gallery image, paste an `otpauth://` link or enter a key manually.
- **Import from other authenticators.** Supports Google Authenticator single &amp; multi-QR batch exports (`otpauth-migration://`), Aegis, 2FAS, andOTP, and plain `otpauth://` lists — with selective preview and duplicate detection.
- **Built for large libraries.** Instant search, pinned favorites and groups. Stays smooth with thousands of accounts.
- **Standards based.** TOTP and HOTP with SHA-1, SHA-256 and SHA-512, 6 to 8 digits and custom periods.
- **Material 3 Expressive.** Google Sans Flex typography, floating pill navigation, wavy progress indicators, 6 curated theme palettes plus Dynamic Color (Material You), Light, Dark &amp; AMOLED modes, and full accessibility support.
- **Encrypted backup.** Export to a password-protected file and restore it anywhere.

## Privacy and security

IronKey is designed so you can verify it, not just trust it.

- **No `INTERNET` permission.** The app cannot connect to a network, and every build is checked automatically.
- **Encrypted at rest.** Secrets are protected with AES-256-GCM using hardware-backed keys where available.
- **Biometric lock.** Fingerprint, face or device credential, with a configurable auto-lock.
- **Screen and clipboard protection.** Codes are hidden from screenshots and recents, and copied codes are cleared automatically.
- **No tracking.** No analytics, no ads, no crash reporters.

Found a vulnerability? Please follow the [security policy](SECURITY.md).

## Download

| Platform | Status | Get it |
| --- | --- | --- |
| Android | Available | [Latest release](https://github.com/Pyrexus/ironkey/releases/latest) |
| Chrome, Edge, Firefox | Available | [Extension ZIP (MV3)](https://github.com/Pyrexus/ironkey/releases/latest) |
| Windows, macOS, Linux | Coming soon | Follow [releases](https://github.com/Pyrexus/ironkey/releases) |

Every release includes SHA-256 checksums so you can verify your download:

```bash
sha256sum androidApp-*.apk ironkey-extension-mv3.zip
```

## Build from source

Builds run on GitHub Actions. Fork the repository, push a branch, and download the APK from the workflow run's artifacts. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

## Contributing

Bug reports, ideas and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) to get started, and open an [issue](https://github.com/Pyrexus/ironkey/issues) if something is wrong.

If IronKey is useful to you, a star helps others find it.

## License

Released under the [GNU General Public License v3.0](LICENSE).
Made by [Quanta Lab](https://pyrexus.github.io/ironkey/).
