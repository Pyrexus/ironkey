package com.ironkey.app.ui

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Scrim
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.ironkey.app.R
import com.ironkey.app.ui.components.AccountActionsSheet
import com.ironkey.app.ui.components.AccountsActionMenu
import com.ironkey.app.ui.components.BackupPasswordDialog
import com.ironkey.app.ui.components.DeleteConfirmDialog
import com.ironkey.app.ui.components.EditAccountDialog
import com.ironkey.app.ui.components.GlidingNavPill
import com.ironkey.app.ui.components.ImportAccountsDialog
import com.ironkey.app.ui.components.ManualEntryDialog
import com.ironkey.app.ui.components.PasteUriDialog
import com.ironkey.app.ui.components.SplashLogoTransitionOverlay
import com.ironkey.app.ui.screens.AccountsScreen
import com.ironkey.app.ui.screens.LockScreen
import com.ironkey.app.ui.screens.QrScanOutcome
import com.ironkey.app.ui.screens.QrScannerScreen
import com.ironkey.app.ui.screens.SettingsScreen
import com.ironkey.app.ui.screens.decodeQrFromBitmap
import com.ironkey.app.ui.theme.IronKeyTheme
import com.ironkey.core.migration.AuthenticatorImportParser
import com.ironkey.core.migration.GoogleAuthMigrationParser
import com.ironkey.core.model.OtpAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

private val backStackSaver = listSaver<List<AppDestination>, String>(
    save = { stack -> stack.map { it.name } },
    restore = { names -> names.map(AppDestination::valueOf) },
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IronKeyApp(
    onRequestBiometricUnlock: () -> Unit,
    viewModel: MainViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var backStack by rememberSaveable(stateSaver = backStackSaver) {
        mutableStateOf(listOf(AppDestination.ACCOUNTS))
    }
    val currentDestination = backStack.last()
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var showScanner by rememberSaveable { mutableStateOf(false) }
    var showManualDialog by rememberSaveable { mutableStateOf(false) }
    var showPasteDialog by rememberSaveable { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<OtpAccount?>(null) }
    var editTarget by remember { mutableStateOf<OtpAccount?>(null) }
    var deleteTarget by remember { mutableStateOf<OtpAccount?>(null) }

    var pendingExportPassword by remember { mutableStateOf<CharArray?>(null) }
    var showExportPasswordDialog by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showImportPreview by remember { mutableStateOf(false) }
    var importCandidates by remember { mutableStateOf<List<OtpAccount>>(emptyList()) }
    var importDuplicateKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    var pendingScannedAccounts by remember { mutableStateOf<List<OtpAccount>?>(null) }
    var migrationParts by remember { mutableStateOf<Map<Int, List<OtpAccount>>>(emptyMap()) }
    var migrationBatchSize by remember { mutableIntStateOf(0) }
    var migrationBatchId by remember { mutableLongStateOf(0L) }
    var migrationProgress by remember { mutableStateOf<String?>(null) }

    var splashCompleted by rememberSaveable { mutableStateOf(false) }
    var headerLogoBounds by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(currentDestination, state.isLocked, showScanner) {
        if (currentDestination != AppDestination.ACCOUNTS || state.isLocked || showScanner) {
            fabMenuExpanded = false
        }
    }

    fun stageAccounts(accounts: List<OtpAccount>) {
        scope.launch {
            runCatching { viewModel.duplicateImportKeys(accounts) }
                .onSuccess { duplicates ->
                    importCandidates = accounts
                    importDuplicateKeys = duplicates
                    showImportPreview = true
                }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Unable to prepare import") }
        }
    }

    fun stageImportText(contents: String) {
        runCatching { AuthenticatorImportParser.parse(contents) }
            .onSuccess(::stageAccounts)
            .onFailure { error ->
                scope.launch { snackbarHostState.showSnackbar(error.message ?: "Unsupported import file") }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.incomingImportUris.collect { rawUri ->
            stageImportText(rawUri)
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
                    stageImportText(qrText)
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

    val accountImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val contents = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (contents != null) {
                    stageImportText(contents)
                } else {
                    snackbarHostState.showSnackbar("Unable to read import file")
                }
            }
        }
    }

    val launchGalleryPicker: () -> Unit = {
        imagePicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val launchFileImport: () -> Unit = {
        accountImportLauncher.launch(
            arrayOf("application/json", "text/*", "application/octet-stream"),
        )
    }

    IronKeyTheme(
        themeMode = state.settings.themeMode,
        dynamicColor = state.settings.dynamicColor,
        themeSeed = state.settings.themeSeed,
    ) {
        val fabScrimAlpha by animateFloatAsState(
            targetValue = if (fabMenuExpanded) 0.32f else 0f,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "fabMenuScrimAlpha",
        )
        BackHandler(
            enabled = currentDestination == AppDestination.ACCOUNTS &&
                !state.isLocked && !showScanner && fabMenuExpanded,
        ) {
            fabMenuExpanded = false
        }
        val reduceMotion = remember {
            runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLocked -> {
                    LockScreen(onUnlockClick = onRequestBiometricUnlock)
                }
                showScanner -> {
                    QrScannerScreen(
                        onQrDetected = { raw ->
                            if (raw.startsWith("otpauth-migration://", ignoreCase = true)) {
                                var outcome = QrScanOutcome.IGNORED
                                runCatching { GoogleAuthMigrationParser.parseBatch(raw) }
                                    .onSuccess { batch ->
                                        if (migrationBatchSize != batch.batchSize ||
                                            migrationBatchId != batch.batchId
                                        ) {
                                            migrationParts = emptyMap()
                                        }
                                        migrationBatchSize = batch.batchSize
                                        migrationBatchId = batch.batchId
                                        val updated = migrationParts + (batch.batchIndex to batch.accounts)
                                        migrationParts = updated
                                        val totalAccounts = updated.values.sumOf { it.size }
                                        migrationProgress = "Google Authenticator · ${updated.size} of " +
                                            "${batch.batchSize} QR · $totalAccounts account(s)"
                                        if (updated.size >= batch.batchSize) {
                                            pendingScannedAccounts = updated.toSortedMap().values.flatten()
                                            outcome = QrScanOutcome.COMPLETED
                                        } else {
                                            outcome = QrScanOutcome.CONTINUE_BATCH
                                        }
                                    }
                                    .onFailure { error ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                error.message ?: "Invalid migration QR",
                                            )
                                        }
                                    }
                                outcome
                            } else {
                                var outcome = QrScanOutcome.IGNORED
                                runCatching { AuthenticatorImportParser.parse(raw) }
                                    .onSuccess { accounts ->
                                        pendingScannedAccounts = accounts
                                        outcome = QrScanOutcome.COMPLETED
                                    }
                                    .onFailure { error ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                error.message ?: "Unsupported QR code",
                                            )
                                        }
                                    }
                                outcome
                            }
                        },
                        onSuccessAnimationFinished = {
                            val accounts = pendingScannedAccounts
                            pendingScannedAccounts = null
                            showScanner = false
                            migrationParts = emptyMap()
                            migrationBatchSize = 0
                            migrationProgress = null
                            if (!accounts.isNullOrEmpty()) {
                                stageAccounts(accounts)
                            }
                        },
                        onPickImage = launchGalleryPicker,
                        onBack = {
                            showScanner = false
                            pendingScannedAccounts = null
                            migrationParts = emptyMap()
                            migrationBatchSize = 0
                            migrationProgress = null
                        },
                        progressText = migrationProgress,
                    )
                }
                else -> {
                    val showNavPill = currentDestination.settingsDestination == null

                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        floatingActionButton = {
                            if (currentDestination == AppDestination.ACCOUNTS) {
                                AccountsActionMenu(
                                    expanded = fabMenuExpanded,
                                    onExpandedChange = { fabMenuExpanded = it },
                                    onScanQr = { showScanner = true },
                                    onPickImage = launchGalleryPicker,
                                    onPasteUri = { showPasteDialog = true },
                                    onManualEntry = { showManualDialog = true },
                                    onImportAccounts = launchFileImport,
                                    modifier = Modifier
                                        .navigationBarsPadding()
                                        .padding(bottom = 78.dp),
                                )
                            }
                        },
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .padding(bottom = if (showNavPill) 76.dp else 12.dp),
                            )
                        },
                    ) { hostPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(hostPadding),
                        ) {
                            NavDisplay(
                                backStack = backStack,
                                onBack = {
                                    if (backStack.size > 1) backStack = backStack.dropLast(1)
                                },
                                modifier = Modifier.fillMaxSize(),
                            ) { destination ->
                                NavEntry(destination) { route ->
                                    when (route) {
                                        AppDestination.ACCOUNTS -> {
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
                                                onPickImage = launchGalleryPicker,
                                                onPasteUri = { showPasteDialog = true },
                                                onManualEntry = { showManualDialog = true },
                                                onImportAccounts = launchFileImport,
                                                onRefresh = viewModel::onRefreshAccounts,
                                                hideLogoForSplash = !splashCompleted && !reduceMotion,
                                                onLogoPositioned = { rect ->
                                                    if (rect.width > 0f) headerLogoBounds = rect
                                                },
                                            )
                                        }
                                        else -> {
                                            SettingsScreen(
                                                settings = state.settings,
                                                activeDestination = route.settingsDestination,
                                                handleSystemBack = false,
                                                onSelectDestination = { selected ->
                                                    if (backStack.last() != route) return@SettingsScreen
                                                    backStack = if (selected == null) {
                                                        backStack.dropLast(1).ifEmpty {
                                                            listOf(AppDestination.ACCOUNTS)
                                                        }
                                                    } else {
                                                        backStack + AppDestination.entries.first {
                                                            it.settingsDestination == selected
                                                        }
                                                    }
                                                },
                                                onSetThemeMode = viewModel::onSetThemeMode,
                                                onSetDynamicColor = viewModel::onSetDynamicColor,
                                                onSetThemeSeed = viewModel::onSetThemeSeed,
                                                onSetBiometricLock = viewModel::onSetBiometricLock,
                                                onSetBlockScreenshots = viewModel::onSetBlockScreenshots,
                                                onSetHideCodes = viewModel::onSetHideCodes,
                                                onSetShowNextCode = viewModel::onSetShowNextCode,
                                                onSetClipboardTimeout = viewModel::onSetClipboardTimeout,
                                                onSetSortMode = viewModel::onSetSortMode,
                                                onExportBackup = { showExportPasswordDialog = true },
                                                onImportBackup = { openBackupLauncher.launch(arrayOf("*/*")) },
                                                onImportQr = { showScanner = true },
                                                onImportQrImage = launchGalleryPicker,
                                                onImportAccounts = launchFileImport,
                                                onPasteUri = { showPasteDialog = true },
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = showNavPill,
                                enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                    slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 },
                                exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                    slideOutVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 2 },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 12.dp),
                            ) {
                                GlidingNavPill(
                                    selectedPage = if (currentDestination == AppDestination.ACCOUNTS) 0 else 1,
                                    onSelectTab = { targetPage ->
                                        backStack = if (targetPage == 0) {
                                            listOf(AppDestination.ACCOUNTS)
                                        } else {
                                            listOf(AppDestination.ACCOUNTS, AppDestination.SETTINGS)
                                        }
                                    },
                                )
                            }

                            if (fabMenuExpanded || fabScrimAlpha > 0f) {
                                Scrim(
                                    contentDescription = stringResource(R.string.close_menu),
                                    modifier = Modifier.fillMaxSize(),
                                    onClick = { fabMenuExpanded = false },
                                    alpha = { fabScrimAlpha },
                                    color = MaterialTheme.colorScheme.scrim,
                                )
                            }
                        }
                    }

                    if (!splashCompleted) {
                        SplashLogoTransitionOverlay(
                            targetBoundsInRoot = headerLogoBounds,
                            reduceMotion = reduceMotion,
                            onFinished = { splashCompleted = true },
                        )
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
                        stageImportText(uri)
                    },
                )
            }

            if (showImportPreview) {
                ImportAccountsDialog(
                    accounts = importCandidates,
                    duplicateKeys = importDuplicateKeys,
                    onDismiss = { showImportPreview = false },
                    onImport = { selected ->
                        showImportPreview = false
                        viewModel.onImportAccounts(selected)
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
