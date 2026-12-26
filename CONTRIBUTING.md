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
3. Run `gradle :core:jvmTest :androidApp:testDebugUnitTest :androidApp:lintDebug` locally before opening a pull request.
4. Open a Pull Request using the PR template.

## Publishing Android updates

Set the repository Actions secrets `IRONKEY_KEYSTORE_BASE64` (base64-encoded release keystore), `IRONKEY_KEYSTORE_PASSWORD`, `IRONKEY_KEY_ALIAS` and `IRONKEY_KEY_PASSWORD` before building. Keep a secure backup. Pushes to `main` and release tags use the same key to sign one universal, updater-enabled APK. The workflow stops if credentials are missing.

The workflow compares the signing certificate with the public SHA-256 fingerprint in `ci.yml`. Forks distributing their own APK must set their own fingerprint. Keep the same certificate for all future updates.

For local development, use `gradle :androidApp:assembleDebug`. The debug package installs separately. Local `assembleGithub` and offline `assembleRelease` outputs are unsigned unless you supply `ironkey_KEYSTORE_PATH`, `ironkey_KEYSTORE_PASSWORD`, `ironkey_KEY_ALIAS` and `ironkey_KEY_PASSWORD` in the environment.

Increment `versionCode`, set `versionName` in `androidApp/build.gradle.kts` and tag the commit with `v` followed by that name. Use versions like `1.2.3` or `1.2.3-alpha01`. Alpha, beta and RC installations follow prereleases as well as stable releases. Stable installations follow stable releases only. The updater downloads `IronKey-v<version>-universal.apk` from the selected release.
