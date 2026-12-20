package com.ironkey.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.data.prefs.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeSeed: (String) -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onSetHideCodes: (Boolean) -> Unit,
    onSetShowNextCode: (Boolean) -> Unit,
    onSetClipboardTimeout: (Int) -> Unit,
    onSetSortMode: (SortMode) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onImportAccounts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val cardListItemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "offline_badge", contentType = "badge") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    ListItem(
                        colors = cardListItemColors,
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.settings_offline_badge_title),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        supportingContent = {
                            Text(
                                text = stringResource(R.string.settings_offline_badge_body),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_shield),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
            }

            item(key = "appearance", contentType = "section") {
                SectionHeader(stringResource(R.string.settings_appearance))
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val modes = ThemeMode.entries
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { idx, mode ->
                                val labelRes = when (mode) {
                                    ThemeMode.SYSTEM -> R.string.theme_system
                                    ThemeMode.LIGHT -> R.string.theme_light
                                    ThemeMode.DARK -> R.string.theme_dark
                                    ThemeMode.AMOLED -> R.string.theme_amoled
                                }
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                                    icon = {},
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_dynamic_color)) },
                            supportingContent = { Text(stringResource(R.string.settings_dynamic_color_sub)) },
                            trailingContent = {
                                Switch(
                                    checked = settings.themeSeed == "dynamic",
                                    onCheckedChange = onSetDynamicColor,
                                )
                            },
                        )
                        Text(
                            text = stringResource(R.string.settings_theme_color),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
                        )
                        val palettes = listOf(
                            "dynamic" to R.string.theme_dynamic,
                            "blue" to R.string.theme_blue,
                            "violet" to R.string.theme_violet,
                            "jade" to R.string.theme_jade,
                            "amber" to R.string.theme_amber,
                            "rose" to R.string.theme_rose,
                            "teal" to R.string.theme_teal,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(palettes, key = { it.first }) { (seed, label) ->
                                FilterChip(
                                    selected = settings.themeSeed == seed,
                                    onClick = { onSetThemeSeed(seed) },
                                    label = { Text(stringResource(label)) },
                                )
                            }
                        }
                    }
                }
            }

            item(key = "security", contentType = "section") {
                SectionHeader(stringResource(R.string.settings_security))
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_biometric_lock)) },
                            supportingContent = { Text(stringResource(R.string.settings_biometric_lock_sub)) },
                            trailingContent = {
                                Switch(
                                    checked = settings.biometricLockEnabled,
                                    onCheckedChange = onSetBiometricLock,
                                )
                            },
                        )
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_hide_codes)) },
                            supportingContent = { Text(stringResource(R.string.settings_hide_codes_sub)) },
                            trailingContent = {
                                Switch(
                                    checked = settings.hideCodesUntilTapped,
                                    onCheckedChange = onSetHideCodes,
                                )
                            },
                        )
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_next_code)) },
                            supportingContent = { Text(stringResource(R.string.settings_next_code_sub)) },
                            trailingContent = {
                                Switch(
                                    checked = settings.showNextCode,
                                    onCheckedChange = onSetShowNextCode,
                                )
                            },
                        )
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = stringResource(R.string.settings_clipboard_timeout),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15 to "15s", 30 to "30s", 60 to "60s", 0 to "Off").forEach { (sec, label) ->
                                    FilterChip(
                                        selected = settings.clipboardTimeoutSeconds == sec,
                                        onClick = { onSetClipboardTimeout(sec) },
                                        label = { Text(label) },
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Sort order",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val sortModes = SortMode.entries
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                sortModes.forEachIndexed { idx, mode ->
                                    SegmentedButton(
                                        selected = settings.sortMode == mode,
                                        onClick = { onSetSortMode(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, sortModes.size),
                                    ) {
                                        Text(if (mode == SortMode.CUSTOM) "Custom" else "Issuer A–Z")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "backup", contentType = "section") {
                SectionHeader(stringResource(R.string.settings_backup))
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column {
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_import_accounts)) },
                            supportingContent = { Text(stringResource(R.string.settings_import_accounts_sub)) },
                            modifier = Modifier.clickable(onClick = onImportAccounts),
                        )
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_export_backup)) },
                            supportingContent = { Text(stringResource(R.string.settings_export_backup_sub)) },
                            modifier = Modifier.clickable(onClick = onExportBackup),
                        )
                        ListItem(
                            colors = cardListItemColors,
                            headlineContent = { Text(stringResource(R.string.settings_import_backup)) },
                            supportingContent = { Text(stringResource(R.string.settings_import_backup_sub)) },
                            modifier = Modifier.clickable(onClick = onImportBackup),
                        )
                    }
                }
            }

            item(key = "quanta_lab", contentType = "footer") {
                Text(
                    text = stringResource(R.string.settings_about_quanta),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    )
}
