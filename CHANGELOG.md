# Changelog

All notable changes to **IronKey** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-26

### Added
- Initial stable release of IronKey for Android (`versionCode 4`) and Manifest V3 browser extension.
- `core` Kotlin Multiplatform module with RFC 6238 (TOTP), RFC 4226 (HOTP), Base32, `otpauth://` URI parser, Google Authenticator `otpauth-migration://` batch protobuf importer, Aegis/2FAS/andOTP/plain-URI import parser, and AES-256-GCM encrypted `.ik` backup format.
- `androidApp` with Jetpack Compose & Material 3 Expressive UI, Room indexed storage, Android Keystore AES-256-GCM encryption, CameraX + ZXing-core QR scanner, biometric/device lock, screenshot blocking (`FLAG_SECURE`), clipboard auto-clear, and edge-to-edge adaptive layouts.
- Optional GitHub distribution (`github` build type) with verified, SHA-256 & signing-certificate checked in-app updates.
- Dedicated `release` offline build with zero `INTERNET` and `REQUEST_INSTALL_PACKAGES` permissions.

### Changed
- Targets Android 17 (API 37) to eliminate OS compatibility warnings on latest Android devices.
- Material 3 Expressive refresh across every screen: segmented lists, connected button groups, floating toolbars, shape-morphing buttons, Material shapes, gliding pill navigation, and motion-scheme transitions.
- Theme palettes derive distinct secondary, tertiary, and tinted surface colours with Dynamic Color (Material You), Light, Dark, and AMOLED modes.
- Google Sans Flex typography includes its roundness axis and matching optical sizes.
- All interface icons use official Material Symbols Rounded.
- Codes roll digit by digit when they refresh or are revealed, paired with smooth wavy progress indicators.

### Fixed
- Resolved Android compatibility popup ("This app isn't compatible with latest Android version") by targeting API 37.
- Improved dark theme readability on the lock screen.
- Prevented stale account details in account action dialogs after pinning or editing.
- Fixed empty-state messaging when a search query has no matches.
- Prevented Accounts tab label truncation and smoothed the wavy timer tip animation.
