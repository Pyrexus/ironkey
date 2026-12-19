package com.ironkey.app.ui

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ironkey.app.R
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.ui.components.AccountActionsSheet
import com.ironkey.app.ui.components.BackupPasswordDialog
import com.ironkey.app.ui.components.DeleteConfirmDialog
import com.ironkey.app.ui.components.EditAccountDialog
import com.ironkey.app.ui.components.ManualEntryDialog
import com.ironkey.app.ui.components.PasteUriDialog
import com.ironkey.app.ui.screens.AccountsScreen
import com.ironkey.app.ui.screens.LockScreen
import com.ironkey.app.ui.screens.OnboardingScreen
import com.ironkey.app.ui.screens.QrScannerScreen
import com.ironkey.app.ui.screens.SettingsScreen
import com.ironkey.app.ui.screens.decodeQrFromBitmap
import com.ironkey.app.ui.theme.IronKeyTheme
import com.ironkey.core.model.OtpAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

private enum class TopTab {
    ACCOUNTS,
    SETTINGS,
}

@Composable
fun IronKeyApp(
    onRequestBiometricUnlock: () -> Unit,
    viewModel: MainViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(TopTab.ACCOUNTS) }
    var showScanner by rememberSaveable { mutableStateOf(false) }
    var showManualDialog by rememberSaveable { mutableStateOf(false) }
    var showPasteDialog by rememberSaveable { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<OtpAccount?>(null) }
    var editTarget by remember { mutableStateOf<OtpAccount?>(null) }
    var deleteTarget by remember { mutableStateOf<OtpAccount?>(null) }

    var pendingExportPassword by remember { mutableStateOf<CharArray?>(null) }
    var showExportPasswordDialog by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val qrText = withContext(Dispatchers.IO) {
                    runCatching {
                        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val src = ImageDecoder.createSource(context.contentResolver, uri)
                            ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                                decoder.isMutableRequired = true
                                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                            }
                        } else {
                            @Suppress("DEPRECATION")
                            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                        }
                        decodeQrFromBitmap(bitmap)
                    }.getOrNull()
                }
                if (qrText != null) {
                    showScanner = false
                    viewModel.onImportUri(qrText)
                } else {
                    snackbarHostState.showSnackbar("No QR code found in selected image")
                }
            }
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        val password = pendingExportPassword
        pendingExportPassword = null
        if (uri != null && password != null) {
            scope.launch {
                runCatching {
                    val bytes = viewModel.exportBackup(password)
                    password.fill('\u0000')
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("Encrypted backup exported")
                }.onFailure {
                    snackbarHostState.showSnackbar(it.message ?: "Export failed")
                }
            }
        } else {
            password?.fill('\u0000')
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
        }
    }

    IronKeyTheme(
        themeMode = state.settings.themeMode,
        dynamicColor = state.settings.dynamicColor,
    ) {
        val reduceMotion = remember {
            runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }
        val reveal = remember { Animatable(if (reduceMotion) 1f else 0.94f) }
        LaunchedEffect(reduceMotion) {
            if (!reduceMotion) {
                reveal.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = reveal.value
                    scaleX = s
                    scaleY = s
                    alpha = ((s - 0.94f) / 0.06f).coerceIn(0f, 1f)
                },
        ) {
            when {
            state.isLocked -> {
                LockScreen(onUnlockClick = onRequestBiometricUnlock)
            }
            !state.settings.onboardingCompleted -> {
                OnboardingScreen(onFinish = viewModel::onCompleteOnboarding)
            }
            showScanner -> {
                QrScannerScreen(
                    onQrDetected = { raw ->
                        showScanner = false
                        viewModel.onImportUri(raw)
                    },
                    onPickImage = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onBack = { showScanner = false },
                )
            }
            else -> {
                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        item(
                            selected = currentTab == TopTab.ACCOUNTS,
                            onClick = { currentTab = TopTab.ACCOUNTS },
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_shield),
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_accounts)) },
                        )
                        item(
                            selected = currentTab == TopTab.SETTINGS,
                            onClick = { currentTab = TopTab.SETTINGS },
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_settings),
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_settings)) },
                        )
                    },
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                    ) { hostPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(hostPadding),
                        ) {
                            when (currentTab) {
                                TopTab.ACCOUNTS -> {
                                    val copiedMsg = if (state.settings.clipboardTimeoutSeconds > 0) {
                                        stringResource(
                                            R.string.copied_code,
                                            state.settings.clipboardTimeoutSeconds,
                                        )
                                    } else {
                                        stringResource(R.string.copied_code_no_clear)
                                    }
                                    AccountsScreen(
                                        state = state,
                                        onSearchChange = viewModel::onSearchQueryChange,
                                        onGroupSelect = viewModel::onGroupSelected,
                                        onTapAccount = { item ->
                                            viewModel.onCopyOrReveal(item, copiedMsg)
                                        },
                                        onLongPressAccount = { item ->
                                            actionTarget = item.account
                                        },
                                        onIncrementHotp = viewModel::onIncrementHotp,
                                        onScanQr = { showScanner = true },
                                        onPickImage = {
                                            imagePicker.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                                ),
                                            )
                                        },
                                        onPasteUri = { showPasteDialog = true },
                                        onManualEntry = { showManualDialog = true },
                                    )
                                }
                                TopTab.SETTINGS -> {
                                    SettingsScreen(
                                        settings = state.settings,
                                        onSetThemeMode = viewModel::onSetThemeMode,
                                        onSetDynamicColor = viewModel::onSetDynamicColor,
                                        onSetBiometricLock = viewModel::onSetBiometricLock,
                                        onSetHideCodes = viewModel::onSetHideCodes,
                                        onSetShowNextCode = viewModel::onSetShowNextCode,
                                        onSetClipboardTimeout = viewModel::onSetClipboardTimeout,
                                        onSetSortMode = viewModel::onSetSortMode,
                                        onExportBackup = { showExportPasswordDialog = true },
                                        onImportBackup = {
                                            openBackupLauncher.launch(arrayOf("*/*"))
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showManualDialog) {
            ManualEntryDialog(
                onDismiss = { showManualDialog = false },
                onConfirm = { account ->
                    showManualDialog = false
                    viewModel.onAddAccount(account)
                },
            )
        }

        if (showPasteDialog) {
            PasteUriDialog(
                onDismiss = { showPasteDialog = false },
                onConfirm = { uri ->
                    showPasteDialog = false
                    viewModel.onImportUri(uri)
                },
            )
        }

        actionTarget?.let { target ->
            AccountActionsSheet(
                account = target,
                onDismiss = { actionTarget = null },
                onTogglePin = { viewModel.onTogglePin(target) },
                onEdit = { editTarget = target },
                onDelete = { deleteTarget = target },
            )
        }

        editTarget?.let { target ->
            EditAccountDialog(
                account = target,
                onDismiss = { editTarget = null },
                onConfirm = { updated ->
                    editTarget = null
                    viewModel.onUpdateAccount(updated)
                },
            )
        }

        deleteTarget?.let { target ->
            DeleteConfirmDialog(
                account = target,
                onDismiss = { deleteTarget = null },
                onConfirm = {
                    deleteTarget = null
                    viewModel.onDeleteAccount(target.id)
                },
            )
        }

        if (showExportPasswordDialog) {
            BackupPasswordDialog(
                title = stringResource(R.string.settings_export_backup),
                onDismiss = { showExportPasswordDialog = false },
                onConfirm = { password ->
                    showExportPasswordDialog = false
                    pendingExportPassword = password
                    createBackupLauncher.launch("ironkey-backup.ironkey")
                },
            )
        }

        pendingImportUri?.let { uri ->
            BackupPasswordDialog(
                title = stringResource(R.string.settings_import_backup),
                onDismiss = { pendingImportUri = null },
                onConfirm = { password ->
                    pendingImportUri = null
                    scope.launch {
                        val bytes = withContext(Dispatchers.IO) {
                            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        }
                        if (bytes != null) {
                            viewModel.importBackup(bytes, password)
                        } else {
                            snackbarHostState.showSnackbar("Unable to read backup file")
                        }
                    }
                },
            )
        }
        }
    }
}

@Preview(name = "Phone Light", device = Devices.PHONE, showBackground = true)
@Preview(name = "Phone Dark", device = Devices.PHONE, showBackground = true)
@Preview(name = "Large Font", device = Devices.PHONE, fontScale = 1.6f, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Composable
private fun AccountsScreenPreview() {
    val sample = listOf(
        AccountUiItem(
            account = OtpAccount(
                id = 1L,
                issuer = "GitHub",
                label = "octocat@github.com",
                secretBase32 = "JBSWY3DPEHPK3PXP",
                group = "Dev",
                pinned = true,
            ),
            formattedCode = "482 910",
            rawCode = "482910",
            nextFormattedCode = "105 339",
            remainingSeconds = 18,
            progress = 0.6f,
            isRevealed = true,
        ),
    )
    IronKeyTheme(themeMode = ThemeMode.LIGHT, dynamicColor = false) {
        AccountsScreen(
            state = MainUiState(
                accounts = sample,
                groups = listOf("Dev", "Work"),
                isLoading = false,
            ),
            onSearchChange = {},
            onGroupSelect = {},
            onTapAccount = {},
            onLongPressAccount = {},
            onIncrementHotp = {},
            onScanQr = {},
            onPickImage = {},
            onPasteUri = {},
            onManualEntry = {},
        )
    }
}
