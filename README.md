<div align="center">

<img src="docs/brand/ironkey-mark.svg" width="96" alt="IronKey logo">

# IronKey

**A fast, private, open-source authenticator.**
No account. No cloud. Offline codes with optional GitHub updates.

[Download](https://github.com/Pyrexus/ironkey/releases) · [Website](https://pyrexus.github.io/ironkey/) · [Security](SECURITY.md)

[![Release](https://img.shields.io/github/v/release/Pyrexus/ironkey?include_prereleases&style=flat&logo=github&logoColor=B4C5FF&label=release&labelColor=1E293B&color=1A56DB)](https://github.com/Pyrexus/ironkey/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B-334155?style=flat&logo=android&logoColor=B4C5FF&labelColor=1E293B)](#download)
[![Encryption](https://img.shields.io/badge/Encryption-AES--256--GCM-1A56DB?style=flat&labelColor=1E293B)](#privacy-and-security)
[![Privacy](https://img.shields.io/badge/Privacy-Zero%20Telemetry-047857?style=flat&labelColor=1E293B)](#privacy-and-security)
[![Standards](https://img.shields.io/badge/RFC-6238%20%C2%B7%204226-334155?style=flat&labelColor=1E293B)](#features)

</div>

<br>

<p align="center">
  <img src="docs/screenshots/hero.webp" alt="IronKey — Material 3 Expressive Offline Authenticator" width="100%">
</p>

<br>

## Overview

IronKey generates two-factor authentication codes on your device. Both Android builds work offline and keep your accounts local. There is no account sync or telemetry.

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
</table>

## Features

- **Fast setup.** Scan a QR code, import from a gallery image, paste an `otpauth://` link or enter a key manually.
- **Import from other authenticators.** Supports Google Authenticator single &amp; multi-QR batch exports (`otpauth-migration://`), Aegis, 2FAS, andOTP, and plain `otpauth://` lists — with selective preview and duplicate detection.
- **Built for large libraries.** Instant search, pinned favorites and groups. Stays smooth with thousands of accounts.
- **Standards based.** TOTP and HOTP with SHA-1, SHA-256 and SHA-512, 6 to 8 digits and custom periods.
- **Material 3 Expressive.** Google Sans Flex typography, floating pill navigation, wavy progress indicators, 6 curated theme palettes plus Dynamic Color (Material You), Light, Dark &amp; AMOLED modes, and full accessibility support.
- **Encrypted backup.** Export a password-protected `.ik` file and restore it anywhere.

## Privacy and security

IronKey is designed so you can verify it, not just trust it.

- **Offline build.** The offline variant is available from source and omits the network and installer permissions.
- **GitHub APK.** The updater contacts GitHub for public releases and downloads the APK only when you tap **Update**. No vault data is sent.
- **Encrypted at rest.** Secrets are protected with AES-256-GCM using hardware-backed keys where available.
- **Biometric lock.** Fingerprint, face or device credential, with a configurable auto-lock.
- **Screen and clipboard protection.** Codes are hidden from screenshots and recents, and copied codes are cleared automatically.
- **No tracking.** No analytics, no ads, no crash reporters.

Found a vulnerability? Please follow the [security policy](SECURITY.md).

## Download

| Platform | Status | Get it |
| --- | --- | --- |
| Android | Universal APK with in-app updates | [Choose `androidApp-universal-github.apk`](https://github.com/Pyrexus/ironkey/releases) |
| Chrome, Edge, Firefox | Build from source | [Browser extension (MV3)](extension/) |
| Windows, macOS, Linux | Coming soon | Follow [releases](https://github.com/Pyrexus/ironkey/releases) |

The GitHub build checks for updates when you open IronKey, once a day. In **Settings → About** you can turn off automatic checks or check manually. You can review the release notes before downloading. Android may ask you to allow installs from IronKey before it shows the installation prompt.

Older prereleases used temporary signing keys. If Android reports a signature conflict, **keep the old app installed until you have made and verified an encrypted backup**. Uninstalling removes your vault.

Every release includes SHA-256 checksums so you can verify your download.

```bash
sha256sum -c SHA256SUMS.txt
```

## Build from source

Run `gradle :androidApp:assembleDebug` for development. See [CONTRIBUTING.md](CONTRIBUTING.md) for release signing and offline builds.

## Contributing

Bug reports, ideas and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) to get started, and open an [issue](https://github.com/Pyrexus/ironkey/issues) if something is wrong.

If IronKey is useful to you, a star helps others find it.

## License

Released under the [GNU General Public License v3.0](LICENSE).
Made by [Quanta Lab](https://pyrexus.github.io/ironkey/).
