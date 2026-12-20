package com.ironkey.app

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ironkey.app.data.prefs.SettingsRepository
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.data.repository.AccountRepository
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Captures real emulator screenshots using DEMO DATA ONLY (fake issuers and fake secrets)
 * across Light, Dark, AMOLED modes and multiple theme color palettes.
 */
@RunWith(AndroidJUnit4::class)
class DemoScreenshotsTest : KoinComponent {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val repository: AccountRepository by inject()
    private val settingsRepository: SettingsRepository by inject()

    @Test
    fun captureDemoScreens() {
        runBlocking {
            settingsRepository.setThemeMode(ThemeMode.LIGHT)
            settingsRepository.setThemeSeed("blue")
        }
        composeRule.waitForIdle()
        Thread.sleep(400)
        saveScreenshot("02-empty-state.png")

        // Seed DEMO accounts only (fake secrets)
        runBlocking {
            repository.addAccount(
                OtpAccount(
                    issuer = "Quanta Cloud",
                    label = "demo@quantalab.example",
                    secretBase32 = "JBSWY3DPEHPK3PXP",
                    type = OtpType.TOTP,
                    algorithm = OtpAlgorithm.SHA1,
                    digits = 6,
                    periodSeconds = 30,
                    group = "Work",
                    pinned = true,
                ),
            )
            repository.addAccount(
                OtpAccount(
                    issuer = "OpenSource Git",
                    label = "maintainer@example.org",
                    secretBase32 = "MZXW6YTBOI",
                    type = OtpType.TOTP,
                    algorithm = OtpAlgorithm.SHA256,
                    digits = 6,
                    periodSeconds = 30,
                    group = "Dev",
                ),
            )
            repository.addAccount(
                OtpAccount(
                    issuer = "Vault Mail",
                    label = "alex@example.net",
                    secretBase32 = "JBSWY3DPEHPK3PXP",
                    type = OtpType.TOTP,
                    algorithm = OtpAlgorithm.SHA1,
                    digits = 6,
                    periodSeconds = 30,
                    group = "Personal",
                ),
            )
        }

        composeRule.waitForIdle()
        Thread.sleep(500)
        saveScreenshot("03-accounts-list.png")

        // Open Add menu
        composeRule.onNodeWithContentDescription("Add account").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)
        saveScreenshot("05-add-menu.png")

        // Close Add menu
        composeRule.onNodeWithContentDescription("Close menu").performClick()
        composeRule.waitForIdle()

        // Settings Light (Ocean/Blue)
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.waitForIdle()
        Thread.sleep(400)
        saveScreenshot("04-settings.png")

        // Theme variations: Dark + Iris (violet), AMOLED + Jade, Light + Rose, Dark + Lagoon (teal)
        captureThemeVariant(ThemeMode.DARK, "violet", "06-accounts-dark-violet.png", "07-settings-dark-violet.png")
        captureThemeVariant(ThemeMode.AMOLED, "jade", "08-accounts-amoled-jade.png", "09-settings-amoled-jade.png")
        captureThemeVariant(ThemeMode.LIGHT, "rose", "10-accounts-light-rose.png", null)
        captureThemeVariant(ThemeMode.DARK, "teal", "11-accounts-dark-teal.png", null)
    }

    private fun captureThemeVariant(
        mode: ThemeMode,
        seed: String,
        accountsFile: String,
        settingsFile: String?,
    ) {
        runBlocking {
            settingsRepository.setThemeMode(mode)
            settingsRepository.setThemeSeed(seed)
        }
        composeRule.onNodeWithText("Accounts").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)
        saveScreenshot(accountsFile)

        if (settingsFile != null) {
            composeRule.onNodeWithText("Settings").performClick()
            composeRule.waitForIdle()
            Thread.sleep(500)
            saveScreenshot(settingsFile)
        }
    }

    private fun saveScreenshot(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, "image/png")
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOWNLOADS}/ironkey-screenshots",
            )
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
    }
}
