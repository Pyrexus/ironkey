package com.ironkey.app.ui

import com.ironkey.app.ui.screens.SettingsDestination

internal enum class AppDestination(val settingsDestination: SettingsDestination? = null) {
    ACCOUNTS,
    SETTINGS,
    APPEARANCE(SettingsDestination.APPEARANCE),
    IMPORT_EXPORT(SettingsDestination.IMPORT_EXPORT),
    ENCRYPTED_BACKUP(SettingsDestination.ENCRYPTED_BACKUP),
    SECURITY_PRIVACY(SettingsDestination.SECURITY_PRIVACY),
    ABOUT(SettingsDestination.ABOUT),
}
