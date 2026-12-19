package com.ironkey.app

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ironkey.app.data.repository.AccountRepository
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Captures real emulator screenshots using DEMO DATA ONLY (fake issuers and fake secrets).
 */
@RunWith(AndroidJUnit4::class)
class DemoScreenshotsTest : KoinComponent {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val repository: AccountRepository by inject()

    @Test
    fun captureDemoScreens() {
        composeRule.waitForIdle()
        saveScreenshot("01-onboarding.png")

        // Advance onboarding
        if (composeRule.onAllNodesWithText("Next").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Next").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Get started").performClick()
            composeRule.waitForIdle()
        }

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
        }

        composeRule.waitForIdle()
        Thread.sleep(500)
        saveScreenshot("03-accounts-list.png")

        // Open Settings tab
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.waitForIdle()
        saveScreenshot("04-settings.png")

        // Back to Accounts & open Add menu
        composeRule.onNodeWithText("Accounts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Add account").performClick()
        composeRule.waitForIdle()
        saveScreenshot("05-add-menu.png")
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
