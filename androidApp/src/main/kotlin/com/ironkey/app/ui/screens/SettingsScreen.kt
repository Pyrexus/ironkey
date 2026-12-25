package com.ironkey.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ironkey.app.BuildConfig
import com.ironkey.app.R
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.ui.components.Accent
import com.ironkey.app.ui.components.ConnectedChoiceGroup
import com.ironkey.app.ui.components.IronKeyLogoMark
import com.ironkey.app.ui.components.SegmentedActionItem
import com.ironkey.app.ui.components.SegmentedColumn
import com.ironkey.app.ui.components.SegmentedSwitchItem
import com.ironkey.app.ui.components.ShapedBadge
import com.ironkey.app.ui.components.ShapedIcon
import com.ironkey.app.ui.components.segmentColors
import com.ironkey.app.ui.theme.ThemePaletteOption
import com.ironkey.app.ui.theme.ThemePaletteOptions
import com.ironkey.app.ui.theme.seededColorScheme
import com.ironkey.app.update.updateSettings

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
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = activeDestination != null) {
        onSelectDestination(null)
    }

    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = activeDestination,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        transitionSpec = {
            val direction = if (targetState != null) 1 else -1
            (slideInHorizontally(motion.defaultSpatialSpec()) { direction * it / 4 } +
                fadeIn(motion.defaultEffectsSpec())) togetherWith
                (slideOutHorizontally(motion.defaultSpatialSpec()) { -direction * it / 6 } +
                    fadeOut(motion.fastEffectsSpec()))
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsHub(
    settings: AppSettings,
    onOpen: (SettingsDestination) -> Unit,
) {
    val modeLabel = stringResource(settings.themeMode.labelRes())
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
                    accent = Accent.PRIMARY,
                    iconRes = R.drawable.ic_backup,
                    title = stringResource(R.string.settings_backup),
                    subtitle = stringResource(R.string.settings_backup_summary),
                ),
                HubEntry(
                    destination = SettingsDestination.IMPORT_EXPORT,
                    accent = Accent.TERTIARY,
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
                    accent = Accent.PRIMARY,
                    iconRes = R.drawable.ic_shield,
                    title = stringResource(R.string.settings_security),
                    subtitle = stringResource(R.string.settings_security_summary),
                ),
                HubEntry(
                    destination = SettingsDestination.APPEARANCE,
                    accent = Accent.TERTIARY,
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
                    accent = Accent.SECONDARY,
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
                style = MaterialTheme.typography.headlineMediumEmphasized,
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
                    SettingsSectionHeading(section.title)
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
    val accent: Accent,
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
    SegmentedColumn {
        entries.forEachIndexed { index, entry ->
            SegmentedActionItem(
                index = index,
                count = entries.size,
                title = entry.title,
                subtitle = entry.subtitle,
                iconRes = entry.iconRes,
                accent = entry.accent,
                onClick = { onOpen(entry.destination) },
            )
        }
    }
}

/** Settings detail page: collapsing flexible app bar over a list of groups. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubScreenFrame(
    title: String,
    onBack: () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsSectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp),
    )
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionHeading(title)
        SegmentedColumn(content = content)
    }
}

/** Segment holding a titled control such as a choice group. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SegmentedControlItem(
    index: Int,
    count: Int,
    title: String,
    iconRes: Int,
    accent: Accent = Accent.SECONDARY,
    control: @Composable () -> Unit,
) {
    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = segmentColors(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShapedIcon(iconRes = iconRes, accent = accent)
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            control()
        }
    }
}

@Composable
private fun EncryptedBackupSubScreen(
    onBack: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
) {
    SubScreenFrame(title = stringResource(R.string.settings_backup), onBack = onBack) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ShapedIcon(iconRes = R.drawable.ic_backup, size = 56.dp, accent = Accent.TERTIARY)
                    Text(
                        text = stringResource(R.string.settings_backup_info),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            SegmentedColumn {
                SegmentedActionItem(
                    index = 0,
                    count = 2,
                    title = stringResource(R.string.settings_export_backup),
                    subtitle = stringResource(R.string.settings_export_backup_sub),
                    iconRes = R.drawable.ic_upload,
                    onClick = onExportBackup,
                )
                SegmentedActionItem(
                    index = 1,
                    count = 2,
                    title = stringResource(R.string.settings_import_backup),
                    subtitle = stringResource(R.string.settings_import_backup_sub),
                    iconRes = R.drawable.ic_download,
                    onClick = onImportBackup,
                )
            }
        }
    }
}

private val ClipboardTimeouts = listOf(15, 30, 60, 0)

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
        item {
            SegmentedColumn {
                SegmentedSwitchItem(
                    index = 0,
                    count = 4,
                    title = stringResource(R.string.settings_biometric_lock),
                    subtitle = stringResource(R.string.settings_biometric_lock_sub),
                    iconRes = R.drawable.ic_fingerprint,
                    accent = Accent.PRIMARY,
                    checked = settings.biometricLockEnabled,
                    onCheckedChange = onSetBiometricLock,
                )
                SegmentedSwitchItem(
                    index = 1,
                    count = 4,
                    title = stringResource(R.string.settings_block_screenshots),
                    subtitle = stringResource(R.string.settings_block_screenshots_sub),
                    iconRes = R.drawable.ic_no_photography,
                    checked = settings.blockScreenshots,
                    onCheckedChange = onSetBlockScreenshots,
                )
                SegmentedSwitchItem(
                    index = 2,
                    count = 4,
                    title = stringResource(R.string.settings_hide_codes),
                    subtitle = stringResource(R.string.settings_hide_codes_sub),
                    iconRes = R.drawable.ic_visibility_off,
                    checked = settings.hideCodesUntilTapped,
                    onCheckedChange = onSetHideCodes,
                )
                SegmentedSwitchItem(
                    index = 3,
                    count = 4,
                    title = stringResource(R.string.settings_next_code),
                    subtitle = stringResource(R.string.settings_next_code_sub),
                    iconRes = R.drawable.ic_update,
                    accent = Accent.TERTIARY,
                    checked = settings.showNextCode,
                    onCheckedChange = onSetShowNextCode,
                )
            }
        }
        item {
            SegmentedControlItem(
                index = 0,
                count = 1,
                title = stringResource(R.string.settings_clipboard_timeout),
                iconRes = R.drawable.ic_timer,
                accent = Accent.TERTIARY,
            ) {
                ConnectedChoiceGroup(
                    options = ClipboardTimeouts,
                    selected = settings.clipboardTimeoutSeconds,
                    onSelect = onSetClipboardTimeout,
                    label = { seconds ->
                        if (seconds == 0) {
                            stringResource(R.string.clipboard_off)
                        } else {
                            stringResource(R.string.clipboard_seconds, seconds)
                        }
                    },
                    fillWidth = true,
                )
            }
        }
    }
}

@Composable
private fun AppearanceSubScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeSeed: (String) -> Unit,
    onSetSortMode: (SortMode) -> Unit,
) {
    val dynamicColorEnabled = settings.themeSeed == "dynamic"
    SubScreenFrame(title = stringResource(R.string.settings_appearance), onBack = onBack) {
        item { ThemePreviewCard() }
        item {
            SegmentedColumn {
                SegmentedControlItem(
                    index = 0,
                    count = 3,
                    title = stringResource(R.string.settings_theme),
                    iconRes = R.drawable.ic_contrast,
                    accent = Accent.PRIMARY,
                ) {
                    ConnectedChoiceGroup(
                        options = ThemeMode.entries,
                        selected = settings.themeMode,
                        onSelect = onSetThemeMode,
                        label = { mode -> stringResource(mode.labelRes()) },
                    )
                }
                SegmentedSwitchItem(
                    index = 1,
                    count = 3,
                    title = stringResource(R.string.settings_dynamic_color),
                    subtitle = stringResource(R.string.settings_dynamic_color_sub),
                    iconRes = R.drawable.ic_photo_library,
                    checked = dynamicColorEnabled,
                    onCheckedChange = onSetDynamicColor,
                )
                SegmentedControlItem(
                    index = 2,
                    count = 3,
                    title = stringResource(R.string.settings_theme_color),
                    iconRes = R.drawable.ic_palette,
                    accent = Accent.TERTIARY,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .selectableGroup()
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
        item {
            SegmentedControlItem(
                index = 0,
                count = 1,
                title = stringResource(R.string.settings_sort_order),
                iconRes = R.drawable.ic_sort,
            ) {
                ConnectedChoiceGroup(
                    options = SortMode.entries,
                    selected = settings.sortMode,
                    onSelect = onSetSortMode,
                    label = { mode ->
                        stringResource(
                            if (mode == SortMode.CUSTOM) {
                                R.string.settings_sort_custom
                            } else {
                                R.string.settings_sort_issuer
                            },
                        )
                    },
                    fillWidth = true,
                )
            }
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.AMOLED -> R.string.theme_amoled
}

/** Live sample of an account in the current palette. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemePreviewCard() {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IronKeyLogoMark(size = 52.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IronKey Vault",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "482 910",
                    style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text(
                    text = "24s",
                    style = MaterialTheme.typography.labelLargeEmphasized.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/** Swatch split into the palette's primary, secondary and tertiary accents. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PaletteSwatchItem(
    option: ThemePaletteOption,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = remember(option.seed) { seededColorScheme(dark = false, seed = option.seed) }
    val swatchSize by animateDpAsState(
        targetValue = if (selected) 56.dp else 48.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "swatchSize",
    )
    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(swatchSize)
                    .clip(if (selected) MaterialShapes.Cookie9Sided.toShape() else CircleShape)
                    .drawBehind {
                        val half = Size(size.width / 2f, size.height / 2f)
                        drawRect(palette.primary, size = Size(size.width, half.height))
                        drawRect(palette.secondaryContainer, topLeft = Offset(0f, half.height), size = half)
                        drawRect(palette.tertiary, topLeft = Offset(half.width, half.height), size = half)
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(26.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(option.labelRes),
            style = if (selected) {
                MaterialTheme.typography.labelSmallEmphasized
            } else {
                MaterialTheme.typography.labelSmall
            },
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
        item {
            SettingsSection(stringResource(R.string.settings_import_section_title)) {
                SegmentedActionItem(
                    index = 0,
                    count = 4,
                    title = stringResource(R.string.settings_import_qr),
                    subtitle = stringResource(R.string.settings_import_qr_sub),
                    iconRes = R.drawable.ic_qr_code_scanner,
                    accent = Accent.PRIMARY,
                    onClick = onImportQr,
                )
                SegmentedActionItem(
                    index = 1,
                    count = 4,
                    title = stringResource(R.string.settings_import_qr_image),
                    subtitle = stringResource(R.string.settings_import_qr_image_sub),
                    iconRes = R.drawable.ic_photo_library,
                    onClick = onImportQrImage,
                )
                SegmentedActionItem(
                    index = 2,
                    count = 4,
                    title = stringResource(R.string.settings_import_accounts),
                    subtitle = stringResource(R.string.settings_import_accounts_sub),
                    iconRes = R.drawable.ic_download,
                    onClick = onImportAccounts,
                )
                SegmentedActionItem(
                    index = 3,
                    count = 4,
                    title = stringResource(R.string.settings_import_paste),
                    subtitle = stringResource(R.string.settings_import_paste_sub),
                    iconRes = R.drawable.ic_link,
                    onClick = onPasteUri,
                )
            }
        }
        item {
            SettingsSection(stringResource(R.string.settings_export_section_title)) {
                SegmentedActionItem(
                    index = 0,
                    count = 1,
                    title = stringResource(R.string.settings_export_backup),
                    subtitle = stringResource(R.string.settings_export_backup_sub),
                    iconRes = R.drawable.ic_upload,
                    accent = Accent.TERTIARY,
                    onClick = onExportBackup,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutSubScreen(
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    SubScreenFrame(title = stringResource(R.string.settings_about), onBack = onBack) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShapedBadge(size = 112.dp) { IronKeyLogoMark(size = 60.dp) }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                    )
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                        Text(
                            text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
        updateSettings()
        item {
            SegmentedColumn {
                SegmentedActionItem(
                    index = 0,
                    count = 4,
                    title = stringResource(R.string.settings_offline_badge_title),
                    subtitle = stringResource(R.string.settings_offline_badge_body),
                    iconRes = R.drawable.ic_wifi_off,
                    accent = Accent.PRIMARY,
                )
                SegmentedActionItem(
                    index = 1,
                    count = 4,
                    title = stringResource(R.string.settings_about_security_title),
                    subtitle = stringResource(R.string.settings_about_security_body),
                    iconRes = R.drawable.ic_lock,
                )
                SegmentedActionItem(
                    index = 2,
                    count = 4,
                    title = stringResource(R.string.settings_about_license_title),
                    subtitle = stringResource(R.string.settings_about_license_body),
                    iconRes = R.drawable.ic_license,
                )
                SegmentedActionItem(
                    index = 3,
                    count = 4,
                    title = stringResource(R.string.settings_support_title),
                    subtitle = stringResource(R.string.settings_support_channel),
                    iconRes = R.drawable.ic_support_agent,
                    accent = Accent.TERTIARY,
                    onClick = { uriHandler.openUri("https://t.me/quanta_labs") },
                )
            }
        }
    }
}
