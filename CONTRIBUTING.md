# Contributing to IronKey

Thank you for contributing to **IronKey**!

## Ground Rules

1. **Offline-first**: Never add `INTERNET` permission, network calls, analytics, or telemetry.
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
   - Permission gate (no `INTERNET` permission)
   - Release APK size gate (< 5 MB)
4. Open a Pull Request using the PR template.
