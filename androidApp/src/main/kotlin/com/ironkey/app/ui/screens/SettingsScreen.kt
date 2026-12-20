package com.ironkey.app.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ironkey.app.BuildConfig
import com.ironkey.app.R
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.ui.components.IronKeyLogoMark
import com.ironkey.app.ui.theme.ThemePaletteOption
import com.ironkey.app.ui.theme.ThemePaletteOptions

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    handleSystemBack: Boolean = true,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = handleSystemBack && activeDestination != null) {
        onSelectDestination(null)
    }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    AnimatedContent(
        targetState = activeDestination,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(spatialSpec) { it / 4 } + fadeIn(effectsSpec)) togetherWith
                    (slideOutHorizontally(spatialSpec) { -it / 6 } + fadeOut(effectsSpec))
            } else {
                (slideInHorizontally(spatialSpec) { -it / 4 } + fadeIn(effectsSpec)) togetherWith
                    (slideOutHorizontally(spatialSpec) { it / 6 } + fadeOut(effectsSpec))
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
    val paletteLabel = if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        stringResource(R.string.theme_dynamic)
    } else {
        val option = ThemePaletteOptions.find { it.seed == settings.themeSeed }
        stringResource(option?.labelRes ?: R.string.theme_blue)
    }

    val sections = listOf(
        HubSection(
            title = stringResource(R.string.settings_section_security),
            entries = listOf(
                HubEntry(
                    destination = SettingsDestination.SECURITY_PRIVACY,
                    iconRes = R.drawable.ic_shield,
                    title = stringResource(R.string.settings_security),
                    subtitle = stringResource(R.string.settings_security_summary),
                ),
            ),
        ),
        HubSection(
            title = stringResource(R.string.settings_section_personalization),
            entries = listOf(
                HubEntry(
                    destination = SettingsDestination.APPEARANCE,
                    iconRes = R.drawable.ic_palette,
                    title = stringResource(R.string.settings_appearance),
                    subtitle = modeLabel + " / " + paletteLabel,
                ),
            ),
        ),
        HubSection(
            title = stringResource(R.string.settings_section_data_backup),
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
            title = stringResource(R.string.settings_section_about),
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
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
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
                bottom = innerPadding.calculateBottomPadding() + 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            sections.forEach { section ->
                item(key = section.title, contentType = "settings-section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            section.entries.forEachIndexed { index, entry ->
                                SettingsHubCard(
                                    entry = entry,
                                    shape = hubEntryShape(index, section.entries.lastIndex),
                                    onClick = { onOpen(entry.destination) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class HubSection(
    val title: String,
    val entries: List<HubEntry>,
)

private data class HubEntry(
    val destination: SettingsDestination,
    val iconRes: Int,
    val title: String,
    val subtitle: String,
)

@Composable
private fun SettingsHubCard(
    entry: HubEntry,
    shape: Shape,
    onClick: () -> Unit,
) {
    SettingsActionRow(
        entry = SettingsActionEntry(
            iconRes = entry.iconRes,
            title = entry.title,
            summary = entry.subtitle,
            onClick = onClick,
        ),
        shape = shape,
    )
}

@Composable
private fun hubEntryShape(index: Int, lastIndex: Int): Shape {
    val outerCorners = MaterialTheme.shapes.large
    val innerCorners = MaterialTheme.shapes.small
    return RoundedCornerShape(
        topStart = if (index == 0) outerCorners.topStart else innerCorners.topStart,
        topEnd = if (index == 0) outerCorners.topEnd else innerCorners.topEnd,
        bottomEnd = if (index == lastIndex) outerCorners.bottomEnd else innerCorners.bottomEnd,
        bottomStart = if (index == lastIndex) outerCorners.bottomStart else innerCorners.bottomStart,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubScreenFrame(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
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
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            content()
        }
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
private fun EncryptedBackupSubScreen(
    onBack: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
) {
    SubScreenFrame(title = stringResource(R.string.settings_backup), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "backup-info", contentType = "information") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_backup),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_info),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            item(key = "backup-actions", contentType = "action-group") {
                SettingsActionGroup(
                    title = stringResource(R.string.settings_section_data_backup),
                    entries = listOf(
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_backup,
                            title = stringResource(R.string.settings_export_backup),
                            summary = stringResource(R.string.settings_export_backup_sub),
                            onClick = onExportBackup,
                        ),
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_download,
                            title = stringResource(R.string.settings_import_backup),
                            summary = stringResource(R.string.settings_import_backup_sub),
                            onClick = onImportBackup,
                        ),
                    ),
                )
            }
        }
    }
}
private data class SecurityToggleEntry(
    val iconRes: Int,
    val title: String,
    val summary: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SecurityToggleGroup(
    title: String,
    entries: List<SecurityToggleEntry>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            entries.forEachIndexed { index, entry ->
                ListItem(
                    checked = entry.checked,
                    onCheckedChange = entry.onCheckedChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) { role = Role.Switch },
                    leadingContent = {
                        Icon(
                            painter = painterResource(entry.iconRes),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = entry.checked,
                            onCheckedChange = null,
                        )
                    },
                    supportingContent = {
                        Text(
                            text = entry.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = entries.size),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    content = {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        thumbContent = {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.primaryContainer,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            checkedBorderColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.surface,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            uncheckedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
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
    SubScreenFrame(title = stringResource(R.string.settings_security), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "security-access", contentType = "toggle-group") {
                SecurityToggleGroup(
                    title = stringResource(R.string.settings_security_group_access),
                    entries = listOf(
                        SecurityToggleEntry(
                            iconRes = R.drawable.ic_lock,
                            title = stringResource(R.string.settings_biometric_lock),
                            summary = stringResource(R.string.settings_biometric_lock_sub),
                            checked = settings.biometricLockEnabled,
                            onCheckedChange = onSetBiometricLock,
                        ),
                        SecurityToggleEntry(
                            iconRes = R.drawable.ic_shield,
                            title = stringResource(R.string.settings_block_screenshots),
                            summary = stringResource(R.string.settings_block_screenshots_sub),
                            checked = settings.blockScreenshots,
                            onCheckedChange = onSetBlockScreenshots,
                        ),
                    ),
                )
            }
            item(key = "security-codes", contentType = "toggle-group") {
                SecurityToggleGroup(
                    title = stringResource(R.string.settings_security_group_codes),
                    entries = listOf(
                        SecurityToggleEntry(
                            iconRes = R.drawable.ic_visibility_off,
                            title = stringResource(R.string.settings_hide_codes),
                            summary = stringResource(R.string.settings_hide_codes_sub),
                            checked = settings.hideCodesUntilTapped,
                            onCheckedChange = onSetHideCodes,
                        ),
                        SecurityToggleEntry(
                            iconRes = R.drawable.ic_visibility,
                            title = stringResource(R.string.settings_next_code),
                            summary = stringResource(R.string.settings_next_code_sub),
                            checked = settings.showNextCode,
                            onCheckedChange = onSetShowNextCode,
                        ),
                    ),
                )
            }
            item(key = "security-clipboard", contentType = "settings-section") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_security_group_clipboard),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.settings_clipboard_timeout),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf(15 to "15s", 30 to "30s", 60 to "60s", 0 to "Off").forEach { (seconds, label) ->
                                FilterChip(
                                    selected = settings.clipboardTimeoutSeconds == seconds,
                                    onClick = { onSetClipboardTimeout(seconds) },
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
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
    val dynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    SubScreenFrame(title = stringResource(R.string.settings_appearance), onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "appearance-preview", contentType = "settings-section") {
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
                                fontWeight = FontWeight.SemiBold,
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
            item(key = "appearance-theme", contentType = "settings-section") {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val modeChoices = listOf(
                            ExpressiveChoice(ThemeMode.SYSTEM.name, stringResource(R.string.theme_system)),
                            ExpressiveChoice(ThemeMode.LIGHT.name, stringResource(R.string.theme_light)),
                            ExpressiveChoice(ThemeMode.DARK.name, stringResource(R.string.theme_dark)),
                            ExpressiveChoice(ThemeMode.AMOLED.name, stringResource(R.string.theme_amoled)),
                        )
                        ExpressiveChoiceGroup(
                            choices = modeChoices,
                            selectedKey = settings.themeMode.name,
                            onSelect = { selectedKey ->
                                onSetThemeMode(ThemeMode.valueOf(selectedKey))
                            },
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        GroupDivider()
                        ListItem(
                            checked = settings.dynamicColor && dynamicColorAvailable,
                            onCheckedChange = onSetDynamicColor,
                            enabled = dynamicColorAvailable,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) { role = Role.Switch },
                            colors = itemColors,
                            content = {
                                Text(
                                    text = stringResource(R.string.settings_dynamic_color),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = stringResource(R.string.settings_dynamic_color_sub),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            verticalAlignment = Alignment.CenterVertically,
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = settings.dynamicColor && dynamicColorAvailable,
                                    onCheckedChange = null,
                                )
                            },
                        )
                    }
                }
            }
            item(key = "appearance-palette", contentType = "settings-section") {
                AnimatedVisibility(
                    visible = !settings.dynamicColor || !dynamicColorAvailable,
                    enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                        expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                    exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                        shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                ) {
                    SettingsGroupCard {
                        Column(modifier = Modifier.padding(vertical = 16.dp)) {
                            Text(
                                text = stringResource(R.string.settings_theme_color),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                items(
                                    items = ThemePaletteOptions,
                                    key = { it.seed },
                                    contentType = { "theme-swatch" },
                                ) { option ->
                                    PaletteSwatchItem(
                                        option = option,
                                        selected = settings.themeSeed == option.seed,
                                        onClick = { onSetThemeSeed(option.seed) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item(key = "appearance-sort", contentType = "settings-section") {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_sort_order),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val sortChoices = listOf(
                            ExpressiveChoice(
                                key = SortMode.CUSTOM.name,
                                label = stringResource(R.string.settings_sort_custom),
                            ),
                            ExpressiveChoice(
                                key = SortMode.ISSUER.name,
                                label = stringResource(R.string.settings_sort_issuer),
                            ),
                        )
                        ExpressiveChoiceGroup(
                            choices = sortChoices,
                            selectedKey = settings.sortMode.name,
                            onSelect = { selectedKey ->
                                onSetSortMode(SortMode.valueOf(selectedKey))
                            },
                        )
                    }
                }
            }
        }
    }
}

private data class ExpressiveChoice(
    val key: String,
    val label: String,
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveChoiceGroup(
    choices: List<ExpressiveChoice>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        choices.forEachIndexed { index, choice ->
            val selected = selectedKey == choice.key
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                choices.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = selected,
                onCheckedChange = { if (it) onSelect(choice.key) },
                shapes = shapes,
                icon = {
                    if (selected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                        )
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = choice.label,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PaletteSwatchItem(
    option: ThemePaletteOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .widthIn(min = 64.dp)
            .heightIn(min = 76.dp)
            .semantics { this.selected = selected },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    )
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(option.swatchPrimary),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
            Text(
                text = stringResource(option.labelRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class SettingsActionEntry(
    val iconRes: Int,
    val title: String,
    val summary: String,
    val onClick: () -> Unit,
)

@Composable
private fun SettingsActionGroup(
    title: String,
    entries: List<SettingsActionEntry>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            entries.forEachIndexed { index, entry ->
                SettingsActionRow(
                    entry = entry,
                    shape = hubEntryShape(index, entries.lastIndex),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsActionRow(
    entry: SettingsActionEntry,
    shape: Shape,
) {
    Surface(
        onClick = entry.onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        ListItem(
            modifier = Modifier.fillMaxWidth(),
            leadingContent = {
                Icon(
                    painter = painterResource(entry.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            },
            trailingContent = {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
            supportingContent = {
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            verticalAlignment = Alignment.CenterVertically,
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            content = {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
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
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "import", contentType = "action-group") {
                SettingsActionGroup(
                    title = stringResource(R.string.settings_import_section),
                    entries = listOf(
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_qr_code_scanner,
                            title = stringResource(R.string.settings_import_qr),
                            summary = stringResource(R.string.settings_import_qr_sub),
                            onClick = onImportQr,
                        ),
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_photo_library,
                            title = stringResource(R.string.settings_import_qr_image),
                            summary = stringResource(R.string.settings_import_qr_image_sub),
                            onClick = onImportQrImage,
                        ),
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_download,
                            title = stringResource(R.string.settings_import_accounts),
                            summary = stringResource(R.string.settings_import_accounts_sub),
                            onClick = onImportAccounts,
                        ),
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_link,
                            title = stringResource(R.string.settings_import_paste),
                            summary = stringResource(R.string.settings_import_paste_sub),
                            onClick = onPasteUri,
                        ),
                    ),
                )
            }
            item(key = "export", contentType = "action-group") {
                SettingsActionGroup(
                    title = stringResource(R.string.settings_export_section),
                    entries = listOf(
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_backup,
                            title = stringResource(R.string.settings_export_backup),
                            summary = stringResource(R.string.settings_export_backup_sub),
                            onClick = onExportBackup,
                        ),
                    ),
                )
            }
        }
    }
}

private data class AboutPolicyEntry(
    val iconRes: Int,
    val title: String,
    val summary: String,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutPolicyRow(
    entry: AboutPolicyEntry,
    shape: Shape,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        ListItem(
            modifier = Modifier.fillMaxWidth(),
            leadingContent = {
                Icon(
                    painter = painterResource(entry.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            },
            supportingContent = {
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            verticalAlignment = Alignment.CenterVertically,
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            content = {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
        )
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
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "about-header", contentType = "banner") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IronKeyLogoMark(size = 64.dp)
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
            item(key = "about-principles", contentType = "policy-group") {
                val entries = listOf(
                    AboutPolicyEntry(
                        iconRes = R.drawable.ic_shield,
                        title = stringResource(R.string.settings_offline_badge_title),
                        summary = stringResource(R.string.settings_offline_badge_body),
                    ),
                    AboutPolicyEntry(
                        iconRes = R.drawable.ic_lock,
                        title = stringResource(R.string.settings_about_security_title),
                        summary = stringResource(R.string.settings_about_security_body),
                    ),
                    AboutPolicyEntry(
                        iconRes = R.drawable.ic_info,
                        title = stringResource(R.string.settings_about_license_title),
                        summary = stringResource(R.string.settings_about_license_body),
                    ),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_about_principles_section),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        entries.forEachIndexed { index, entry ->
                            AboutPolicyRow(
                                entry = entry,
                                shape = hubEntryShape(index, entries.lastIndex),
                            )
                        }
                    }
                }
            }
            item(key = "about-support", contentType = "action-group") {
                SettingsActionGroup(
                    title = stringResource(R.string.settings_support_section),
                    entries = listOf(
                        SettingsActionEntry(
                            iconRes = R.drawable.ic_link,
                            title = stringResource(R.string.settings_support_channel),
                            summary = stringResource(R.string.settings_support_channel_sub),
                            onClick = { uriHandler.openUri("https://t.me/Quanta_Labs") },
                        ),
                    ),
                )
            }
        }
    }
}
