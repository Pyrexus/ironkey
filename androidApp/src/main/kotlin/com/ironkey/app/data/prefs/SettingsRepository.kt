package com.ironkey.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ironkey_settings")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED,
}

enum class SortMode {
    CUSTOM,
    ISSUER,
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val themeSeed: String = "dynamic",
    val biometricLockEnabled: Boolean = false,
    val blockScreenshots: Boolean = true,
    val hideCodesUntilTapped: Boolean = false,
    val showNextCode: Boolean = false,
    val clipboardTimeoutSeconds: Int = 30,
    val sortMode: SortMode = SortMode.CUSTOM,
    val onboardingCompleted: Boolean = false,
)

class SettingsRepository(private val context: Context) {
    val settings: Flow<AppSettings> =
        context.dataStore.data.map { prefs ->
            AppSettings(
                themeMode =
                    prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                        ?: ThemeMode.SYSTEM,
                dynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: true,
                themeSeed = prefs[KEY_THEME_SEED] ?: "dynamic",
                biometricLockEnabled = prefs[KEY_BIOMETRIC_LOCK] ?: false,
                blockScreenshots = prefs[KEY_BLOCK_SCREENSHOTS] ?: true,
                hideCodesUntilTapped = prefs[KEY_HIDE_CODES] ?: false,
                showNextCode = prefs[KEY_NEXT_CODE] ?: false,
                clipboardTimeoutSeconds = prefs[KEY_CLIPBOARD_TIMEOUT] ?: 30,
                sortMode =
                    prefs[KEY_SORT_MODE]?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }
                        ?: SortMode.CUSTOM,
                onboardingCompleted = prefs[KEY_ONBOARDING] ?: false,
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeSeed(seed: String) {
        context.dataStore.edit {
            it[KEY_THEME_SEED] = seed
            it[KEY_DYNAMIC_COLOR] = seed == "dynamic"
        }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[KEY_BIOMETRIC_LOCK] = enabled }
    }

    suspend fun setBlockScreenshots(enabled: Boolean) {
        context.dataStore.edit { it[KEY_BLOCK_SCREENSHOTS] = enabled }
    }

    suspend fun setHideCodes(enabled: Boolean) {
        context.dataStore.edit { it[KEY_HIDE_CODES] = enabled }
    }

    suspend fun setShowNextCode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NEXT_CODE] = enabled }
    }

    suspend fun setClipboardTimeout(seconds: Int) {
        context.dataStore.edit { it[KEY_CLIPBOARD_TIMEOUT] = seconds }
    }

    suspend fun setSortMode(mode: SortMode) {
        context.dataStore.edit { it[KEY_SORT_MODE] = mode.name }
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { it[KEY_ONBOARDING] = true }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_THEME_SEED = stringPreferencesKey("theme_seed")
        val KEY_BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val KEY_BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots")
        val KEY_HIDE_CODES = booleanPreferencesKey("hide_codes")
        val KEY_NEXT_CODE = booleanPreferencesKey("show_next_code")
        val KEY_CLIPBOARD_TIMEOUT = intPreferencesKey("clipboard_timeout")
        val KEY_SORT_MODE = stringPreferencesKey("sort_mode")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_completed")
    }
}
