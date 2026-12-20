package com.ironkey.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.data.prefs.SettingsRepository
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.data.repository.AccountRepository
import com.ironkey.app.security.ClipboardHelper
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpType
import com.ironkey.core.otp.OtpGenerator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountUiItem(
    val account: OtpAccount,
    val formattedCode: String,
    val rawCode: String,
    val nextFormattedCode: String?,
    val remainingSeconds: Int,
    val progress: Float,
    val isRevealed: Boolean,
)

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val isLocked: Boolean = false,
    val searchQuery: String = "",
    val selectedGroup: String = "",
    val groups: List<String> = emptyList(),
    val accounts: List<AccountUiItem> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val clipboardHelper: ClipboardHelper,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedGroup = MutableStateFlow("")
    private val revealedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val unlockedSession = MutableStateFlow(false)
    private val refreshVersion = MutableStateFlow(0L)
    private val isRefreshing = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _incomingImportUris = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val incomingImportUris = _incomingImportUris.asSharedFlow()

    private val tickerMillis = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(100L)
        }
    }

    private val debouncedQuery = searchQuery.debounce(150L)

    private val settingsFlow = settingsRepository.settings

    private val accountsFlow = combine(
        debouncedQuery,
        selectedGroup,
        settingsFlow,
        refreshVersion,
    ) { query, group, settings, _ ->
        Triple(query, group, settings.sortMode)
    }.flatMapLatest { (query, group, sortMode) ->
        accountRepository.observeAccounts(query, group, sortMode)
    }.onEach { isRefreshing.value = false }

    val uiState: StateFlow<MainUiState> = combine(
        settingsFlow,
        accountsFlow,
        accountRepository.observeGroups(),
        tickerMillis,
        combine(searchQuery, selectedGroup, revealedIds, unlockedSession, isRefreshing) { q, g, r, u, refreshing ->
            FilterSnapshot(q, g, r, u, refreshing)
        },
    ) { settings, accounts, groups, nowMillis, snap ->
        val epochSeconds = nowMillis / 1000L
        val items = accounts.map { acc ->
            val rawCode = OtpGenerator.generateForAccount(acc, epochSeconds)
            val nextCode = if (settings.showNextCode && acc.type == OtpType.TOTP) {
                OtpGenerator.formatCode(OtpGenerator.generateNextTotp(acc, epochSeconds))
            } else {
                null
            }
            val remaining = if (acc.type == OtpType.TOTP) {
                OtpGenerator.remainingSeconds(nowMillis, acc.periodSeconds)
            } else {
                0
            }
            val progress = if (acc.type == OtpType.TOTP) {
                OtpGenerator.progressFraction(nowMillis, acc.periodSeconds)
            } else {
                1f
            }
            AccountUiItem(
                account = acc,
                formattedCode = OtpGenerator.formatCode(rawCode),
                rawCode = rawCode,
                nextFormattedCode = nextCode,
                remainingSeconds = remaining,
                progress = progress,
                isRevealed = !settings.hideCodesUntilTapped || acc.id in snap.revealedIds,
            )
        }
        MainUiState(
            settings = settings,
            isLocked = settings.biometricLockEnabled && !snap.unlockedSession,
            searchQuery = snap.query,
            selectedGroup = snap.group,
            groups = groups,
            accounts = items,
            isLoading = false,
            isRefreshing = snap.isRefreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MainUiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onGroupSelected(group: String) {
        selectedGroup.value = group
    }

    fun onRefreshAccounts() {
        if (isRefreshing.value) return
        isRefreshing.value = true
        refreshVersion.update { it + 1L }
    }

    fun onUnlockSuccess() {
        unlockedSession.value = true
    }

    fun onCopyOrReveal(item: AccountUiItem, copiedMessage: String) {
        val settings = uiState.value.settings
        if (settings.hideCodesUntilTapped && !item.isRevealed) {
            revealedIds.update { it + item.account.id }
            return
        }
        val label = item.account.issuer.ifBlank { item.account.label }
        clipboardHelper.copyOtp(label, item.rawCode, settings.clipboardTimeoutSeconds)
        _events.tryEmit(copiedMessage)
    }

    fun onIncrementHotp(id: Long) {
        viewModelScope.launch {
            accountRepository.incrementHotp(id)
        }
    }

    fun onTogglePin(account: OtpAccount) {
        viewModelScope.launch {
            accountRepository.setPinned(account.id, !account.pinned)
        }
    }

    fun onAddAccount(account: OtpAccount) {
        viewModelScope.launch {
            runCatching { accountRepository.addAccount(account) }
                .onSuccess { _events.tryEmit("Added ${account.issuer.ifBlank { account.label }}") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to add account") }
        }
    }

    fun onIncomingDeepLinkUri(uri: String) {
        _incomingImportUris.tryEmit(uri)
    }

    fun onImportUri(uri: String) {
        viewModelScope.launch {
            runCatching { accountRepository.importUri(uri) }
                .onSuccess { count -> _events.tryEmit("Imported $count account(s)") }
                .onFailure { _events.tryEmit(it.message ?: "Invalid QR or otpauth link") }
        }
    }

    fun onImportAccounts(accounts: List<OtpAccount>) {
        viewModelScope.launch {
            runCatching { accountRepository.importAccounts(accounts) }
                .onSuccess { summary ->
                    _events.tryEmit(
                        "Imported " + summary.imported + " account(s), skipped " +
                            summary.skippedDuplicates + " duplicate(s)",
                    )
                }
                .onFailure { _events.tryEmit(it.message ?: "Import failed") }
        }
    }

    suspend fun duplicateImportKeys(accounts: List<OtpAccount>): Set<String> =
        accountRepository.duplicateIdentityKeys(accounts)

    fun onUpdateAccount(account: OtpAccount) {
        viewModelScope.launch {
            accountRepository.updateAccount(account)
        }
    }

    fun onDeleteAccount(id: Long) {
        viewModelScope.launch {
            accountRepository.deleteAccount(id)
        }
    }

    fun onSetThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onSetDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
            settingsRepository.setThemeSeed(if (enabled) "dynamic" else "blue")
        }
    }

    fun onSetThemeSeed(seed: String) {
        viewModelScope.launch { settingsRepository.setThemeSeed(seed) }
    }

    fun onSetBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBiometricLock(enabled)
            if (!enabled) unlockedSession.value = true
        }
    }

    fun onSetBlockScreenshots(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setBlockScreenshots(enabled) }
    }

    fun onSetHideCodes(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHideCodes(enabled)
            revealedIds.value = emptySet()
        }
    }

    fun onSetShowNextCode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowNextCode(enabled) }
    }

    fun onSetClipboardTimeout(seconds: Int) {
        viewModelScope.launch { settingsRepository.setClipboardTimeout(seconds) }
    }

    fun onSetSortMode(mode: SortMode) {
        viewModelScope.launch { settingsRepository.setSortMode(mode) }
    }

    fun onCompleteOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted() }
    }

    suspend fun exportBackup(password: CharArray): ByteArray =
        accountRepository.exportEncryptedBackup(password)

    fun importBackup(blob: ByteArray, password: CharArray) {
        viewModelScope.launch {
            runCatching { accountRepository.importEncryptedBackup(blob, password) }
                .onSuccess { count -> _events.tryEmit("Restored $count account(s)") }
                .onFailure { _events.tryEmit("Backup decryption failed: wrong password or corrupt file") }
        }
    }

    private data class FilterSnapshot(
        val query: String,
        val group: String,
        val revealedIds: Set<Long>,
        val unlockedSession: Boolean,
        val isRefreshing: Boolean,
    )
}
