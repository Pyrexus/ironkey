package com.ironkey.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ironkey.app.BuildConfig
import com.ironkey.app.R
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.ui.components.IronKeyLogoMark
import com.ironkey.app.ui.theme.ThemePaletteOption
import com.ironkey.app.ui.theme.ThemePaletteOptions

@Composable
fun SettingsScreen(
    settings: AppSettings,
    activeDestination: SettingsDestination?,
    onSelectDestination: (SettingsDestination?) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeSeed: (String) -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onSetBlockScreenshots: (Boolean) -> Unit,
    onSetHideCodes: (Boolean) -> Unit,
    onSetShowNextCode: (Boolean) -> Unit,
    onSetClipboardTimeout: (Int) -> Unit,
    onSetSortMode: (SortMode) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onImportQr: () -> Unit,
    onImportQrImage: () -> Unit,
    onImportAccounts: () -> Unit,
    onPasteUri: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = activeDestination != null) {
        onSelectDestination(null)
    }

    AnimatedContent(
        targetState = activeDestination,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 6 } + fadeOut(tween(180)))
            }
        },
        label = "settingsNavigation",
    ) { destination ->
        when (destination) {
            null -> SettingsHub(
                settings = settings,
                onOpen = onSelectDestination,
            )
            SettingsDestination.ENCRYPTED_BACKUP -> EncryptedBackupSubScreen(
                onBack = { onSelectDestination(null) },
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup,
            )
            SettingsDestination.SECURITY_PRIVACY -> SecurityPrivacySubScreen(
                settings = settings,
                onBack = { onSelectDestination(null) },
                onSetBiometricLock = onSetBiometricLock,
                onSetBlockScreenshots = onSetBlockScreenshots,
                onSetHideCodes = onSetHideCodes,
                onSetShowNextCode = onSetShowNextCode,
                onSetClipboardTimeout = onSetClipboardTimeout,
            )
            SettingsDestination.APPEARANCE -> AppearanceSubScreen(
                settings = settings,
                onBack = { onSelectDestination(null) },
                onSetThemeMode = onSetThemeMode,
                onSetDynamicColor = onSetDynamicColor,
                onSetThemeSeed = onSetThemeSeed,
                onSetSortMode = onSetSortMode,
            )
            SettingsDestination.IMPORT_EXPORT -> ImportExportSubScreen(
                onBack = { onSelectDestination(null) },
                onImportQr = onImportQr,
                onImportQrImage = onImportQrImage,
                onImportAccounts = onImportAccounts,
                onPasteUri = onPasteUri,
                onExportBackup = onExportBackup,
            )
            SettingsDestination.ABOUT -> AboutSubScreen(
                onBack = { onSelectDestination(null) },
            )
        }
    }
}

@Composable
private fun SettingsHub(
    settings: AppSettings,
    onOpen: (SettingsDestination) -> Unit,
) {
    val modeLabel = stringResource(
        when (settings.themeMode) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
            ThemeMode.AMOLED -> R.string.theme_amoled
        },
    )
    val paletteLabel = if (settings.themeSeed == "dynamic") {
        stringResource(R.string.theme_dynamic)
    } else {
        val option = ThemePaletteOptions.find { it.seed == settings.themeSeed }
        stringResource(option?.labelRes ?: R.string.theme_blue)
    }

    val sections = listOf(
        HubSection(
            title = stringResource(R.string.settings_group_vault_data),
            entries = listOf(
                HubEntry(
                    destination = SettingsDestination.ENCRYPTED_BACKUP,
                    iconRes = R.drawable.ic_backup,
                    title = stringResource(R.string.settings_backup),
                    subtitle = stringResource(R.string.settings_backup_summary),
                ),
                HubEntry(
                    destination = SettingsDestination.IMPORT_EXPORT,
                    iconRes = R.drawable.ic_import_export,
                    title = stringResource(R.string.settings_import_export),
                    subtitle = stringResource(R.string.settings_import_export_summary),
                ),
            ),
        ),
        HubSection(
            title = stringResource(R.string.settings_group_preferences),
            entries = listOf(
                HubEntry(
                    destination = SettingsDestination.SECURITY_PRIVACY,
                    iconRes = R.drawable.ic_shield,
                    title = stringResource(R.string.settings_security),
                    subtitle = stringResource(R.string.settings_security_summary),
                ),
                HubEntry(
                    destination = SettingsDestination.APPEARANCE,
                    iconRes = R.drawable.ic_palette,
                    title = stringResource(R.string.settings_appearance),
                    subtitle = "$modeLabel · $paletteLabel",
                ),
            ),
        ),
        HubSection(
            title = stringResource(R.string.settings_group_app),
            entries = listOf(
                HubEntry(
                    destination = SettingsDestination.ABOUT,
                    iconRes = R.drawable.ic_info,
                    title = stringResource(R.string.settings_about),
                    subtitle = stringResource(R.string.settings_about_summary),
                ),
            ),
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    letterSpacing = (-0.7).sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(sections.size, key = { sections[it].title }) { index ->
                val section = sections[index]
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    SettingsHubGroup(
                        entries = section.entries,
                        onOpen = onOpen,
                    )
                }
            }
        }
    }
}

private data class HubEntry(
    val destination: SettingsDestination,
    val iconRes: Int,
    val title: String,
    val subtitle: String,
)

private data class HubSection(
    val title: String,
    val entries: List<HubEntry>,
)

@Composable
private fun SettingsHubGroup(
    entries: List<HubEntry>,
    onOpen: (SettingsDestination) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column {
            entries.forEachIndexed { index, entry ->
                SettingsHubRow(
                    entry = entry,
                    onClick = { onOpen(entry.destination) },
                )
                if (index < entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHubRow(
    entry: HubEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(entry.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubScreenFrame(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.navigate_back),
                    )
                }
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier.statusBarsPadding(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        content()
    }
}

@Composable
private fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        content()
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
    )
}

@Composable
private fun SettingsSectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
    )
}

@Composable
private fun SettingsIconBadge(iconRes: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    iconRes: Int,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
) {
    val interactionModifier = if (onClick == null) {
        Modifier
    } else {
        Modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(interactionModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingsIconBadge(iconRes)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showChevron) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = if (checked) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun EncryptedBackupSubScreen(
    onBack: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
) {
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)
    SubScreenFrame(title = stringResource(R.string.settings_backup), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_backup),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_info),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            item {
                SettingsGroupCard {
                    Column {
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_export_backup)) },
                            supportingContent = { Text(stringResource(R.string.settings_export_backup_sub)) },
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_backup),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            trailingContent = {
                                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
                            },
                            modifier = Modifier.clickable(onClick = onExportBackup),
                        )
                        GroupDivider()
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_import_backup)) },
                            supportingContent = { Text(stringResource(R.string.settings_import_backup_sub)) },
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_download),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            trailingContent = {
                                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
                            },
                            modifier = Modifier.clickable(onClick = onImportBackup),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityPrivacySubScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onSetBlockScreenshots: (Boolean) -> Unit,
    onSetHideCodes: (Boolean) -> Unit,
    onSetShowNextCode: (Boolean) -> Unit,
    onSetClipboardTimeout: (Int) -> Unit,
) {
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)
    SubScreenFrame(title = stringResource(R.string.settings_security), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_biometric_lock)) },
                            supportingContent = { Text(stringResource(R.string.settings_biometric_lock_sub)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.biometricLockEnabled,
                                    onCheckedChange = onSetBiometricLock,
                                )
                            },
                        )
                        GroupDivider()
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_block_screenshots)) },
                            supportingContent = { Text(stringResource(R.string.settings_block_screenshots_sub)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.blockScreenshots,
                                    onCheckedChange = onSetBlockScreenshots,
                                )
                            },
                        )
                        GroupDivider()
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_hide_codes)) },
                            supportingContent = { Text(stringResource(R.string.settings_hide_codes_sub)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.hideCodesUntilTapped,
                                    onCheckedChange = onSetHideCodes,
                                )
                            },
                        )
                        GroupDivider()
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_next_code)) },
                            supportingContent = { Text(stringResource(R.string.settings_next_code_sub)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.showNextCode,
                                    onCheckedChange = onSetShowNextCode,
                                )
                            },
                        )
                    }
                }
            }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_clipboard_timeout),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15 to "15s", 30 to "30s", 60 to "60s", 0 to "Off").forEach { (sec, label) ->
                                FilterChip(
                                    selected = settings.clipboardTimeoutSeconds == sec,
                                    onClick = { onSetClipboardTimeout(sec) },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppearanceSubScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeSeed: (String) -> Unit,
    onSetSortMode: (SortMode) -> Unit,
) {
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)
    val dynamicColorEnabled = settings.themeSeed == "dynamic"
    SubScreenFrame(title = stringResource(R.string.settings_appearance), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live accent preview card
            item {
                SettingsGroupCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IronKeyLogoMark(size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "IronKey Vault",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "482 910",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "24s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Theme mode & Dynamic color
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val modes = ThemeMode.entries
                        AppearanceChoiceGroup(
                            choices = modes.map { mode ->
                                val labelRes = when (mode) {
                                    ThemeMode.SYSTEM -> R.string.theme_system
                                    ThemeMode.LIGHT -> R.string.theme_light
                                    ThemeMode.DARK -> R.string.theme_dark
                                    ThemeMode.AMOLED -> R.string.theme_amoled
                                }
                                AppearanceChoice(
                                    label = stringResource(labelRes),
                                    selected = settings.themeMode == mode,
                                    onSelect = { onSetThemeMode(mode) },
                                )
                            },
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        GroupDivider()
                        ListItem(
                            colors = itemColors,
                            headlineContent = { Text(stringResource(R.string.settings_dynamic_color)) },
                            supportingContent = { Text(stringResource(R.string.settings_dynamic_color_sub)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.themeSeed == "dynamic",
                                    onCheckedChange = onSetDynamicColor,
                                )
                            },
                        )
                    }
                }
            }

            // Curated color palette grid
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme_color),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .alpha(if (dynamicColorEnabled) 0.4f else 1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ThemePaletteOptions.forEach { option ->
                                PaletteSwatchItem(
                                    option = option,
                                    selected = !dynamicColorEnabled && settings.themeSeed == option.seed,
                                    enabled = !dynamicColorEnabled,
                                    onClick = { onSetThemeSeed(option.seed) },
                                )
                            }
                        }
                    }
                }
            }

            // Sort order
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_sort_order),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val sortModes = SortMode.entries
                        AppearanceChoiceGroup(
                            choices = sortModes.map { mode ->
                                AppearanceChoice(
                                    label = stringResource(
                                        if (mode == SortMode.CUSTOM) {
                                            R.string.settings_sort_custom
                                        } else {
                                            R.string.settings_sort_issuer
                                        },
                                    ),
                                    selected = settings.sortMode == mode,
                                    onSelect = { onSetSortMode(mode) },
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

private data class AppearanceChoice(
    val label: String,
    val selected: Boolean,
    val onSelect: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppearanceChoiceGroup(
    choices: List<AppearanceChoice>,
) {
    ButtonGroup(
        modifier = Modifier.wrapContentWidth(Alignment.Start),
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState)
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        choices.forEach { choice ->
            toggleableItem(
                checked = choice.selected,
                label = choice.label,
                icon = if (choice.selected) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    null
                },
                onCheckedChange = { checked ->
                    if (checked) choice.onSelect()
                },
            )
        }
    }
}

@Composable
private fun PaletteSwatchItem(
    option: ThemePaletteOption,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(option.swatchPrimary)
                .then(
                    if (selected) {
                        Modifier.border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape,
                        )
                    } else {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            shape = CircleShape,
                        )
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier.size(22.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = option.swatchPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(option.labelRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ImportExportSubScreen(
    onBack: () -> Unit,
    onImportQr: () -> Unit,
    onImportQrImage: () -> Unit,
    onImportAccounts: () -> Unit,
    onPasteUri: () -> Unit,
    onExportBackup: () -> Unit,
) {
    SubScreenFrame(title = stringResource(R.string.settings_import_export), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionHeading(stringResource(R.string.settings_import_section_title))
                    SettingsGroupCard {
                        Column {
                            SettingsActionRow(
                                title = stringResource(R.string.settings_import_qr),
                                subtitle = stringResource(R.string.settings_import_qr_sub),
                                iconRes = R.drawable.ic_qr_code_scanner,
                                onClick = onImportQr,
                                showChevron = true,
                            )
                            GroupDivider()
                            SettingsActionRow(
                                title = stringResource(R.string.settings_import_qr_image),
                                subtitle = stringResource(R.string.settings_import_qr_image_sub),
                                iconRes = R.drawable.ic_photo_library,
                                onClick = onImportQrImage,
                                showChevron = true,
                            )
                            GroupDivider()
                            SettingsActionRow(
                                title = stringResource(R.string.settings_import_accounts),
                                subtitle = stringResource(R.string.settings_import_accounts_sub),
                                iconRes = R.drawable.ic_download,
                                onClick = onImportAccounts,
                                showChevron = true,
                            )
                            GroupDivider()
                            SettingsActionRow(
                                title = stringResource(R.string.settings_import_paste),
                                subtitle = stringResource(R.string.settings_import_paste_sub),
                                iconRes = R.drawable.ic_link,
                                onClick = onPasteUri,
                                showChevron = true,
                            )
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionHeading(stringResource(R.string.settings_export_section_title))
                    SettingsGroupCard {
                        SettingsActionRow(
                            title = stringResource(R.string.settings_export_backup),
                            subtitle = stringResource(R.string.settings_export_backup_sub),
                            iconRes = R.drawable.ic_backup,
                            onClick = onExportBackup,
                            showChevron = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutSubScreen(
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    SubScreenFrame(title = stringResource(R.string.settings_about), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SettingsGroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(88.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                IronKeyLogoMark(size = 56.dp)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsGroupCard {
                        SettingsActionRow(
                            title = stringResource(R.string.settings_offline_badge_title),
                            subtitle = stringResource(R.string.settings_offline_badge_body),
                            iconRes = R.drawable.ic_shield,
                        )
                    }
                    SettingsGroupCard {
                        SettingsActionRow(
                            title = stringResource(R.string.settings_about_security_title),
                            subtitle = stringResource(R.string.settings_about_security_body),
                            iconRes = R.drawable.ic_lock,
                        )
                    }
                    SettingsGroupCard {
                        SettingsActionRow(
                            title = stringResource(R.string.settings_about_license_title),
                            subtitle = stringResource(R.string.settings_about_license_body),
                            iconRes = R.drawable.ic_info,
                        )
                    }
                    SettingsGroupCard {
                        SettingsActionRow(
                            title = stringResource(R.string.settings_support_title),
                            subtitle = stringResource(R.string.settings_support_channel),
                            iconRes = R.drawable.ic_link,
                            onClick = { uriHandler.openUri("https://t.me/quanta_labs") },
                            showChevron = true,
                        )
                    }
                }
            }
        }
    }
}
