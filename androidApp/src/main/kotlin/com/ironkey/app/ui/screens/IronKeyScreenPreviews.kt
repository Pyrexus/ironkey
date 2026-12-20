package com.ironkey.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.ui.AccountUiItem
import com.ironkey.app.ui.MainUiState
import com.ironkey.app.ui.components.AccountsActionMenu
import com.ironkey.app.ui.components.GlidingNavPill
import com.ironkey.app.ui.theme.IronKeyTheme
import com.ironkey.core.model.OtpAccount

/** The full theme, font scale, and window size matrix for each redesigned screen. */
@Preview(
    name = "Phone / Light",
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Phone / Dark",
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Phone / Light / Large text",
    widthDp = 390,
    heightDp = 844,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Phone / Dark / Large text",
    widthDp = 390,
    heightDp = 844,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Medium / Light",
    widthDp = 600,
    heightDp = 960,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Medium / Dark",
    widthDp = 600,
    heightDp = 960,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Medium / Light / Large text",
    widthDp = 600,
    heightDp = 960,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Medium / Dark / Large text",
    widthDp = 600,
    heightDp = 960,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Expanded / Light",
    widthDp = 1000,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Expanded / Dark",
    widthDp = 1000,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Expanded / Light / Large text",
    widthDp = 1000,
    heightDp = 900,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Expanded / Dark / Large text",
    widthDp = 1000,
    heightDp = 900,
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class IronKeyScreenPreviews

@IronKeyScreenPreviews
@Composable
fun HomeScreenPreview() {
    HomeStatePreview(state = MainUiState(isLoading = false))
}

@IronKeyScreenPreviews
@Composable
fun PopulatedHomeScreenPreview() {
    HomeStatePreview(
        state = MainUiState(
            isLoading = false,
            groups = listOf("Personal", "Work"),
            accounts = listOf(
                AccountUiItem(
                    account = OtpAccount(
                        id = 1L,
                        issuer = "Example Workplace",
                        label = "alexandra@example-workplace.com",
                        secretBase32 = "",
                        group = "Work",
                        pinned = true,
                    ),
                    formattedCode = "123 456",
                    rawCode = "123456",
                    nextFormattedCode = "654 321",
                    remainingSeconds = 18,
                    progress = 0.6f,
                    isRevealed = true,
                ),
                AccountUiItem(
                    account = OtpAccount(
                        id = 2L,
                        issuer = "Example Personal Account",
                        label = "alexandra@example.com",
                        secretBase32 = "",
                        digits = 8,
                        group = "Personal",
                    ),
                    formattedCode = "1234 5678",
                    rawCode = "12345678",
                    nextFormattedCode = null,
                    remainingSeconds = 6,
                    progress = 0.2f,
                    isRevealed = false,
                ),
            ),
        ),
    )
}

@Composable
private fun HomeStatePreview(state: MainUiState) {
    IronKeyTheme(dynamicColor = false, themeSeed = "plum") {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            floatingActionButton = {
                AccountsActionMenu(
                    expanded = false,
                    onExpandedChange = {},
                    onScanQr = {},
                    onPickImage = {},
                    onPasteUri = {},
                    onManualEntry = {},
                    onImportAccounts = {},
                    modifier = Modifier.navigationBarsPadding().padding(bottom = 78.dp),
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                AccountsScreen(
                    state = state,
                    onSearchChange = {},
                    onGroupSelect = {},
                    onTapAccount = {},
                    onLongPressAccount = {},
                    onIncrementHotp = {},
                    onScanQr = {},
                    onPickImage = {},
                    onPasteUri = {},
                    onManualEntry = {},
                    onImportAccounts = {},
                    onRefresh = {},
                )
                GlidingNavPill(
                    selectedPage = 0,
                    onSelectTab = {},
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                )
            }
        }
    }
}

@IronKeyScreenPreviews
@Composable
fun MainSettingsScreenPreview() {
    SettingsDestinationPreview(destination = null)
}

@IronKeyScreenPreviews
@Composable
fun AppearanceScreenPreview() {
    SettingsDestinationPreview(destination = SettingsDestination.APPEARANCE)
}

@IronKeyScreenPreviews
@Composable
fun ImportExportScreenPreview() {
    SettingsDestinationPreview(destination = SettingsDestination.IMPORT_EXPORT)
}

@IronKeyScreenPreviews
@Composable
fun AboutScreenPreview() {
    SettingsDestinationPreview(destination = SettingsDestination.ABOUT)
}

@IronKeyScreenPreviews
@Composable
fun SecurityPrivacyScreenPreview() {
    SettingsDestinationPreview(destination = SettingsDestination.SECURITY_PRIVACY)
}

@Composable
private fun SettingsDestinationPreview(destination: SettingsDestination?) {
    IronKeyTheme(dynamicColor = false, themeSeed = "plum") {
        SettingsScreen(
            settings = AppSettings(dynamicColor = false, themeSeed = "plum"),
            activeDestination = destination,
            onSelectDestination = {},
            onSetThemeMode = {},
            onSetDynamicColor = {},
            onSetThemeSeed = {},
            onSetBiometricLock = {},
            onSetBlockScreenshots = {},
            onSetHideCodes = {},
            onSetShowNextCode = {},
            onSetClipboardTimeout = {},
            onSetSortMode = {},
            onExportBackup = {},
            onImportBackup = {},
            onImportQr = {},
            onImportQrImage = {},
            onImportAccounts = {},
            onPasteUri = {},
        )
    }
}
