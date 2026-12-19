# Changelog

All notable changes to **IronKey** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial repository setup, GPL-3.0 license, security policy, and GitHub Actions CI/CD workflows.
- `core` Kotlin Multiplatform module with RFC 6238 (TOTP), RFC 4226 (HOTP), Base32, `otpauth://` URI parser, Google Authenticator `otpauth-migration://` protobuf importer, and encrypted backup format.
- `androidApp` Phase 1 with Jetpack Compose & Material 3 Expressive UI, Room indexed storage, Android Keystore AES-256-GCM encryption, CameraX + ZXing-core QR scanner, biometric lock, and edge-to-edge adaptive layouts.
