# Changelog

All notable changes to **IronKey** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed
- Material 3 Expressive refresh across every screen: segmented lists, connected button groups, floating toolbars, shape-morphing buttons, Material shapes, and motion-scheme transitions.
- Theme palettes now derive distinct secondary, tertiary, and tinted surface colours.
- Google Sans Flex now includes its roundness axis and uses matching optical sizes.
- All interface icons are now official Material Symbols Rounded.
- Codes roll digit by digit when they refresh or are revealed.

### Fixed
- The lock screen is now readable in dark themes.
- Account actions no longer use outdated account details after a pin or edit.
- Searches without results no longer say that there are no accounts.

### Added
- Initial repository setup, GPL-3.0 license, security policy, and GitHub Actions CI/CD workflows.
- `core` Kotlin Multiplatform module with RFC 6238 (TOTP), RFC 4226 (HOTP), Base32, `otpauth://` URI parser, Google Authenticator `otpauth-migration://` protobuf importer, and encrypted backup format.
- `androidApp` Phase 1 with Jetpack Compose & Material 3 Expressive UI, Room indexed storage, Android Keystore AES-256-GCM encryption, CameraX + ZXing-core QR scanner, biometric lock, and edge-to-edge adaptive layouts.
