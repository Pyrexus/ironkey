# Contributing to IronKey

Thank you for contributing to **IronKey**!

## Ground Rules

1. **Offline-first**. Keep authentication offline. Only the `github` build may access the network, exclusively for public IronKey releases. Keep updater code and permissions in `androidApp/src/github`. No analytics or telemetry.
2. **Material 3 Expressive only**: Use `androidx.compose.material3` (`MaterialExpressiveTheme`, `MotionScheme.expressive()`, `*Defaults`, `MaterialTheme.colorScheme` / `typography` / `shapes`). Never import Material 2 (`androidx.compose.material.*`) or hardcode colors/font sizes.
3. **APK size budget**: Keep the Android release APK under **5 MB**. Avoid heavy dependencies.
4. **Tests**: Core cryptographic/OTP logic must include RFC 4226 / RFC 6238 test vectors.

## Workflow

1. Fork the repository and create a feature branch from `main`.
2. Follow [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:`, `ci:`, `chore:`, `test:`).
3. Ensure all GitHub Actions checks (`ci.yml`) pass on your Pull Request:
   - `ktlint` & `detekt`
   - Unit tests (`:core:allTests` / `:androidApp:testDebugUnitTest`)
   - Android Lint
   - Permission gate for the offline and GitHub APKs
   - Release APK size gate (< 5 MB)
4. Open a Pull Request using the PR template.

## Publishing Android updates

Set the repository Actions secrets `IRONKEY_KEYSTORE_BASE64` (base64-encoded release keystore), `IRONKEY_KEYSTORE_PASSWORD`, `IRONKEY_KEY_ALIAS` and `IRONKEY_KEY_PASSWORD` before publishing. Keep a secure backup and reuse the same signing key across releases. CI artifacts use temporary keys and cannot update published installations.

Increment `versionCode`, set `versionName` in `androidApp/build.gradle.kts` and tag the commit with `v` followed by that name. Use versions like `1.2.3` or `1.2.3-alpha01`. Alpha, beta and RC installations follow prereleases as well as stable releases. Stable installations follow stable releases only. The updater downloads `androidApp-universal-github.apk` from the selected release.
